# 0.1.18-test 候选：手势修复 + 更新提醒 + 数据包更新入口 + 中英双语

> **历史记录**：0.1.18 发布前的阶段验证档案；部分状态后来被 SnowCraft 拖动修复与正式发布验收取代。 当前规则与状态见 [INDEX.md](INDEX.md)。


> 2026-12-19 后续更正：同一未发布候选继续追加了 Gitee 数据源与分享，并把手势排除限定为仅 SnowCraft；最终产物 hash 见 [VERIFICATION-0.1.18-SOURCES.md](VERIFICATION-0.1.18-SOURCES.md)。本文“手势修复已解决”的早期判断不成立：模拟器用 adb 输入把红队拖到舞台外黑边并松手后可复现角色消失，随后点击使角色出现在斜线边界处。后续已在 SnowCraft 专用输入层修复（同一 0.1.18-test/19 候选，模拟器复测通过，真机待复验）：根因与修复见 [ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md](ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md)。

日期：2026-12-19
版本：`0.1.18-test` / versionCode 19（**本地候选，尚未发布到 GitHub**；GitHub 当前正式版仍是 0.1.15 / 16）
来源：用户真机反馈 —— 红队拖到屏幕最右侧边缘后消失、下次点击又跟过来；长按空白处弹出无用菜单

## 1. 改动（均只在启动器里，不改数据包）

### 1.1 右边缘系统手势排除（`GameActivity.kt`）

- 新增 `excludeRightEdgeFromBackGesture()`：在 `isFlash` 的 `stageContainer` 设置完成后，对 `window.decorView`
  注册布局监听并调用 `View.setSystemGestureExclusionRects`（API 29+），排除屏幕**右侧 200dp** 的整列区域。
- 游戏为横屏时红队位于右侧；只排除右侧，**左侧边缘仍留给系统返回手势/启动器暂停菜单**。
- 布局变化时重新计算，rect 基于 view 本地坐标；density 2.625、屏幕 2400×1080 时实测 rect 为
  `[1875,0][2400,1080]`。另在 `Log.i("GameHost", ...)` 记录设置的 rect。
- 不改 SWF、不改数据包；合成「松手」事件曾在 0.1.11 阶段验证不可靠（原版角色只注册 `onRelease`，
  外部松手不等价于 `releaseOutside`），因此本次不做这种补偿。

### 1.2 关闭 Ruffle 自带的长按上下文菜单（`host.html`）

- `window.RufflePlayer.config` 增加 `contextMenu: "off"`。
- 原因：触摸长按 800ms 且移动 <15px 时，Ruffle 默认会弹出自带 context menu（全屏/音量/关于 Ruffle 等）。
  本游戏用系统返回打开启动器暂停菜单，不需要 Ruffle 菜单。

## 2. 构建与产物（本地候选）

- 构建：`:app:testDebugUnitTest`（26 项通过）、`:app:assembleDebug`、`:app:assembleRelease`（发行密钥签名）、
  `:app:lintRelease`（0 errors / 10 warnings）。
- 构建参数：`childhoodVersionName=0.1.18-test`、`childhoodVersionCode=19`，内嵌与 0.1.15 正式版相同的 GitHub
  source/catalog/launcher URL（便于真机覆盖安装后继续使用在线目录）。
- **`dist/childhood-save-0.1.18-test-release-signed.apk`**：8,703,516 字节，
  SHA-256 `a5788b6aa6eda7b0e054dd73c705bb0190d41e5c5469b14ec2f02526158061e5`；
  versionName `0.1.18-test`、versionCode 19；非 debuggable；v2；证书 `673409a9…ed286`（与正式 0.1.15 同签名）。
- `dist/childhood-save-0.1.18-test-debug.apk`：10,406,756 字节，SHA-256
  `943dfe9ca3b5b580812dc993e14ccb63ac0f3f6f702fc03b4ebfad6334786fac`（调试签名，不可覆盖正式版）。
- 候选**尚未**更新 `launcher.json` / 未创建 GitHub Release；当前离线采用的发布仍是 v0.1.15。

## 3. 模拟器验证（Pixel_6 AVD，Android 15 / API 35）

