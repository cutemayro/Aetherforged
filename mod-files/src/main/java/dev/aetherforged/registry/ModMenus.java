package dev.aetherforged.registry;

import dev.aetherforged.AetherforgedMod;
import dev.aetherforged.menu.AetherCubeMenu;
import dev.aetherforged.menu.AetherFuelerMenu;
import dev.aetherforged.menu.AetherInfuserMenu;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(Registries.MENU, AetherforgedMod.MOD_ID);

    public static final Supplier<MenuType<AetherFuelerMenu>> AETHER_FUELER =
            MENUS.register("aether_fueler", () -> IMenuTypeExtension.create(AetherFuelerMenu::new));

    public static final Supplier<MenuType<AetherInfuserMenu>> AETHER_INFUSER =
            MENUS.register("aether_infuser", () -> IMenuTypeExtension.create(AetherInfuserMenu::new));

    public static final Supplier<MenuType<AetherCubeMenu>> AETHER_CUBE =
            MENUS.register("aether_cube", () -> IMenuTypeExtension.create(AetherCubeMenu::new));

    private ModMenus() {
    }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
    }
}
