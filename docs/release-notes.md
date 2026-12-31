# Tech Helper 1.0.0

## Features

- **Flux Dust crafting recipe** (Flux Networks optional): 8 redstone dust around 1 obsidian in a crafting table
  crafts 1 `fluxnetworks:flux_dust`; the obsidian catalyst is **not consumed** and stays in the grid.
  The recipe only loads when `fluxnetworks:flux_dust` exists.
- **Flux Dust smelting recipe** (Flux Networks optional): `minecraft:redstone` smelts into `fluxnetworks:flux_dust`
  (200 ticks, 0.1 XP). Addresses the request in Flux-Networks issue #586 for an alternative to the
  bedrock + obsidian in-world recipe.
- **Mekanism Canteen x Sophisticated Backpacks feeding upgrade**: the canteen is now treated as food by the
  feeding upgrade (filter slot accepts it, the upgrade feeds from it while it has Nutritional Paste).
  - 1.20.1 Forge: mixin adds a synthetic food view to the canteen and makes its `use()` return
    `InteractionResult.CONSUME` when drinkable. The mixin is applied only when Mekanism is installed.
  - 1.21.1 NeoForge: a default `minecraft:food` component is added to `mekanism:canteen` when Mekanism is
    loaded; Mekanism's own `use()` already returns `CONSUME` on this version.

## Compatibility

- Minecraft 1.20.1 / Forge 47.3.0 (Java 17)
- Minecraft 1.21.1 / NeoForge 21.1.248+ (Java 21)
- Flux Networks, Mekanism and Sophisticated Core are optional; all recipe JSONs are gated by
  `mod_loaded` + `item_exists` conditions and the canteen bridge checks the mod/class presence at runtime.