1. **安装/数据**：在已装有正式签名 0.1.15 的模拟器上直接 `adb install -r` 候选 signed APK 成功（同密钥），
   SnowCraft 1.0.1 与数据保留。
2. **长按菜单 — 修前复现**：在官方 0.1.15 的 SnowCraft 画面空白处长按约 1s，出现 Ruffle 菜单条目
   `About Ruffle (0.9.0-nightly…)`（截图 `docs/screenshots/0.1.18/before-longpress-ruffle-menu.png`）。
3. **长按菜单 — 修后**：0.1.18-test 进入 SnowCraft，等加载到对局后在同一空白处长按 1s 再松手：
   UI dump 中不再有任何 Ruffle/全屏/音量/隐藏菜单条目；游戏画面正常继续
   （`after-longpress-no-menu.png`）。游戏对局未被破坏。
4. **暂停入口**：`adb shell input keyevent 4` 仍返回「游戏已暂停／继续游戏／重新开始／退出游戏」；
   继续游戏后可再返回暂停并退出到详情页（`pause-menu-via-back.png`）。`onBackPressed` 行为未变。
5. **系统手势排除区确认**：启动游戏后 logcat 出现
   `GameHost: right-edge gesture exclusion [1875,0][2400,1080]`；同时 `dumpsys window` 显示
   `mSystemGestureExclusion=SkRegion((1875,0,2400,1080))`，证明 Android 已收到右侧 200dp 的排除区。
   证据：`build/qa/v21-gesture-exclusion-log.txt`、`v21-gesture-exclusion-dumpsys.txt`。
6. **注入手势限制**：`adb shell input touchscreen swipe` 从左右边缘滑动在当前模拟器都没有触发系统返回（注入事件不参与手势导航判定），
   所以真正「拖红队到右边缘」与「左边缘滑动返回」仍需真机复验；模拟器只能验证排除区注册与其它 UI 行为。
7. 候选安装后系统状态：0.1.18-test（versionCode 19）；SnowCraft 1.0.1 仍已安装；测试退出回 SnowCraft 详情。

## 4. 仍待 / 边界

- **真机复验**：按住红队拖到屏幕最右侧边缘松手 → 角色不应消失；下一次点按不应跟随粘连；同时左边缘滑动返回仍应打开暂停菜单。
- 其它原因导致的触摸取消（多指、系统弹窗、通知栏下拉等）仍可能让原版 SWF 的拖动标记残留（原版只注册 onRelease），
  本次没有用不可靠的合成事件处理；本次只针对已定位的「右边缘被系统返回手势截走」。
- 待确认后再决定是否把候选作为新的 GitHub Release（需更新 versionCode/launcher.json 并上传新 APK；数据包与 catalog 不变）。
- 数据包 `snowcraft-1.0.1.csgame` 未改动（SHA-256 `a4b3be22…c59dec37`）。

## 5. 更新检查与提醒（同日追加，0.1.18-test / versionCode 19）

### 5.1 启动器更新

- 旧版在「关于」里的「检查更新」行已移到 **设置 → 应用信息 → 检查更新**（在关于童年存档上方）；关于页不再重复。
- 设置页该行显示「当前版本 0.1.18-test」；当有更新时显示绿色圆点（`Palette.SUCCESS` 的小实心圆）+
  「发现新版本 0.1.19-test」；底栏「设置」图标右上角也显示同款小绿点，读屏名称变为「设置，有可用更新」。
- **冷启动自动检查**：`UpdateState.coldStartChecked` 每次进程只放行一次；`UpdateClient.checkSilently()` 读取
  `launcher.json` 并与本机 `versionCode` 比较，只记录 `UpdateState.launcherUpdate`，**不 toast、不弹窗、不自动下载/安装、失败不重试**。
  旧「仅首次安装后 `catalogRefreshedAt==0` 才刷新目录」的判断已移除，改为同样每次进程冷启动刷新一次目录。
  状态放在进程级 `UpdateState`（Activity 换主题重建时提醒仍保留；进程重启才重新检查）。
- 用户点「检查更新」仍走 `UpdateClient.check`：显示「发现新版本」弹窗；只有用户点「下载更新」才下载、
  校验 SHA-256/包名/versionCode/签名并交系统安装器。
