package dev.aetherforged.item;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.UseAction;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class HearthstoneItem extends Item {
    private static final int COOLDOWN_TICKS = 20 * 10; // 10 seconds
    private static final int CHANNEL_TICKS = 50;       // 2.5 seconds hold to teleport

    public HearthstoneItem(Settings settings) {
        super(settings);
    }

    @Override
    public int getMaxUseTime(ItemStack stack, LivingEntity user) {
        return CHANNEL_TICKS;
    }

    @Override
    public UseAction getUseAction(ItemStack stack) {
        return UseAction.BOW;
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        user.setCurrentHand(hand);
        return ActionResult.CONSUME;
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        if (world.isClient() || !(user instanceof ServerPlayerEntity player)) {
            return;
        }

        ServerWorld serverWorld = (ServerWorld) world;
        int elapsed = CHANNEL_TICKS - remainingUseTicks;
        double progress = (double) elapsed / CHANNEL_TICKS;

        // Swirling portal ring around the player while channeling
        double angle = elapsed * 0.45;
        double radius = 0.85 * (1.0 - 0.35 * progress);
        double px = player.getX() + Math.cos(angle) * radius;
        double py = player.getY() + 0.35 + (progress * 1.45);
        double pz = player.getZ() + Math.sin(angle) * radius;
        serverWorld.spawnParticles(ParticleTypes.PORTAL, px, py, pz, 2, 0.05, 0.05, 0.05, 0.02);

        if (elapsed % 5 == 0) {
            serverWorld.spawnParticles(ParticleTypes.END_ROD, px, py, pz, 1, 0.03, 0.03, 0.03, 0.01);
        }

        // Rising amethyst chime every 0.5s while holding
        if (elapsed % 10 == 0 && remainingUseTicks > 0) {
            float pitch = 0.8F + (float) (progress * 0.9F);
            serverWorld.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME,
                    SoundCategory.PLAYERS, 0.55F, pitch);
        }

        // Live countdown on action bar
        if (elapsed % 2 == 0) {
            double secondsLeft = Math.max(0.0, remainingUseTicks / 20.0);
            player.sendMessage(
                    Text.translatable("message.aetherforged.hearthstone_channeling",
                            String.format(Locale.ROOT, "%.1f", secondsLeft))
                            .formatted(Formatting.AQUA),
                    true
            );
        }
    }

    @Override
    public boolean onStoppedUsing(ItemStack stack, World world, LivingEntity user, int remainingUseTicks) {
        if (!world.isClient() && user instanceof ServerPlayerEntity player && remainingUseTicks > 0) {
            player.sendMessage(
                    Text.translatable("message.aetherforged.hearthstone_canceled").formatted(Formatting.GRAY),
                    true
            );
        }
        return false;
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        if (world.isClient() || !(user instanceof ServerPlayerEntity player)) {
            return stack;
        }

        ServerWorld originWorld = (ServerWorld) world;
        MinecraftServer server = originWorld.getServer();

        BlockPos targetPos = player.getSpawnPointPosition();
        RegistryKey<World> targetDim = player.getSpawnPointDimension();
        ServerWorld targetWorld = targetDim != null ? server.getWorld(targetDim) : null;

        // Fall back to Overworld world spawn if the player has no personal bed/anchor
        if (targetPos == null || targetWorld == null) {
            targetWorld = server.getOverworld();
            targetPos = targetWorld.getSpawnPos();
        }

        // Origin departure burst
        originWorld.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_ENDERMAN_TELEPORT,
                SoundCategory.PLAYERS, 0.9F, 1.0F);
        originWorld.spawnParticles(ParticleTypes.PORTAL,
                player.getX(), player.getY() + 1.0, player.getZ(),
                30, 0.45, 0.8, 0.45, 0.25);

        // Teleport safely above the target block center
        double destX = targetPos.getX() + 0.5;
        double destY = targetPos.getY() + 0.6;
        double destZ = targetPos.getZ() + 0.5;
        player.teleport(targetWorld, destX, destY, destZ, Set.of(), player.getYaw(), player.getPitch(), false);
        player.setVelocity(0.0, 0.0, 0.0);
        player.fallDistance = 0.0F;

        // Arrival chime & glow
        targetWorld.playSound(null, targetPos, SoundEvents.BLOCK_AMETHYST_BLOCK_RESONATE,
                SoundCategory.PLAYERS, 1.0F, 1.1F);
        targetWorld.spawnParticles(ParticleTypes.END_ROD,
                destX, destY + 0.8, destZ,
                24, 0.5, 0.7, 0.5, 0.05);

        player.getItemCooldownManager().set(stack, COOLDOWN_TICKS);
        player.sendMessage(
                Text.translatable("message.aetherforged.hearthstone_used").formatted(Formatting.LIGHT_PURPLE),
                true
        );
        return stack;
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.translatable("tooltip.aetherforged.hearthstone.desc").formatted(Formatting.GRAY));
        tooltip.add(Text.translatable("tooltip.aetherforged.hearthstone.hold_hint").formatted(Formatting.DARK_GRAY));
        tooltip.add(Text.translatable("tooltip.aetherforged.hearthstone.cooldown").formatted(Formatting.DARK_GRAY));
    }
}
