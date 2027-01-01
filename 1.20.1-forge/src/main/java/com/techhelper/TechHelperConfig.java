package com.techhelper;

import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Common config ({@code config/tech_helper-common.toml}). Every toggle only affects Tech Helper's own
 * behaviour; nothing here rewrites the config files of Flux Networks, Mekanism or Sophisticated Core.
 *
 * <p>Each option has an explicit translation key ({@code tech_helper.configuration.<name>}) used by
 * the in-game config screens (NeoForge's ConfigurationScreen and ports), with zh_cn / en_us entries in
 * the mod's lang files. Comments are bilingual (Chinese first, then English) so the raw TOML file is
 * readable in both languages too.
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
        builder.comment("科技辅助功能开关。", "Tech Helper feature toggles.")
                .translation("tech_helper.configuration.features")
                .push("features");
        ENABLE_FLUX_DUST_RECIPE = builder
                .comment("加载通量粉尘工作台配方（8 红石围 1 黑曜石 → 8 通量粉，黑曜石不消耗）。需要安装 Flux Networks。",
                        "Load the Flux Dust crafting recipe (8 redstone around a non-consumed obsidian -> 8 flux dust). Requires Flux Networks.")
                .translation("tech_helper.configuration.enableFluxDustCrafting")
                .define("enableFluxDustCrafting", true);
        ENABLE_CANTEEN_BRIDGE = builder
                .comment("让精妙背包的喂食升级把 Mekanism 餐壶当作食物（过滤槽可放入，可按营养值判断何时喂）。",
                        "Expose the Mekanism Canteen to food-aware upgrades (Sophisticated Backpacks feeding upgrade).")
                .translation("tech_helper.configuration.enableCanteenFeedingBridge")
                .define("enableCanteenFeedingBridge", true);
        CANTEEN_FOOD_NUTRITION = builder
                .comment("喂食升级看到的餐壶合成 nutrition（1–40，默认 20）。HALF 档在饥饿缺口 ≥ nutrition/2 时开始喂；实际回复量由 Mekanism 的 finishUsingItem 计算（越饿回得越多）。",
                        "Synthetic nutrition (1-40, default 20) of the canteen's food view. The feeding upgrade uses it to decide when to feed: HALF feeds once missing hunger reaches nutrition / 2.")
                .translation("tech_helper.configuration.canteenFoodNutrition")
                .defineInRange("canteenFoodNutrition", 20, 1, 40);
        ENABLE_FAST_MEKANISM_ITEM_OUTPUT = builder
                .comment("让所有 Mekanism 机器尝试每 tick 输出一次物品（原版约每 10 tick 一次）；每次输出量仍由 Mekanism 自己的 outputItems() 决定。",
                        "Make every Mekanism machine try to eject its items once per tick instead of once every 10 ticks. The amount per ejection stays exactly what Mekanism itself would push.")
                .translation("tech_helper.configuration.enableFastMekanismItemOutput")
                .define("enableFastMekanismItemOutput", true);
        MEKANISM_ITEM_OUTPUT_INTERVAL = builder
                .comment("快速输出开启时两次输出尝试的间隔（1–10 tick）：1 = 每 tick，10 = Mekanism 原版节奏。",
                        "Ticks between item eject attempts (1-10) while enableFastMekanismItemOutput is on. 1 = every tick, 10 = Mekanism's own cadence.")
                .translation("tech_helper.configuration.mekanismItemOutputInterval")
                .defineInRange("mekanismItemOutputInterval", 1, 1, 10);
        DISABLE_NARRATOR_HOTKEY = builder
                .comment("客户端：屏蔽原版 Ctrl+B 切换复述模式（Narrator）的快捷键，防止误触；输入框（如书本编辑）里的 Ctrl+B 仍放行。",
                        "Client-side: block the vanilla Ctrl+B narrator toggle hotkey so it cannot be triggered accidentally.")
                .translation("tech_helper.configuration.disableNarratorHotkey")
                .define("disableNarratorHotkey", true);
        DISABLE_HITBOX_HOTKEY = builder
                .comment("客户端：屏蔽原版 F3+B 切换碰撞箱显示的调试快捷键（F3+B 是碰撞箱，不是复述模式）。",
                        "Client-side: block the vanilla F3+B debug hitbox toggle hotkey (F3+B toggles hitboxes, not the narrator).")
                .translation("tech_helper.configuration.disableHitboxHotkey")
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
                case "disable_narrator_hotkey" -> DISABLE_NARRATOR_HOTKEY.get();
                case "disable_hitbox_hotkey" -> DISABLE_HITBOX_HOTKEY.get();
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
