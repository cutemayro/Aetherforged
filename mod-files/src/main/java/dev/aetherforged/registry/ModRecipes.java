package dev.aetherforged.registry;

import dev.aetherforged.AetherforgedMod;
import dev.aetherforged.recipe.AetherInfuserRecipe;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(Registries.RECIPE_TYPE, AetherforgedMod.MOD_ID);

    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, AetherforgedMod.MOD_ID);

    public static final DeferredRegister<RecipeBookCategory> RECIPE_BOOK_CATEGORIES =
            DeferredRegister.create(Registries.RECIPE_BOOK_CATEGORY, AetherforgedMod.MOD_ID);

    public static final Supplier<RecipeType<AetherInfuserRecipe>> AETHER_INFUSER_TYPE =
            RECIPE_TYPES.register("aether_infusing",
                    () -> RecipeType.simple(
                            ResourceLocation.fromNamespaceAndPath(AetherforgedMod.MOD_ID, "aether_infusing")
                    ));

    public static final Supplier<RecipeSerializer<AetherInfuserRecipe>> AETHER_INFUSER_SERIALIZER =
            RECIPE_SERIALIZERS.register("aether_infusing", AetherInfuserRecipe.Serializer::new);

    public static final Supplier<RecipeBookCategory> AETHER_INFUSER_CATEGORY =
            RECIPE_BOOK_CATEGORIES.register("aether_infusing", RecipeBookCategory::new);

    private ModRecipes() {
    }

    public static void register(IEventBus modEventBus) {
        RECIPE_TYPES.register(modEventBus);
        RECIPE_SERIALIZERS.register(modEventBus);
        RECIPE_BOOK_CATEGORIES.register(modEventBus);
    }
}
