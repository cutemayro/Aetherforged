package dev.aetherforged.item;

import dev.aetherforged.block.AetherCableBlock;
import dev.aetherforged.block.AetherCubeBlock;
import dev.aetherforged.block.AetherFuelerBlock;
import dev.aetherforged.block.entity.AetherCableBlockEntity;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class AetherWrenchItem extends Item {
    private static final double ARM_THRESHOLD = 0.1875; // 3/16 block (outside 6x6x6 core)

    public AetherWrenchItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        Player player = context.getPlayer();

        if (player == null) {
            return InteractionResult.PASS;
        }

        // Shift + Right-Click: dismantle Aetherforged machines, cubes, and cables
        if (player.isShiftKeyDown()
                && (block instanceof AetherCableBlock
                || block instanceof AetherCubeBlock
                || block instanceof AetherFuelerBlock)) {
            if (!level.isClientSide()) {
                ItemStack drop = new ItemStack(block);
                if (!player.getAbilities().instabuild) {
                    player.getInventory().placeItemBackInInventory(drop);
                }
                level.removeBlock(pos, false);
                level.playSound(
                        null,
                        pos,
                        SoundEvents.ITEM_PICKUP,
                        SoundSource.PLAYERS,
                        0.7F,
                        1.1F
                );
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        // Right-Click on Aether Cable: toggle connection on targeted side
        if (block instanceof AetherCableBlock cableBlock) {
            if (!level.isClientSide() && level.getBlockEntity(pos) instanceof AetherCableBlockEntity cableBe) {
                Direction targetSide = getTargetDirection(context, pos);
                boolean nowBlocked = cableBe.toggleSideBlocked(targetSide);

                // Keep neighboring Aether Cable in sync so no half-arms remain
                BlockPos neighborPos = pos.relative(targetSide);
                if (level.getBlockState(neighborPos).getBlock() instanceof AetherCableBlock neighborCable
                        && level.getBlockEntity(neighborPos) instanceof AetherCableBlockEntity neighborBe) {
                    neighborBe.setSideBlocked(targetSide.getOpposite(), nowBlocked);
                    level.invalidateCapabilities(neighborPos);
                    neighborCable.refreshConnections(level, neighborPos);
                }

                level.invalidateCapabilities(pos);
                cableBlock.refreshConnections(level, pos);

                level.playSound(
                        null,
                        pos,
                        SoundEvents.UI_BUTTON_CLICK.value(),
                        SoundSource.BLOCKS,
                        0.6F,
                        nowBlocked ? 0.75F : 1.25F
                );

                String sideName = targetSide.getName().toUpperCase(Locale.ROOT);
                String key = nowBlocked
                        ? "message.aetherforged.wrench_disconnected"
                        : "message.aetherforged.wrench_connected";
                player.displayClientMessage(Component.translatable(key, sideName), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        return InteractionResult.PASS;
    }

    private static Direction getTargetDirection(UseOnContext context, BlockPos pos) {
        Vec3 hit = context.getClickLocation();
        double dx = hit.x - (pos.getX() + 0.5);
        double dy = hit.y - (pos.getY() + 0.5);
        double dz = hit.z - (pos.getZ() + 0.5);

        double ax = Math.abs(dx);
        double ay = Math.abs(dy);
        double az = Math.abs(dz);
        double max = Math.max(ax, Math.max(ay, az));

        // If player clicked along one of the cable arms, pick that arm's direction
        if (max > ARM_THRESHOLD) {
            if (ax >= ay && ax >= az) {
                return dx >= 0 ? Direction.EAST : Direction.WEST;
            } else if (ay >= ax && ay >= az) {
                return dy >= 0 ? Direction.UP : Direction.DOWN;
            } else {
                return dz >= 0 ? Direction.SOUTH : Direction.NORTH;
            }
        }

        // Otherwise fall back to the clicked face on the center core
        return context.getClickedFace();
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.aetherforged.wrench.toggle_hint")
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("tooltip.aetherforged.wrench.dismantle_hint")
                .withStyle(ChatFormatting.GRAY));
    }
}
