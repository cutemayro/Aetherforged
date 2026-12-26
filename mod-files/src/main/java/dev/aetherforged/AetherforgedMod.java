package dev.aetherforged;

import dev.aetherforged.client.AetherCubeScreen;
import dev.aetherforged.client.AetherFuelerScreen;
import dev.aetherforged.client.AetherInfuserScreen;
import dev.aetherforged.network.CycleSideConfigPayload;
import dev.aetherforged.network.ToggleAutoEjectPayload;
import dev.aetherforged.registry.ModBlockEntities;
import dev.aetherforged.registry.ModBlocks;
import dev.aetherforged.registry.ModItems;
import dev.aetherforged.registry.ModMenus;
import dev.aetherforged.registry.ModRecipes;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(AetherforgedMod.MOD_ID)
public class AetherforgedMod {
    public static final String MOD_ID = "aetherforged";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public AetherforgedMod(IEventBus modEventBus) {
        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModRecipes.register(modEventBus);

        modEventBus.addListener(this::addCreative);
        modEventBus.addListener(this::registerCapabilities);
        modEventBus.addListener(this::registerPayloads);

        LOGGER.info("Aetherforged (NeoForge 1.21.1) initialized! Ready for magic and tech.");
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ModItems.AETHER_PIECE);
            event.accept(ModItems.AETHER_SHARD);
        } else if (event.getTabKey() == CreativeModeTabs.NATURAL_BLOCKS) {
            event.accept(ModBlocks.AETHER_ORE);
        } else if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(ModBlocks.AETHER_BLOCK);
        } else if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            event.accept(ModBlocks.AETHER_FUELER);
            event.accept(ModBlocks.AETHER_INFUSER);
            event.accept(ModBlocks.AETHER_CABLE);
            event.accept(ModBlocks.AETHER_CUBE_TIER_1);
            event.accept(ModBlocks.AETHER_CUBE_TIER_2);
            event.accept(ModBlocks.AETHER_CUBE_TIER_3);
        } else if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.AETHER_WRENCH);
            event.accept(ModItems.WAYFINDER_LANTERN);
            event.accept(ModItems.HEARTHSTONE);
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
                CycleSideConfigPayload.TYPE,
                CycleSideConfigPayload.STREAM_CODEC,
                CycleSideConfigPayload::handle
        );
        registrar.playToServer(
                ToggleAutoEjectPayload.TYPE,
                ToggleAutoEjectPayload.STREAM_CODEC,
                ToggleAutoEjectPayload::handle
        );
    }

    private void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.AETHER_FUELER.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.AETHER_FUELER.get(),
                (be, side) -> be.getItemHandler()
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.AETHER_INFUSER.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.AETHER_INFUSER.get(),
                (be, side) -> be.getItemHandler(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.AETHER_CABLE.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
        event.registerBlockEntity(
                Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.AETHER_CUBE.get(),
                (be, side) -> be.getEnergyStorage(side)
        );
    }

    @EventBusSubscriber(modid = MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            event.register(ModMenus.AETHER_FUELER.get(), AetherFuelerScreen::new);
            event.register(ModMenus.AETHER_INFUSER.get(), AetherInfuserScreen::new);
            event.register(ModMenus.AETHER_CUBE.get(), AetherCubeScreen::new);
        }
    }
}
