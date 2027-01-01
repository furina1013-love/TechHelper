# Tech Helper · 科技辅助

<img src="art/icon.png" width="96" alt="Tech Helper logo">

[![build](https://github.com/furina1013-love/TechHelper/actions/workflows/build.yml/badge.svg)](https://github.com/furina1013-love/TechHelper/actions/workflows/build.yml)

给科技模组体验打点小补丁的轻量辅助模组：随手能做的通量粉尘，以及让精妙背包的喂食升级真正认得 Mekanism 的餐壶。

Small quality-of-life companion for tech mods: craftable Flux Dust and a Mekanism Canteen that the
Sophisticated Backpacks feeding upgrade can actually use.

| 版本 / Build | 加载器 / Loader | Minecraft | Java |
|---|---|---|---|
| [1.20.1-forge](1.20.1-forge/) | Forge 47.3.0 | 1.20.1 | 17 |
| [1.21.1-neoforge](1.21.1-neoforge/) | NeoForge 21.1.248+ | 1.21.1 | 21 |

## 功能 / Features

### 1. 通量粉尘：工作台配方（Flux Networks 可选）

- 8 个红石粉围住 1 个黑曜石（标签 `forge:obsidian` / `c:obsidians/normal`，兼容其它模组加入标签的黑曜石）→ 8 个 `fluxnetworks:flux_dust`；**黑曜石不消耗**，合成后留在格子里。
- 走自定义配方类型 `tech_helper:flux_dust_crafting`，但配方类直接继承原版 `ShapedRecipe`：配方书（点击自动摆料）按 3×3 形状摆放，JEI / REI / EMI 按有序配方显示。
- 对应 Flux Networks 需要「基岩 + 黑曜石 + 丢红石」的露天配方（[issue #586](https://github.com/SonarSonic/Flux-Networks/issues/586) 请求更简单的获取方式，[WIKI](https://github.com/SonarSonic/Flux-Networks/wiki/Getting-Started)）。

### 2. Mekanism 餐壶 × 精妙背包喂食升级（两者都可选）

精妙背包的喂食升级只认「有食物属性且 `use()` 返回 `CONSUME`」的物品（源码：Sophisticated Core `FeedingUpgradeWrapper`）；
Mekanism 的 `mekanism:canteen` 是一个装营养膏流体的容器，1.20.1 里 `use()` 返回 `success`，所以升级既不会把它放进过滤槽，也不会拿它喂食
（[Sophisticated Backpacks #630](https://github.com/P3pp3rF1y/SophisticatedBackpacks/issues/630) 的作者明确表示不会为此做专门适配）。本模组补上这层桥接：

- **1.20.1 Forge**（mixin，仅当检测到 Mekanism 时应用）：
  - `Item` 上的 `isEdible()` / 无参 `getFoodProperties()` 让餐壶被识别为食物（供过滤槽等按物品判断的路径使用）；
  - 餐壶可饮用时把 `use()` 的返回值改成 `InteractionResult.CONSUME`；
  - 实际喂食仍由 Mekanism 自己的 `finishUsingItem` 完成（按营养膏量扣流体、按玩家饥饿值喂食）。
- **1.21.1 NeoForge**：给 `mekanism:canteen` 加上默认的 `minecraft:food` 数据组件；1.21.1 的 Mekanism `use()` 本来就在可饮用时返回 `CONSUME`。
- 用合成的 nutrition 值只是给喂食升级判断时机：`HALF` 档按 `canteenFoodNutrition / 2` 的饥饿缺口开始喂（默认 20 → 缺口 ≥ 10 时喂），`ANY` 档随时喂；**实际回复多少、扣多少营养膏始终由 Mekanism 的 `finishUsingItem` 决定**（`min(20 − 饥饿值, 营养膏 / mbPerFood)`，越饿一次回得越多）。
- 不做“按营养膏余量动态计算 nutrition”：Mekanism 的算法本身就是越饿回得越多，nutrition 只影响喂食升级「何时开始喂」，固定值 + 可配置更可控；空壶（< 50 mB）不会被 Mekanism 的 `use()` 接受，喂食升级也就不会触发。
- 使用方式：把餐壶放进喂食升级的过滤槽（或按升级设置匹配），背包里放足营养膏的餐壶即可自动喂食。

### 3. Mekanism 机器每 tick 输出物品（默认开启）

Mekanism 机器的物品自动输出由 `TileComponentEjector` 控制：`tickServer()` 里 `tickDelay` 归零才调用一次 `outputItems()`，输出后重新设为 10（1.21.1 是 `TICKS_PER_HALF_SECOND`），也就是约 10 tick 才尝试输出一次。本模组在 `tickServer()` 头部把计数器清零，让**所有** Mekanism 机器（本体 / 工厂 / 附属）每 tick 都尝试输出一次。

- 每次输出量不变：仍由 Mekanism 自己的 `outputItems()` 按输出槽、目标容器容量和传输请求决定（和原版一次弹出的量完全一样），只是频率从约 10 tick 一次变成每 tick 一次。
- 只影响物品（ITEM）输出；化学/流体/能量输出本来就用各自的速率配置，不受影响。
- 用配置 `features.enableFastMekanismItemOutput`（默认 `true`）关闭后恢复原版节奏；开启时可用 `features.mekanismItemOutputInterval`（1–10，默认 1）在每 tick 与原版 10 tick 之间取中间值。
- 1.20.1 与 1.21.1 各有一个 `EjectorMixin`，由 mixin 插件在检测到 Mekanism 时才应用。

### 4. 诊断命令 `/techhelper status`

只读命令，输出当前检测到的集成与配置状态，便于排障（无需 OP，命令等级 0）：

- Flux Networks 是否加载、`fluxnetworks:flux_dust` 是否注册、通量粉尘配方开关是否启用，以及该配方是否真的被加载（`recipe loaded`）；
- Mekanism 是否加载、`mekanism:canteen` 是否注册、餐壶喂食桥接是否启用、`canteenFoodNutrition` 当前值；
- Mekanism 机器每 tick 输出是否启用及其间隔；
- Sophisticated Core 是否加载。

### 5. 配置开关（`config/tech_helper-common.toml`）

只改本模组自己的行为，不动 Flux Networks / Mekanism / 精妙核心的配置文件；也仍然可以用数据包 / KubeJS 覆盖或删除配方（配方 ID `tech_helper:flux_dust_crafting`）。

| 配置项 | 默认 | 作用 |
|---|---|---|
| `features.enableFluxDustCrafting` | `true` | 是否加载通量粉尘工作台配方（8 红石 → 8 通量粉，黑曜石不消耗；配方里的 `tech_helper:config_enabled` 条件读取它） |
| `features.enableCanteenFeedingBridge` | `true` | 是否启用餐壶 → 喂食升级的食物视图桥接（关掉后餐壶恢复原样） |
| `features.canteenFoodNutrition` | `20` | 餐壶合成食物视图的 nutrition（1–40）。喂食升级的 HALF 档按 `nutrition / 2` 的饥饿缺口开始喂 |
| `features.enableFastMekanismItemOutput` | `true` | 所有 Mekanism 机器每 tick 尝试输出一次物品（每次输出量仍按 Mekanism 的 `outputItems()`） |
| `features.mekanismItemOutputInterval` | `1` | 快速输出开启时两次输出尝试的间隔（1–10 tick）。1 = 每 tick，10 = Mekanism 原版节奏 |
| `features.disableNarratorHotkey` | `true` | 客户端：屏蔽原版 Ctrl+B 切换复述模式（Narrator）的快捷键，防止误触 |
| `features.disableHitboxHotkey` | `false` | 客户端：屏蔽原版 F3+B 切换碰撞箱显示的调试快捷键（F3+B 是碰撞箱，不是复述模式） |

配置界面（NeoForge 自带 ConfigurationScreen / 移植版配置界面）里的名称与提示通过语言文件显示中文：每个配置项都设置了显式翻译键 `tech_helper.configuration.<选项名>`，提示键为 `<键>.tooltip`，分组键为 `tech_helper.configuration.features`，标题键为 `tech_helper.configuration.title`、`tech_helper.configuration.section.tech_helper.common.toml.title`；`zh_cn` / `en_us` 均已提供。配置文件本身的注释也是中英双语（中文在前）。

配置未加载时开关按 `true` 处理，未知选项也按 `true`，不会让配方包加载报错。

#### 5. Curios 饰品栏支持 Mekanism 喷气背包（Curios 可选）

Mekanism 自己的喷气背包（`mekanism:jetpack`、`mekanism:jetpack_armored`）已经实现了 Curios 集成：飞行逻辑 `IJetpackItem#getJetpack` 会在胸甲槽之后查找 Curios 槽位，客户端也注册了 Curios 渲染器；缺的只是“哪些物品能放进哪个 Curios 槽位”的物品标签。本模组补上：

- 1.20.1：`data/curios/tags/items/back.json`；1.21.1：`data/curios/tags/item/back.json`，把两个喷气背包加入 `curios:back`（背部）物品标签；
- 标签条目写成 `{ "id": "...", "required": false }`，没装 Mekanism 或 Curios 时不报错、无副作用；不影响原版胸甲槽位佩戴；
- Curios 是从物品标签读取槽位归属的（`curios:<槽位>`），所以放进背部饰品栏后，飞行/悬停、HUD、渲染都直接走 Mekanism 原有逻辑，本模组不需要额外 mixin；
- 想放到其它槽位（如 `body`）可用数据包在 `data/curios/tags/.../body.json` 里追加同样的条目。

### 6. 屏蔽复述模式快捷键（客户端，默认开启）

原版「复述模式」（Narrator）的切换键是 **Ctrl+B**（F3+B 是切换碰撞箱显示，两者不同）。本模组在客户端用 mixin 拦截 `KeyboardHandler.keyPress`：

- `features.disableNarratorHotkey`（默认 `true`）：当原版本会触发复述切换时（Ctrl+B、复述可用、1.21.1 还要求原版「复述模式快捷键」选项开启、且没有聚焦可输入文本的 EditBox），直接取消这次按键；
- 保留原版对 EditBox 的放行（例如书本编辑里 Ctrl+B 加粗仍然有效）；
- `features.disableHitboxHotkey`（默认 `false`）：可选屏蔽 F3+B 碰撞箱切换，需要时再打开；
- 这两个 mixin 在 mixin 配置的 `client` 列表里，只在客户端加载，服务端不受影响。

### 模组图标

`art/icon.png`（128×128，8 红石环绕黑曜石 + 通量火花）随两个 jar 打包，`mods.toml` / `neoforge.mods.toml` 里以 `logoFile="icon.png"` 引用，显示在模组列表里。

### 已知限制

- 餐壶桥接让 `mekanism:canteen` 在所有模组眼里都算「食物」（带合成 nutrition），其它按食物属性判断的模组（如 Diet 类）也会把它当食物看待；关掉 `features.enableCanteenFeedingBridge` 即可恢复原样。
- 餐壶开关与 `canteenFoodNutrition` 在运行时读取，改配置重载即对喂食升级生效；**1.21.1 的 `minecraft:food` 默认组件是在注册阶段一次性加上的**，直接读该组件的模组在重启前仍会看到启动时的值。
- 1.21.1 的「每 tick 输出」只改 `tickServer()` 里的 `tickDelay`，不改每次输出量；如果目标容器每 tick 只接收一次，实际吞吐以容器为准。

## 可选依赖

Flux Networks、Mekanism、Sophisticated Core 全部是可选的：

- 配方 JSON 都带 `forge:mod_loaded` + `forge:item_exists`（1.20.1）/ `neoforge:mod_loaded` + `neoforge:item_exists`（1.21.1）条件，没有对应模组时直接跳过，不报错、不影响配方包加载；
- 餐壶桥接在 1.20.1 用 mixin 插件检查类资源、在 1.21.1 用 `ModList.isLoaded("mekanism")` + 注册表查找，没装 Mekanism 就不启用；
- 先前版本附带过「红石粉熔炼成通量粉尘」配方，因可能与其他熔炉配方冲突已在 1.1.0 移除；
- `mods.toml` / `neoforge.mods.toml` 中这些模组只声明为 optional，不要求版本，也不会强行安排加载顺序。

## 构建 / Build

构建在 **GitHub Actions** 上跑（[.github/workflows/build.yml](.github/workflows/build.yml)）：矩阵分别构建两版并把 jar 作为 artifact 上传；打 `v*` tag 时自动建 Release，附两个 jar：
`tech_helper-<ver>-mc1.20.1-forge.jar`、`tech_helper-<ver>-mc1.21.1-neoforge.jar`。

本地手动构建（可选）：

```sh
cd 1.20.1-forge && ./gradlew build      # -> build/libs/tech_helper-1.8.1.jar
cd 1.21.1-neoforge && ./gradlew build   # -> build/libs/tech_helper-1.8.1.jar
```

## 验证 / Testing

进游戏后可先用 `/techhelper status` 确认依赖检测与开关状态，再按 [docs/testing.md](docs/testing.md) 逐项验证。

## 拉取成品 / Pull built jars

```sh
python3 tools/pull_release.py            # 拉取 latest release 到 dist/
python3 tools/pull_release.py v1.8.1     # 拉取指定 tag
```

脚本用 GitHub Release API 下载两个 jar 并写 `dist/SHA256SUMS.txt`（凭据读 `../_private/tokens/githubtoken.txt` 或环境变量 `GITHUB_TOKEN`）。`dist/` 不入库。

## 调研记录 / Research

细节与来源见 [docs/research-notes.md](docs/research-notes.md)。

## License

MIT