- 实测：
  - 设置页新行显示「当前版本 0.1.18-test」；关于页没有「检查更新」；截图 `settings-update-row.png`。
  - 点「检查更新」真实读取 GitHub raw：显示「当前版本 0.1.18-test 已是最新版本。」（`settings-check-up-to-date.png`）。
  - 用临时 secret gist 提供假清单 versionCode 20 / versionName 0.1.19-test，构建**同签名 QA 候选**（只把
    `childhoodLauncherUpdateUrl` 指到 gist）覆盖安装后：冷启动自动检查成功，未点任何检查按钮，设置行即显示绿点
    「发现新版本 0.1.19-test」，底栏设置图标有绿点，读屏 desc 为「设置，有可用更新」
    （`launcher-update-dot-settings.png`、`launcher-update-dot-library.png`）。随后换回正常 main URL 的包，
    冷启动后显示「当前版本 0.1.18-test」、无绿点；gist 已删除。**线上 launcher.json 始终未改**。

### 5.2 数据包更新

- 新增 `UpdateState.gameUpdates` 与 `MainActivity.refreshGameUpdateState()`：冷启动/刷新目录/安装/卸载/本地导入后，
  用在线目录缓存的 `download.versionCode` 和已安装 manifest 的 `versionCode` 比较，记录可更新的游戏。
- 详情页（「我的游戏」点进同一个页面）在「版本信息」下方新增 **「检查更新」** 行（已安装且配置在线目录时显示）：
  默认「已是最新」；有目录更新时显示绿色圆点 +「发现新版本 1.0.2」；已有「更新游戏」按钮保留。
- 点「检查更新」→ `MainActivity.checkGameUpdate()`：`检查数据包更新 / 正在连接目录源…` 进度框 → `OnlineCatalog.refresh`
  → 重新 `Catalog.load` + 比较 → 无更新弹「当前版本 1.0.1 已是最新版本。」；有更新弹「发现新版本」+「更新游戏」；
  无在线来源时提示；网络失败弹「检查失败」+ 重试。**不会自动下载安装**。
- `install()` 成功、`importLocal()` 成功之后，若配置了在线目录，会再静默调用一次 `refreshCatalog(manual=false)`
  更新目录与更新状态。
- 实测：
  - 真实目录（1.0.1 = 已装 1.0.1）：详情「检查更新」显示「已是最新」；点击后显示「当前版本 1.0.1 已是最新版本。」
    （`detail-update-row-latest.png`、`detail-check-up-to-date.png`）。
  - 用 adb root 临时修改**本机应用缓存** `files/online-catalog.json`：SnowCraft `version=1.0.2` / `versionCode=10002`
    （未改 GitHub、未改数据包/目录线上文件）→ 飞行模式冷启动 → 详情出现绿点 +「发现新版本 1.0.2」，
      上方也出现「更新游戏」按钮（`detail-update-dot.png`）。
  - 关闭飞行模式、保持临时缓存为 1.0.2 → **不点刷新目录**直接冷启动：后台自动刷新目录为真实的 1.0.1 后，
    详情自动回到「已是最新」（`v22-08-coldstart-catalog-refreshed`，本地 QA）。原始缓存已恢复。

### 5.3 中间构建产物（正常 main URL，非 QA；已被 §6 的最终候选取代）

此轮 `4ebfbfcc…f14348ad` 的构建随后加入了中英双语，已被 §6 的最终候选覆盖；`dist/` 中同名文件现在是 §6 的最终版。
当时 26 项单测通过；最终为 34 项（新增本地化与目录本地化测试）。

## 6. 中英双语（最终候选；0.1.18-test / versionCode 19）

### 6.1 实现

- **语言状态与选择**：`LanguageManager.kt` 持久化 `system` / `zh` / `en`（SharedPreferences `language`）；
  `跟随系统` 时系统语言 `zh*` 用中文、其它一律英文；`MainActivity` / `GameActivity` 在 `onCreate` 开头应用，
  手动选择后 `recreate()` 立即生效。设置 → 外观新增「语言」行与三项选择器。数据包/目录的展示语言读取同一个当前语言，
  不提供数据包独立语言选择。
