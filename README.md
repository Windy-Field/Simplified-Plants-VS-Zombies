# 植物大战僵尸（Java 版）

这是一个使用 Java Swing 编写的《植物大战僵尸》桌面端学习项目，不依赖外部游戏引擎，适合用于学习 Java 图形界面开发、固定时间步长游戏循环、GIF 逐帧动画播放、碰撞检测、JSON 关卡读写以及图形化工具开发。

项目代码结构清晰、规避复杂语法糖，适合大一至大二同学阅读源码与动手扩展。

> [!IMPORTANT]
> - **授权声明**：本项目**仅用于学习交流，禁止用于商业用途，严禁抄袭**。源代码遵循 [CC BY-NC 4.0](LICENSE) 许可协议，作者：**Windy-Field / Octorange**。
> - **素材说明**：本仓库**不包含游戏图片与音频素材**（`assets/` 已忽略）。如需获取完整运行素材，请联系 **3519936734@qq.com**。

---

## 核心特性

- **多种关卡模式**：支持常规选卡关卡、传送带关卡与坚果保龄球关卡，内置开场镜头的推拉演出、阳光收集、卡片冷却与小推车防线机制。
- **丰富的战斗单位**：
  - **21 种植物**（19 种常规植物 + 2 种保龄球专用植物）：涵盖产阳光（向日葵、双子向日葵、阳光菇）、远程射击（豌豆、寒冰、双发、三线、小喷菇、胆小菇）、近战与一次性植物（坚果、土豆雷、大嘴花、窝瓜、地刺、樱桃炸弹、火爆辣椒、寒冰菇、魅惑菇）以及火炬树桩子弹转换与夜间植物睡眠机制。
  - **9 种僵尸**：普通僵尸、路障僵尸、铁桶僵尸、旗帜僵尸、读报僵尸、小丑僵尸、橄榄球僵尸、巨人僵尸与小鬼僵尸，包含防具脱落、独臂、掉头流血、开盒自爆及巨人砸击/半血投掷小鬼等机制。
- **植物与僵尸图鉴**：主菜单右下角可打开图鉴，浏览全部已实现品种的 GIF 动画、数值与能力介绍，支持白天/夜间草坪背景切换、分页及动画暂停。
- **图形化关卡编辑器**：支持可视化拖拽编排波次与出怪行、配置卡池/禁选/必选植物、导入自定义选关封面，并支持一键保存与开发者模式试玩。
- **三档战斗倍速与自动化自检**：支持 `1x`、`1.5x`、`2x` 固定步长倍速切换，并提供无需打开窗口的控制台全链路自检程序。

---

## 游戏截图

| 主菜单 | 选卡界面 |
| --- | --- |
| ![主菜单](screenshots/menu.png) | ![选卡界面](screenshots/level-1.png) |

| 关卡选择 | 第 4 关 |
| --- | --- |
| ![关卡选择](screenshots/level-selection.png) | ![第 4 关](screenshots/level-3-play.png) |

| 经典关卡 | 传送带关卡 |
| --- | --- |
| ![经典关卡](screenshots/level-0-play.png) | ![传送带关卡](screenshots/level-4-play.png) |

| 坚果保龄球关卡 | 关卡编辑器 |
| --- | --- |
| ![坚果保龄球关卡](screenshots/level-5-play.png) | ![关卡编辑器](screenshots/editor.png) |

| 植物图鉴 | 僵尸图鉴 |
| --- | --- |
| ![植物图鉴](screenshots/almanac-plants.png) | ![僵尸图鉴](screenshots/almanac-zombies.png) |

---

## 更新日志

### V1.10（当前版本）

- **优化选关界面入口**：现在支持在选关界面右下角快速打开当前选中关卡的编辑器，返回选关后可无缝衔接。

### V1.9

