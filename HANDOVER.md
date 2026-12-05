# 《巷口土地》（LanesideShrine）交接与构想文档

> 最后更新：2026-12-05
> 状态：已完成 `soil_deity_statue`（土地公像 Blockbench 建模、`.nbt` 双庙宇直读匹配、固定 8 秒柔光晕粒子）、`wood_powder`、`pollen`、受祝福原版熔炉 Mixin、`incense_stick`（香建模、1 分钟保持 15 格全高白灰下延燃烧、熄灭后上方白灰逐步剥落至 6 格残桩、仅燃烧期 8 格驱怪、未燃掉原香/燃中无掉落/熄灭 75% 掉 `incense_ash`）、**香灰桶（`incense_ash_bucket`）+ 香灰炼药锅（`incense_ash_cauldron`，1～3 层、燃烧中途可补灰、不可扑灭、雨天照常烧、每层 20 分钟、8 格驱怪）** 以及 **土地庙自然生成**（所有村庄必定附带 1 座路边土地庙 + 野外平原/森林/针叶林等群系稀有偶发生成）；`Incense Burner.bbmodel`（`12×4×12` 炼药锅铸铁色圆碗小香炉）已建模留档，待后续继续金香/高阶香种、土地庇佑 Buff 或民俗道具/世界奇遇开发。

---

## 1. 项目概览与技术栈

| 项 | 值 |
|---|---|
| 中文名 | 《巷口土地》 |
| 英文名 | `LanesideShrine` |
| 模组 ID | `lanesideshrine` |
| 主包 | `com.github.ztymilk.lanesideshrine` |
| Minecraft | `1.21.11` |
| 模组加载器 | Fabric Loader `0.20.1` |
| Fabric API | `0.141.6+1.21.11` |
| Loom | `1.19-SNAPSHOT`（`net.fabricmc.fabric-loom-remap`） |
| 映射 | **Mojang 官方映射**（`loom.officialMojangMappings()`） |
| Java 编译目标 | 21（Gradle 运行建议配 JDK 25，与同工作区 `HeavenlyPalace` 一致） |

