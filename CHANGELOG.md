# Changelog

## [1.1.0] - 2026-12-31

- Removed the redstone -> flux dust smelting recipe (possible conflicts with other furnace recipes).
- Added common config `config/tech_helper-common.toml` with `enableFluxDustCrafting` and `enableCanteenFeedingBridge`.
- Added recipe condition `tech_helper:config_enabled` (used by the Flux Dust crafting recipe).

## [1.0.0] - 2026-12-31

- Flux Dust crafting recipe (8 redstone around obsidian, obsidian not consumed).
- Mekanism Canteen bridge for the Sophisticated Backpacks feeding upgrade (Forge 1.20.1 mixin, NeoForge 1.21.1 food data component).
