package dev.aetherforged.menu;

import dev.aetherforged.block.entity.AetherInfuserBlockEntity;
import dev.aetherforged.registry.ModBlocks;
import dev.aetherforged.registry.ModMenus;
import dev.aetherforged.util.SideConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.SlotItemHandler;

public class AetherInfuserMenu extends AbstractContainerMenu {
    private final AetherInfuserBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public AetherInfuserMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                (AetherInfuserBlockEntity) inv.player.level().getBlockEntity(extraData.readBlockPos()),
                new SimpleContainerData(7));
    }

    public AetherInfuserMenu(int containerId, Inventory inv, AetherInfuserBlockEntity entity, ContainerData data) {
        super(ModMenus.AETHER_INFUSER.get(), containerId);
        checkContainerDataCount(data, 7);
        this.blockEntity = entity;
        this.level = inv.player.level();
        this.data = data;

        // Vessel (Input 1 - cyan)
        this.addSlot(new SlotItemHandler(entity.getItemHandler(), AetherInfuserBlockEntity.SLOT_VESSEL, 48, 35));
        // Catalyst (Input 2 - purple)
        this.addSlot(new SlotItemHandler(entity.getItemHandler(), AetherInfuserBlockEntity.SLOT_CATALYST, 72, 35));
        // Output (amber - extract only)
        this.addSlot(new SlotItemHandler(entity.getItemHandler(), AetherInfuserBlockEntity.SLOT_OUTPUT, 128, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        addPlayerInventory(inv);
        addPlayerHotbar(inv);
        addDataSlots(data);
    }

    public BlockPos getBlockPos() {
        return blockEntity.getBlockPos();
    }

    public Direction getFacing() {
        return blockEntity.getFacing();
    }

    public SideConfig.SideMode getSideMode(Direction side) {
        return SideConfig.unpackMode(data.get(6), side);
    }

    public boolean isAutoEject() {
        return SideConfig.unpackAutoEject(data.get(6));
    }

    public int getEnergy() {
        return (data.get(0) & 0xFFFF) | ((data.get(1) & 0xFFFF) << 16);
    }

    public int getMaxEnergy() {
        return Math.max(1, (data.get(2) & 0xFFFF) | ((data.get(3) & 0xFFFF) << 16));
    }

    public int getProgress() {
        return data.get(4);
    }

    public int getMaxProgress() {
        return Math.max(1, data.get(5));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copy = sourceStack.copy();

        if (index < 3) {
            if (!this.moveItemStackTo(sourceStack, 3, 39, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.moveItemStackTo(sourceStack, 0, 2, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (sourceStack.isEmpty()) {
            sourceSlot.set(ItemStack.EMPTY);
        } else {
            sourceSlot.setChanged();
        }
        sourceSlot.onTake(player, sourceStack);
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(this.level, this.blockEntity.getBlockPos()),
                player, ModBlocks.AETHER_INFUSER.get());
    }

    private void addPlayerInventory(Inventory inv) {
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory inv) {
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col, 8 + col * 18, 142));
        }
    }
}
