package dev.aetherforged.registry;

import dev.aetherforged.AetherforgedMod;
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
import net.minecraft.util.Rarity;
import net.minecraft.util.math.intprovider.UniformIntProvider;

public final class ModBlocks {
    public static final Item AETHER_PIECE = registerItem(
            "aether_piece",
            new Item.Settings().rarity(Rarity.UNCOMMON)
    );

    public static final Block AETHER_ORE = registerBlock(
            "aether_ore",
            new ExperienceDroppingBlock(
                    UniformIntProvider.create(2, 5),
                    AbstractBlock.Settings.copy(Blocks.DEEPSLATE_IRON_ORE)
                            .registryKey(RegistryKey.of(RegistryKeys.BLOCK, Identifier.of(AetherforgedMod.MOD_ID, "aether_ore")))
                            .strength(4.5f, 3.0f)
                            .requiresTool()
                            .luminance(state -> 4)
            )
    );

    public static final Block AETHER_BLOCK = registerBlock(
            "aether_block",
            new Block(
                    AbstractBlock.Settings.copy(Blocks.AMETHYST_BLOCK)
                            .registryKey(RegistryKey.of(RegistryKeys.BLOCK, Identifier.of(AetherforgedMod.MOD_ID, "aether_block")))
                            .strength(4.0f, 5.0f)
                            .requiresTool()
                            .luminance(state -> 7)
            )
    );

    private ModBlocks() {
    }

    private static Item registerItem(String name, Item.Settings settings) {
        Identifier id = Identifier.of(AetherforgedMod.MOD_ID, name);
        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
        return Registry.register(Registries.ITEM, itemKey, new Item(settings.registryKey(itemKey)));
    }

    private static Block registerBlock(String name, Block block) {
        Identifier id = Identifier.of(AetherforgedMod.MOD_ID, name);
        RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
        Registry.register(Registries.BLOCK, blockKey, block);

        RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
        Registry.register(
                Registries.ITEM,
                itemKey,
                new BlockItem(block, new Item.Settings().registryKey(itemKey).useBlockPrefixedTranslationKey())
        );

        return block;
    }

    public static void registerModBlocks() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries ->
                entries.add(AETHER_PIECE)
        );
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries ->
                entries.add(AETHER_ORE)
        );
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries ->
                entries.add(AETHER_BLOCK)
        );
    }
}
