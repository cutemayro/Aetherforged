package dev.aetherforged.block;

import com.mojang.serialization.MapCodec;
import dev.aetherforged.block.entity.AetherCubeBlockEntity;
import dev.aetherforged.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class AetherCubeBlock extends BaseEntityBlock {
    private static final MapCodec<AetherCubeBlock> CODEC =
            simpleCodec(props -> new AetherCubeBlock(1, 100_000, 1_000, props));

    private final int tier;
    private final int capacity;
    private final int maxTransfer;

    public AetherCubeBlock(int tier, int capacity, int maxTransfer, Properties properties) {
        super(properties);
        this.tier = tier;
        this.capacity = capacity;
        this.maxTransfer = maxTransfer;
    }

    public int getTier() {
        return tier;
    }

    public int getCapacity() {
        return capacity;
    }

    public int getMaxTransfer() {
        return maxTransfer;
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AetherCubeBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
            if (level.getBlockEntity(pos) instanceof AetherCubeBlockEntity cube) {
                serverPlayer.openMenu(cube, buf -> {
                    buf.writeBlockPos(pos);
                    buf.writeInt(tier);
                });
            }
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.AETHER_CUBE.get(), AetherCubeBlockEntity::serverTick);
    }
}
