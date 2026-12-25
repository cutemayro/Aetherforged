package dev.aetherforged.menu;

import dev.aetherforged.block.entity.AetherFuelerBlockEntity;
import dev.aetherforged.registry.ModBlocks;
import dev.aetherforged.registry.ModItems;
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

public class AetherFuelerMenu extends AbstractContainerMenu {
    private final AetherFuelerBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;

    public AetherFuelerMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                (AetherFuelerBlockEntity) inv.player.level().getBlockEntity(extraData.readBlockPos()),
                new SimpleContainerData(5));
    }

    public AetherFuelerMenu(int containerId, Inventory inv, AetherFuelerBlockEntity entity, ContainerData data) {
        super(ModMenus.AETHER_FUELER.get(), containerId);
        checkContainerDataCount(data, 5);
        this.blockEntity = entity;
        this.level = inv.player.level();
        this.data = data;

        this.addSlot(new SlotItemHandler(entity.getItemHandler(), 0, 56, 35) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return stack.is(ModItems.AETHER_PIECE.get());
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
        return SideConfig.unpackMode(data.get(4), side);
    }

    public boolean isAutoEject() {
        return SideConfig.unpackAutoEject(data.get(4));
    }

    public int getEnergy() { return data.get(0); }
    public int getMaxEnergy() { return data.get(1); }
    public int getBurnTime() { return data.get(2); }
    public int getMaxBurnTime() { return data.get(3); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot sourceSlot = this.slots.get(index);
        if (sourceSlot == null || !sourceSlot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack sourceStack = sourceSlot.getItem();
        ItemStack copy = sourceStack.copy();

        if (index == 0) {
            if (!this.moveItemStackTo(sourceStack, 1, 37, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (sourceStack.is(ModItems.AETHER_PIECE.get())) {
                if (!this.moveItemStackTo(sourceStack, 0, 1, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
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
                player, ModBlocks.AETHER_FUELER.get());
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
