package dev.aetherforged.registry;

import dev.aetherforged.AetherforgedMod;
import dev.aetherforged.block.entity.AetherCableBlockEntity;
import dev.aetherforged.block.entity.AetherCubeBlockEntity;
import dev.aetherforged.block.entity.AetherFuelerBlockEntity;
import dev.aetherforged.block.entity.AetherInfuserBlockEntity;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AetherforgedMod.MOD_ID);

    public static final Supplier<BlockEntityType<AetherFuelerBlockEntity>> AETHER_FUELER =
            BLOCK_ENTITIES.register(
                    "aether_fueler",
                    () -> BlockEntityType.Builder.of(AetherFuelerBlockEntity::new, ModBlocks.AETHER_FUELER.get()).build(null)
            );

    public static final Supplier<BlockEntityType<AetherInfuserBlockEntity>> AETHER_INFUSER =
            BLOCK_ENTITIES.register(
                    "aether_infuser",
                    () -> BlockEntityType.Builder.of(AetherInfuserBlockEntity::new, ModBlocks.AETHER_INFUSER.get()).build(null)
            );

    public static final Supplier<BlockEntityType<AetherCableBlockEntity>> AETHER_CABLE =
            BLOCK_ENTITIES.register(
                    "aether_cable",
                    () -> BlockEntityType.Builder.of(AetherCableBlockEntity::new, ModBlocks.AETHER_CABLE.get()).build(null)
            );

    public static final Supplier<BlockEntityType<AetherCubeBlockEntity>> AETHER_CUBE =
            BLOCK_ENTITIES.register(
                    "aether_cube",
                    () -> BlockEntityType.Builder.of(
                            AetherCubeBlockEntity::new,
                            ModBlocks.AETHER_CUBE_TIER_1.get(),
                            ModBlocks.AETHER_CUBE_TIER_2.get(),
                            ModBlocks.AETHER_CUBE_TIER_3.get()
                    ).build(null)
            );

    private ModBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
