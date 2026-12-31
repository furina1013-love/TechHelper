package com.techhelper.recipe;

import com.mojang.serialization.MapCodec;
import java.util.function.Function;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * Codec/stream-codec wrapper around the vanilla shaped recipe serializer, so the recipe JSON stays a
 * normal shaped recipe (pattern / key / result) plus our recipe type and the usual
 * {@code neoforge:conditions}.
 */
public final class FluxDustRecipeSerializer implements RecipeSerializer<FluxDustRecipe> {
    public static final MapCodec<FluxDustRecipe> CODEC =
            ShapedRecipe.Serializer.CODEC.xmap(FluxDustRecipe::from, Function.identity());
    public static final StreamCodec<RegistryFriendlyByteBuf, FluxDustRecipe> STREAM_CODEC =
            ShapedRecipe.Serializer.STREAM_CODEC.map(FluxDustRecipe::from, Function.identity());

    @Override
    public MapCodec<FluxDustRecipe> codec() {
        return CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, FluxDustRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