### 当前仓库状态
- **Java 源码（`src/main/java/com/github/ztymilk/lanesideshrine/`）**：
  - `LanesideShrine.java`：模组主入口（`MOD_ID = "lanesideshrine"`、`id(String)` 工具方法），`onInitialize()` 按顺序调用 `ModBlockRegistry.initialize()` → `ModBlockEntityRegistry.initialize()` → `ModItemRegistry.initialize()` → `ModParticleRegistry.initialize()` → `ModCreativeTabRegistry.initialize()` → `SoilDeityStatueTracker.initialize()` → `IncenseSourceTracker.initialize()` → `IncenseAshCauldronInteractions.initialize()`；
  - `client/LanesideShrineClient.java` & `client/particle/SoilShrineAuraParticle.java`：客户端入口（已配置 `fabric.mod.json` `"client"` 入口），注册暖黄色渐隐柔光粒子 `soil_shrine_aura`；
  - `registry/ModRegistry.java`：统一封装 `registerBlock`（自动注册对应 `BlockItem`）、`registerBlockWithoutItem`（如无独立物品形态的 `incense_ash_cauldron`）、`registerBlockEntity`、`registerItem`（自动收集到 `MOD_TAB_ITEMS`）与 `registerParticle`；
  - `registry/ModCreativeTabRegistry.java`：注册《巷口土地》专属创造模式标签页（`lanesideshrine:lanesideshrine`，封面图标暂用 `IncenseAshItemRegistry.INCENSE_ASH`，展示 `ModRegistry.getModTabItems()`）；
  - `registry/block/soil_shrine/SoilDeityStatueRegistry.java` & `block/SoilDeityStatueBlock.java` & `block/entity/SoilDeityStatueBlockEntity.java` & `block/shrine/SoilShrineMatcher.java` & `block/shrine/SoilDeityStatueTracker.java`：土地公像方块、方块实体、激活坐标追踪与 `.nbt` 模板直读匹配器（固定每 8 秒释放灵气光环）；
  - `block/IncenseStickBlock.java` & `block/entity/IncenseStickBlockEntity.java` & `registry/block/soil_shrine/IncenseStickRegistry.java` & `registry/block_entity/soil_shrine/IncenseStickBlockEntityRegistry.java`：线香方块与方块实体（`stage = 0..15`，1 分钟燃烧 + 3 秒落灰残桩 6 格）；
  - `block/IncenseAshCauldronBlock.java` & `block/entity/IncenseAshCauldronBlockEntity.java` & `block/cauldron/IncenseAshCauldronInteractions.java` & `registry/block/soil_shrine/IncenseAshCauldronRegistry.java` & `registry/block_entity/soil_shrine/IncenseAshCauldronBlockEntityRegistry.java`：香灰炼药锅（继承 `AbstractCauldronBlock`，支持 `level=1..3` 与 `lit=false/true`，每层 20 分钟，燃烧中可续加香灰不熄灭，不可扑灭且防雨，比较器按层输出 `1/2/3`，破坏及中键对应 `minecraft:cauldron`）；
  - `block/shrine/IncenseSourceTracker.java`、`block/incense/IncenseIgnitionHelper.java` & `entity/ai/FleeIncenseGoal.java`：解耦后的活跃焚香源追踪器（按各香源独立记录驱散半径，当前线香与香灰炼药锅均为 `8` 格，预留后续金香等不同半径扩展）、共用点火消耗辅助与非 Boss 敌对生物逃离 AI；
  - `registry/item/soil_shrine/` 下的 `IncenseAshItemRegistry.java`、`IncenseAshBucketItemRegistry.java`、`WoodPowderItemRegistry.java`、`PollenItemRegistry.java` 及对应 `item/` 类：`incense_ash`（香灰）、`incense_ash_bucket`（香灰桶，堆叠 1）、`wood_powder`（木粉）与 `pollen`（花粉）；
  - `mixin/StructureTemplateAccessor.java`、`StructurePiecesBuilderAccessor.java`、`StructureMixin.java`、`worldgen/VillageShrineInjector.java`、`MobMixin.java` & `AbstractFurnaceBlockEntityMixin.java`：世界生成土地庙注入、非豁免敌对怪物避邪 AI 注入、原版熔炉土地庇佑配方拦截；
  - `mixin/ExampleMixin.java`：模板残留，后续可按需清理。
- **资源文件（`src/main/resources/`）**：
  - `fabric.mod.json`（含 `main` 与 `client` 入口）、`lanesideshrine.mixins.json`、`assets/lanesideshrine/icon.png`；
  - 方块/物品/粒子/语言资源：`soil_deity_statue`、`incense_stick`、`incense_ash`、`incense_ash_bucket`、`incense_ash_cauldron`（复用原版 `template_cauldron_level1/2/full`，配套柔和暖灰 `incense_ash_content.png` 与零星淡炭渐变火星 `incense_ash_content_lit.png`）、`wood_powder`、`pollen`、`soil_shrine_aura` 粒子与 `zh_cn.json` / `en_us.json`；
  - 数据包资源：`data/lanesideshrine/structure/soil_shrine.nbt`、`simple_soil_shrine.nbt`、`recipe/`（`wood_powder_from_planks.json`、`pollen_from_flowers.json`、`incense_stick.json`、`incense_ash_bucket.json`）、`loot_table/blocks/`、`tags/`（含 `minecraft:cauldrons` 与 `minecraft:mineable/pickaxe`）及 `worldgen/` 村庄与野外生成配置。
