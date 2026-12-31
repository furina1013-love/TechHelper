package com.techhelper.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

/**
 * A shaped recipe that behaves exactly like the vanilla {@link ShapedRecipe} it wraps, except that the
 * centre catalyst (the middle ingredient of the pattern, obsidian in the default recipe) is handed
 * back to the crafting grid instead of being consumed. Every other slot keeps the vanilla remainder
 * rules (bucket, bottle, ...).
 *
 * <p>Extending {@link ShapedRecipe} instead of implementing {@code CraftingRecipe} by hand matters:
 * the recipe book placement and JEI/EMI shape display check {@code instanceof ShapedRecipe}.
 */
public final class FluxDustRecipe extends ShapedRecipe {
    public FluxDustRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern,
                          ItemStack result, boolean showNotification) {
        super(group, category, pattern, result, showNotification);
    }

    /** Rebuilds this recipe from the vanilla shaped recipe parsed by the vanilla serializer. */
    public static FluxDustRecipe from(ShapedRecipe base) {
        return new FluxDustRecipe(base.getGroup(), base.category(), base.pattern, base.getResultItem(null),
                base.showNotification());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> remaining = super.getRemainingItems(input);
        Ingredient catalyst = catalystIngredient();
        if (!catalyst.isEmpty()) {
            for (int slot = 0; slot < remaining.size(); slot++) {
                ItemStack stack = input.getItem(slot);
                if (!stack.isEmpty() && catalyst.test(stack)) {
                    remaining.set(slot, stack.copyWithCount(1));
                }
            }
        }
        return remaining;
    }

    /** The pattern's centre ingredient, taken from the recipe itself so datapack overrides stay in control. */
    private Ingredient catalystIngredient() {
        NonNullList<Ingredient> ingredients = getIngredients();
        int width = getWidth();
        int center = (getHeight() / 2) * width + (width / 2);
        return center >= 0 && center < ingredients.size() ? ingredients.get(center) : Ingredient.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.FLUX_DUST_CRAFTING.get();
    }
}
