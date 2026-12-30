package dev.aetherforged.registry;

import dev.aetherforged.AetherforgedMod;
import dev.aetherforged.item.AetherWrenchItem;
import dev.aetherforged.item.HearthstoneItem;
import dev.aetherforged.item.WayfinderLanternItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AetherforgedMod.MOD_ID);

    public static final DeferredItem<Item> AETHER_PIECE = ITEMS.registerSimpleItem(
            "aether_piece",
            new Item.Properties().rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<Item> AETHER_SHARD = ITEMS.registerSimpleItem(
            "aether_shard",
            new Item.Properties().rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<Item> AETHER_WRENCH = ITEMS.registerItem(
            "aether_wrench",
            AetherWrenchItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)
    );

    public static final DeferredItem<Item> WAYFINDER_LANTERN = ITEMS.registerItem(
            "wayfinder_lantern",
            WayfinderLanternItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.RARE)
    );

    public static final DeferredItem<Item> HEARTHSTONE = ITEMS.registerItem(
            "hearthstone",
            HearthstoneItem::new,
            new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)
    );

    public static final DeferredItem<BlockItem> AETHER_ORE_ITEM = ITEMS.registerSimpleBlockItem(
            "aether_ore",
            ModBlocks.AETHER_ORE
    );

    public static final DeferredItem<BlockItem> AETHER_BLOCK_ITEM = ITEMS.registerSimpleBlockItem(
            "aether_block",
            ModBlocks.AETHER_BLOCK
    );

    public static final DeferredItem<BlockItem> AETHER_FUELER_ITEM = ITEMS.registerSimpleBlockItem(
            "aether_fueler",
            ModBlocks.AETHER_FUELER
    );

    public static final DeferredItem<BlockItem> AETHER_INFUSER_ITEM = ITEMS.registerSimpleBlockItem(
            "aether_infuser",
            ModBlocks.AETHER_INFUSER
    );

    public static final DeferredItem<BlockItem> AETHER_CABLE_ITEM = ITEMS.registerSimpleBlockItem(
            "aether_cable",
            ModBlocks.AETHER_CABLE
    );

    public static final DeferredItem<BlockItem> AETHER_CUBE_TIER_1_ITEM = ITEMS.registerSimpleBlockItem(
            "aether_cube_tier_1",
            ModBlocks.AETHER_CUBE_TIER_1
    );

    public static final DeferredItem<BlockItem> AETHER_CUBE_TIER_2_ITEM = ITEMS.registerSimpleBlockItem(
            "aether_cube_tier_2",
            ModBlocks.AETHER_CUBE_TIER_2
    );

    public static final DeferredItem<BlockItem> AETHER_CUBE_TIER_3_ITEM = ITEMS.registerSimpleBlockItem(
            "aether_cube_tier_3",
            ModBlocks.AETHER_CUBE_TIER_3
    );

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}
