package dev.aetherforged.registry;

import dev.aetherforged.AetherforgedMod;
import dev.aetherforged.block.AetherFuelerBlock;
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

    private ModBlocks() {
    }

    public static void register(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}
