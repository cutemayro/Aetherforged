package dev.aetherforged.network;

import dev.aetherforged.AetherforgedMod;
import dev.aetherforged.util.SideConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record CycleSideConfigPayload(BlockPos pos, int relativeSideOrdinal, boolean reverse)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<CycleSideConfigPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(AetherforgedMod.MOD_ID, "cycle_side_config")
            );

    public static final StreamCodec<FriendlyByteBuf, CycleSideConfigPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC, CycleSideConfigPayload::pos,
                    ByteBufCodecs.VAR_INT, CycleSideConfigPayload::relativeSideOrdinal,
                    ByteBufCodecs.BOOL, CycleSideConfigPayload::reverse,
                    CycleSideConfigPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(CycleSideConfigPayload payload, IPayloadContext context) {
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
            SideConfig.RelativeSide[] sides = SideConfig.RelativeSide.values();
            if (payload.relativeSideOrdinal() < 0 || payload.relativeSideOrdinal() >= sides.length) {
                return;
            }
            if (level.getBlockEntity(pos) instanceof SideConfig.Configurable configurable) {
                SideConfig.RelativeSide relSide = sides[payload.relativeSideOrdinal()];
                Direction worldSide = relSide.toWorld(configurable.getFacing());
                configurable.getSideConfig().cycle(
                        worldSide,
                        configurable.getAllowedSideModes(),
                        payload.reverse()
                );
                configurable.onSideConfigChanged(worldSide);
            }
        });
    }
}
