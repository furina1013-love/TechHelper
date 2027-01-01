# Changelog

## [1.8.1] - 2027-01-01

- Added zh_cn / en_us config translations (explicit `tech_helper.configuration.*` keys + tooltips).
- Config comments are bilingual (Chinese + English).

## [1.8.0] - 2027-01-01

- Added client-side `disableNarratorHotkey` (default true): blocks the vanilla Ctrl+B narrator toggle.
- Added optional `disableHitboxHotkey` (default false): blocks the F3+B debug hitbox toggle.

## [1.7.0] - 2027-01-01

- Reverted dynamic canteen nutrition (fixed `canteenFoodNutrition` again); removed the interface overwrite mixins.
- Added Curios `back` slot tags for `mekanism:jetpack` and `mekanism:jetpack_armored` (optional entries).

## [1.6.0] - 2026-12-31

- Dynamic canteen food view: nutrition follows the remaining nutritional paste (min of config cap and
  paste / Mekanism's mbPerFood); empty canteen is no longer food for the feeding upgrade.
- New interface mixins on `IForgeItem#getFoodProperties` (1.20.1) and `IItemExtension#getFoodProperties` (1.21.1).
- `canteenFoodNutrition` is now the cap of the dynamic value.

## [1.5.0] - 2026-12-31

- Added mod logo (`icon.png` + `logoFile`).
- Added `features.mekanismItemOutputInterval` (1-10 ticks, default 1).
- `/techhelper status` reports recipe load state and output interval.
- Flux Dust catalyst uses obsidian tags (`forge:obsidian` / `c:obsidians/normal`).

## [1.4.0] - 2026-12-31

- Flux Dust recipe extends `ShapedRecipe` (recipe book places it as 3x3, JEI shows it as shaped).
- Catalyst is read from the recipe's centre ingredient instead of a hardcoded obsidian check.
- Cached canteen `FoodProperties`; mixin plugin skips canteen-only mixins without Mekanism.
- Forge version now comes from `mod_version`; docs corrected for 1.21.1 config reload behaviour.

## [1.3.0] - 2026-12-31

- Added read-only `/techhelper status` diagnostics command (both loaders).
- Flux Dust crafting recipe now yields 8 flux dust per 8 redstone (obsidian catalyst still not consumed).

## [1.2.0] - 2026-12-31

- New config option `features.canteenFoodNutrition` to tune when the feeding upgrade starts using the canteen.
- New config option `features.enableFastMekanismItemOutput` (default `true`): all Mekanism machines eject items every tick
  (same per-ejection amount as Mekanism's own `outputItems()`), via a `TileComponentEjector` mixin on both loaders.
- NeoForge 1.21.1 now ships its own mixin config (`tech_helper.mixins.json`, `[[mixins]]` in neoforge.mods.toml).

## [1.1.0] - 2026-12-31

- Removed the redstone -> flux dust smelting recipe (possible conflicts with other furnace recipes).
- Added common config `config/tech_helper-common.toml` with `enableFluxDustCrafting` and `enableCanteenFeedingBridge`.
- Added recipe condition `tech_helper:config_enabled` (used by the Flux Dust crafting recipe).

## [1.0.0] - 2026-12-31

- Flux Dust crafting recipe (8 redstone around obsidian, obsidian not consumed).
- Mekanism Canteen bridge for the Sophisticated Backpacks feeding upgrade (Forge 1.20.1 mixin, NeoForge 1.21.1 food data component).
