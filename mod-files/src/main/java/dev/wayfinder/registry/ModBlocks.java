package dev.wayfinder.registry;

import dev.wayfinder.WayfinderMod;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ExperienceDroppingBlock;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.intprovider.UniformIntProvider;

public final class ModBlocks {
    public static final Block AETHER_ORE = registerOreBlock(
            "aether_ore",
            UniformIntProvider.create(2, 5),
            AbstractBlock.Settings.copy(Blocks.DEEPSLATE_IRON_ORE)
                    .strength(4.5f, 3.0f)
                    .requiresTool()
                    .luminance(state -> 4)
    );

    private ModBlocks() {
    }

    private static Block registerOreBlock(String name, UniformIntProvider xpRange, AbstractBlock.Settings settings) {
        Identifier id = Identifier.of(WayfinderMod.MOD_ID, name);
        RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
        Block block = Registry.register(
                Registries.BLOCK,
                blockKey,
                new ExperienceDroppingBlock(xpRange, settings.registryKey(blockKey))
        );

        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
        Registry.register(
                Registries.ITEM,
                itemKey,
                new BlockItem(block, new Item.Settings().registryKey(itemKey).useBlockPrefixedTranslationKey())
        );

        return block;
    }

    public static void registerModBlocks() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries ->
                entries.add(AETHER_ORE)
        );
    }
}
