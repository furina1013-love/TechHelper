package com.techhelper.recipe;

import com.techhelper.TechHelper;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRecipes {
    public static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, TechHelper.MODID);

    /** {@code tech_helper:flux_dust_crafting}: a shaped recipe whose obsidian catalyst is not consumed. */
    public static final RegistryObject<RecipeSerializer<FluxDustRecipe>> FLUX_DUST_CRAFTING =
            SERIALIZERS.register("flux_dust_crafting", FluxDustRecipeSerializer::new);

    private ModRecipes() {
    }
}
