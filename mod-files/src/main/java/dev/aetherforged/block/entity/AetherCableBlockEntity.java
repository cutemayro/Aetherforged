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

public class AetherCableBlockEntity extends BlockEntity {
    public static final int TRANSFER_RATE = 5_000; // 5 kFE/t

    private final EnergyStorage energyStorage = new EnergyStorage(TRANSFER_RATE, TRANSFER_RATE, TRANSFER_RATE);

    public AetherCableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.AETHER_CABLE.get(), pos, state);
    }

    public IEnergyStorage getEnergyStorage() {
        return energyStorage;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, AetherCableBlockEntity be) {
        int stored = be.energyStorage.getEnergyStored();
        if (stored <= 0) {
            return;
        }

        boolean changed = false;
        // First pass: push to non-cable energy consumers (machines, storage cubes)
        for (Direction dir : Direction.values()) {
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

        // Second pass: balance energy smoothly with adjacent cables
        for (Direction dir : Direction.values()) {
            if (be.energyStorage.getEnergyStored() <= 0) break;
            BlockPos targetPos = pos.relative(dir);
            if (level.getBlockEntity(targetPos) instanceof AetherCableBlockEntity other) {
                int myEnergy = be.energyStorage.getEnergyStored();
                int otherEnergy = other.energyStorage.getEnergyStored();
                if (myEnergy > otherEnergy + 1) {
                    int diff = (myEnergy - otherEnergy) / 2;
                    int toSend = Math.min(TRANSFER_RATE, diff);
                    int accepted = other.energyStorage.receiveEnergy(toSend, false);
                    if (accepted > 0) {
                        be.energyStorage.extractEnergy(accepted, false);
                        other.setChanged();
                        changed = true;
                    }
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
}
