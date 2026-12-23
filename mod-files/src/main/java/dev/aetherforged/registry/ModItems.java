package dev.aetherforged.registry;

import dev.aetherforged.AetherforgedMod;
import dev.aetherforged.item.HearthstoneItem;
import dev.aetherforged.item.WayfinderLanternItem;
import java.util.function.Function;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.Items;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public final class ModItems {
    public static final Item AETHER_SHARD = register(
            "aether_shard",
            Item::new,
            new Item.Settings().rarity(Rarity.UNCOMMON)
    );

    public static final Item WAYFINDER_LANTERN = register(
            "wayfinder_lantern",
            WayfinderLanternItem::new,
            new Item.Settings().maxCount(1).rarity(Rarity.RARE)
    );

    public static final Item HEARTHSTONE = register(
            "hearthstone",
            HearthstoneItem::new,
            new Item.Settings().maxCount(1).rarity(Rarity.EPIC)
    );

    private ModItems() {}

    private static Item register(String name, Function<Item.Settings, Item> factory, Item.Settings settings) {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(AetherforgedMod.MOD_ID, name));
        return Items.register(key, factory, settings);
    }

    public static void initialize() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.INGREDIENTS).register(entries -> {
            entries.add(AETHER_SHARD);
        });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            entries.add(WAYFINDER_LANTERN);
            entries.add(HEARTHSTONE);
        });
    }
}
