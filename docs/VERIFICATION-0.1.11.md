# 0.1.11-test 验收记录：暂停菜单统一、动作文案、详情、触控与下载阶段

> **历史记录**：0.1.11 阶段验证档案。 当前规则与状态见 [INDEX.md](INDEX.md)。


> 后续 0.1.12-test 全量复审发现并修复了「我的游戏 · 开始游戏」裁切等 5 项问题，最新状态见
> [AUDIT-0.1.12.md](AUDIT-0.1.12.md)。本页保留为 0.1.11 的历史验收证据。

日期：2026-12-18
工程：`D:\童年存档\childhood-save`（构建使用 ASCII 映射 `S:\childhood-save`）
测试机：Pixel_6 AVD，Android 15 / API 35，1080×2400，420 dpi，手势导航；未连接真机
测试 APK：`dist/childhood-save-0.1.11-test-debug.apk`（等于 `dist/childhood-save-launcher-preview-debug.apk`）
版本：`versionName 0.1.11-test` / `versionCode 12`，调试签名

> 本记录把「已实现」「已实测」「待实测」分开写。模拟器证据不替代真机验收。
> 截图在 [docs/screenshots/0.1.11](screenshots/0.1.11)，原始 UI dump / QA 脚本 / 测试夹具另存于
> `build/qa/` 与 `D:\童年存档\qa-0.1.11\`（不入库、不进入 APK）。

## 1. 构建、单测与 APK

| 项 | 结果 |
|---|---|
| `:app:testDebugUnitTest` | **21/21 通过**：Catalog 3、LauncherUpdate 2、PackageValidator 10、SaveBackup 2、新增 VersionInfo 4 |
| `:app:assembleDebug` | 通过；10,258,881 字节；SHA-256 `b432231904a614d28f23cfdc6eda0360af09fc9869308fe622c01eac87c86752` |
| `:app:assembleRelease`（无签名配置） | 通过；8,636,383 字节；SHA-256 `ac6caa9491dea42eb70cf3fe7025078b37b2aca7a5c89d614f25c16c9a5c9669`；未签名，仅供检查 |
| `:app:lintRelease` | 通过；0 errors，10 warnings |
| Debug 签名证书 SHA-256 | `8cfe6e0a7e1a45aad3de2e479047eb422acb732e2f0e4aa348ef42818b0420e3`（与 0.1.10-test 相同） |
| Debug APK 条目 | `assets/catalog.json`、`assets/demo.csgame`（自研 Demo）、Ruffle；无原版 SWF/包；无 QA 标记 |
| 无签名 release APK 条目 | `assets/catalog.json`、Ruffle；`.csgame`/`.swf` 为 0；不可调试；`apksigner` 报未签名 |
| 最终 APK 清理核对 | 临时 `qa_ca` / `qa_network_security_config` / `localhost:8443` 字符串均不存在；BuildConfig 目录与更新地址为空 |

交付：`dist/childhood-save-0.1.11-test-debug.apk`，同时把 `dist/childhood-save-launcher-preview-debug.apk`
更新为同一文件；旧的 0.1.10-test 预览另存为 `dist/childhood-save-0.1.10-test-debug.apk`（`fffb4766…92fb0`）。

### 最终 APK 回归（清理临时信任之后）

新装/清数据后用**最终 debug APK** 从「游戏库 → SnowCraft → 本地导入」选择 `D:\童年存档\local\snowcraft.csgame`：

- 安装后 manifest `version 1.0.0`、`versionCode 10000`；包 SHA-256 `df2ec585…7cd3`（与验收基线一致）。
- 设备上 `files/games/snowcraft/game/movie.swf` SHA-256 = `c16213617be1e5d4cfe7479447535e84375cbd5ecb7ccdfc987c8ffc9247304d`，与 `local/snowcraft.swf` 逐字节一致。
- 从「开始游戏」进入横屏《打雪仗》，返回键打开同一套暂停菜单（继续游戏 / 重新开始 / 退出游戏），点「退出游戏」回到 MainActivity。
- 结束时模拟器字体恢复为 1.0；SnowCraft 1.0.0 已安装；Demo 未安装；临时 HTTPS 目录缓存已随清数据移除。

## 2. 已实现 + 已实测

### 2.1 统一横竖屏暂停菜单

实现：`GameActivity.showPauseMenu()` 始终使用竖排栈；`Dialogs.showThemedDialog()` 在 `compact`、三按钮或
`fontScale ≥ 1.3` 时自动竖排，顺序固定为**主按钮在首**：`继续游戏 → 重新开始 → 退出游戏`。继续游戏为
主色填充按钮，另外两项为同宽 TONAL 按钮（48 dp 高、8 dp 间隔、水波纹）。窗口居中且 `min(86% 屏宽, 360 dp)`；
`compact` 仍保留滚动容器以兜底超大字体。

**竖屏 Web Demo（2 倍字体）**

- `settings put system font_scale 2.0` 后从示例游戏详情进入「开始游戏」；用 DevTools 把得分置 3。
- 返回键：标题「游戏已暂停」；三个按钮自上而下 `继续游戏 / 重新开始 / 退出游戏`，每个 814×163 px、
  全部在屏内；对话框窗宽约 928 px ≤ 360 dp（945 px）——见 [09-pause-portrait-2x](screenshots/0.1.11/09-pause-portrait-2x.png)。
- 点「继续游戏」→ 弹窗消失，`document.getElementById('score').textContent` 仍为 `3`（同一局）。[10](screenshots/0.1.11/10-demo-after-continue-2x.png)
- 再进退暂停 → 点「重新开始」→ 分数变回 `0`（新局）。[11](screenshots/0.1.11/11-demo-after-restart-2x.png)
- 再进 → 点「退出游戏」→ `topResumedActivity=MainActivity`，WebView DevTools `/json` 返回 `[]`（页面已销毁）。

**横屏《打雪仗》（2 倍字体，原版包）**

- 从 SnowCraft 详情「开始游戏」进入横屏 Flash 舞台；返回键打开暂停菜单：帧大小 945×903 px，位于
  `[791,88]–[1736,991]`，宽 945 px = 360 dp；水平中心 1263.5 px，恰为游戏安全窗口 `[128,2400]` 的中心
  （竖屏模拟器横置后左侧开孔占 128 px）。三个按钮 945 px 级外框内 831×163 px、顺序同上，全部可见。[13](screenshots/0.1.11/13-pause-landscape-2x.png)
- 继续：`window.__qaMarker=42`，暂停时 `playbackPaused=true, playerApi.suspended=true`；点继续后
  marker=42、`playbackPaused=false, suspended=false`，截图仍在关卡对局（非开场画面）。[14](screenshots/0.1.11/14-snowcraft-after-continue-2x.png)
- 重新开始：`marker` 变 `undefined`、`hasPlayer=true`、`paused=false`，截图回到 Seasons greetings 开场
  → 确实重新加载了新局。[15](screenshots/0.1.11/15-snowcraft-after-restart-2x.png)
- 退出游戏：`topResumedActivity=MainActivity`，DevTools `/json` 返回 `[]` → 游戏 WebView 已销毁。

**非 2 倍字体回归**：最终 debug APK 上以 1 倍字体再次开暂停 → 三按钮顺序一致、每个高 126 px（48 dp）、
点「退出游戏」回到启动器。横屏宽度上限、竖屏居中、顺序已在两种屏幕方向实测。

### 2.2 动作文案与详情字段

实现：`gameActionLabel(installed, hasDownload, builtin)`，库列表、收藏列表、详情共用；`versionInfoText()` 输出
版本 / 已安装版本 / 下载大小 / 安装占用；详情统计卡区分「下载大小」与「安装占用」。

已实测（最终 debug 或 QA 叠加构建，入口均为实际界面）：

| 场景 | 实际动作与显示 | 结果 |
|---|---|---|
| SnowCraft 已安装（库 / 我的游戏 / 详情） | `开始游戏` | 三处一致；见 [31](screenshots/0.1.11/31-final-library-snowcraft-installed-0.1.11.png) |
| SnowCraft 未安装，无在线下载（最终 APK） | `本地导入` | 点按打开系统 DocumentsUI；选中本地原版包后导入成功并校验 SWF 哈希 |
| SnowCraft 未安装，有在线下载（HTTPS 测试构建） | `下载` | 点按下载并安装 1.0.3；随后行按钮变 `开始游戏`，见 [33](screenshots/0.1.11/33-not-installed-download-size-0.1.11.png) |
| 在线条目有新版本且已安装 | 详情出现 `更新游戏` | 1.0.0→1.0.1、1.0.1→1.0.2、1.0.2→1.0.3 均走此入口 |
| Debug 内置自研 Demo 未安装 | `安装示例` | 点按安装后变 `开始游戏`；release 不显示 builtin 条目 |
| Demo 详情 | 统计卡：发行年份、已安装版本 1.0.0、安装占用 2.4 KB | [02](screenshots/0.1.11/02-demo-detail-0.1.11.png)、[06](screenshots/0.1.11/06-demo-detail-2x-0.1.11.png) |
| SnowCraft 详情 | 1999 / 已安装版本 1.0.0 / **安装占用 834.2 KB**；行「版本信息 v1.0.0」 | 已无「版本更新日志」字样；[04](screenshots/0.1.11/04-snowcraft-detail-0.1.11.png) |
| 版本信息（已安装、本地） | 「版本 1.0.0（versionCode 10000）／已安装版本 1.0.0／安装占用 834.2 KB（解压后的游戏文件，不含存档）」 | [03](screenshots/0.1.11/03-demo-version-info-0.1.11.png) |
| 版本信息（未安装、在线） | 「版本 1.0.3（versionCode 10003）／尚未安装／下载大小 1.3 MB（.csgame 安装包）」；统计卡第三格为「下载大小」 | [33](screenshots/0.1.11/33-not-installed-download-size-0.1.11.png)、[34](screenshots/0.1.11/34-version-info-not-installed-0.1.11.png) |
| 版本信息（已安装且有下载信息） | 同时列「下载大小 1.3 MB」与「安装占用 891.7 KB（解压后的游戏文件，不含存档）」并说明两者不同 | [35](screenshots/0.1.11/35-version-info-both-sizes-0.1.11.png) |

> 1.3 MB / 891.7 KB 来自本地 HTTPS 夹具的 1.0.3 测试包（原版 SWF 未改，仅在 manifest 改版本并加入 4000 个
> 占位填充文件，用来拖长安装阶段）；它不是公开分发的包。原版 1.0.0 的安装占用为 834.2 KB。

其他同步文案：我的游戏空态改为「从游戏库下载，或本地导入 .csgame」；存储卡改为「已安装游戏占用」；
已安装行显示「v1.0.0 · 安装占用 834.2 KB」。

### 2.3 触控面积、按压反馈与读屏语义

实现：`Ui.kt` 新增 `rippleBackground()`（显式圆角遮罩 + RippleDrawable，透明填充也可见波纹）、`iconButton()`；
`actionButton()` 最小高度 48 dp、最小宽度 48 dp、内边距 12 dp；`chip()`/`infoRow()` 加 48 dp 下限与水波纹；
卸载从 12 sp 小字改为 48 dp 描边按钮；主题选择器每行 ≥48 dp、有水波纹与 selected 状态。

已实测：

- uiautomator 边界：详情「返回」126×126 px（48 dp）、收藏 126×126 px；筛选 chip 高 126 px；详情操作按钮高
  126 px；「卸载」172×126 px（≥48 dp）；列表行高 241 px。
- 「返回」`content-desc=返回`；收藏按钮未收藏时 `content-desc=收藏 SnowCraft`，点按后变
  `取消收藏 SnowCraft` 且 `selected=true`；再次点按恢复。收藏页数量随 `toggleFavorite` 更新。
  API 30+ 还设置 `stateDescription`（已收藏/未收藏）。底栏容器 `content-desc` 为「游戏库/我的游戏/收藏/设置」，
  子图标不再重复朗读，`selected` 随页面切换。
- 水波纹对比：对收藏图标发 `input motionevent DOWN` 并截图，按钮内区平均亮度（0–255）从未按的
  236.51 → 按下 214.73；主按钮「开始游戏」107.23 → 138.25。修复前透明填充按钮的水波纹看不到，加入
  显式 mask 后可见（[29](screenshots/0.1.11/29-favorite-pressed-with-mask.png) 为按下态）。
- 筛选 chip、信息行、主题行、弹窗按钮共用同一带遮罩的 ripple 背景；弹窗/进度框按钮 ≥48 dp。

**待实测**：没有开启 TalkBack 做实际朗读/焦点走查；上述是 uiautomator 语义验证，不是读屏实播验收。
`announceForAccessibility`（进度阶段）与 `stateDescription` 的实际播报也在待实测内。

### 2.4 统一下载/刷新进度、失败重试、阶段与取消

实现：

- `TaskProgressDialog`（`Dialogs.kt`）：标题 + 阶段文字 + 横/不确定进度条 + 可选「取消」；同一套用于游戏
  下载、启动器更新下载、手动刷新目录；非 modal 取消（不能点外/返回关闭）；阶段切换用
  `announceForAccessibility`，进度百分比不播报以避免刷屏。
- 游戏安装阶段：`InstallPhase.DOWNLOAD → VERIFY → INSTALL`（`GameInstaller` / `VerifiedDownload` 回调）。
  下载阶段显示百分比与「取消」；进入校验（SHA-256/包校验）或安装（解压切换）后隐藏并停用取消。
  取消只可能在 DOWNLOAD 阶段抛出 `CancellationException`，临时文件删除，旧版本目录未动。
- 失败弹窗带「重试/取消」：下载阶段失败为「下载失败」；有已安装版本时为「更新失败」并追加
  「已安装的版本会保留，可以继续游玩。」；刷新失败为「刷新失败」+「重试/取消」。
- 本地导入/安装完成提示带版本号；成功、取消、失败均有 Toast。安装前已安装版本在失败/取消后继续可玩。

本地 HTTPS 夹具（**仅 QA 构建**）：`adb reverse tcp:8443 tcp:8443`；临时 debug-only
`network_security_config` + QA CA；`-PchildhoodCatalogUrl=https://localhost:8443/catalog.json`。
目录由 `tools/prepare-catalog.py` 生成；更新包由原版包改 `version/versionCode`（1.0.1/10001、1.0.2/10002、
1.0.3/10003，后两者加 QA 填充文件）生成，SWF 始终与原件同哈希。测试后删除 CA/清单叠加并重建最终 APK
（见第 1 节清理核对）。

