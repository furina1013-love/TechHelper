package com.techhelper.compat;

import com.techhelper.TechHelperConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidUtil;

/**
 * Mekanism Canteen support for the Sophisticated Backpacks feeding upgrade (Forge 1.20.1).
 *
 * <p>Mekanism's canteen is a fluid container, not an item with {@code FoodProperties}, and its
 * {@code use()} returns {@code InteractionResultHolder.success}. The feeding upgrade requires both
 * a non-null food view and {@code InteractionResult.CONSUME}, so we expose a fixed synthetic food
 * view (nutrition from the config, default 20) and turn the result into {@code consume} when the
 * canteen can actually be drunk. Nothing here touches Mekanism classes directly: the item is
 * matched by registry id, so Mekanism stays an optional dependency.
 *
 * <p>Why not make nutrition follow the remaining paste? Mekanism's canteen restores
 * {@code min(20 - foodLevel, paste / mbPerFood)} per drink, i.e. the hungrier the player is, the
 * more hunger one drink restores. The feeding upgrade's "when to feed" check only looks at a
 * static nutrition value, so a fixed value is the meaningful knob; how much is actually restored
 * (and consumed) is always decided by Mekanism's own {@code finishUsingItem}.
 */
public final class CanteenCompat {
    private static final ResourceLocation CANTEEN_ID = new ResourceLocation("mekanism", "canteen");
    /** Mekanism's own {@code use()} threshold (50 mB of Nutritional Paste per use start). */
    private static final int PASTE_PER_USE = 50;

    private static int cachedNutrition = Integer.MIN_VALUE;
    private static FoodProperties cachedFood;

    private CanteenCompat() {
    }

    /** Synthetic food view; nutrition is configurable (default 20 = a full hunger bar). */
    public static FoodProperties foodProperties() {
        int nutrition = TechHelperConfig.canteenFoodNutrition();
        if (cachedFood == null || cachedNutrition != nutrition) {
            cachedNutrition = nutrition;
            cachedFood = new FoodProperties.Builder()
                    .nutrition(nutrition)
                    .saturationMod(0.0F)
                    .build();
        }
        return cachedFood;
    }

    public static boolean isCanteen(Item item) {
        return TechHelperConfig.canteenBridgeEnabled() && CANTEEN_ID.equals(BuiltInRegistries.ITEM.getKey(item));
    }

    public static boolean isCanteen(ItemStack stack) {
        return isCanteen(stack.getItem());
    }

    /** Mirrors the condition in {@code ItemCanteen.use}: not creative, hungry and enough paste. */
    public static boolean canDrink(Player player, ItemStack stack) {
        if (!isCanteen(stack) || player.isCreative() || !player.canEat(false)) {
            return false;
        }
        return FluidUtil.getFluidContained(stack).map(fluid -> fluid.getAmount()).orElse(0) >= PASTE_PER_USE;
    }
}
