package dev.aetherforged.block.entity;

import dev.aetherforged.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jetbrains.annotations.Nullable;

public class AetherCableBlockEntity extends BlockEntity {
    public static final int TRANSFER_RATE = 5_000; // 5 kFE/t
    private static final int INPUT_LOCK_TICKS = 4;

    private final EnergyStorage energyStorage = new EnergyStorage(TRANSFER_RATE, TRANSFER_RATE, TRANSFER_RATE);
    private final int[] inputCooldown = new int[6];
    private final IEnergyStorage[] sidedWrappers = new IEnergyStorage[6];
    private int blockedMask = 0;

    public AetherCableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AETHER_CABLE.get(), pos, state);
        for (Direction dir : Direction.values()) {
            this.sidedWrappers[dir.ordinal()] = new SidedEnergyWrapper(dir);
        }
    }

    public boolean isSideBlocked(Direction dir) {
        return (blockedMask & (1 << dir.ordinal())) != 0;
    }

    public void setSideBlocked(Direction dir, boolean blocked) {
        int bit = 1 << dir.ordinal();
        int updated = blocked ? (blockedMask | bit) : (blockedMask & ~bit);
        if (updated != blockedMask) {
            blockedMask = updated;
            setChanged();
        }
    }

    public boolean toggleSideBlocked(Direction dir) {
        boolean next = !isSideBlocked(dir);
        setSideBlocked(dir, next);
        return next;
    }

    @Nullable
    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        if (side != null && isSideBlocked(side)) {
            return null;
        }
        return side != null ? sidedWrappers[side.ordinal()] : energyStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AetherCableBlockEntity be) {
        for (int i = 0; i < 6; i++) {
            if (be.inputCooldown[i] > 0) {
                be.inputCooldown[i]--;
            }
        }
        if (be.energyStorage.getEnergyStored() <= 0) {
            return;
        }

        boolean changed = false;
        // First pass: push to non-cable energy consumers (machines, storage cubes)
        for (Direction dir : Direction.values()) {
            if (be.isSideBlocked(dir)) continue;
            if (be.inputCooldown[dir.ordinal()] > 0) continue;
            if (be.energyStorage.getEnergyStored() <= 0) break;
            BlockPos targetPos = pos.relative(dir);
            BlockEntity neighborBe = level.getBlockEntity(targetPos);
            if (neighborBe instanceof AetherCableBlockEntity) {
                continue;
            }
            IEnergyStorage neighbor = level.getCapability(Capabilities.EnergyStorage.BLOCK, targetPos, dir.getOpposite());
            if (neighbor != null && neighbor.canReceive()) {
                int toSend = Math.min(TRANSFER_RATE, be.energyStorage.getEnergyStored());
                int accepted = neighbor.receiveEnergy(toSend, false);
                if (accepted > 0) {
                    be.energyStorage.extractEnergy(accepted, false);
                    changed = true;
                }
            }
        }

        // Second pass: push smoothly along adjacent cables
        for (Direction dir : Direction.values()) {
            if (be.isSideBlocked(dir)) continue;
            if (be.inputCooldown[dir.ordinal()] > 0) continue;
            if (be.energyStorage.getEnergyStored() <= 0) break;
            BlockPos targetPos = pos.relative(dir);
            if (level.getBlockEntity(targetPos) instanceof AetherCableBlockEntity other) {
                if (other.isSideBlocked(dir.getOpposite())) continue;
                int myEnergy = be.energyStorage.getEnergyStored();
                int otherEnergy = other.energyStorage.getEnergyStored();
                if (myEnergy > otherEnergy + 1) {
                    int diff = (myEnergy - otherEnergy) / 2;
                    int toSend = Math.min(TRANSFER_RATE, diff);
                    IEnergyStorage targetStorage = other.getEnergyStorage(dir.getOpposite());
                    if (targetStorage != null) {
                        int accepted = targetStorage.receiveEnergy(toSend, false);
                        if (accepted > 0) {
                            be.energyStorage.extractEnergy(accepted, false);
                            other.setChanged();
                            changed = true;
                        }
                    }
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
            if (isSideBlocked(side)) {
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
            if (isSideBlocked(side)) {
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
            return !isSideBlocked(side) && energyStorage.canExtract();
        }

        @Override
        public boolean canReceive() {
            return !isSideBlocked(side) && energyStorage.canReceive();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Energy", energyStorage.serializeNBT(registries));
        tag.putInt("BlockedMask", blockedMask);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Energy")) {
            energyStorage.deserializeNBT(registries, tag.get("Energy"));
        }
        blockedMask = tag.getInt("BlockedMask");
    }
}
