# 童年存档 · Codex 交接文档

> **历史记录**：早期交接与打包线索；旧盘符/重制路线已过期。 当前规则与状态见 [INDEX.md](INDEX.md)。


交接日期：2026-12-12
工作区：`E:\童年存档\childhood-save`
先读：`docs/DEVELOPMENT_STATUS.md`（真实状态）、`docs/SnowCraftRemaster.md`（重制记录，部分过期）、`docs/M3.md`（J2ME 方案）、`README.md`（项目说明）。

2026-12-13 更新：当前 SnowCraft 开发基线为原版 SWF，由 Ruffle 等比放大。第一优先级为 Android 横屏比例和触屏体验。下文保留 12 月 12 日的历史交接内容，重制版姿态验收和第 9 关验证暂缓，以 [开发状态](DEVELOPMENT_STATUS.md) 顶部的当前方向为准。

---

## 0. 这个项目是什么

Android 经典游戏启动器「童年存档」：

- 单 APK 壳：游戏库 / 我的游戏 / 收藏 / 设置。
- 游戏以独立 `.csgame`（ZIP）数据包安装。
- 运行时：
  - `flash-ruffle`：Ruffle WebView，跑 SnowCraft 原版 SWF。
  - `web-js`：WebView + Canvas，跑 SnowCraft 矢量重制。
  - J2ME：未集成，只有外部 J2ME-Loader 基线。
- 目标：单 APK 壳、离线、无广告/账号/遥测；原版体验优先。

**重要：`app-debug.apk` 是壳，不是 SnowCraft 独立游戏 APK。**
SnowCraft 需要 `.csgame` 数据包，通过「我的游戏 → 本地导入」安装。

---

## 1. 环境与构建

### 1.1 环境

- Windows 工作区：`E:\童年存档\childhood-save`
- JDK：Android Studio JBR（`C:\Program Files\Android\Android Studio\jbr`）
- Android SDK：`C:\Users\YZK\AppData\Local\Android\Sdk`
- Gradle wrapper 9.4.1；AGP 9.2.1；compileSdk 36；minSdk 28；targetSdk 35。
- AGP **不接受非 ASCII 工程路径**，所以构建走 `S:\childhood-save`（`subst S:`）。

### 1.2 构建命令

```powershell
Set-ExecutionPolicy -Scope Process Bypass -Force
. E:\童年存档\.toolchain\env.ps1

Push-Location S:\childhood-save
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain
Pop-Location
```

产物：

```text
E:\童年存档\childhood-save\app\build\outputs\apk\debug\app-debug.apk
```

当前基线（2026-12-12）：

- APK 10,201,866 字节，约 9.7 MB。
- 单测 9/9。
- `versionName 0.1.0`（和文档里的 v1.4 不一致，见任务）。

### 1.3 安装/测试

```powershell
adb install -r E:\童年存档\childhood-save\app\build\outputs\apk\debug\app-debug.apk
```

APK 安装后是「童年存档」壳。导入游戏：

1. 打开「童年存档」。
2. 底部「我的游戏」。
3. 右上「本地导入」。
4. 选择 `snowcraft-remaster-vector.csgame` 或 `app/src/main/assets/snowcraft-remaster.csgame` 的副本。
5. 在卡片点「开始」。

**旧包陷阱**：

- `adb install -r` **不会覆盖**设备上已安装的 `.csgame`。
- 如果改了重制版但画面没变，先检查游戏详情里版本/包体积，或卸载该游戏包后重新导入。
- 彻底清除：

```powershell
adb shell pm clear com.childhoodsave.app
```

会清应用数据（包括 WebView localStorage 和已安装包），之后要重新导入。不要随意在用户真机上执行。

---

## 2. 关键文件地图

### 2.1 壳

```text
app/src/main/java/com/childhoodsave/app/
  MainActivity.kt       壳入口/导航/游戏库/详情/导入/启动
  GameActivity.kt       独立进程 WebView、Ruffle、暂停菜单、Flash 存档桥
  GameInstaller.kt      .csgame 安装（staging + 原子切换）
  PackageValidator.kt   ZIP 校验（路径穿越/重复/体积）
  Catalog.kt            内置目录 + 已安装 manifest 合并
  LibraryScreen.kt
  MyGamesScreen.kt
  FavoritesScreen.kt
  DetailScreen.kt
  SettingsScreen.kt
  theme/ThemePalette.kt 5 套主题
  Ui.kt                 dp/tv/rounded/coverView 等
```

关键行为：

- `MainActivity` 竖屏；`GameActivity` 横屏全屏。
- 游戏包安装在 `files/games/<gameId>/`，启动时读 `manifest.json`。
- Flash 存档：`saves/<gameId>/storage.json`。
- web-js 存档：目前由游戏自己写 WebView `localStorage`，**没有壳桥**。

### 2.2 SnowCraft 重制

