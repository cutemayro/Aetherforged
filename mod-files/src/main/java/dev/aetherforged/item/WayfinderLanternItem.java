package dev.aetherforged.item;

import java.util.List;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class WayfinderLanternItem extends Item {
    private static final String KEY_BOUND = "WayfinderBound";
    private static final String KEY_X = "WayfinderX";
    private static final String KEY_Y = "WayfinderY";
    private static final String KEY_Z = "WayfinderZ";
    private static final String KEY_DIM = "WayfinderDim";
    private static final int GUIDE_COOLDOWN_TICKS = 40; // 2 seconds

    public WayfinderLanternItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);

        if (world.isClient()) {
            return ActionResult.SUCCESS;
        }

        ServerWorld serverWorld = (ServerWorld) world;
        ServerPlayerEntity player = (ServerPlayerEntity) user;
        String currentDim = serverWorld.getRegistryKey().getValue().toString();

        // Sneak + Right-Click: Bind current coordinates as the lantern's waypoint
        if (player.isSneaking()) {
            BlockPos pos = player.getBlockPos();
            NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
            nbt.putBoolean(KEY_BOUND, true);
            nbt.putInt(KEY_X, pos.getX());
            nbt.putInt(KEY_Y, pos.getY());
            nbt.putInt(KEY_Z, pos.getZ());
            nbt.putString(KEY_DIM, currentDim);
            stack.set(DataComponentTypes.CUSTOM_DATA, NbtComponent.of(nbt));

            serverWorld.playSound(null, pos, SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, SoundCategory.PLAYERS, 1.0F, 1.15F);
            serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
                    player.getX(), player.getY() + 1.1, player.getZ(),
                    18, 0.45, 0.45, 0.45, 0.03);
            player.sendMessage(
                    Text.translatable("message.aetherforged.bound", pos.getX(), pos.getY(), pos.getZ())
                            .formatted(Formatting.AQUA),
                    true
            );
            return ActionResult.SUCCESS;
        }

        // Regular Right-Click: Show Spirit Trail & compass distance toward waypoint
        NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
        if (!nbt.getBoolean(KEY_BOUND)) {
            player.sendMessage(
                    Text.translatable("message.aetherforged.unbound").formatted(Formatting.GRAY),
                    true
            );
            return ActionResult.SUCCESS;
        }

        String savedDim = nbt.getString(KEY_DIM);
        if (!savedDim.equals(currentDim)) {
            serverWorld.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(),
                    SoundCategory.PLAYERS, 0.8F, 0.7F);
            player.sendMessage(
                    Text.translatable("message.aetherforged.other_dimension").formatted(Formatting.RED),
                    true
            );
            return ActionResult.SUCCESS;
        }

        int tx = nbt.getInt(KEY_X);
        int ty = nbt.getInt(KEY_Y);
        int tz = nbt.getInt(KEY_Z);
        Vec3d start = player.getPos().add(0.0, 1.2, 0.0);
        Vec3d target = new Vec3d(tx + 0.5, ty + 1.0, tz + 0.5);
        Vec3d delta = target.subtract(start);
        double distance = Math.sqrt(delta.x * delta.x + delta.y * delta.y + delta.z * delta.z);
        String direction = toCardinalDirection(delta.x, delta.z);

        // Spawn a glowing spirit trail pointing toward the waypoint
        if (distance > 1.5) {
            Vec3d dir = delta.normalize();
            int steps = Math.min(18, (int) Math.ceil(distance * 1.5));
            for (int i = 1; i <= steps; i++) {
                double dist = 0.65 * i;
                Vec3d point = start.add(dir.multiply(dist));
                serverWorld.spawnParticles(ParticleTypes.END_ROD,
                        point.x, point.y, point.z,
                        1, 0.04, 0.04, 0.04, 0.0);
                if (i % 3 == 0) {
                    serverWorld.spawnParticles(ParticleTypes.SOUL_FIRE_FLAME,
                            point.x, point.y, point.z,
                            1, 0.03, 0.03, 0.03, 0.01);
                }
            }
        }

        // Brief Speed I burst on the ground for brisk exploration
        if (player.isOnGround() && distance > 8.0) {
            player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 60, 0, true, false));
        }

        serverWorld.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP,
                SoundCategory.PLAYERS, 0.7F, 1.25F);
        player.getItemCooldownManager().set(stack, GUIDE_COOLDOWN_TICKS);

        player.sendMessage(
                Text.translatable("message.aetherforged.distance", Math.round(distance), direction)
                        .formatted(Formatting.GOLD),
                true
        );
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean hasGlint(ItemStack stack) {
        NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
        return nbt.getBoolean(KEY_BOUND) || super.hasGlint(stack);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        NbtCompound nbt = stack.getOrDefault(DataComponentTypes.CUSTOM_DATA, NbtComponent.DEFAULT).copyNbt();
        if (nbt.getBoolean(KEY_BOUND)) {
            tooltip.add(Text.translatable("tooltip.aetherforged.lantern.bound",
                    nbt.getInt(KEY_X), nbt.getInt(KEY_Y), nbt.getInt(KEY_Z))
                    .formatted(Formatting.AQUA));
        } else {
            tooltip.add(Text.translatable("tooltip.aetherforged.lantern.unbound")
                    .formatted(Formatting.GRAY));
        }
        tooltip.add(Text.translatable("tooltip.aetherforged.lantern.bind_hint")
                .formatted(Formatting.DARK_GRAY));
        tooltip.add(Text.translatable("tooltip.aetherforged.lantern.guide_hint")
                .formatted(Formatting.DARK_GRAY));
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
