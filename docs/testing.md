# 游戏内验证清单 / Manual verification checklist

CI 只保证编译、jar 结构与 mixin refmap 正确；下面这些步骤用于进游戏确认行为。

## 一、先看诊断命令

进入世界（有 OP 与否均可）输入 `/techhelper status`，应输出：

- `fluxnetworks loaded` 与 `flux dust registered` 和你的安装情况一致；`recipe loaded` 表示通量粉尘配方是否真的被数据包加载（关掉开关或没有 Flux Networks 时应为 false）；
- `recipe flux_dust_crafting enabled`、`feeding bridge enabled`、`fast item output enabled`（含 `interval=`）与配置一致；
- `sophisticatedcore loaded` 反映是否装了精妙核心。

## 通量粉尘工作台配方

1. 安装 Flux Networks（1.20.1 为 7.x，1.21.1 为 8.x），启动游戏进入世界。
2. 打开工作台，按 3×3 摆法：中间放黑曜石（或用带 `forge:obsidian` / `c:obsidians/normal` 标签的等价黑曜石），周围 8 格放红石粉。
3. 预期：合成槽出现 8 个通量粉尘；取走后**黑曜石还在合成格里**，8 个红石粉各消耗 1 个（堆叠时只少 1 个）。
4. JEI / REI / EMI 里应能搜到该配方，分类为工作台，且显示为 3×3 有序配方（不是无序配方）。
5. 反向检查：去掉 Flux Networks（或把配置 `features.enableFluxDustCrafting` 设为 `false`）后启动，日志里不应出现配方解析错误，配方书里没有该配方。
6. 用数据包覆盖：新建数据包，在 `data/tech_helper/recipe/flux_dust_crafting.json`（1.20.1 是 `recipes`）放入自己的 JSON，应能替换本模组的配方；若把中心材料换成别的物品（如哭泣的黑曜石），合成后返回的应是那个中心材料（催化剂取自配方中心材料，不写死黑曜石）。
7. 配方书：打开配方书，点通量粉尘配方，应自动在 3×3 工作台按「中间黑曜石、周围 8 红石」摆好（不再按 1×1 摆放）。

## Mekanism 餐壶 × 精妙背包喂食升级

1. 同时安装 Mekanism 与 Sophisticated Backpacks（1.20.1 / 1.21.1 各自的对应版本）。
2. 做一个 1.20.1 或 1.21.1 的背包，装上喂食升级（Feeding Upgrade / Advanced Feeding Upgrade）。
3. 把装有营养膏的 `mekanism:canteen` 放进背包，并把它加入喂食升级的过滤槽（点开升级界面，把餐壶拖进过滤槽，应该能放进去）。
4. 把饱食度降到一半以下（HALF 档）或任意低值（ANY 档），观察：
   - 角色自动喝餐壶，饱食度回满；
   - 餐壶仍在背包里，只是营养膏量减少（不会被吃掉一个）；
   - 餐壶空了以后不再触发喂食，也不会被删除。
5. 创造模式 / 饱食度满时：不应触发喂食。
6. 动态 nutrition 检查：用指令/容器把餐壶里的营养膏调到很少（例如 100 mB = 2 点饥饿值，`/techhelper status` 之外可用 Mekanism 的储罐界面查看），把饱食度降到只缺 1–2 点（HALF 档）：喂食升级应在缺口 ≥ `nutrition / 2` 时就开始喂（100 mB → nutrition 2 → 缺 1 点即喂），而不是等到缺 10 点；营养膏不足 50 mB（nutrition 0）时不应再触发喂食。
7. 关掉配置 `features.enableCanteenFeedingBridge`（或卸载 Mekanism）：餐壶恢复原样，喂食升级的过滤槽不收餐壶，游戏不崩。
8. 1.20.1 额外检查日志：若 Mekanism 未安装，不应出现 mixin 找不到目标的报错（mixin 由 `MekanismMixinPlugin` 跳过）。

## 配置

- 配置文件路径：`config/tech_helper-common.toml`（两版一致，Forge / NeoForge 通用命名）。
- `enableFluxDustCrafting`：配方条件在数据包加载时求值，改完需要重载数据包（`/reload`）或重启。
- `enableFastMekanismItemOutput` / `mekanismItemOutputInterval`：mixin 运行时读取配置，改完重载配置即生效。
- `enableCanteenFeedingBridge` / `canteenFoodNutrition` 在运行时读取，重载配置即对喂食升级生效；**1.21.1 的 `minecraft:food` 默认组件在注册阶段一次性写入**，直接读该组件的模组重启前仍看到启动值。
