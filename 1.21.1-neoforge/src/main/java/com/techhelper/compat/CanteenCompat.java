package com.techhelper.compat;

import net.minecraft.world.food.FoodProperties;

/**
 * Constants for the Mekanism Canteen <-> feeding-upgrade bridge on 1.21.1.
 *
 * <p>The feeding upgrade decides three things from food properties: whether a stack is edible, when
 * to feed (nutrition / 2 vs. missing hunger for its HALF setting) and whether the filter slot
 * accepts the item. A canteen restores as much hunger as needed, so nutrition 20 (a full hunger bar)
 * makes the HALF setting feed at or below half hunger, like other full meals. Mekanism itself only
 * reads the fluid tank in {@code finishUsingItem}, so these values do not change how much the canteen
 * actually feeds.
 */
public final class CanteenCompat {
    /** Synthetic food view of the canteen (nutrition 20, no saturation: Mekanism handles the feeding). */
    public static final FoodProperties CANTEEN_FOOD = new FoodProperties.Builder()
            .nutrition(20)
            .saturationModifier(0.0F)
            .build();

    private CanteenCompat() {
    }
}
