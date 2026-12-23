package dev.wayfinder;

import dev.wayfinder.registry.ModBlocks;
import dev.wayfinder.registry.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WayfinderMod implements ModInitializer {
    public static final String MOD_ID = "wayfinder";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModItems.initialize();
        ModBlocks.registerModBlocks();
        LOGGER.info("Wayfinder's Lantern initialized! Happy exploring.");
    }
}
