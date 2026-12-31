package com.techhelper.recipe;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;

/**
 * JSON/network codec for {@link FluxDustRecipe}. Parsing and serialising are delegated to the vanilla
 * shaped recipe serializer, so the recipe JSON stays a normal {@code minecraft:crafting_shaped}
 * recipe (pattern / key / result, with optional {@code conditions}).
 */
public final class FluxDustRecipeSerializer implements RecipeSerializer<FluxDustRecipe> {
    @Override
    public FluxDustRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
        return FluxDustRecipe.from(RecipeSerializer.SHAPED_RECIPE.fromJson(recipeId, json));
    }

    @Override
    public FluxDustRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
        return FluxDustRecipe.from(RecipeSerializer.SHAPED_RECIPE.fromNetwork(recipeId, buffer));
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, FluxDustRecipe recipe) {
        RecipeSerializer.SHAPED_RECIPE.toNetwork(buffer, recipe);
    }
}
