package dev.aetherforged.menu;

import dev.aetherforged.block.entity.AetherCubeBlockEntity;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class AetherCubeMenu extends AbstractContainerMenu {
    private final AetherCubeBlockEntity blockEntity;
    private final Level level;
    private final ContainerData data;
    private final int tier;

    public AetherCubeMenu(int containerId, Inventory inv, FriendlyByteBuf extraData) {
        this(containerId, inv,
                (AetherCubeBlockEntity) inv.player.level().getBlockEntity(extraData.readBlockPos()),
                new SimpleContainerData(5),
                extraData.readInt());
    }

    public AetherCubeMenu(int containerId, Inventory inv, AetherCubeBlockEntity entity, ContainerData data, int tier) {
        super(ModMenus.AETHER_CUBE.get(), containerId);
        checkContainerDataCount(data, 5);
        this.blockEntity = entity;
        this.level = inv.player.level();
        this.data = data;
        this.tier = tier;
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

    public int getTier() {
        return tier;
    }

    public int getEnergy() {
        return (data.get(0) & 0xFFFF) | ((data.get(1) & 0xFFFF) << 16);
    }

    public int getMaxEnergy() {
        return Math.max(1, (data.get(2) & 0xFFFF) | ((data.get(3) & 0xFFFF) << 16));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(
                ContainerLevelAccess.create(this.level, this.blockEntity.getBlockPos()),
                player,
                this.blockEntity.getBlockState().getBlock()
        );
    }
}
