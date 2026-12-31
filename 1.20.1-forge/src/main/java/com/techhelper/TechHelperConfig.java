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

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.comment("Tech Helper feature toggles").push("features");
        ENABLE_FLUX_DUST_RECIPE = builder
                .comment("Load the Flux Dust crafting recipe (8 redstone around a non-consumed obsidian).")
                .define("enableFluxDustCrafting", true);
        ENABLE_CANTEEN_BRIDGE = builder
                .comment("Expose the Mekanism Canteen to food-aware upgrades (Sophisticated Backpacks feeding upgrade).")
                .define("enableCanteenFeedingBridge", true);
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
                default -> true;
            };
        } catch (RuntimeException ex) {
            return true;
        }
    }

    public static boolean canteenBridgeEnabled() {
        return isFeatureEnabled("canteen_feeding_bridge");
    }
}