- **关卡与导航优化**：新增选关界面，支持自定义截图封面或自动战场封面、双击封面进入关卡以及局内随时返回选关。
- **植物与僵尸图鉴**：主菜单可浏览全部已实现品种的 GIF 动画、基础数值与中文能力介绍，支持键盘操作与暂停播放。
- **新增战斗单位**：加入巨人僵尸（挥棒砸击、半血投掷）与小鬼僵尸。
- **数值调整**：普通豌豆、冰豌豆及蘑菇子弹伤害由 `20` 提升为 `25`，火焰豌豆由 `40` 提升为 `50`。
- **重要修复**：修正大嘴花吞咽与爆炸死亡特效、传送带入场时序与卡片队列重叠问题。

### V1.8

- **铲子工具**：新增铲子卡槽，点击植物即可移除，点击空草坪格自动收回，右键取消操作。
- **新增僵尸**：加入橄榄球僵尸。
- **AI 优化**：优化窝瓜索敌逻辑，优先锁定近处目标，并支持压扁落点附近的多个敌人。

### V1.7

- **新增植物**：加入双子向日葵，每次生产两颗阳光。

### V1.6

- **子弹转换系统**：加入火炬树桩与火焰豌豆；普通豌豆经过火炬树桩变为火焰豌豆，冰豌豆经过后恢复为普通豌豆并失去减速效果。

### V1.5 及更早版本

- **核心框架与玩法**：实现固定时间步长战斗与 `1x / 1.5x / 2x` 倍速切换、小丑僵尸、传送带关卡、坚果保龄球关卡、图形化关卡编辑器，以及开场演出、阳光收集、卡片冷却和小推车防线等基础机制。

---

## 快速开始

### 环境要求

- **操作系统**：Windows
- **Java 版本**：JDK 17 或更高版本（脚本会自动检测 `JAVA_HOME` 或常见安装路径）
- **运行资源**：需保留完整的 `assets/` 素材目录与仓库自带的 `lib/gson-2.11.0.jar`

### 启动命令

在项目根目录运行以下命令（或直接双击 `run.bat` / `editor.bat`）：

```bat
run.bat            :: 启动游戏（默认选中第 1 关）
run.bat 3          :: 启动游戏并默认选中第 4 关（参数 0~5 对应第 1~6 关）
run.bat test       :: 运行自动化自检（无窗口模式）
run.bat editor     :: 打开关卡编辑器并载入第 1 关
run.bat editor 3   :: 打开关卡编辑器并载入第 4 关
editor.bat         :: 快捷打开关卡编辑器（等效于 run.bat editor）
```

> [!TIP]
> 进入游戏后点击“冒险模式”打开选关页，命令行中的关卡参数用于设置默认选中项；通过编辑器“保存并试玩”则会直接载入当前正在编辑的关卡。
>
> 如需使用 Maven 编译，也可运行 `mvn -B package --file pom.xml`（构建配置见 [pom.xml](pom.xml)）。

**程序入口**：
- 游戏主程序：`src/main/java/pvz/Main.java`
- 关卡编辑器：`src/main/java/pvz/EditorMain.java`

---

## 游戏操作与快捷键

### 战斗界面

| 操作 | 作用 |
| --- | --- |
| 点击植物卡片，再点击草坪 | 种植对应植物 |
| 点击铲子，再点击植物 | 铲除草坪上的植物 |
| 点击空草坪格 | 自动收回手中的铲子 |
| 鼠标右键 | 取消手中持有的卡片或铲子 |
| 点击右上角倍速按钮 | 切换 `1x`、`1.5x`、`2x` 战斗速度 |
| 点击右上角“返回选关”或按 `Esc` | 放弃当前对局并返回选关界面 |

### 选关与图鉴快捷键

- **选关界面**：单击选中关卡，双击封面或按 `Enter` 开始游戏；方向键切换关卡，`PageUp` / `PageDown` 翻页，`Esc` 返回主菜单；右下角按钮可快速打开编辑器。
- **图鉴界面**：方向键选择条目，`PageUp` / `PageDown` 翻页，`Tab` 切换植物/僵尸分类，`Space` 暂停/继续 GIF 动画，`Esc` 返回主菜单。

---

## 关卡编辑器