- **构建与工具环境**：
  - `build.gradle.kts` 使用标准单 `src/main` 源码集（未配置 DataGen，也未拆分客户端源码集）；本机运行 Gradle 需使用 **JDK 25**（当前可用路径 `D:\JetBrains\IntelliJ IDEA 2026.2.1\jbr`）。
  - **Blockbench MCP 已配通**：Blockbench 桌面端已装 `MCP Server v1.10.1`（`jasonjgardner/blockbench-mcp-plugin`，端点 `http://localhost:3000/bb-mcp`，带视口截图能力）；Antigravity 主配置及 `C:\Users\23818\.dsh\agy-accounts\` 下全部 3 个隔离账号的 `.gemini/config/mcp_config.json` 均已同步写入 `blockbench` 与 `bbmodel`（开启 Blockbench 桌面端后，新开会话即可直接调用 MCP）。
- **设计资料与参考目录 `.sources/`**（AI 接手必读，用于和用户对齐设计方案与美术参考）：
  - **`.sources/docs/`** — 分模块设计文档与讨论记录：
    - `.sources/docs/soil_shrine.md`：第一期核心「土地庙」设计文档。**已确定英文命名为 `Soil Shrine`**（神像为 `Soil Deity Statue`，简易迁移小龛为 `Simple Soil Shrine`，暂不做土地婆）；**已实现当前阶段闭环**：完整土地庙（`soil_shrine.nbt`）或无材质限制的简易土地龛（`simple_soil_shrine.nbt`）内点燃原版红蜡烛激活土地公（固定每 8 秒扩散一圈暖黄色灵气光环）→ 在土地公周边使用原版熔炉可将木板（`#minecraft:planks`）烧制成木粉（`wood_powder`），后续再衔接「木粉 + 花粉 + 木棍 → 线香 → 香灰（`incense_ash`）」。与用户讨论土地庙细节时，应先读取该文件并与用户逐项对齐、更新沉淀。
  - **`.sources/real_referances/`**（注意实际目录名拼写为 `real_referances`，读取与引用时以原路径为准）— 现实民俗参考图库：
    - `.sources/real_referances/tudi.png`：传统青石雕微型土地庙实物照片（青灰花岗岩、翘角瓦檐、铜钱纹瓦当、金元宝屋脊、双石柱楹联、拱形神龛门洞）。
    - `.sources/real_referances/tudixiang.jpg`：土地公与土地婆双尊坐像实物参考图（左土地公：白长须、冠帽、红金袍、持玉如意与金元宝；右土地婆：白发盘髻配额饰、红粉金纹服饰、持金元宝与玉如意）。用户正构思在 1 格神龛内做**土地公 + 土地婆并排双像**。
  - **`.sources/blockbenchs/`** — 建模工程与贴图参考区：
    - `.sources/blockbenchs/soil_deity.bbmodel`、`incense_stick.bbmodel`、`incense_ash.bbmodel`、`incense_ash_bucket.bbmodel`、`woodpowder.bbmodel`、`pollen.bbmodel`：已完成建模或绘制并接入模组的工程文件；
    - `.sources/blockbenchs/Incense Burner.bbmodel`：已完成的 `12×4×12` 炼药锅铸铁色圆平底碗小香炉建模（含 16×16 贴图），暂留档待后续接入玩法；
    - `.sources/blockbenchs/texture_referances/`（注意实际目录名拼写为 `texture_referances`）：存放从 MC 1.21.11 提取的原版贴图参考 `gunpowder.png`、`bucket.png`、`oak_planks.png`、`dark_oak_planks.png`、`spruce_planks.png`。
  - **交接与写作规范**：`.sources/` 为策划与参考资料区，AI 接手对话或准备与用户细化某模块前，应主动检查并读取 `.sources/docs/`、`.sources/real_referances/` 与 `.sources/blockbenchs/` 中的对应内容，确保能把已定事项、待定选项与视觉参考清晰、准确地讲给用户；方案敲定后同步更新对应 `.md` 文档再进入编码。

---

## 2. 系列定位与设计原则

### 2.1 在“神话系列”中的位置
本项目作为**民间神话系列第一站**（轻基建、强氛围、重交互），后续可自然衔接：
1. **《巷口土地》**：主世界民间香火、土地山神与精怪奇遇；
2. **海上蓬莱篇**（构想中）：由老渔民/鬼市残破海图引出海上寻仙、仙雾岛屿与炼丹采药；
3. **天庭篇**（`HeavenlyPalace`）：积累仙缘与素材后再向上衔接天宫重建筑维度。

