package dev.aetherforged.registry;

import dev.aetherforged.AetherforgedMod;
import dev.aetherforged.block.entity.AetherFuelerBlockEntity;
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

    private ModBlockEntities() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCK_ENTITIES.register(modEventBus);
    }
}
