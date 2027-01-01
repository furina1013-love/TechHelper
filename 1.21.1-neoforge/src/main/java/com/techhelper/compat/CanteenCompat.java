package com.techhelper.compat;

import com.techhelper.TechHelperConfig;
import net.minecraft.world.food.FoodProperties;

/**
 * Constants for the Mekanism Canteen &lt;-&gt; feeding-upgrade bridge on 1.21.1.
 *
 * <p>The feeding upgrade decides three things from food properties: whether a stack is edible, when
 * to feed (nutrition / 2 vs. missing hunger for its HALF setting) and whether the filter slot
 * accepts the item. A canteen restores {@code min(20 - foodLevel, paste / mbPerFood)} per drink (the
 * hungrier the player, the more one drink restores), so the food view uses a fixed nutrition value
 * from the config (default 20). Mekanism's own {@code finishUsingItem} still decides how much paste
 * is drained and how much hunger is restored.
 */
public final class CanteenCompat {
    private static int cachedNutrition = Integer.MIN_VALUE;
    private static FoodProperties cachedFood;

    private CanteenCompat() {
    }

    /** Synthetic food view of the canteen (no saturation: Mekanism handles the feeding). */
    public static FoodProperties foodProperties() {
        int nutrition = TechHelperConfig.canteenFoodNutrition();
        if (cachedFood == null || cachedNutrition != nutrition) {
            cachedNutrition = nutrition;
            cachedFood = new FoodProperties.Builder()
                    .nutrition(nutrition)
                    .saturationModifier(0.0F)
                    .build();
        }
        return cachedFood;
    }
}
