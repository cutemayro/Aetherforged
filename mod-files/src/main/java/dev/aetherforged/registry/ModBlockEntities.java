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
                    () -> new BlockEntityType<>(AetherFuelerBlockEntity::new, ModBlocks.AETHER_FUELER.get())
            );

    public static final Supplier<BlockEntityType<AetherInfuserBlockEntity>> AETHER_INFUSER =
            BLOCK_ENTITIES.register(
                    "aether_infuser",
                    () -> new BlockEntityType<>(AetherInfuserBlockEntity::new, ModBlocks.AETHER_INFUSER.get())
            );

    public static final Supplier<BlockEntityType<AetherCableBlockEntity>> AETHER_CABLE =
            BLOCK_ENTITIES.register(
                    "aether_cable",
                    () -> new BlockEntityType<>(AetherCableBlockEntity::new, ModBlocks.AETHER_CABLE.get())
            );

    public static final Supplier<BlockEntityType<AetherCubeBlockEntity>> AETHER_CUBE =
            BLOCK_ENTITIES.register(
                    "aether_cube",
                    () -> new BlockEntityType<>(
                            AetherCubeBlockEntity::new,
                            ModBlocks.AETHER_CUBE_TIER_1.get(),
                            ModBlocks.AETHER_CUBE_TIER_2.get(),
                            ModBlocks.AETHER_CUBE_TIER_3.get()
                    )
            );

    private ModBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