```text
games-src/snowcraft-remaster/
  manifest.json
  cover.png
  game/
    index.html
    style.css
    game.js
    art-ref/
      side-green.svg      游戏实际使用的绿队侧视
      side-red.svg        红队配色
      green.svg / red.svg 3/4 视角（当前未用于游戏）
      poses/
        green-walk1.svg
        green-walk2.svg
        green-charge.svg
        green-throw.svg
        green-hit.svg
        red-*.svg         对应红队
    credits/
      376.png .. 420.png  原版 Credits 帧
```

- 角色 SVG 来源：`E:\童年存档\原始游戏数据\game_character_8_views`。
- 游戏使用 `03_right.svg` 的侧视版本，红队镜像。
- `poses/*.svg` 是 Python 对 SVG 分组路径加 transform 生成：
  - `near-shoe` / `far-shoe`
  - `near-sleeve` / `far-sleeve`
  - `near-mitten` / `far-mitten`
  - `torso` / `head`
- 这些 transform 是**手工估计**，没有经过原版动作帧校准；最需要验收。

### 2.3 重制版 JS 关键函数

在 `game/game.js` 中搜索：

- `const LEVELS`：9 关数据；第 9 关是随机 50 人。
- `startGame(index)`：重置分数、写存档、开始关卡。
- `startLevel(index)`：红/绿出生点、人数、walkSpeed。
- `update(dt)`：输入、AI、雪球、关卡状态。
- `stepClassicBall(b)`：原版 20fps 雪球物理。
- `hitTarget(target, ball)`：扣血、眩晕/倒地时长、得分。
- `drawRefDude(...)`：使用 SVG 角色/姿态。
- `drawNewDude(...)`：手绘角色（**仅作为 SVG 加载失败回退**）。
- `openCredits()`：376–420 帧动画。
- `readSave()` / `writeSave()`：localStorage。

### 2.4 原版资源（不在仓库）

```text
E:\童年存档\local\
  snowcraft.swf                 原版 SWF（Flash 包用）
  snowcraft.csgame              SnowCraft 原版 Flash 包
  snowcraft-remaster-audio/     13 个原版 MP3
  snowcraft-remaster-*.csgame   历史包（有旧版本，注意别误用）
  bounce-tales.jar              J2ME 基线
```

`local/` 不属于仓库；原版 SWF/JAR/音频不应直接公开分发。

---

## 3. 打包重制版（必须按顺序）

`app/src/main/assets/snowcraft-remaster.csgame` 不是直接从 `games-src` 自动同步的，必须重新打包。

### 3.1 带原版音效打包

```powershell
# 1) 把本地原版音频临时放进源码
Copy-Item E:\童年存档\local\snowcraft-remaster-audio\* `
  E:\童年存档\childhood-save\games-src\snowcraft-remaster\game\audio\ -Force

# 2) 打包（会包含 game/audio、game/credits、game/art-ref）
Set-ExecutionPolicy -Scope Process Bypass -Force
. E:\童年存档\.toolchain\env.ps1
Push-Location S:\childhood-save
python tools/pack-game.py snowcraft-remaster
Pop-Location

# 3) 删除临时音频，避免原版音频进入源码仓库
Remove-Item E:\童年存档\childhood-save\games-src\snowcraft-remaster\game\audio -Recurse -Force

