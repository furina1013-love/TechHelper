# Tech Helper 1.8.1

## New

- **Config screen localization**: every config option now has an explicit translation key
  (`tech_helper.configuration.<option>`, tooltip `<key>.tooltip`) and the `zh_cn` / `en_us` language files
  provide names and tooltips for the config screen (NeoForge's built-in ConfigurationScreen and ports).
  Also added the screen title / section keys (`tech_helper.configuration.title`,
  `tech_helper.configuration.section.tech_helper.common.toml[.title]`) and the `features` group label.
- Config file comments are now bilingual (Chinese first, then English), so the raw
  `config/tech_helper-common.toml` is readable in Chinese too.

# Tech Helper 1.8.0

## New

- **Narrator hotkey disabled by default** (`features.disableNarratorHotkey`, client-side): the vanilla
  Ctrl+B narrator toggle is cancelled by a client mixin on `KeyboardHandler.keyPress` whenever vanilla
  would actually toggle the narrator (narrator available, and on 1.21.1 the vanilla "Narrator Hotkey"
  accessibility option enabled). Ctrl+B still reaches an EditBox that can consume input (e.g. bold in the
  book editor). Set the option to `false` to restore vanilla behaviour.
- Optional `features.disableHitboxHotkey` (default `false`): also blocks the F3+B debug hitbox toggle
  (note: F3+B toggles hitboxes, not the narrator).
- Both mixins live in the `client` list of `tech_helper.mixins.json`, so they are never loaded on a
  dedicated server.

# Tech Helper 1.7.0

## Changes

- **Removed the dynamic canteen nutrition** (reverted the 1.6.0 change): Mekanism's canteen restores
  `min(20 - foodLevel, paste / mbPerFood)` per drink, so the hungrier the player is, the more one drink
  restores; a nutrition value derived from the remaining paste was meaningless for the feeding upgrade's
  "when to feed" check. The synthetic food view is back to the fixed, configurable `canteenFoodNutrition`
  (1-40, default 20), and the `IForgeItemMixin` / `IItemExtensionMixin` interface overwrites are removed.
- **Curios support for Mekanism's two jetpacks**: added `curios:back` item tag entries for
  `mekanism:jetpack` and `mekanism:jetpack_armored` (`data/curios/tags/items/back.json` on 1.20.1,
  `data/curios/tags/item/back.json` on 1.21.1, entries marked `required: false`). Mekanism already reads
  jetpacks from Curios slots for flight/HUD and renders them, so no code or mixin is needed - the missing
  piece was only the slot-assignment tag.

# Tech Helper 1.6.0

## New

- **Dynamic canteen food view**: the Mekanism Canteen's synthetic nutrition is now
  `min(canteenFoodNutrition, paste mB / Mekanism's general.nutritionalPasteMBPerFood)` (50 mB per hunger
  point by default, read reflectively from Mekanism's config with a 50 fallback), so the Sophisticated
  Backpacks feeding upgrade's HALF setting adapts to how much the canteen can actually restore and an
  empty canteen (nutrition 0) is no longer treated as food. Paste consumption still goes through
  Mekanism's own `finishUsingItem`.
  - 1.20.1: new interface mixin on `IForgeItem#getFoodProperties(ItemStack, LivingEntity)`.
  - 1.21.1: new interface mixin on `IItemExtension#getFoodProperties(ItemStack, LivingEntity)`; the
    default `minecraft:food` component stays for mods that read the component directly.
- `canteenFoodNutrition` is now the **upper bound** of the dynamic value (still 1-40, default 20).

# Tech Helper 1.5.0

## New

- Mod logo (`icon.png`, 128x128) shipped in both jars and declared via `logoFile` in the mod metadata.
- Config option `features.mekanismItemOutputInterval` (1-10 ticks, default 1): spacing between item eject
  attempts while `enableFastMekanismItemOutput` is on. 1 = every tick, 10 = Mekanism's own cadence.
- `/techhelper status` now also reports whether `tech_helper:flux_dust_crafting` is actually loaded
  (`recipe loaded: true/false`, respecting the config switch and Flux Networks presence) and the output interval.
- Flux Dust recipe catalyst uses the obsidian item tag (`forge:obsidian` on 1.20.1, `c:obsidians/normal` on
  1.21.1) instead of the hardcoded `minecraft:obsidian`, so modded obsidian that joins those tags also works.

# Tech Helper 1.4.0

## Improvements

- Flux Dust recipe now extends the vanilla `ShapedRecipe` instead of wrapping it by hand: the recipe book
  places it as a 3x3 shape and JEI/REI/EMI display it as a shaped recipe (previously the recipe book treated
  it as a 1x1 recipe).
- The non-consumed catalyst is taken from the recipe's centre ingredient instead of a hardcoded obsidian
  check, so datapack overrides that change the centre item keep that item.
- The synthetic canteen `FoodProperties` is cached per nutrition value instead of being rebuilt on every
  lookup.
- The Mekanism mixin plugin also skips the canteen-only `Item` mixin when Mekanism is absent.
- Forge build takes its version from `gradle.properties` (`mod_version`) instead of a second hardcoded copy.

## Docs

- Corrected the config reload notes: on 1.21.1 the `minecraft:food` component is applied at registration,
  so changing `enableCanteenFeedingBridge` or `canteenFoodNutrition` needs a game restart.
- Added a recipe-book placement check and datapack-override note to `docs/testing.md`.

# Tech Helper 1.3.0

## New

- Read-only diagnostics command `/techhelper status`: reports which optional mods (Flux Networks, Mekanism,
  Sophisticated Core) are loaded, whether `fluxnetworks:flux_dust` / `mekanism:canteen` are registered, and the
  current state of every feature toggle.

# Tech Helper 1.2.0

## New

- Config option `features.enableFastMekanismItemOutput` (default `true`): every Mekanism machine now tries to
  eject items once per tick instead of once every 10 ticks (mixin on `TileComponentEjector`, zeroing its
  private `tickDelay` at the head of `tickServer()`). The amount per ejection is untouched - `outputItems()`
  still pushes what Mekanism itself would push; chemical/fluid/energy eject rates are not affected.
  Disable it in `config/tech_helper-common.toml` to restore Mekanism's default 10-tick cadence.

- Config option `features.canteenFoodNutrition` (1-40, default 20): nutrition of the synthetic food view
  the feeding upgrade sees for the Mekanism Canteen. The upgrade's HALF setting feeds once missing hunger
  reaches `nutrition / 2` (default 10); ANY ignores it. Mekanism still decides how much the canteen feeds.

# Tech Helper 1.1.0

## Changes

- **Removed** the `minecraft:redstone` -> `fluxnetworks:flux_dust` smelting recipe: it could clash with
  other furnace recipes in packs. The crafting-table recipe with the non-consumed obsidian catalyst stays.
- **New common config** `config/tech_helper-common.toml`:
  - `features.enableFluxDustCrafting` (default `true`) - toggles the Flux Dust crafting recipe via the
    recipe condition `tech_helper:config_enabled`;
  - `features.enableCanteenFeedingBridge` (default `true`) - toggles the Mekanism Canteen -> feeding-upgrade bridge.
- The recipe can still be removed or replaced by a datapack / KubeJS using its id `tech_helper:flux_dust_crafting`.

## Features

- **Flux Dust crafting recipe** (Flux Networks optional): 8 redstone dust around 1 obsidian crafts **8**
  `fluxnetworks:flux_dust`; the obsidian catalyst is **not consumed** and stays in the grid.
- **Mekanism Canteen x Sophisticated Backpacks feeding upgrade** (Mekanism / Sophisticated Core optional):
  the canteen gets a synthetic food view so the filter slot accepts it and the upgrade can feed from it.
  - 1.20.1 Forge: mixin adds the food view to the canteen and returns `InteractionResult.CONSUME` from
    `use()` when drinkable; applied only when Mekanism is installed.
  - 1.21.1 NeoForge: a default `minecraft:food` component is added to `mekanism:canteen` when Mekanism is
    loaded (Mekanism's own `use()` already returns `CONSUME` on this version).

## Compatibility

- Minecraft 1.20.1 / Forge 47.3.0 (Java 17)
- Minecraft 1.21.1 / NeoForge 21.1.248+ (Java 21)
- Flux Networks, Mekanism and Sophisticated Core are optional; recipe JSONs are gated by mod_loaded +
  item_exists conditions and the canteen bridge checks mod/class presence at runtime.
