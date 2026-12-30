package dev.aetherforged.registry;

import dev.aetherforged.AetherforgedMod;
import dev.aetherforged.block.AetherCableBlock;
import dev.aetherforged.block.AetherCubeBlock;
import dev.aetherforged.block.AetherFuelerBlock;
import dev.aetherforged.block.AetherInfuserBlock;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AetherforgedMod.MOD_ID);

    public static final DeferredBlock<Block> AETHER_ORE = BLOCKS.registerBlock(
            "aether_ore",
            props -> new DropExperienceBlock(UniformInt.of(2, 5), props),
            BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE_IRON_ORE)
                    .strength(4.5f, 3.0f)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 4)
    );

    public static final DeferredBlock<Block> AETHER_BLOCK = BLOCKS.registerSimpleBlock(
            "aether_block",
            BlockBehaviour.Properties.ofFullCopy(Blocks.AMETHYST_BLOCK)
                    .strength(4.0f, 5.0f)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 7)
    );

    public static final DeferredBlock<AetherFuelerBlock> AETHER_FUELER = BLOCKS.registerBlock(
            "aether_fueler",
            AetherFuelerBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(3.5f, 6.0f)
                    .sound(SoundType.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(AetherFuelerBlock.LIT) ? 12 : 2)
    );

    public static final DeferredBlock<AetherInfuserBlock> AETHER_INFUSER = BLOCKS.registerBlock(
            "aether_infuser",
            AetherInfuserBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(3.5f, 6.0f)
                    .sound(SoundType.DEEPSLATE)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(AetherInfuserBlock.LIT) ? 12 : 2)
    );

    public static final DeferredBlock<AetherCableBlock> AETHER_CABLE = BLOCKS.registerBlock(
            "aether_cable",
            AetherCableBlock::new,
            BlockBehaviour.Properties.of()
                    .strength(1.5f, 3.0f)
                    .sound(SoundType.COPPER)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()
    );

    public static final DeferredBlock<AetherCubeBlock> AETHER_CUBE_TIER_1 = BLOCKS.registerBlock(
            "aether_cube_tier_1",
            props -> new AetherCubeBlock(1, 100_000, 1_000, props),
            BlockBehaviour.Properties.of()
                    .strength(3.5f, 6.0f)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 6)
    );

    public static final DeferredBlock<AetherCubeBlock> AETHER_CUBE_TIER_2 = BLOCKS.registerBlock(
            "aether_cube_tier_2",
            props -> new AetherCubeBlock(2, 250_000, 2_500, props),
            BlockBehaviour.Properties.of()
                    .strength(4.0f, 6.5f)
                    .sound(SoundType.AMETHYST)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 8)
    );

    public static final DeferredBlock<AetherCubeBlock> AETHER_CUBE_TIER_3 = BLOCKS.registerBlock(
            "aether_cube_tier_3",
            props -> new AetherCubeBlock(3, 500_000, 5_000, props),
            BlockBehaviour.Properties.of()
                    .strength(4.5f, 7.0f)
                    .sound(SoundType.AMETHYST)
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> 10)
    );

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
