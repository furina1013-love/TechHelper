package com.techhelper.recipe;

import com.mojang.serialization.MapCodec;
import com.techhelper.TechHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, TechHelper.MODID);

    /** {@code tech_helper:flux_dust_crafting}: a shaped recipe whose obsidian catalyst is not consumed. */
    public static final DeferredHolder<RecipeSerializer<?>, FluxDustRecipeSerializer> FLUX_DUST_CRAFTING =
            SERIALIZERS.register("flux_dust_crafting", FluxDustRecipeSerializer::new);

    /** Condition codecs used by the recipe JSONs ({@code tech_helper:config_enabled}). */
    public static final DeferredRegister<MapCodec<? extends ICondition>> CONDITION_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, TechHelper.MODID);

    static {
        CONDITION_SERIALIZERS.register("config_enabled", () -> ConfigCondition.CODEC);
    }

    private ModRecipes() {
    }
}