- **启动器文案**：`UiText.kt` 的 `tr(zh)` / `trf(template, …)` 是唯一本地化入口；`EnText.kt` 集中维护 278 条英文译文
  （模板用 `{0}`、`{1}`）。22 个源文件中的界面、对话框、进度提示、错误、toast、读屏名称全部迁移；无按界面散落的
  `if (English)`。启动器的标题/按钮/版本/帮助/隐私/版权/开源许可等均为英文；GPL/Apache/MIT 原文保持英文。
- **隐私政策与帮助**：`LegalContent` 改为按语言返回；隐私政策版本仍 `1.0`、生效日期仍 `2026-12-18`（英文写作
  `December 18, 2026`），只做翻译。顺手修正了的旧文案中已不存在的入口：存储用量改指向「我的游戏」存储卡、
  移除已下线的「设置 → 本地导入 / 备份 Flash 存档」描述；未改变政策实质。
- **数据包 `locales` 兼容扩展**：`schemaVersion` 仍为 `1`；旧字段保留为中文基础（`title` 继续支持语言对象）。
  新增可选 `locales.en`：`title`/`subtitle`/`description`/`intro`/`controls`/`highlights`（数组）。
  `Catalog.parse` 与 `Catalog.load` 增加 `language: AppLanguage`（默认当前语言），英文字段优先、逐字段回退旧基础字段，
  空 `highlights` 回退旧数组。旧启动器忽略未知的 `locales`，旧包在英文启动器中回退中文。
  `tools/prepare-catalog.py` 会把 `locales` 和 `title` 对象中的其它语言名称带入目录；`docs/CSGAME-v1.md`、两份
  `docs/examples/csgame-*-v1.json` 已同步规范。
- **SnowCraft 1.0.2**：只改 `manifest.json`：`version=1.0.2`、`versionCode=10002`、新增 `locales.en`（标题、副标题、
  简介、操作说明、简介长文 3 条看点的英文）。`cover.png`（411,762 字节）与 `game/movie.swf`（441,752 字节）逐字节
  与 1.0.1 相同。包 796,708 字节，SHA-256 `063d1ecc545f2f1c3b6adce98f4a9a282044afdecfadf2046d0925aca13d0bbb`。
  本地 `local/snowcraft-1.0.2.csgame`、`dist/snowcraft-1.0.2.csgame`、`local/snowcraft-1.0.2.manifest.json`。
- **内置目录/Demo**：`app/src/main/assets/catalog.json` SnowCraft 升 1.0.2 并带英文；自研 Demo 升 1.0.2（debug 包用
  `app/src/debug/assets/demo.csgame`）并带英文。根 `catalog.json` 已由更新后的 `prepare-catalog.py` 生成为双语条目
  （下载 URL 指向 v0.1.15 Release 额外附件 `snowcraft-1.0.2.csgame`）。**已上传**：1.0.2 作为 v0.1.15 Release 的额外附件，双语根 catalog 已推送到 main（见 §6.3）。
- **响应式**：2.0x 英文实测发现底栏标签挤压、首页搜索框被「Refresh catalog」挤窄、`infoRow` 中「Check for updates」
  被值列挤成逐字换行、My games 小标题被长提示挤成 0 宽。修复：`infoRow` 在 `fontScale>=1.5` 改标题/值上下两行；
  搜索区大字体改上下排列；底栏标签在大字体下限定一列并自动缩小到 8–11sp；My games 小标题区同样上下排列。

### 6.2 自动检查与模拟器验证（Pixel_6 AVD / Android 15，0.1.18-test 签名包）

