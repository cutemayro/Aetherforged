package dev.aetherforged.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public record AetherInfuserRecipeInput(ItemStack vessel, ItemStack catalyst) implements RecipeInput {
    @Override
    public ItemStack getItem(int index) {
        return index == 0 ? vessel : catalyst;
    }

    @Override
    public int size() {
        return 2;
    }
}
