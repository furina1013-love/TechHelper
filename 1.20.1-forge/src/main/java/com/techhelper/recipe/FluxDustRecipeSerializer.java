package com.techhelper.recipe;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * JSON/network codec for {@link FluxDustRecipe}. The shaped pattern, key, result and
 * {@code conditions} handling are delegated to the vanilla shaped recipe serializer, so the recipe
 * JSON stays identical to a normal {@code minecraft:crafting_shaped} recipe (plus our recipe type).
 */
public final class FluxDustRecipeSerializer implements RecipeSerializer<FluxDustRecipe> {
    @Override
    public FluxDustRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
        return new FluxDustRecipe(RecipeSerializer.SHAPED_RECIPE.fromJson(recipeId, json));
    }

    @Override
    public FluxDustRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
        return new FluxDustRecipe(RecipeSerializer.SHAPED_RECIPE.fromNetwork(recipeId, buffer));
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, FluxDustRecipe recipe) {
        RecipeSerializer.SHAPED_RECIPE.toNetwork(buffer, recipe.delegate());
    }
}
