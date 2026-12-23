package dev.aetherforged;

import dev.aetherforged.registry.ModBlocks;
import dev.aetherforged.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(AetherforgedMod.MOD_ID)
public class AetherforgedMod {
    public static final String MOD_ID = "aetherforged";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public AetherforgedMod(IEventBus modEventBus) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);

        modEventBus.addListener(this::addCreative);

        LOGGER.info("Aetherforged (NeoForge) initialized! Ready for magic and tech.");
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.AETHER_PIECE);
            event.accept(ModItems.AETHER_SHARD);
        } else if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModBlocks.AETHER_ORE);
        } else if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(ModBlocks.AETHER_BLOCK);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.WAYFINDER_LANTERN);
            event.accept(ModItems.HEARTHSTONE);
        }
    }
}
