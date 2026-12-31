package com.techhelper.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * A shaped recipe that behaves exactly like the vanilla {@link ShapedRecipe} it wraps, except that the
 * centre catalyst (the middle ingredient of the pattern, obsidian in the default recipe) is handed
 * back to the crafting grid instead of being consumed. Every other slot keeps the vanilla remainder
 * rules (bucket, bottle, ...).
 *
 * <p>Extending {@link ShapedRecipe} instead of implementing {@code CraftingRecipe} by hand matters:
 * Forge's recipe book placement checks {@code instanceof IShapedRecipe} (which ShapedRecipe
 * implements) and JEI/EMI show shaped recipes by {@code instanceof ShapedRecipe}. A plain wrapper
 * would be placed as a 1x1 recipe by the recipe book and displayed as shapeless.
 */
public final class FluxDustRecipe extends ShapedRecipe {
    public FluxDustRecipe(ResourceLocation id, String group, CraftingBookCategory category, int width, int height,
                          NonNullList<Ingredient> ingredients, ItemStack result, boolean showNotification) {
        super(id, group, category, width, height, ingredients, result, showNotification);
    }

    /** Rebuilds this recipe from the vanilla shaped recipe parsed by the vanilla serializer. */
    public static FluxDustRecipe from(ShapedRecipe base) {
        return new FluxDustRecipe(base.getId(), base.getGroup(), base.category(), base.getWidth(), base.getHeight(),
                base.getIngredients(), base.getResultItem(RegistryAccess.EMPTY), base.showNotification());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remaining = super.getRemainingItems(container);
        Ingredient catalyst = catalystIngredient();
        if (!catalyst.isEmpty()) {
            for (int slot = 0; slot < remaining.size(); slot++) {
                ItemStack stack = container.getItem(slot);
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
