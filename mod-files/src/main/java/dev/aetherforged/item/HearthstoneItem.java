package dev.aetherforged.item;

import java.util.Locale;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class HearthstoneItem extends Item {
    private static final int COOLDOWN_TICKS = 20 * 10; // 10 seconds
    private static final int CHANNEL_TICKS = 50;       // 2.5 seconds hold to teleport

    public HearthstoneItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return CHANNEL_TICKS;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (level.isClientSide() || !(entity instanceof ServerPlayer player)) {
            return;
        }

        ServerLevel serverLevel = (ServerLevel) level;
        int elapsed = CHANNEL_TICKS - remainingUseDuration;
        double progress = (double) elapsed / CHANNEL_TICKS;

        // Swirling portal ring around the player while channeling
        double angle = elapsed * 0.45;
        double radius = 0.85 * (1.0 - 0.35 * progress);
        double px = player.getX() + Math.cos(angle) * radius;
        double py = player.getY() + 0.35 + (progress * 1.45);
        double pz = player.getZ() + Math.sin(angle) * radius;
        serverLevel.sendParticles(ParticleTypes.PORTAL, px, py, pz, 2, 0.05, 0.05, 0.05, 0.02);

        if (elapsed % 5 == 0) {
            serverLevel.sendParticles(ParticleTypes.END_ROD, px, py, pz, 1, 0.03, 0.03, 0.03, 0.01);
        }

        // Rising amethyst chime every 0.5s while holding
        if (elapsed % 10 == 0 && remainingUseDuration > 0) {
            float pitch = 0.8F + (float) (progress * 0.9F);
            serverLevel.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.PLAYERS, 0.55F, pitch);
        }

        // Live countdown on action bar
        if (elapsed % 2 == 0) {
            double secondsLeft = Math.max(0.0, remainingUseDuration / 20.0);
            player.displayClientMessage(
                    Component.translatable("message.aetherforged.hearthstone_channeling",
                            String.format(Locale.ROOT, "%.1f", secondsLeft))
                            .withStyle(ChatFormatting.AQUA),
                    true
            );
        }
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!level.isClientSide() && entity instanceof ServerPlayer player && timeLeft > 0) {
            player.displayClientMessage(
                    Component.translatable("message.aetherforged.hearthstone_canceled").withStyle(ChatFormatting.GRAY),
                    true
            );
        }
        return false;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        if (level.isClientSide() || !(entity instanceof ServerPlayer player)) {
            return stack;
        }

        ServerLevel originLevel = (ServerLevel) level;
        MinecraftServer server = originLevel.getServer();

        BlockPos targetPos = player.getRespawnPosition();
        ResourceKey<Level> targetDim = player.getRespawnDimension();
        ServerLevel targetLevel = targetDim != null ? server.getLevel(targetDim) : null;

        // Fall back to Overworld world spawn if the player has no personal bed/anchor
        if (targetPos == null || targetLevel == null) {
            targetLevel = server.overworld();
            targetPos = targetLevel.getSharedSpawnPos();
        }

        // Origin departure burst
        originLevel.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT,
                SoundSource.PLAYERS, 0.9F, 1.0F);
        originLevel.sendParticles(ParticleTypes.PORTAL,
                player.getX(), player.getY() + 1.0, player.getZ(),
                30, 0.45, 0.8, 0.45, 0.25);

        // Teleport safely above the target block center
        double destX = targetPos.getX() + 0.5;
        double destY = targetPos.getY() + 0.6;
        double destZ = targetPos.getZ() + 0.5;
        player.teleportTo(targetLevel, destX, destY, destZ, Set.of(), player.getYRot(), player.getXRot(), false);
        player.setDeltaMovement(0.0, 0.0, 0.0);
        player.fallDistance = 0.0F;

        // Arrival chime & glow
        targetLevel.playSound(null, targetPos, SoundEvents.AMETHYST_BLOCK_RESONATE,
                SoundSource.PLAYERS, 1.0F, 1.1F);
        targetLevel.sendParticles(ParticleTypes.END_ROD,
                destX, destY + 0.8, destZ,
                24, 0.5, 0.7, 0.5, 0.05);

        player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
        player.displayClientMessage(
                Component.translatable("message.aetherforged.hearthstone_used").withStyle(ChatFormatting.LIGHT_PURPLE),
                true
        );
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.aetherforged.hearthstone.desc").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.aetherforged.hearthstone.hold_hint").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.aetherforged.hearthstone.cooldown").withStyle(ChatFormatting.DARK_GRAY));
    }
}
