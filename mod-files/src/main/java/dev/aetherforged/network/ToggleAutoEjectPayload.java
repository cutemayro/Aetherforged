package dev.aetherforged.network;

import dev.aetherforged.AetherforgedMod;
import dev.aetherforged.util.SideConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ToggleAutoEjectPayload(BlockPos pos) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ToggleAutoEjectPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(AetherforgedMod.MOD_ID, "toggle_auto_eject")
            );

    public static final StreamCodec<FriendlyByteBuf, ToggleAutoEjectPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, ToggleAutoEjectPayload::pos,
                    ToggleAutoEjectPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ToggleAutoEjectPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (player == null) {
                return;
            }
            Level level = player.level();
            BlockPos pos = payload.pos();
            if (!level.isLoaded(pos)) {
                return;
            }
            if (player.distanceToSqr(Vec3.atCenterOf(pos)) > 64.0) {
                return;
            }
            if (level.getBlockEntity(pos) instanceof SideConfig.Configurable configurable) {
                configurable.getSideConfig().toggleAutoEject();
                configurable.onSideConfigChanged(configurable.getFacing());
            }
        });
    }
}