### 2.2 核心设计原则
- **轻建材、重灵气与规矩**：不提前堆积几十套宫殿建筑方块；主要依托主世界村庄、路边、竹林、山野，用 **3×3×3 微型建筑 + 少数强交互方块/物品** 立住中式民俗味。
- **差异化定位（重要避坑）**：
  - 社区已有同题材模组 `[TDG] 土地公 (TuDiGong : Wayfinder)`，主打“潜行 3 次召唤土地公输出结构/群系坐标”。
  - 本作**刻意避开纯“坐标导航工具人”路线**，聚焦**香火供奉、宅院庇护、山野回礼、精怪讨封、子夜鬼市与民间禁忌规矩**。

---

## 3. 总体玩法蓝图（四个递进切片）

> 按“做完一块就有一块的完整体验”拆分，不一口气铺太大。

### 切片一：土地庙 & 香火系统（第一期 MVP 核心）
- **自然生成微型地标**：村口/路边土地庙、深山/洞口山神龛（体量 3×3 左右，底座与屋檐可大量复用原版石材/苔石/木头）。
- **状态演化**：
  - **荒废态**：长苔、蜘蛛网、香炉熄灭（甚至夜间会有小怪在附近游荡）。
  - **香火旺盛态**：清理杂草、插上**线香**、摆上**供品**（瓜果、熟食等）后，袅袅青烟升起、灯火微亮。
- **土味神通（实用但不破坏原版节奏）**：
  - **镇宅避邪**：香火持续期间，以庙为中心小半径内减少敌对怪物刷新，成为野外安全歇脚点；
  - **地气丰饶**：小幅加快周边作物生长；次日清晨香案上可能留下山野回礼（草药、野果、古铜钱等）；
  - **问路祈愿**：上香祈求指引时，放出可视化微光/引路小纸鹤飘向附近村庄或奇遇点（而非冷冰冰刷聊天栏坐标）。

### 切片二：精怪“讨封”与山野奇遇（第二阶段）
- **黄皮子 / 白狐讨封**：黄昏或林间偶遇直立作揖盯住玩家的精怪，触发简洁对话选择（“你看我像人，还是像神？”），不同回答引发报恩衔药、耗神小状态、偷食物恶作剧或特殊符箓彩蛋。
- **山魈 / 鬼打墙**：深夜林中遇迷雾、听假音效或罗盘乱转，用**爆竹（竹子+火药）**或灯笼/灶灰破局，而非单纯近战数值对拼。

### 切片三：子夜“鬼市 / 妖市” & 阴兵借道（第三阶段）
- **昼夜反差小据点**：白天只是荒野破凉亭/老槐树下空地；子时亮起青/红灯笼，出现撑伞狐女、河伯使者、夜间货郎。
- **特殊交易规矩**：不收绿宝石，改收香灰、古铜钱、稀奇食材或夜间收集的露水/灵物；鸡鸣天亮即散去。
- **阴兵借道**：夜间先有打更梆子声提示；熄灭手持火把蹲伏路边或躲入土地庙庇护圈可平安观礼（队尾偶掉古钱/残符），持火把冲撞则触发惊扰惩罚。

### 切片四：民间小法器 & 通向蓬莱的引子（中后期）
- **接地气器物**：线香、黄符（贴门防扰 / 贴亡灵定身 / 折引路纸鹤）、桃木剑/铜钱剑、爆竹、引魂灯/走马灯。
- **海图线索**：后期可通过鬼市或海边奇遇获得残破海图/定风信物，自然接向**蓬莱仙岛**。

---

## 4. 第一期 MVP 建议范围（待在工作区中最终确认）

建议第一版只聚焦 **切片一（土地庙闭环）**，把最小核心先跑通：
1. **核心方块（2~3 个）**：
   - 土地神像 / 神龛主体方块（支持朝向、荒废/香火两种状态）
   - 小香炉（可插香、冒烟粒子、放供品）
   - （可选）石灯笼 / 功德箱或供案
