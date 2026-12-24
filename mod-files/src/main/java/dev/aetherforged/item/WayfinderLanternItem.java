package dev.aetherforged.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class WayfinderLanternItem extends Item {
    private static final String KEY_BOUND = "WayfinderBound";
    private static final String KEY_X = "WayfinderX";
    private static final String KEY_Y = "WayfinderY";
    private static final String KEY_Z = "WayfinderZ";
    private static final String KEY_DIM = "WayfinderDim";
    private static final int GUIDE_COOLDOWN_TICKS = 40; // 2 seconds

    public WayfinderLanternItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide()) {
            return InteractionResultHolder.success(stack);
        }

        ServerLevel serverLevel = (ServerLevel) level;
        ServerPlayer serverPlayer = (ServerPlayer) player;
        String currentDim = serverLevel.dimension().location().toString();

        // Sneak + Right-Click: Bind current coordinates as the lantern's waypoint
        if (serverPlayer.isShiftKeyDown()) {
            BlockPos pos = serverPlayer.blockPosition();
            CompoundTag nbt = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            nbt.putBoolean(KEY_BOUND, true);
            nbt.putInt(KEY_X, pos.getX());
            nbt.putInt(KEY_Y, pos.getY());
            nbt.putInt(KEY_Z, pos.getZ());
            nbt.putString(KEY_DIM, currentDim);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(nbt));

            serverLevel.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.15F);
            serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    serverPlayer.getX(), serverPlayer.getY() + 1.1, serverPlayer.getZ(),
                    18, 0.45, 0.45, 0.45, 0.03);
            serverPlayer.displayClientMessage(
                    Component.translatable("message.aetherforged.bound", pos.getX(), pos.getY(), pos.getZ())
                            .withStyle(ChatFormatting.AQUA),
                    true
            );
            return InteractionResultHolder.success(stack);
        }

        // Regular Right-Click: Show Spirit Trail & compass distance toward waypoint
        CompoundTag nbt = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (!nbt.getBoolean(KEY_BOUND)) {
            serverPlayer.displayClientMessage(
                    Component.translatable("message.aetherforged.unbound").withStyle(ChatFormatting.GRAY),
                    true
            );
            return InteractionResultHolder.success(stack);
        }

        String savedDim = nbt.getString(KEY_DIM);
        if (!savedDim.equals(currentDim)) {
            serverLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.NOTE_BLOCK_BASS.value(),
                    SoundSource.PLAYERS, 0.8F, 0.7F);
            serverPlayer.displayClientMessage(
                    Component.translatable("message.aetherforged.other_dimension").withStyle(ChatFormatting.RED),
                    true
            );
            return InteractionResultHolder.success(stack);
        }

        int tx = nbt.getInt(KEY_X);
        int ty = nbt.getInt(KEY_Y);
        int tz = nbt.getInt(KEY_Z);
        Vec3 start = serverPlayer.position().add(0.0, 1.2, 0.0);
        Vec3 target = new Vec3(tx + 0.5, ty + 1.0, tz + 0.5);
        Vec3 delta = target.subtract(start);
        double distance = Math.sqrt(delta.x * delta.x + delta.y * delta.y + delta.z * delta.z);
        String direction = toCardinalDirection(delta.x, delta.z);

        // Spawn a glowing spirit trail pointing toward the waypoint
        if (distance > 1.5) {
            Vec3 dir = delta.normalize();
            int steps = Math.min(18, (int) Math.ceil(distance * 1.5));
            for (int i = 1; i <= steps; i++) {
                double dist = 0.65 * i;
                Vec3 point = start.add(dir.scale(dist));
                serverLevel.sendParticles(ParticleTypes.END_ROD,
                        point.x, point.y, point.z,
                        1, 0.04, 0.04, 0.04, 0.0);
                if (i % 3 == 0) {
                    serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                            point.x, point.y, point.z,
                            1, 0.03, 0.03, 0.03, 0.01);
                }
            }
        }

        // Brief Speed I burst on the ground for brisk exploration
        if (serverPlayer.onGround() && distance > 8.0) {
            serverPlayer.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false));
        }

        serverLevel.playSound(null, serverPlayer.blockPosition(), SoundEvents.EXPERIENCE_ORB_PICKUP,
                SoundSource.PLAYERS, 0.7F, 1.25F);
        serverPlayer.getCooldowns().addCooldown(this, GUIDE_COOLDOWN_TICKS);

        serverPlayer.displayClientMessage(
                Component.translatable("message.aetherforged.distance", Math.round(distance), direction)
                        .withStyle(ChatFormatting.GOLD),
                true
        );
        return InteractionResultHolder.success(stack);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        CompoundTag nbt = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return nbt.getBoolean(KEY_BOUND) || super.isFoil(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        CompoundTag nbt = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (nbt.getBoolean(KEY_BOUND)) {
            tooltip.add(Component.translatable("tooltip.aetherforged.lantern.bound",
                    nbt.getInt(KEY_X), nbt.getInt(KEY_Y), nbt.getInt(KEY_Z))
                    .withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("tooltip.aetherforged.lantern.unbound")
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltip.add(Component.translatable("tooltip.aetherforged.lantern.bind_hint")
                .withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.translatable("tooltip.aetherforged.lantern.guide_hint")
                .withStyle(ChatFormatting.DARK_GRAY));
    }

    private static String toCardinalDirection(double dx, double dz) {
        if (Math.abs(dx) < 0.5 && Math.abs(dz) < 0.5) {
            return "Here";
        }
        double angle = Math.toDegrees(Math.atan2(dx, -dz)); // 0 = N (-Z), 90 = E (+X)
        if (angle < 0) angle += 360.0;
        String[] dirs = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        int idx = (int) Math.round(angle / 45.0) % 8;
        return dirs[idx];
    }
}