在选关页右下角点击“关卡编辑器”即可打开当前选中的关卡（再次点击会切回已打开的编辑器并保留未保存修改）；也可通过 `run.bat editor` 独立启动。

![关卡编辑器](screenshots/editor.png)

编辑器的网格横向代表波次（Wave），纵向代表草坪的 5 行。每个格子记录对应波次与行出现的僵尸种类及数量：

| 操作 | 作用 |
| --- | --- |
| 将僵尸拖入格子 | 在指定波次与行添加僵尸 |
| 单击格子 | 选中当前格子 |
| `Ctrl + 左键` / `Ctrl + 右键` | 减少 / 增加格子内的僵尸数量 |
| 鼠标滚轮 | 快速增减当前格子内的僵尸数量 |
| 拖动格子到另一格子 | 移动内容；若目标格已有内容则互换 |
| 拖出网格外或按 `Delete` | 删除格子内的僵尸 |
| 按 `R` 或勾选“随机行出怪” | 该波次的僵尸改为随机行出现 |

### 关卡参数与试玩

- **基础配置**：支持设置初始阳光、阳光生成间隔、出怪间隔、卡槽数量（范围 `1~8`）、卡池模式、禁用植物与必选植物（禁用与必选仅对普通选卡关卡生效）。
- **关卡截图封面**：右侧“关卡截图”区域可导入 `PNG`、`JPG`、`JPEG` 或 `GIF`（取首帧）作为选关封面，图片会转为 PNG 存入 `assets/levels/screenshots/`；点击“恢复自动”并保存可切回自动生成的战场预览封面。
- **试玩与开发者模式**：点击“保存并试玩”会在独立试玩窗口运行当前关卡（同一编辑器复用同一个试玩窗口）。勾选“开发者模式”后，试玩画面会显示碰撞箱、血量及场上对象数量（该选项不写入关卡 JSON）。

---

## 素材目录与自检程序

### 素材目录结构

```text
assets/
├── Cards/       植物卡片图片
├── Map/         关卡背景图片
├── Plants/      植物各状态 GIF 动画
├── Screen/      主菜单与 UI 界面图片
├── Zombies/     僵尸各状态 GIF 动画
├── bullets/     子弹图片与命中效果
├── new_assets/  扩展新素材、待整理素材
└── levels/      关卡配置（level_0.json ~ level_5.json）与自定义截图
```

- 新增素材命名与梳理结果见 [docs/asset-import/README.md](docs/asset-import/README.md)
- 后续扩展植物与僵尸技能参考见 [docs/asset-import/creative-skills.md](docs/asset-import/creative-skills.md)
- 数值与界面设计说明见 [docs/combat-values.md](docs/combat-values.md) 与 [docs/interface-design.md](docs/interface-design.md)

### 自动化自检

当素材增删或修改代码后，推荐运行 `run.bat test`。自检程序会在无窗口模式（`-Djava.awt.headless=true`）下依次执行以下检查：

1. **代码风格检查（`JavaStyleTest`）**：核对源码是否符合项目基础编码规范（如不使用 Lambda、三目运算符、复合赋值与自增减等）。
2. **资源与资料表校验**：检查界面图片、背景宽度、植物/僵尸资料表、卡片及全套 GIF 动画是否缺失或损坏。
3. **战斗与回归测试**：
   - `CombatTest`：验证九种僵尸总血量、各类子弹伤害、受伤阶段切换、爆炸死亡及巨人/小鬼特殊动作。
   - `GameInterfaceTest`、`AlmanacTest`、`LevelScreenshotTest`、`ConveyorRegressionTest`：验证阳光显示、选关交互与 DPI 缩放、图鉴绘制、封面存取以及传送带/保龄球队列时序。
   - 土豆雷、窝瓜、大嘴花、铲子、火炬转换、种植与出怪全流程模拟。
4. **编辑器与渲染检查**：校验编辑器网格/调色板绘制以及关卡 JSON 读写（测试期间会临时使用 `assets/levels/level_99.json`，结束后自动清理）。

全部通过后终端会输出 `PASS` 字样，并将静态预览截图保存至 `build/` 目录。