2. **核心物品（2~3 个）**：
   - 线香（合成简易、右键点香消耗）
   - 古铜钱 / 土地回礼小物件
   - 引路纸鹤或平安符（上供后的具象回报）
3. **最小世界生成**：
   - 1~2 个小体量 `.nbt` 结构（荒废路边土地庙），以合适权重生成在平原/森林/村庄周边。

---

## 5. 架构与工程约定

### 5.1 不做 Gradle 客户端源码集分离（保持单 `src/main`）
- 沿用同工作区 `HeavenlyPalace` / `CELESTIUM` 的做法：**不开启 `splitEnvironmentSourceSets()`**，所有源码保持在 `src/main/java/com/github/ztymilk/lanesideshrine/` 下。
- **分包约定**（实现类与注册类分离、按模块拆分子注册类）：
  - `item/`（及后续 `block/` 等）：放具体物品/方块实现类（如 `item/SoilIncenseAshItem.java`）；
  - `registry/ModRegistry.java`：统一封装 `registerBlock`、`registerItem` 与创造栏条目收集；
  - `registry/ModCreativeTabRegistry.java`：注册模组专属创造模式标签页；
  - `registry/item/`、`registry/block/`：总入口（如 `registry/item/ModItemRegistry.java`），其下按品类名建子包存放具体注册类（如 `registry/item/incense_ash/IncenseAshItemRegistry.java`）。
- **入口软隔离规范**：
  - 公共逻辑（方块、物品、方块实体、交互、结构）由 `LanesideShrine`（`ModInitializer`）注册；
  - 一旦出现纯客户端逻辑（如 `BlockEntityRenderer`、镂空渲染层 `ChunkSectionLayer`、自定义粒子客户端工厂、GUI `Screen`），统一放入 `client/` 子包，并在 `fabric.mod.json` 添加 `"client"` 入口（`ClientModInitializer`）；
  - **严禁在公共包或主入口中 `import` 客户端类**，确保独立服务端可正常启动。

### 5.2 Minecraft 1.21.11 + Mojang 映射注意事项
- `Identifier` 位于 `net.minecraft.resources.Identifier`（已有 `LanesideShrine.id(path)`）。
- 数据包目录统一为单数：`recipe/`、`loot_table/`、`advancement/`、`tags/block/`、`worldgen/`。
- 物品模型必须具备两层索引入口 `assets/lanesideshrine/items/<id>.json`，否则物品栏显示紫黑块。
- 若注册 `BlockItem` 时未调用 `.useBlockDescriptionPrefix()`，翻译键前缀默认是 `item.lanesideshrine.<id>`（建议全项目统一选一种并保持到底）。
- **修改权限约定**：由用户主导代码与资源改动，讨论确认方案后再落盘实现。

---

## 6. 下一步待决与待收尾事项

> 当前已完成 **土地庙自然生成与熔炉闭环** + **线香/香灰/香灰桶/香灰炼药锅**，详细基础设定见 `.sources/docs/soil_shrine.md`，建筑外观参考 `.sources/real_referances/tudi.png`。

1. **土地加成 Buff & 供奉交互**：第一期 MVP 选定哪几种具体庇佑（如护身抗性/回血/防饿、农耕地力催熟、山野回礼），以及如何通过敬香、单份 `SoilIncenseAshItem` 祈福或供案触发。
2. **高阶香种与小香炉接入**：规划「金香」配方与更大驱散半径（可直接复用 `IncenseSourceTracker` 的按源半径设计），以及将已建好模的 `Incense Burner.bbmodel` 接入便携小香炉/插香用途。
3. **民俗器物与野外/夜间事件（切片二/三）**：规划爆竹、引路纸鹤、荒废态破败土地庙修缮，或黄皮子/白狐讨封、子夜鬼市等民俗奇遇。
4. **模板清理**：确认移除未使用的 `ExampleMixin.java`。
