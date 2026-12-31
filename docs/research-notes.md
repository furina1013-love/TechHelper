# Research notes

Sources used to pin the item ids and the behaviour we integrate with (verified 2026-12-31).

| Topic | Finding | Source |
|---|---|---|
| Flux Dust id | `fluxnetworks:flux_dust` on both the 1.20 and 1.21 branches | `SonarSonic/Flux-Networks` `register/RegistryItems.java` (branches `1.20`, `1.21`) |
| Flux Dust default recipe | throw redstone dust between bedrock and obsidian, left-click the obsidian (consumes the obsidian / may turn the base to cobblestone); considered awkward | Flux Networks wiki "Getting Started"; GitHub issue #586 "Bring Back Flux Dust Smelting Recipe" (open), #515 "Open Json Recipe For Creating Flux for pack creators" (open) |
| Canteen id | `mekanism:canteen`; 1.20.1 `ItemCanteen.use()` returns `InteractionResultHolder.success`, 1.21.1 returns `consume` when drinkable; food is stored as Nutritional Paste fluid (50 mB per hunger point by default) | `mekanism/Mekanism` `common/item/gear/ItemCanteen.java` (branches `1.20.x`, `1.21.x`); Mekanism wiki Canteen |
| Feeding upgrade logic | `SophisticatedCore` `upgrades/feeding/FeedingUpgradeWrapper`: requires non-null `FoodProperties` with nutrition >= 1, nutrition to decide when to feed, filter slot accepts `ItemStack::isEdible` (1.20.1) / `getFoodProperties(null) != null` (1.21.1), and the food's `use()` must return `InteractionResult.CONSUME` | `P3pp3rF1y/SophisticatedCore` `FeedingUpgradeWrapper.java`, `FilterLogic.java` (branches `1.20.x`, `1.21.x`) |
| Canteen request | "Mekanism Canteen should be feeding upgrade usable!" — closed by the maintainer as not planned (canteen is not marked as food code-wise) | SophisticatedBackpacks issue #630 |
| 1.21.1 food data | food is the `minecraft:food` data component; `Item.isEdible()` is gone on 1.21.1, `ItemStack#getFoodProperties(LivingEntity)` reads the component | decompiled sources of NeoForge 21.1.249 + Minecraft 1.21.1 |
| 1.20.1 food data | `Item.isEdible()` / `Item.getFoodProperties()` (no-arg) back `ItemStack.isEdible()` / `IForgeItem#getFoodProperties(stack, entity)` | decompiled Forge 1.20.1-47.3.0 (official mappings) |