---

## 项目结构

源码位于 `src/`，文档位于 `docs/`，展示截图位于 `screenshots/`，构建与打包公共脚本位于 `scripts/`；`build/` 保存编译产物与自检截图，`target/` 为 Maven 构建目录，`dist/` 保存绿色免安装发行包。

```text
src/main/java/pvz/
├── Main.java                     桌面游戏入口
├── EditorMain.java               独立关卡编辑器入口
├── browser/
│   └── BrowserGame.java          浏览器环境适配入口
├── plant/                        植物资料、卡片与行为逻辑
│   ├── BulletTransformation.java 子弹转换规则定义
│   ├── Card.java                 卡片实例与冷却状态
│   ├── Cards.java                卡槽卡片生成与排布
│   ├── CloseAttackActions.java   近战与保龄球植物行为
│   ├── InstantPlantActions.java  一次性即时植物行为
│   ├── Plant.java                植物对象与状态
│   ├── PlantActionType.java      植物行为分类枚举
│   ├── PlantActions.java         植物行为调度与坚果换图
│   ├── PlantCatalog.java         植物固定资料总表
│   ├── PlantDefinition.java      单种植物参数定义
│   ├── ShooterActions.java       射手植物攻击行为
│   └── SunProducerActions.java   产阳光植物行为
├── zombie/                       僵尸资料、出场与特殊效果
│   ├── Zombie.java               僵尸对象与状态
│   ├── ZombieActions.java        行走、啃食及巨人/小鬼特殊动作
│   ├── ZombieCatalog.java        僵尸固定资料总表
│   ├── ZombieDefinition.java     单种僵尸参数定义
│   ├── ZombieEffects.java        死亡、爆炸与灰烬效果
│   └── ZombieSpawn.java          波次出怪记录
├── game/                         游戏核心流程、渲染与界面
│   ├── Almanac.java              图鉴浏览、分页与动画控制
│   ├── AlmanacDescriptions.java  图鉴中文名称与能力描述
│   ├── CombatSystem.java         战斗实体更新与碰撞结算
│   ├── Game.java                 主流程、输入监听与界面切换
│   ├── GameRenderer.java         游戏画面绘制
│   ├── GameScreen.java           画面状态枚举
│   ├── GameState.java            当前对局运行时数据
│   ├── LevelPreview.java         自动生成选关战场封面
│   ├── LevelSelection.java       选关界面布局、翻页与输入
│   └── LevelSystem.java          关卡波次、传送带与胜负判定
├── level/                        关卡配置与 JSON 解析
│   ├── Level.java                关卡数据模型
│   ├── LevelJson.java            关卡 JSON 字段约定
│   ├── LevelLoader.java          关卡读取与编号发现
│   └── LevelScreenshot.java      自定义封面导入与适配
├── world/                        资源加载、公共实体与常量
│   ├── Assets.java               图片与 GIF 动画统一加载
│   ├── Bullet.java               子弹实体与命中判定
│   ├── Car.java                  小推车防线实体
│   ├── Layout.java               全局坐标、数值与界面常量
│   ├── Sprite.java               可绘制游戏对象基类
│   └── Sun.java                  阳光实体与收集动画
├── tools/                        通用工具类
│   ├── AssetToolkit.java         图片缩放与裁剪工具
│   └── TextDrawing.java          文字测量与居中绘制
└── editor/                       图形化关卡编辑器
    ├── CheckListPanel.java       禁用/必选植物多选列表
    ├── EditorDragController.java 拖放交互接口
    ├── EditorGrid.java           波次-行二维出怪网格
    ├── EditorIcons.java          编辑器图标缓存
    ├── EditorPalette.java        僵尸选择面板
    ├── LevelDesign.java          编辑器关卡模型与 JSON 读写
    └── LevelEditor.java          编辑器主窗口与试玩调度

src/test/java/pvz/
├── AlmanacTest.java              图鉴资料、草坪背景与动画检查
├── CombatTest.java               血量、子弹伤害、爆炸与特殊动作检查
├── ConveyorRegressionTest.java   传送带与保龄球入场及队列检查
├── DeveloperModeTest.java        开发者模式调试绘制检查
├── GameInterfaceTest.java        阳光数字样式与选关跳转检查
├── JavaStyleTest.java            Java 代码风格约束检查
├── LevelScreenshotTest.java      关卡封面导入与 JSON 读写检查
└── SelfCheckTest.java            项目综合自检总入口
```

