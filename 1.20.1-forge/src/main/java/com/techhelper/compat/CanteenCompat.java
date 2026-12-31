package com.techhelper.compat;

import com.techhelper.TechHelperConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.FluidUtil;

/**
 * Mekanism Canteen support for the Sophisticated Backpacks feeding upgrade (Forge 1.20.1).
 *
 * <p>Mekanism's canteen is a fluid container, not an item with {@code FoodProperties}, and its
 * {@code use()} returns {@code InteractionResultHolder.success}. The feeding upgrade requires both
 * a non-null food view and {@code InteractionResult.CONSUME}, so we expose a synthetic food view and
 * turn the result into {@code consume} when the canteen can actually be drunk.
 *
 * <p>The food view is dynamic: its nutrition is the number of hunger points the canteen can restore
 * right now ({@code paste mB / Mekanism's mbPerFood}, one point per 50 mB by default), capped by
 * {@code features.canteenFoodNutrition}. An empty canteen reports nutrition 0, so the feeding
 * upgrade treats it as not food. Mekanism itself still decides how much paste is drained in
 * {@code finishUsingItem}; these values only drive the upgrade's "is food / when to feed" checks.
 *
 * <p>Mekanism classes are never referenced directly: the item is matched by registry id and its
 * config value is read reflectively, so Mekanism stays an optional dependency.
 */
public final class CanteenCompat {
    private static final ResourceLocation CANTEEN_ID = new ResourceLocation("mekanism", "canteen");
    /** Mekanism's own {@code use()} threshold (50 mB of Nutritional Paste per use start). */
    private static final int PASTE_PER_USE = 50;
    /** Upper bound of the {@code canteenFoodNutrition} config and of the precomputed food table. */
    private static final int MAX_NUTRITION = 40;
    private static final FoodProperties[] FOOD_BY_NUTRITION = new FoodProperties[MAX_NUTRITION + 1];
    /** Mekanism's {@code general.nutritionalPasteMBPerFood}, cached once read (fallback 50 mB). */
    private static volatile int cachedPastePerFood = -1;

    static {
        for (int nutrition = 0; nutrition <= MAX_NUTRITION; nutrition++) {
            FOOD_BY_NUTRITION[nutrition] = new FoodProperties.Builder()
                    .nutrition(nutrition)
                    .saturationMod(0.0F)
                    .build();
        }
    }

    private CanteenCompat() {
    }

    /** Food view with the configured cap (for stack-unaware callers such as {@code Item#getFoodProperties()}). */
    public static FoodProperties foodProperties() {
        return FOOD_BY_NUTRITION[clampNutrition(TechHelperConfig.canteenFoodNutrition())];
    }

    /** Food view for a concrete stack: nutrition follows the remaining paste, capped by config. */
    public static FoodProperties foodProperties(ItemStack stack) {
        return FOOD_BY_NUTRITION[nutritionFor(stack)];
    }

    /** Hunger points the canteen can restore right now: min(cap, paste / mbPerFood). */
    public static int nutritionFor(ItemStack stack) {
        int amount = FluidUtil.getFluidContained(stack).map(FluidStack::getAmount).orElse(0);
        int perFood = pastePerFood();
        int points = perFood > 0 ? amount / perFood : 0;
        return Math.min(clampNutrition(TechHelperConfig.canteenFoodNutrition()), Math.max(0, points));
    }

    private static int clampNutrition(int nutrition) {
        return Math.max(0, Math.min(MAX_NUTRITION, nutrition));
    }

    /**
     * Mekanism's {@code general.nutritionalPasteMBPerFood} (default 50 mB per hunger point), read
     * reflectively so this class never links against Mekanism. Returns 50 until the value is read
     * successfully (e.g. before Mekanism's config is loaded).
     */
    private static int pastePerFood() {
        int cached = cachedPastePerFood;
        if (cached > 0) {
            return cached;
        }
        try {
            Class<?> configClass = Class.forName("mekanism.common.config.MekanismConfig");
            Object general = configClass.getField("general").get(null);
            Object value = general.getClass().getField("nutritionalPasteMBPerFood").get(general);
            Object read = value.getClass().getMethod("get").invoke(value);
            if (read instanceof Integer perFood && perFood > 0) {
                cachedPastePerFood = perFood;
                return perFood;
            }
        } catch (Throwable ignored) {
            // Mekanism or its config is not available yet: fall back to the default and retry later.
        }
        return 50;
    }

    /** Pure registry-id check: is this the Mekanism canteen? (No config gate.) */
    public static boolean isCanteenItem(ItemStack stack) {
        return CANTEEN_ID.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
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
