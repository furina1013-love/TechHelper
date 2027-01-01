package com.techhelper;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Common config ({@code config/tech_helper-common.toml}). Every toggle only affects Tech Helper's own
 * behaviour; nothing here rewrites the config files of Flux Networks, Mekanism or Sophisticated Core.
 */
public final class TechHelperConfig {
    public static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue ENABLE_FLUX_DUST_RECIPE;
    private static final ForgeConfigSpec.BooleanValue ENABLE_CANTEEN_BRIDGE;
    private static final ForgeConfigSpec.IntValue CANTEEN_FOOD_NUTRITION;
    private static final ForgeConfigSpec.BooleanValue ENABLE_FAST_MEKANISM_ITEM_OUTPUT;
    private static final ForgeConfigSpec.IntValue MEKANISM_ITEM_OUTPUT_INTERVAL;
    private static final ForgeConfigSpec.BooleanValue DISABLE_NARRATOR_HOTKEY;
    private static final ForgeConfigSpec.BooleanValue DISABLE_HITBOX_HOTKEY;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Tech Helper feature toggles").push("features");
        ENABLE_FLUX_DUST_RECIPE = builder
                .comment("Load the Flux Dust crafting recipe (8 redstone around a non-consumed obsidian).")
                .define("enableFluxDustCrafting", true);
        ENABLE_CANTEEN_BRIDGE = builder
                .comment("Expose the Mekanism Canteen to food-aware upgrades (Sophisticated Backpacks feeding upgrade).")
                .define("enableCanteenFeedingBridge", true);
        CANTEEN_FOOD_NUTRITION = builder
                .comment("Synthetic nutrition (1-40, default 20) of the canteen's food view. The feeding upgrade uses it to decide when to feed: HALF feeds once missing hunger reaches nutrition / 2.")
                .defineInRange("canteenFoodNutrition", 20, 1, 40);
        ENABLE_FAST_MEKANISM_ITEM_OUTPUT = builder
                .comment("Make every Mekanism machine try to eject its items once per tick instead of once every 10 ticks. The amount per ejection stays exactly what Mekanism itself would push.")
                .define("enableFastMekanismItemOutput", true);
        MEKANISM_ITEM_OUTPUT_INTERVAL = builder
                .comment("Ticks between item eject attempts (1-10) while enableFastMekanismItemOutput is on. 1 = every tick, 10 = Mekanism's own cadence.")
                .defineInRange("mekanismItemOutputInterval", 1, 1, 10);
        DISABLE_NARRATOR_HOTKEY = builder
                .comment("Client-side: block the vanilla Ctrl+B narrator toggle hotkey so it cannot be triggered accidentally.")
                .define("disableNarratorHotkey", true);
        DISABLE_HITBOX_HOTKEY = builder
                .comment("Client-side: block the vanilla F3+B debug hitbox toggle hotkey (F3+B toggles hitboxes, not the narrator).")
                .define("disableHitboxHotkey", false);
        builder.pop();
        SPEC = builder.build();
    }

    private TechHelperConfig() {
    }

    /**
     * Reads a feature flag by its recipe-condition option name. Returns {@code true} for unknown options
     * and when the config is not loaded yet, so data generation and early datapack parsing never break.
     */
    public static boolean isFeatureEnabled(String option) {
        try {
            return switch (option) {
                case "flux_dust_crafting" -> ENABLE_FLUX_DUST_RECIPE.get();
                case "canteen_feeding_bridge" -> ENABLE_CANTEEN_BRIDGE.get();
                case "fast_mekanism_item_output" -> ENABLE_FAST_MEKANISM_ITEM_OUTPUT.get();
                default -> true;
            };
        } catch (RuntimeException ex) {
            return true;
        }
    }

    public static boolean canteenBridgeEnabled() {
        return isFeatureEnabled("canteen_feeding_bridge");
    }

    public static boolean fastMekanismItemOutput() {
        try {
            return ENABLE_FAST_MEKANISM_ITEM_OUTPUT.get();
        } catch (RuntimeException ex) {
            return true;
        }
    }

    public static int mekanismItemOutputInterval() {
        try {
            return MEKANISM_ITEM_OUTPUT_INTERVAL.get();
        } catch (RuntimeException ex) {
            return 1;
        }
    }

    public static boolean disableNarratorHotkey() {
        try {
            return DISABLE_NARRATOR_HOTKEY.get();
        } catch (RuntimeException ex) {
            return true;
        }
    }

    public static boolean disableHitboxHotkey() {
        try {
            return DISABLE_HITBOX_HOTKEY.get();
        } catch (RuntimeException ex) {
            return false;
        }
    }

    public static int canteenFoodNutrition() {
        try {
            return CANTEEN_FOOD_NUTRITION.get();
        } catch (RuntimeException ex) {
            return 20;
        }
    }
}