### 架构与编码约定

- **数据集中管理**：`PlantCatalog` 与 `ZombieCatalog` 统一维护植物与僵尸的固定资料；全局坐标、时间、血量与伤害常量统一写在 `Layout` 中，`LevelJson` 统一约定关卡 JSON 字段，避免在业务类中散落判断品种名称。
- **职责清晰分离**：`PlantActions` 调度植物行为，`ZombieActions` 统一处理僵尸动作，`CombatSystem` 编排每帧战斗更新顺序，`LevelSystem` 控制波次与过关逻辑。
- **扩展与测试规范**：新增品种时优先复用已有行为类别，少量差异写为行为类中的具名方法；新增战斗规则测试集中在 `CombatTest`，通用检查由 `SelfCheckTest` 统一调用。
- **安全的 JSON 序列化**：编辑器使用 Gson 的 `JsonObject` / `JsonArray` 读写缩进格式的关卡文件，保证字段与历史关卡兼容。

---

## 扩展开发指南

源码中保留了按顺序编号的扩展注释 `TODO【01】`～`TODO【20】` 作为学习与二次开发路标（请保留这些编号注释），其中标注为可选的步骤仅在需要对应特性时执行：

| 编号 | 扩展步骤 | 主要涉及文件 |
| --- | --- | --- |
| `01` | 设计共用数值常量 | `Layout` |
| `02～05` | 植物属性、素材登记、资料表与坐标偏移 | `PlantDefinition`、`Assets`、`PlantCatalog`、`Plant` |
| `06～09` | 子弹素材、发射高度与子弹选择 | `Assets`、`Layout`、`ShooterActions` |
| `10～11` | 植物特殊行为与自定义绘制 | `PlantActions`、`GameRenderer` |
| `12～14` | 僵尸属性、素材登记与资料表 | `ZombieDefinition`、`Assets`、`ZombieCatalog` |
| `15～17` | 僵尸状态切换、死亡效果与特殊技能 | `Zombie`、`ZombieActions` |
| `18～20` | 动画名单登记与行为自检 | `SelfCheckTest` |

### 示例：新增植物（以“寒冰双发射手”为例）

#### 必做步骤

1. **准备素材**：将植物状态动画放入 `assets/Plants/IceRepeater/`，目录与文件使用英文命名；将卡片图片放入 `assets/Cards/` 并与 `PlantDefinition.cardPicture` 保持一致。
2. **登记动画**：在 `world/Assets.java` 的 `loadPlants()` 中登记动画（普通动画用 `animation()`，序列帧用 `sequence()`，拉伸动画用 `stretchedAnimation()`）。
3. **录入资料表**：在 `plant/PlantCatalog.java` 中追加一条完整的 `PlantDefinition`，并在 `AlmanacDescriptions.java` 补充中文名称与能力说明。
4. **绑定或扩展行为**：选择对应的 `PlantActionType`，必要时在对应行为类中增加具名方法（尽量复用现有逻辑）。
5. **加入自检**：在 `SelfCheckTest.java` 的 `ANIMATIONS` 名单中登记新动画；若涉及传送带或保龄球模式，同步准备对应卡片与测试。
6. **运行验证**：执行 `run.bat test`，确认全部检查输出 `PASS`。

#### 可选步骤

- **白天睡眠**：准备 `植物名Sleep` 动画，并在 `PlantDefinition` 中将 `sleepsAtDay` 设为 `true`。
- **绘制微调**：通过 `PlantDefinition` 中的 `rootShift` 或 `verticalShift` 调整贴图偏移。
- **攻击切换**：设置 `PlantDefinition.attackAnimation`，并在行为逻辑中切换攻击状态动画。
- **特殊子弹与转换**：在 `Assets.loadBullets()` 登记子弹并在 `ShooterActions.bulletNameFor()` 中指定；如需改动伤害或命中效果，更新 `Bullet`；仅当植物会改变经过它的子弹时配置 `BulletTransformation`。