已实测：

| 场景 | 证据与结果 |
|---|---|
| 启动自动同步 | 首次启动后台 GET `/catalog.json`，成功缓存；库出现在线条目（清数据后的最终 APK 不含测试 URL，无此入口） |
| 手动刷新 · 进度 | 点「刷新目录」→「刷新游戏目录 / 正在连接目录源…」不确定进度条；[17](screenshots/0.1.11/17-refresh-progress-0.1.11.png) |
| 手动刷新 · 失败 | 让目录返回截断 JSON →「刷新失败／继续使用现有目录。End of input at character 27 of …」+取消/重试；[18](screenshots/0.1.11/18-refresh-failure-0.1.11.png) |
| 手动刷新 · 重试 | 恢复合法目录并点「重试」→ 弹窗关闭、再次 GET 并成功；随后点击刷新成功且缓存更新（[19](screenshots/0.1.11/19-refresh-success-0.1.11.png)） |
| 更新下载 · 进度/取消 | 限速+20% 处服务端停顿：弹窗显示「下载 SnowCraft / 正在下载 20% / 取消」；点取消后按钮变「正在取消…」[20](screenshots/0.1.11/20-update-progress-20pct-0.1.11.png)、[21](screenshots/0.1.11/21-update-cancelling-0.1.11.png)；停顿结束后仍在 1.0.0、详情仍有「更新游戏」，manifest 版本 1.0.0，无 VERIFY/INSTALL 日志 |
| 更新下载 · SHA 失败与保留旧版 | 服务端返回等长损坏包 →「更新失败／下载文件 SHA-256 校验失败／已安装的版本会保留，可以继续游玩。」+取消/重试 [23](screenshots/0.1.11/23-update-sha-failure-0.1.11.png)；manifest 仍 1.0.0；取消后点「开始游戏」能进 SnowCraft 对局 [24](screenshots/0.1.11/24-old-version-still-playable-0.1.11.png) |
| 更新下载 · 重试成功 | 修复服务文件后点「重试」→ 成功到 1.0.1；manifest 1.0.1，SWF 哈希仍 `c162…304d`；logcat `phase=VERIFY` → `phase=INSTALL`（06:39:57.806 → .808） |
| 安装阶段 UI | 1.0.3（4000 个填充文件）更新时逐帧截图抓到「正在下载 67%」→「正在安装…」→ 完成 1.0.3；[20b](screenshots/0.1.11/20b-update-progress-67pct.png)、[30](screenshots/0.1.11/30-update-installing-stage.png)；logcat VERIFY 06:44:35.647 → INSTALL 06:44:35.681（约 34 ms） |
| 下载主按钮 | 未安装状态点库列表「下载」→ 完成 1.0.3 安装；行按钮变「开始游戏」；详情同时显示下载大小与安装占用（[35](screenshots/0.1.11/35-version-info-both-sizes-0.1.11.png)） |
| 原版包完整性 | 上述 1.0.1~1.0.3 安装/保留旧版/取消/失败之后，SWF 均与 `local/snowcraft.swf` 同哈希；最终清数据后本地导入原版 1.0.0 仍可进入对局 |

