package dev.aetherforged.block.entity;

import dev.aetherforged.block.AetherCubeBlock;
import dev.aetherforged.menu.AetherCubeMenu;
import dev.aetherforged.registry.ModBlockEntities;
import dev.aetherforged.util.SideConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

public class AetherCubeBlockEntity extends BlockEntity implements MenuProvider, SideConfig.Configurable {
    private static final int INPUT_LOCK_TICKS = 10;
    private static final SideConfig.SideMode[] ALLOWED_MODES = {
            SideConfig.SideMode.NONE,
            SideConfig.SideMode.INPUT,
            SideConfig.SideMode.OUTPUT,
            SideConfig.SideMode.BOTH
    };

    private final int tier;
    private final int capacity;
    private final int maxTransfer;
    private final EnergyStorage energyStorage;
    private final SideConfig sideConfig = new SideConfig(SideConfig.SideMode.BOTH);
    private final int[] inputCooldown = new int[6];
    private final IEnergyStorage[] sidedWrappers = new IEnergyStorage[6];

    // Split 32-bit ints into low/high 16-bit halves so ContainerData never overflows on 100k–500k FE
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyStorage.getEnergyStored() & 0xFFFF;
                case 1 -> (energyStorage.getEnergyStored() >>> 16) & 0xFFFF;
                case 2 -> capacity & 0xFFFF;
                case 3 -> (capacity >>> 16) & 0xFFFF;
                case 4 -> sideConfig.pack();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // Client-side sync handled inside AetherCubeMenu
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public AetherCubeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AETHER_CUBE.get(), pos, state);
        if (state.getBlock() instanceof AetherCubeBlock cube) {
            this.tier = cube.getTier();
            this.capacity = cube.getCapacity();
            this.maxTransfer = cube.getMaxTransfer();
        } else {
            this.tier = 1;
            this.capacity = 100_000;
            this.maxTransfer = 1_000;
        }
        this.energyStorage = new EnergyStorage(this.capacity, this.maxTransfer, this.maxTransfer);
        for (Direction dir : Direction.values()) {
            this.sidedWrappers[dir.ordinal()] = new SidedEnergyWrapper(dir);
        }
    }

    public int getTier() {
        return tier;
    }

    @Override
    public SideConfig getSideConfig() {
        return sideConfig;
    }

    @Override
    public Direction getFacing() {
        return Direction.NORTH;
    }

    @Override
    public SideConfig.SideMode[] getAllowedSideModes() {
        return ALLOWED_MODES;
    }

    @Override
    public void onSideConfigChanged(Direction worldSide) {
        setChanged();
        if (this.level != null) {
            this.level.invalidateCapabilities(this.worldPosition);
            this.level.updateNeighborsAt(this.worldPosition, this.getBlockState().getBlock());
        }
    }

    @Nullable
    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        if (side != null && sideConfig.getMode(side) == SideConfig.SideMode.NONE) {
            return null;
        }
        return side != null ? sidedWrappers[side.ordinal()] : energyStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AetherCubeBlockEntity be) {
        for (int i = 0; i < 6; i++) {
            if (be.inputCooldown[i] > 0) {
                be.inputCooldown[i]--;
            }
        }
        if (be.energyStorage.getEnergyStored() <= 0) {
            return;
        }
        boolean changed = false;
        for (Direction dir : Direction.values()) {
            SideConfig.SideMode mode = be.sideConfig.getMode(dir);
            if (!mode.allowsOutput()) {
                continue;
            }
            // Never push energy right back into a BOTH face that is actively feeding us
            if (mode == SideConfig.SideMode.BOTH && be.inputCooldown[dir.ordinal()] > 0) {
                continue;
            }
            if (be.energyStorage.getEnergyStored() <= 0) break;
            BlockPos targetPos = pos.relative(dir);
            BlockEntity neighborBe = level.getBlockEntity(targetPos);
            if (neighborBe instanceof AetherCubeBlockEntity other && other.getTier() >= be.tier
                    && other.energyStorage.getEnergyStored() >= be.energyStorage.getEnergyStored()) {
                continue;
            }
            IEnergyStorage neighbor = level.getCapability(Capabilities.EnergyStorage.BLOCK, targetPos, dir.getOpposite());
            if (neighbor != null && neighbor.canReceive()) {
                int toSend = Math.min(be.maxTransfer, be.energyStorage.getEnergyStored());
                int accepted = neighbor.receiveEnergy(toSend, false);
                if (accepted > 0) {
                    be.energyStorage.extractEnergy(accepted, false);
                    changed = true;
                }
            }
        }
        if (changed) {
            be.setChanged();
        }
    }

    private class SidedEnergyWrapper implements IEnergyStorage {
        private final Direction side;

        private SidedEnergyWrapper(Direction side) {
            this.side = side;
        }

        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            if (!sideConfig.getMode(side).allowsInput()) {
                return 0;
            }
            int accepted = energyStorage.receiveEnergy(toReceive, simulate);
            if (!simulate && accepted > 0) {
                inputCooldown[side.ordinal()] = INPUT_LOCK_TICKS;
                setChanged();
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            if (!sideConfig.getMode(side).allowsOutput()) {
                return 0;
            }
            int extracted = energyStorage.extractEnergy(toExtract, simulate);
            if (!simulate && extracted > 0) {
                setChanged();
            }
            return extracted;
        }

        @Override
        public int getEnergyStored() {
            return energyStorage.getEnergyStored();
        }

        @Override
        public int getMaxEnergyStored() {
            return energyStorage.getMaxEnergyStored();
        }

        @Override
        public boolean canExtract() {
            return sideConfig.getMode(side).allowsOutput() && energyStorage.canExtract();
        }

        @Override
        public boolean canReceive() {
            return sideConfig.getMode(side).allowsInput() && energyStorage.canReceive();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Energy", energyStorage.serializeNBT(registries));
        sideConfig.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Energy")) {
            energyStorage.deserializeNBT(registries, tag.get("Energy"));
        }
        sideConfig.load(tag);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.aetherforged.aether_cube_tier_" + tier);
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AetherCubeMenu(containerId, playerInventory, this, this.data, this.tier);
    }
}