#### 植物行为类别一览

| 行为类别（`PlantActionType`） | 处理器 | 说明 |
| --- | --- | --- |
| `SUN_PRODUCER` | `SunProducerActions` | 周期性生产阳光 |
| `SHOOTER` | `ShooterActions` | 向同行前方僵尸发射子弹 |
| `INSTANT` | `InstantPlantActions` | 播放一次动画后立即触发效果 |
| `CLOSE_ATTACK` | `CloseAttackActions` | 敌人进入近距离后发动攻击（含保龄球） |
| `WALL_NUT` | `PlantActions.updateWallNut` | 根据剩余血量切换裂纹贴图 |

### 新增僵尸流程

1. 将行走、攻击、死亡及特殊动作 GIF 放入 `assets/Zombies/`。
2. 在 `world/Assets.java` 的 `loadZombies()` 中登记各状态动画。
3. 在 `zombie/ZombieCatalog.java` 中新增 `ZombieDefinition` 与对应的 `LABELS` 中文名称（关卡编辑器会自动读取，无需额外修改编辑器名单）。
4. 若需特殊状态动画，填写资料表字段并核对默认值约定；特殊技能统一在 `ZombieActions` 中添加具名方法，复用通用移动、索敌、攻击与冻结流程。
5. 在 `AlmanacDescriptions.java` 补充图鉴说明，在 `SelfCheckTest.java` 登记动画，在 `CombatTest.java` 添加新战斗规则测试，最后运行 `run.bat test` 验证。

---

## 制作绿色免安装包

如需分发给未安装 Java 环境的 Windows 电脑，可在项目根目录打开 PowerShell 运行：

```powershell
.\package.ps1
```

脚本会编译代码、生成 `game.jar`，通过 `jlink` 裁剪只包含 `java.desktop` 模块的精简运行时，并自动组装输出 `dist/MyPVZ/` 与 `dist/MyPVZ.zip`（含 `play-game.bat`、`level-editor.bat`、故障排查用的 `diagnose.bat`、完整 `assets/` 与依赖许可）。

常用打包参数：

```powershell
.\package.ps1 -SkipPackage      # 仅组装发行目录，跳过最后的 zip 压缩（适合快速调试）
.\package.ps1 -Name CustomName   # 自定义 dist/ 下的输出目录名称
```

> `dist/` 已列入 `.gitignore`，不会提交到版本库。

---

## 技术实现说明

- **图形渲染**：基于纯 Java Swing + AWT 双缓冲绘制，不依赖任何第三方游戏引擎。
- **动画机制**：解析 GIF 逐帧图像及帧延迟，结合统一逻辑时钟驱动动画播放。
- **数据持久化**：使用 Gson 2.11.0 读写结构化 JSON 关卡文件，本地依赖已随仓库提供于 `lib/`。
- **碰撞与时间步长**：植物、僵尸与子弹采用矩形边界盒检测（僵尸额外计算躯干有效判定区）；战斗采用固定时间步长推进，确保不同倍速下的判定与伤害一致。

---

## 版权与许可

- **源代码**：采用 [CC BY-NC 4.0](https://creativecommons.org/licenses/by-nc/4.0/) 许可协议，详见 [LICENSE](LICENSE)。允许学习、修改和署名分享，**禁止任何商业用途**。
- **第三方依赖**：项目内含 Gson 2.11.0（Apache License 2.0），详见 [lib/README.md](lib/README.md) 与 [lib/GSON-LICENSE](lib/GSON-LICENSE)。
- **游戏素材**：图片、动画与音频版权均归原权利人所有，不适用上述源代码许可协议，请勿用于商业用途。

**作者**：Windy-Field / Octorange（3519936734@qq.com）