**说明**：`正在校验安装包…` 的可见时间只有约 34 ms，本轮没有在逐帧截图里抓到该文案；阶段确实
被调用（logcat 有 VERIFY 记录），SHA 失败弹窗也来自校验阶段。`正在安装…` 已被截到。启动器自更新的
下载/校验/签名核对对话框已改为共用 `TaskProgressDialog`，但该入口需要真实 GitHub 发布地址与同签名
新版 APK，**本轮没有实际入口跑**（见待实测）。上一轮“本地更新缓存”回归仍以旧实现为证据，不能当
本次改动后的实测。

## 3. 待实测 / 未完成

| 项 | 状态 / 阻塞 | 下一步 |
|---|---|---|
| 真机验收 | **未做**：adb 只有 `emulator-5586`，无实体设备 | 装 0.1.11-test debug：系统栏/手势/开孔、触屏手感、音频、前后台、暂停三按钮、安装与同签名覆盖升级（保留包/收藏/存档）|
| TalkBack 实播 | 未开启 TalkBack 做人工走查；已做 content-desc/selected 的 uiautomator 检查 | 开 TalkBack 读返回/收藏/暂停三按钮/进度阶段，与实际朗读一致后打勾 |
| 启动器自更新下载流程 | 未用本次的新进度框实测；没有真实 GitHub 仓库与发布地址 | 配置 `childhoodLauncherUpdateUrl` 后按旧清单/本地缓存办法回归，再上真实 GitHub HTTPS |
| 真实 GitHub 目录/游戏下载 | 只有本地 HTTPS 夹具；`github.com` 上的真实目录、封面、包、APK 下载未联调 | 建 GitHub 仓库、上传 Release 附件、`prepare-catalog.py --download-url`、`prepare-release.py` 生成清单并填 Gradle 参数 |
| GitHub 源配置 | **未配置**：本机无 GitHub 凭据/仓库；最终 debug/release 的 `CATALOG_URL`、`LAUNCHER_UPDATE_URL` 为空 | 需项目方给出 OWNER/REPO 与发布 tag；`build/qa/launcher-template.json` 只是占位 OWNER 模板 |
| 正式发布版本号 | 未决定；当前仍为 `0.1.11-test` | 真机验收后改用正式 versionName/versionCode |
| 公开源码素材审计 | 未完成：仓库有 `docs/screenshots/`（含原版/重制历史图）与 `games-src/snowcraft-remaster/game/art-ref/`（用户提供 SVG，分发权待确认）；公开前必须处理 | 按 [ASSET_POLICY](ASSET_POLICY.md) 审核；仅保留有分发权资源，或改为私有仓库 |
| 真机：右下角角色消失 / 系统触摸中断 | 延续上轮：模拟器未复现/用户接受取消触摸的残留拖动状态 | 真机按 CSGAME-v1 真机复测步骤执行并记录 |
| 本机新建发行密钥的确认与备份 | 已生成并用于本地签名验证 APK；**尚未用于任何公开发布**，需项目方确认/离线备份（见下） | 保管 `D:\童年存档\release-signing\` 的 keystore 与密码；若已有既定发行密钥，以既有为准 |

## 4. 本地签名验证（正式发布准备）

- 本机新建了专用发行密钥：`D:\童年存档\release-signing\childhood-release.p12`（PKCS12，RSA 4096，别名
  `childhood-save`，有效期 10000 天）。**keystore、密码、`load-release-env.ps1` 均在仓库外，仅本机保存**，
  不要提交。建议立即离线备份；丢失后无法给已安装用户升级。
- 证书 SHA-256：`673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`
  （`release-signing/cert-sha256.txt`；DN `CN=Childhood Save, OU=Launcher, O=Childhood Save, L=Local, ST=Local, C=CN`）。
- 以该环境变量配置构建的 0.1.11-test **签名 release 验证包**：`dist/childhood-save-0.1.11-test-release-signed.apk`
  （8,640,479 字节，SHA-256 `d445f992e318a2170595abf76e7513236cd3c8819973b5f797f18e2495d9541d`）。
  `apksigner verify --verbose --print-certs`：Verifies；v2=true，签名 1 个；非 debuggable；无嵌入游戏/SWF。
  这是**签名配置验证包**（版本仍带 `-test`，未填 GitHub 地址），不是发布附件。
- `tools/prepare-release.py` 以该 APK + 新证书 + 占位 `OWNER/childhood-save` + `v0.1.11-test` 生成了
  `build/qa/launcher-template.json`（读取的版本/字节/SHA 与 APK 一致）→ 工具链和签名配置可用；
  **OWNER、tag、APK 文件名需要换成真实 GitHub 发布值后才能当 launcher.json 使用**。
- 仍未配置：GitHub 仓库/源地址、真实上线后的目录与更新清单。**项目方于 2026-12-18 确认沿用这份新建发行密钥**，
  applicationId 保持 `com.childhoodsave.app`。请完成离线备份；这份密钥从此就是后续覆盖升级的身份，不能再换。

## 5. 证据索引

- 关键截图：[docs/screenshots/0.1.11](screenshots/0.1.11)（含 2x 横/竖暂停、版本信息三态、刷新失败、下载进度、
  取消中、SHA 失败、安装阶段、水波纹按下态、最终库）。
- 本地 QA 复制：`D:\童年存档\qa-0.1.11\`（`qa.py`、`cdp.mjs`、`shot`、`dump-*`、`https/` 测试证书与包）；
  `build/qa/` 为同一份工作目录（在 Gradle `build/` 下，可能被 clean 清掉）。
- 细项日志：`build/qa/dump-pause-portrait-2x.txt`、`dump-pause-landscape-2x.txt`、
  `dump-not-installed-online-detail.txt`、`dump-update-sha-failure.txt`、`dump-update-after-cancel.txt` 等。
- 已实测命令：`adb -s emulator-5586 ...`（详见 dump 与 QA 脚本）；构建用 `.toolchain/env.ps1` 后
  `Set-Location S:\childhood-save` 运行上面 Gradle 任务（`--offline`）。
