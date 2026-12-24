package dev.aetherforged.block.entity;

import dev.aetherforged.block.AetherCubeBlock;
import dev.aetherforged.menu.AetherCubeMenu;
import dev.aetherforged.registry.ModBlockEntities;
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

public class AetherCubeBlockEntity extends BlockEntity implements MenuProvider {
    private final int tier;
    private final int capacity;
    private final int maxTransfer;
    private final EnergyStorage energyStorage;

    // Split 32-bit ints into low/high 16-bit halves so ContainerData never overflows on 100k–500k FE
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyStorage.getEnergyStored() & 0xFFFF;
                case 1 -> (energyStorage.getEnergyStored() >>> 16) & 0xFFFF;
                case 2 -> capacity & 0xFFFF;
                case 3 -> (capacity >>> 16) & 0xFFFF;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            // Client-side sync handled inside AetherCubeMenu
        }

        @Override
        public int getCount() {
            return 4;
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
    }

    public int getTier() {
        return tier;
    }

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AetherCubeBlockEntity be) {
        if (be.energyStorage.getEnergyStored() <= 0) {
            return;
        }
        boolean changed = false;
        for (Direction dir : Direction.values()) {
            if (be.energyStorage.getEnergyStored() <= 0) break;
            BlockPos targetPos = pos.relative(dir);
            BlockEntity neighborBe = level.getBlockEntity(targetPos);
            // Don't ping-pong power into another storage cube of equal/higher tier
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

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Energy", energyStorage.serializeNBT(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Energy")) {
            energyStorage.deserializeNBT(registries, tag.get("Energy"));
        }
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