# 4) 构建 APK
Push-Location S:\childhood-save
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain
Pop-Location
```

当前包应为 77 个条目，约 997 KB；包含：

- 13 个 `game/audio/*.mp3`
- 45 个 `game/credits/*.png`
- 14 个 `game/art-ref/*.svg`（含 poses）

### 3.2 无原版音效的公开构建

如果仓库要公开，必须把音频、Credits 原版帧从 `.csgame` 移除，或改为可分发素材。当前 `.gitignore` **只保护源码 `game/audio/`**，不保护已打包的 `assets/snowcraft-remaster.csgame`。

### 3.3 同时生成独立本地包

```powershell
# 在音频临时存在时，也可以打成 local/*.csgame
# 参考 docs/DEVELOPMENT_STATUS.md 的包内容；不要用旧的 clean/full/final 包
```

---

## 4. 当前任务优先级

### P0-A：动作视觉验收（最优先）

目标：确认 `poses/*.svg` 的关节没有错位。

步骤：

1. 装 APK，导入当前 `snowcraft-remaster-vector.csgame`。
2. 进入游戏，观察：
   - walk1 / walk2 的鞋子和袖子
   - charge 的近侧手臂
   - throw 的前伸手臂
   - hit 的双臂/头
3. 如错位，直接改 `poses/*.svg` 中对应元素的 transform：
   - 旋转中心用 SVG 坐标；
   - near/far shoe 变换不要破坏脚底；
   - mitten 必须跟 sleeve 大致相连。
4. 重新打包、重新导入、再截图。

**不要**用已删除的错误截图当证据：清理前曾出现 Launcher/Downloads/My Games 的误截图；姿态验收必须重新截取。

### P0-B：第 9 关正式难度

- 原版数据是 50 个绿队，**不要为了通关减人数/血量**，除非产品明确决定。
- 测试构建（红 999 / 绿 1 / 自动贴近）已全清 SCORE 2300；正式 2 血未真人通关。
- 需要真人试玩并记录：是否能打过、卡在哪一关、是否是操作问题。
- 如果决定降低难度，必须明确写成“非原版平衡”，不能悄悄改。

### P1-A：绿队 AI 与物理的精确对齐

- `ballingFrames` / `cockingFrames` 已存在。
- 随机走位边界目前 `0–500 / 0–300`，原版 `checkline(610,0,0,340)` 是边界钳制，不是简单矩形。
- 红队蓄力是时间累积，原版 meter 帧驱动；需要时再对齐。
- 雪球命中检查顺序（移动前/后）与原版可能不同。

### P1-B：web-js 存档桥

- 当前只有 localStorage；应用卸载会丢。
- 如果要“卸载游戏包保留、卸载应用也不丢”，需要：
  - 启动时从 `saves/<gameId>/storage.json` 注入；
  - 暂停/退出时导出；
  - 参考 `GameActivity.kt` 的 Flash 桥。
- 这会改动壳，不只是 game.js。

### P1-C：包更新/旧包

- 安装 APK 不覆盖 `.csgame`。
- 建议做“已安装包版本比较/提示更新”，或至少在详情页显示包版本。
- 当前 `manifest.version` 是 `0.1.0`，与文档 `v1.4` 不一致；统一版本号。

### P2：J2ME / M4 / 发布

- J2ME 单 APK 集成未开始；先读 `docs/M3.md`，不要在没决策前直接移植整个 J2ME-Loader。
- 北京浮生记 M4 未开始；缺 `sound/`、`News.txt` 等素材（见旧记录）。
- 没有 git 仓库；建议先 `git init` 并提交当前状态，否则 Codex 无法可靠 diff/回滚。
- 没有 release 签名；当前只有 debug APK。
- 没有真机验收；模拟器 Pixel_6/Android 14。

---

## 5. 已知代码陷阱

1. **`phase` 与 `aiPhase`**
   - `d.phase` 是角色动画相位数值，参与 `Math.sin`。
   - 绿队 AI 状态曾经误用 `d.phase` 覆盖成字符串，导致 `NaN`、角色被画到屏幕外。
   - 现在 AI 状态是 `d.aiPhase`；不要改回去。

2. **`resize` 的 0 尺寸**
   - WebView 启动时 `innerHeight` 可能为 0，`view.oy` 变 NaN，`createLinearGradient` 抛错黑屏。
   - 已加 `if (!cw || !ch) return;` 和 `isFinite(scale)` 保护；不要删。

3. **HTML 脚本顺序**
   - `game.js` 必须在 Credits DOM 之后加载（`</body>` 前）。
   - 否则 `creditsBtn` 为 null，启动黑屏。

4. **开始页 pointerdown**
   - 开始页的 `pointerdown` 会启动游戏；按钮/链接要 `closest('button')` 跳过，否则点“制作名单”会先开局。

5. **旧包优先**
   - `GameActivity` 读 `files/games/<id>`，不是 APK 内 assets。
   - 导入新包才会更新。

6. **AGP 非 ASCII 路径**
   - 直接 `gradlew` 在 `E:\童年存档` 可能失败；用 `S:\`。

7. **模拟器坐标**
   - 壳是竖屏，游戏是横屏；adb 坐标容易点错。
   - 先 `uiautomator dump` 找 `开始` 的 bounds，再点；不要硬编码横屏坐标。

---

## 6. 验收清单（每次交付前）

```text
[ ] gradlew :app:testDebugUnitTest :app:assembleDebug 通过（9/9）
[ ] APK 安装成功，壳能打开
[ ] 我的游戏能导入当前 .csgame
[ ] 开始游戏能进入，不黑屏
[ ] 经典模式：拖动、蓄力、固定方向投掷、命中加分
[ ] 走路/蓄力/投掷/受击姿态视觉正常（截图）
[ ] 绿队 3 血、红队 2 血
[ ] 存档：继续 LEVEL n、新游戏
[ ] 原版 SFX 能播放（至少日志/听感）
[ ] Credits 376–420 动画能打开
[ ] 第 9 关：保留 50 人；记录真人结果
[ ] 确认包内没有误带旧素材/旧版本
```

---

## 7. 给 Codex 的第一条执行指令（建议）

> 先读 `docs/DEVELOPMENT_STATUS.md` 和本文件；不要直接改玩法/人数。
> 第一步只做动作视觉验收：用当前 APK + `local/snowcraft-remaster-vector.csgame` 进游戏，截 walk1/walk2/charge/throw/hit 五张图，逐个检查 SVG 关节，修 `games-src/snowcraft-remaster/game/art-ref/poses/*.svg`。
> 修完重新跑 `tools/pack-game.py` + Gradle，重新导入，再截同一组图。
> 在这之前不要动第 9 关 50 人数据。

---

## 8. 重要边界

- 原版 SWF/JAR、原版 SFX、原版 Credits 画面是受版权保护的素材；当前 APK/包内已经包含 SFX 和 Credits 帧。公开仓库/分发前必须处理。
- `local/` 是开发机本地目录，不是仓库内容。
- 当前无 git 历史；任何大改前先建立版本控制。
