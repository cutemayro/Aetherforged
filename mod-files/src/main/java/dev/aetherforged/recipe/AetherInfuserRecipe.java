package dev.aetherforged.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.aetherforged.registry.ModRecipes;
import java.util.List;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public record AetherInfuserRecipe(
        Ingredient vessel,
        Ingredient catalyst,
        ItemStack result,
        int energy,
        int processTime
) implements Recipe<AetherInfuserRecipeInput> {

    @Override
    public boolean matches(AetherInfuserRecipeInput input, Level level) {
        if (level.isClientSide()) {
            return false;
        }
        return vessel.test(input.vessel()) && catalyst.test(input.catalyst());
    }

    @Override
    public ItemStack assemble(AetherInfuserRecipeInput input, HolderLookup.Provider registries) {
        return result.copy();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(List.of(vessel, catalyst));
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return ModRecipes.AETHER_INFUSER_CATEGORY.get();
    }

    @Override
    public RecipeSerializer<? extends Recipe<AetherInfuserRecipeInput>> getSerializer() {
        return ModRecipes.AETHER_INFUSER_SERIALIZER.get();
    }

    @Override
    public RecipeType<? extends Recipe<AetherInfuserRecipeInput>> getType() {
        return ModRecipes.AETHER_INFUSER_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<AetherInfuserRecipe> {
        public static final MapCodec<AetherInfuserRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                Ingredient.CODEC.fieldOf("vessel").forGetter(AetherInfuserRecipe::vessel),
                Ingredient.CODEC.fieldOf("catalyst").forGetter(AetherInfuserRecipe::catalyst),
                ItemStack.STRICT_CODEC.fieldOf("result").forGetter(AetherInfuserRecipe::result),
                Codec.INT.optionalFieldOf("energy", 20_000).forGetter(AetherInfuserRecipe::energy),
                Codec.INT.optionalFieldOf("process_time", 100).forGetter(AetherInfuserRecipe::processTime)
        ).apply(inst, AetherInfuserRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, AetherInfuserRecipe> STREAM_CODEC =
                StreamCodec.composite(
                        Ingredient.CONTENTS_STREAM_CODEC, AetherInfuserRecipe::vessel,
                        Ingredient.CONTENTS_STREAM_CODEC, AetherInfuserRecipe::catalyst,
                        ItemStack.STREAM_CODEC, AetherInfuserRecipe::result,
                        ByteBufCodecs.VAR_INT, AetherInfuserRecipe::energy,
                        ByteBufCodecs.VAR_INT, AetherInfuserRecipe::processTime,
                        AetherInfuserRecipe::new
                );

        @Override
        public MapCodec<AetherInfuserRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AetherInfuserRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
