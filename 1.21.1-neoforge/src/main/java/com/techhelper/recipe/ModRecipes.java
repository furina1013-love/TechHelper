package com.techhelper.recipe;

import com.techhelper.TechHelper;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(Registries.RECIPE_SERIALIZER, TechHelper.MODID);

    /** {@code tech_helper:flux_dust_crafting}: a shaped recipe whose obsidian catalyst is not consumed. */
    public static final DeferredHolder<RecipeSerializer<?>, FluxDustRecipeSerializer> FLUX_DUST_CRAFTING =
            SERIALIZERS.register("flux_dust_crafting", FluxDustRecipeSerializer::new);

    private ModRecipes() {
    }
}
