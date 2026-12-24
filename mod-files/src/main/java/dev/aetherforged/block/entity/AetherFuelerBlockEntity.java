package dev.aetherforged.block.entity;

import dev.aetherforged.block.AetherFuelerBlock;
import dev.aetherforged.menu.AetherFuelerMenu;
import dev.aetherforged.registry.ModBlockEntities;
import dev.aetherforged.registry.ModItems;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class AetherFuelerBlockEntity extends BlockEntity implements MenuProvider, SideConfig.Configurable {
    public static final int CAPACITY = 10_000;
    public static final int GENERATION_RATE = 100; // FE/t
    public static final int MAX_BURN_TICKS = 100;  // 100 ticks * 100 FE/t = 10,000 FE per Piece of Aether

    private static final SideConfig.SideMode[] ALLOWED_MODES = {
            SideConfig.SideMode.NONE,
            SideConfig.SideMode.OUTPUT
    };

    private int burnTime = 0;
    private final SideConfig sideConfig = new SideConfig(SideConfig.SideMode.OUTPUT);

    private final ItemStackHandler itemHandler = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(ModItems.AETHER_PIECE.get());
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };

    private final EnergyStorage energyStorage = new EnergyStorage(CAPACITY, 0, GENERATION_RATE) {
        @Override
        public boolean canReceive() {
            return false;
        }
    };

    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> energyStorage.getEnergyStored();
                case 1 -> energyStorage.getMaxEnergyStored();
                case 2 -> burnTime;
                case 3 -> MAX_BURN_TICKS;
                case 4 -> sideConfig.pack();
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> setEnergyStored(value);
                case 2 -> burnTime = value;
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 5;
        }
    };

    public AetherFuelerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AETHER_FUELER.get(), pos, state);
    }

    public ItemStackHandler getItemHandler() {
        return itemHandler;
    }

    @Nullable
    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        if (side != null && !sideConfig.getMode(side).allowsOutput()) {
            return null;
        }
        return energyStorage;
    }

    @Override
    public SideConfig getSideConfig() {
        return sideConfig;
    }

    @Override
    public Direction getFacing() {
        BlockState state = getBlockState();
        if (state.hasProperty(AetherFuelerBlock.FACING)) {
            return state.getValue(AetherFuelerBlock.FACING);
        }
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

    public ContainerData getData() {
        return data;
    }

    private void setEnergyStored(int amount) {
        int clamped = Math.max(0, Math.min(CAPACITY, amount));
        int current = energyStorage.getEnergyStored();
        if (clamped > current) {
            internalReceive(clamped - current);
        } else if (clamped < current) {
            energyStorage.extractEnergy(current - clamped, false);
        }
    }

    private void internalReceive(int amount) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Energy", Math.min(CAPACITY, energyStorage.getEnergyStored() + amount));
        energyStorage.deserializeNBT(this.level != null ? this.level.registryAccess() : null, tag.get("Energy"));
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AetherFuelerBlockEntity be) {
        boolean dirty = false;
        boolean wasLit = state.getValue(AetherFuelerBlock.LIT);

        if (be.burnTime <= 0 && be.energyStorage.getEnergyStored() < CAPACITY) {
            ItemStack fuel = be.itemHandler.getStackInSlot(0);
            if (!fuel.isEmpty() && fuel.is(ModItems.AETHER_PIECE.get())) {
                be.itemHandler.extractItem(0, 1, false);
                be.burnTime = MAX_BURN_TICKS;
                dirty = true;
            }
        }

        if (be.burnTime > 0) {
            be.burnTime--;
            int current = be.energyStorage.getEnergyStored();
            if (current < CAPACITY) {
                int space = CAPACITY - current;
                int toAdd = Math.min(GENERATION_RATE, space);
                be.internalReceive(toAdd);
            }
            dirty = true;
        }

        if (be.energyStorage.getEnergyStored() > 0) {
            for (Direction dir : Direction.values()) {
                if (!be.sideConfig.getMode(dir).allowsOutput()) {
                    continue;
                }
                if (be.energyStorage.getEnergyStored() <= 0) {
                    break;
                }
                BlockPos targetPos = pos.relative(dir);
                IEnergyStorage neighbor = level.getCapability(Capabilities.EnergyStorage.BLOCK, targetPos, dir.getOpposite());
                if (neighbor != null && neighbor.canReceive()) {
                    int maxExtract = Math.min(GENERATION_RATE, be.energyStorage.getEnergyStored());
                    int accepted = neighbor.receiveEnergy(maxExtract, false);
                    if (accepted > 0) {
                        be.energyStorage.extractEnergy(accepted, false);
                        dirty = true;
                    }
                }
            }
        }

        boolean isLit = be.burnTime > 0;
        if (wasLit != isLit) {
            level.setBlock(pos, state.setValue(AetherFuelerBlock.LIT, isLit), Block.UPDATE_ALL);
            dirty = true;
        }

        if (dirty) {
            be.setChanged();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inventory", itemHandler.serializeNBT(registries));
        tag.putInt("BurnTime", burnTime);
        tag.put("Energy", energyStorage.serializeNBT(registries));
        sideConfig.save(tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inventory")) {
            itemHandler.deserializeNBT(registries, tag.getCompound("Inventory"));
        }
        burnTime = tag.getInt("BurnTime");
        if (tag.contains("Energy")) {
            energyStorage.deserializeNBT(registries, tag.get("Energy"));
        }
        sideConfig.load(tag);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.aetherforged.aether_fueler");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new AetherFuelerMenu(containerId, playerInventory, this, this.data);
    }
}
