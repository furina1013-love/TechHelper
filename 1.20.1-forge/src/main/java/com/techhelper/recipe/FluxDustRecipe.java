package com.techhelper.recipe;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

/**
 * A shaped recipe that behaves exactly like the wrapped vanilla {@link ShapedRecipe}, except that
 * obsidian used as the centre catalyst is handed back to the crafting grid instead of being consumed.
 * All other slots still follow the vanilla remainder rules (bucket, bottle, ...).
 */
public final class FluxDustRecipe implements CraftingRecipe {
    private final ShapedRecipe delegate;

    public FluxDustRecipe(ShapedRecipe delegate) {
        this.delegate = delegate;
    }

    public ShapedRecipe delegate() {
        return delegate;
    }

    @Override
    public boolean matches(CraftingContainer container, Level level) {
        return delegate.matches(container, level);
    }

    @Override
    public ItemStack assemble(CraftingContainer container, RegistryAccess registryAccess) {
        return delegate.assemble(container, registryAccess);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return delegate.canCraftInDimensions(width, height);
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return delegate.getResultItem(registryAccess);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer container) {
        NonNullList<ItemStack> remaining = NonNullList.withSize(container.getContainerSize(), ItemStack.EMPTY);
        for (int slot = 0; slot < remaining.size(); slot++) {
            ItemStack stack = container.getItem(slot);
            if (stack.is(Items.OBSIDIAN)) {
                remaining.set(slot, stack.copyWithCount(1));
            } else if (stack.hasCraftingRemainingItem()) {
                remaining.set(slot, stack.getCraftingRemainingItem());
            }
        }
        return remaining;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return delegate.getIngredients();
    }

    @Override
    public boolean isSpecial() {
        return delegate.isSpecial();
    }

    @Override
    public boolean showNotification() {
        return delegate.showNotification();
    }

    @Override
    public String getGroup() {
        return delegate.getGroup();
    }

    @Override
    public ItemStack getToastSymbol() {
        return delegate.getToastSymbol();
    }

    @Override
    public ResourceLocation getId() {
        return delegate.getId();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.FLUX_DUST_CRAFTING.get();
    }

    @Override
    public RecipeType<?> getType() {
        return delegate.getType();
    }

    @Override
    public boolean isIncomplete() {
        return delegate.isIncomplete();
    }

    @Override
    public CraftingBookCategory category() {
        return delegate.category();
    }
}