- **单测 34 项全部通过**（原 26 + 新增 `I18nTest` 3 + `CatalogLocalizationTest` 5）：
  - 三种语言模式/系统语言解析（zh-CN、zh-TW、ja-JP 等）；
  - `tr` / `trf` 的英文结果、`themeDisplayName`、`friendlyErrorMessage`、`versionInfoText`、`gameActionLabel`；
  - 扫描 `src/main/java` 中所有 `tr("…")`/`trf("…")` 字面量 key（含多行/`\n`）与 `EnText.map` 的覆盖；
  - `locales.en` 正常取英文、中文保留基础字段、缺失/空字段回退旧中文、`title` 对象 `en` 回退、空 highlights 回退。
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintRelease` 通过；lint 0 errors / 10 warnings。
- **实测语言切换**：模拟器系统 `en-US`，初始 `system` 显示英文；设置 → 语言选「简体中文」后立即变回中文；
  再选 English 后全部恢复英文；再选「跟随系统」仍为英文。重启后设置持续生效（SharedPreferences）。
- **英文界面抽检文件**（`build/qa/shots/v23-*`，docs 验收截图仅本地）：Library/Settings、关于页（含 tagline/开发
  信息/页脚）、Privacy（生效日期与完整段）、版权与开源许可、Theme picker、语言选择器、Storage usage、离线
  `Check for updates` 失败对话框（Update check failed / Cannot reach… / Retry / Cancel）、GameActivity 暂停菜单
  （Game paused / Resume game / Restart / Exit game）全部为英文；中文开发者署名与 `简体中文` 选项保持专名。
- **中文界面回归**：切回中文后 Settings/主页文字恢复正常（`v23-05-zh-settings`）；原本的中文单测通过。
- **数据包实测**：将新双语 `catalog.json` 放入本机缓存（飞行模式防旧 main 覆盖）。已装 1.0.1 时详情显示
  「发现新版本 1.0.2」/英文 `New version available: 1.0.2`；通过英文 UI 的 My games → Local import → 系统文件选择器
  选择 `snowcraft-1.0.2.csgame` 安装成功，顶部 `Installed version 1.0.2`、副标题 `Snowball fight · 3v3`、英文 intro/
  3 条 highlights/controls 均来自新清单；底部更新提示清为 `Up to date`。旧 1.0.1 在英文模式缺英文字段时回退中文
  （`v23-08-en-detail-old-1.0.1`），兼容预期成立。
- **真实 GitHub 在线升级**：把 1.0.2 上传到 v0.1.15 Release 并将双语 `catalog.json` 推到 main 后，在模拟器
  （adbd root）删除已装游戏目录并用系统文件选择器重新本地导入 1.0.1；应用冷启动已通过系统代理拉到新 main catalog。
  英文详情显示旧 1.0.1（基础中文字段回退）与 `Update game` 按钮；点按后进度框显示 `Download SnowCraft` /
  `Connecting to download source…`，约 8 秒后自动完成，详情变为 `Installed version 1.0.2`、英文副标题与 intro，
  底部从 `New version available: 1.0.2` 清为 `Up to date`。另从 GitHub 直接下载 1.0.2 到
  `build/qa/snowcraft-1.0.2.github.csgame`，SHA-256 与本地/Release digest `063d1ecc…d0bbb` 一致。
- **字体**：1.0 英文正常；1.3 英文 Library/Settings 正常（首页副标题自然换行，`Check for updates` 两行但可读）；
  2.0 英文在以上响应式修复后 Library/Settings/Detail/My games 无截断、无重叠（`v23-24/25/26/27/29`）。最后已将
  font_scale 恢复 1.0、退出游戏、关闭飞行模式、清除代理。
- **边界**：App 的应用名称资源随系统语言（默认英文 `app_name=Childhood Save`、`values-zh-rCN=童年存档`）；
  应用内手动选语言不调用 Android per-app LocaleManager，因此系统桌面的应用图标标签仍按系统语言，桌面之外系统界面不受影响。

### 6.3 此阶段产物（已被 §7 的更新日志最终候选取代）

| 文件 | 字节数 | SHA-256 |
|---|---:|---|
| `dist/childhood-save-0.1.18-test-release-signed.apk` | 8,747,612 | `a0a702b84d9951cf2812935b0ab25c972b07105ee477f40250a84829b05e06ae` |
| `dist/childhood-save-0.1.18-test-debug.apk` | 10,459,584 | `b5a15c5abfb04806b7fb3c2586572e54db2ecf2f346d4b796ae47ea63489f869` |
| `dist/snowcraft-1.0.2.csgame` | 796,708 | `063d1ecc545f2f1c3b6adce98f4a9a282044afdecfadf2046d0925aca13d0bbb` |

签名证书 `673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`，与 0.1.15 同发行密钥，可覆盖安装。
**发布状态**：SnowCraft 1.0.2 已作为 v0.1.15 Release 的额外附件上传（原 APK/cover/1.0.1 未改），
双语 `catalog.json` 已推送到 main。`launcher.json` 与 Release 的 0.1.15 APK 未改；**0.1.18-test APK 本身尚未发布到 GitHub**，
待用户真机复验后再创建新 Release。

## 7. 更新日志与 Flash 操作说明（0.1.18-test / versionCode 19；随后由 §8 UI 精简取代）

### 7.1 实现

- **两套独立日志，共用解析与排版组件**：`Changelog.kt` 定义 `ChangelogEntry(versionCode, version, changes)`，
  结构 `changes: { zh: [...], en: [...] }`。版本匹配只看各自版本域的 `versionCode`；当前语言缺日志时回退另一语言。
  两套历史互不引用，也不共享版本号。
- **启动器日志**：`app/src/main/assets/launcher-changelog.json` 是构建时随 APK 内置的快照（当前含 0.1.18-test code19、
  0.1.15 code16）；`launcher.json` 也带日志（用 `tools/prepare-launcher.py` 从同一快照复制，只写到当前 versionCode）。
  设置 → 应用信息 → 「检查更新」下方新增「更新日志」行，读内置快照，断网可用；检查更新成功后，发现新版时显示
  `(已安装 code, 最新 code]` 的全部条目，已是最新时显示最新版本的条目。日志弹窗 `compact=true`，长内容可滚动。
  当前已发布的 `launcher.json` 仍为 0.1.15/code16，只含 0.1.15 条目；等 0.1.18 正式发布时更新版本号后再同步带出 0.1.18 条目。
- **数据包日志**：数据包 `manifest.json` 顶层的 `changelog` 是权威来源，版本用本包的 `versionCode`；安装后本地可读。
  `tools/prepare-catalog.py` 将其复制进 `catalog.json` 条目，供下载前检查更新展示；`Catalog.parse/load` 读取并放入
  `GameInfo.changelog`（已安装包优先，旧 1.0.2 无此字段时可用目录副本）。详情页在版本信息/检查更新附近新增
  「更新日志」行（`changelog` 非空才显示），显示完整历史。检查数据包更新：发现新版时显示旧包 code→新包 code 的历史；
  已是最新/无在线来源时显示当前版本的条目；失败时仍可从详情页的离线入口查看。
- **SnowCraft 1.0.3**：在 1.0.2 基础上仅改 manifest：`version=1.0.3` / `versionCode=10003` + `changelog`
  （1.0.3、1.0.2、1.0.1、1.0.0 各一条简短中英文记录），并保留 `locales.en`。SWF/封面与 1.0.1/1.0.2 逐字节相同。
  包 797,004 字节，SHA-256 `8129b8d7201b4cd2a6322af7ff173d85210bc6ea7b9b4b7e7c42d5520423b9bb`。
  Demo 同步到 1.0.3，catalog 生成条目带相同结构。根 `catalog.json` 与 `app/src/main/assets/catalog.json` 均更新到
  SnowCraft/Demo 1.0.3（含 `changelog`、`locales.en`）。
- **发布**：`snowcraft-1.0.3.csgame` 已作为 v0.1.15 Release 的额外附件上传；带 `changelog` 的双语 `catalog.json`
  已推送到 main（commit `244a002`）。原有 0.1.15 APK/cover/1.0.1 未动，`launcher.json` 的 versionCode 仍是 16，
  0.1.18-test APK 仍未发布。
- **Flash 手势说明**：`DetailScreen.controlsMessage()` 在 `platform == "Flash"`（不区分大小写）时于原 controls 文案
  后追加固定中英文说明：「屏幕右侧边缘保留给 Flash 游戏操作，拖动不会被系统返回手势打断；返回键或左侧边缘向内滑动
  仍可打开暂停菜单；长按空白处不再弹出 Ruffle 菜单」。非 Flash 游戏不追加。属于启动器行为提示，不写入任何数据包
  的 `controls` 字段；`game.controls` 为空时仍先显示「暂无操作说明。」再追加说明。

### 7.2 检查与验收

- **40 项 JVM 单测全部通过**（原 34 + `ChangelogTest` 6）：日志按 versionCode 降序去重、丢弃非法/空日志、
  语言回退、区间/最新筛选、`withChangelogSection` 双语、启动器 Release 与 Catalog 各自携带日志、内置启动器快照
  含 0.1.18-test code19 且中英文完整。`I18nTest` 的自动覆盖检查已加入新增的「更新日志」与手势说明两条翻译。
- `:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintRelease` 通过；lint 0 errors / 10 warnings。
- 模拟器实测（Pixel_6 / Android 15，en-US 跟随系统，font_scale 1.0）：
  - 设置 → 应用信息出现 `Changelog` 行；点击显示 `v0.1.18-test` 的 4 条英文说明和 `v0.1.15` 的 2 条说明，
    设置「检查更新」在已是最新时也把当前版本的内置日志附在结果里（`v24-01/02/03`）。
  - **真实在线数据包更新**：已将 1.0.3 上传 v0.1.15 额外附件并推送带日志的 catalog；首次重试时 raw.githubusercontent 的
    5 分钟缓存仍返回旧 1.0.2，待缓存刷新后冷启动拉到 1.0.3。详情显示 `New version available: 1.0.3` 与绿点；点
    `Check for updates` 的弹窗为 `Current version: 1.0.2. Update available: 1.0.3.` + `Changelog v1.0.3
    • Added version history.`；点 `Update game` 从 GitHub 下载并安装成功，顶部 `Installed version 1.0.3`、
    底部 `Up to date`。随后点详情「Changelog」显示 v1.0.3/1.0.2/1.0.1/1.0.0 四条英文记录；切到中文后显示对应
    四条中文记录，`更新日志` 行与弹窗均正常。`Controls` 弹窗在英文与中文下都紧接原操作说明追加了手势说明。
  - 2.0x 中文设置页的「检查更新/更新日志」采用上下两行信息行；2.0x 中文更新日志弹窗可滚动显示完整内容（截图
    `v24-10/11`）。随后恢复 font_scale=1.0、语言=跟随系统（当前系统 en-US → 英文），清空代理，退出所有对话框。
  - 截图：`build/qa/shots/v24-01…v24-11`（可复制的验收图在 `docs/screenshots/0.1.18/`，仅本地）；关键证据
    `v24-02-en-launcher-changelog-dialog`、`v24-03-en-launcher-latest-with-log`、
    `v24-06-en-data-check-with-changelog`、`v24-08-en-data-changelog-dialog`、`v24-09-en-controls-gesture-note`。

### 7.3 此阶段产物（已被 §8 取代）

| 文件 | 字节数 | SHA-256 |
|---|---:|---|
| `dist/childhood-save-0.1.18-test-release-signed.apk` | 8,761,028 | `e188ca70677cfc648867d399c6b343084dd4706a11fdfc32f6ccacd1206a3d1e` |
| `dist/childhood-save-0.1.18-test-debug.apk` | 10,476,236 | `bb16c730587be3776851f91f7cfc541b45ca63bf299c9f44bef18664d635b6eb` |
| `dist/snowcraft-1.0.3.csgame` | 797,004 | `8129b8d7201b4cd2a6322af7ff173d85210bc6ea7b9b4b7e7c42d5520423b9bb` |

签名证书不变：`673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`，可覆盖 0.1.15 保留数据。
SnowCraft 1.0.2（796,708 字节）与 1.0.3 均在 v0.1.15 Release 附件中。

## 8. 按真机截图反馈做 UI 精简（最终候选，0.1.18-test / versionCode 19）

### 8.1 改动

1. **游戏库筛选胶囊降低视觉高度**：`chip()` 的 `minimumHeight` 从 48dp 改为 36dp，去掉 `LibraryScreen`
   对 chip 再次设 48dp 的代码；每个 chip 放入最小 48dp 的透明 `FrameLayout`，通过 `TouchDelegate` 把整个 48dp
   高度都作为点击热区。`All` / `Flash` 在 420dpi 下的 TextView 高度由 126px 变为 94px（约 36dp），触控面积不缩水。
2. **删除详情页顶部重复的「更新游戏」按钮**：移除 `DetailScreen` 中 `installed && download.versionCode > game.versionCode`
   时额外添加的 `actionButton("更新游戏")`。顶部现在只保留「开始游戏」与「卸载」；更新操作只在下方「检查更新」
   弹窗的 positive 按钮中保留（该按钮未删除）。
3. **设置「关于童年存档」→「关于」**：列表标签改用已有 `tr("关于")`（英文 `About`）；关于页面内容与标题不变。
4. **设置「检查更新」不再附带日志**：`UpdateClient.check` 的两种结果弹窗恢复为纯状态文案（已是最新 / 发现新版本、
   版本号与下载大小）；设置 → 应用信息的「更新日志」行现在由 `Changelog.merge(localHistory, pendingUpdate?.changelog)` 生成，
   即内置已安装历史 + 最近检查到的线上新版本条目，这样移出弹窗后仍可看到新版日志，且消除了重复。
5. **数据包详情「检查更新」也不再附带日志**：`MainActivity.checkGameUpdate` 的发现新版/已是最新/无在线来源三个分支
   都只显示状态与操作；`Catalog.load` 的已安装 `changelog` 改为 `Changelog.merge(manifest.changelog, listing.changelog)`，
   因此旧包自带的日志不会盖住目录里尚未安装的新版本条目，详情页「更新日志」按钮始终显示合并后的完整历史。
6. 删除已无用的 `withChangelogSection` 辅助；`Changelog.merge` 在主来源与目录/在线补充重复 versionCode 时保留主来源优先。
   数据格式、`catalog.json`、SnowCraft 1.0.3 与 GitHub 附件无需变更，也无需重新上传。

### 8.2 验证

- **40 项 JVM 单测全部通过**（`ChangelogTest` 用 `mergePrefersInstalledHistoryAndAddsNewerCatalogEntries` 替换了已删除
  的 `withChangelogSection` 测试，其余 39 项不变）；`:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease
  :app:lintRelease` 通过，lint 0 errors / 10 warnings。
- 模拟器（Pixel_6 / Android 15，en-US 跟随系统）：
  - Library：`All`/`Flash` 文本视图从 126px 降为 94px；在胶囊外、原 48dp slot 内（y=532）点击成功选中 `Flash`；
    2.0x 字体下 chip 高 113px，文字不截断（`v25-01/04/08`）。
  - Settings：`Check for updates` 的结果只剩 `Version 0.1.18-test is up to date.`，不含 Changelog；
    「更新日志」行仍独立可打开；「关于童年存档」标签已变为 `About`（`v25-02/03`）。
  - 重新用本地导入安装旧 1.0.2，打开详情：顶部只有 `Play` 与 `Uninstall`（没有重复的 `Update game`）；
    下方 `Check for updates` 行仍显示绿点 + `New version available: 1.0.3`；点击后弹窗只有
    `Current version: 1.0.2. Update available: 1.0.3.` 与 `Not now` / `Update game`，不再带日志；
    下方的 `Changelog` 行显示合并后的 v1.0.3/1.0.2/1.0.1/1.0.0 四条英文记录。随后在弹窗中点 `Update game`
    成功恢复到已安装 1.0.3（`v25-05/06/07`）。
  - 已恢复 font_scale 1.0、跟随系统（en-US）、清空代理，模拟器安装版本为最终候选 + SnowCraft 1.0.3。
- 线上状态未变：`catalog.json` 1.0.3 + 4 条 log，`launcher.json` 0.1.15/16 + 0.1.15 一条 log，未发布新 Release；
  SnowCraft 1.0.3（797,004 字节，`8129b8d7…0423b9bb`）仍在 v0.1.15 Release 附件中。

### 8.3 最终产物

| 文件 | 字节数 | SHA-256 |
|---|---:|---|
| `dist/childhood-save-0.1.18-test-release-signed.apk` | 8,761,432 | `75660ffe3e3e87540786216cb26dd17d652703181512950e198729b40b3c81f6` |
| `dist/childhood-save-0.1.18-test-debug.apk` | 10,477,260 | `a5306079cb30f4cdadb24dc79df07ded9f13900baf1ddb88c2f49eec59b78297` |
| `dist/snowcraft-1.0.3.csgame` | 797,004 | `8129b8d7201b4cd2a6322af7ff173d85210bc6ea7b9b4b7e7c42d5520423b9bb` |

签名证书不变（`673409a9…ed286`）；本次只改启动器 UI 与日志读取逻辑，未改数据格式或数据包。
