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
