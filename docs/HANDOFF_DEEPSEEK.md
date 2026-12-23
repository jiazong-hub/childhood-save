# 开发交接

最后更新：2026-12-23
当前正式版：**0.1.23 / versionCode 24**（2026-12-23发布）；同日追加三款正式数据包

当前正式内容：启动器0.1.23新增顶层页面滑动、平板宽屏导航、图标操作/左滑卸载、子页面与返回历史保留；同日追加发布《纸牌》1.0.0、《蜘蛛纸牌》1.0.0、《扫雷》1.0.1并更新目录到六款游戏。发布说明与验收见 [RELEASE-NOTES-0.1.23.md](RELEASE-NOTES-0.1.23.md)、[VERIFICATION-GITHUB-0.1.23.md](VERIFICATION-GITHUB-0.1.23.md)、[VERIFICATION-GAMES-2026-12-23.md](VERIFICATION-GAMES-2026-12-23.md)。早期0.1.22及更早资料保留为历史，不再代表当前基线。

**默认只做本地工作。没有用户明确要求，不提交推送、不建 Tag/Release、不上传资产。修改前先给方案并等待用户确认。每次推送后必须同步受影响的当前文档（见 WORKING_RULES.md）。**

## 先读

1. [WORKING_RULES.md](WORKING_RULES.md)：审批门禁、发布边界、玩家文案、状态与封面比例、推送后文档同步。
2. [COMPONENT_BOUNDARIES.md](COMPONENT_BOUNDARIES.md)：启动器不内置游戏资料；数据包、目录与启动器按最小发布单元更新。
3. [NEW_GAME_CHECKLIST.md](NEW_GAME_CHECKLIST.md)：新游戏原版证据、完整双语、第三方账目、真实成品验收、封面与状态检查。
4. [PLAYER_FACING_COPY.md](PLAYER_FACING_COPY.md)：玩家可见只写游戏内容、客观署名与适配分工；风险只在内部文档。
5. [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md)：当前基线、已验证、已知限制、下一步。
6. [RELEASE.md](RELEASE.md)：正式构建、双平台推送与发布后核对步骤。
7. [INDEX.md](INDEX.md)：当前有效的游戏、契约、发布与历史档案入口。

## 当前发布基线与产物

- 源码仓库：`D:\童年存档\childhood-save`；分支 `main`；ASCII 构建路径 `S:\childhood-save`（AGP 拒绝非 ASCII 路径）。
- Gitee 文件镜像：`D:\童年存档\gitee-mirror`，分支 `master`；只放 `catalog.json`、`launcher.json`、README 与 `files/` 当前核心附件，不放源码/测试候选/签名密钥。
- GitHub Release `v0.1.23` 为 Latest；旧 `v0.1.22`、`v0.1.21`、`v0.1.20`、`v0.1.19`、`v0.1.18`、`v0.1.15` 及资产保留。Gitee 镜像保留六款当前游戏附件；镜像 APK 已替换为 0.1.23。`v0.1.23` Release同日追加了三个数据包及两张纸牌封面附件。
- 启动器正式 APK：`dist/childhood-save-0.1.23.apk`，**8,904,464字节**，SHA-256 `ade3af49824604b186102c281a55a6f3917a6991148eaabc6274a43d24a44b3c`；非debuggable，v2发行签名，证书 SHA-256 `673409a9…ed286`。
- 根 `launcher.json` 指向 `v0.1.23/childhood-save-0.1.23.apk`，bytes/sha256 与附件一致；`app/src/main/assets/launcher-changelog.json` 含0.1.23条目（中英文各3条）并与在线 `launcher.json` 同步，共7条历史。清单 SHA-256 `3c29ee3746be2c5e5d4cc8330175fd79a8af5c2b46578adfb822f7cd1cca781b`。
- 根 `catalog.json` 当前6款：SnowCraft、北京浮生记、黄金矿工、扫雷、纸牌、蜘蛛纸牌；SHA-256 `c344015f95ef2958f1195010f971ce6b5e18bfa7e3d66bd118ac918519f8e0ed`。新三款下载/封面指向`v0.1.23`追加附件并带Gitee镜像；`dist/`、素材源码、QA日志截图均在 `.gitignore` 中，只本地保留。

| 游戏 | 正式版本 / code | 本地正式包 | 字节数 | SHA-256 |
|---|---|---:|---:|---|
| SnowCraft | 1.0.4 / 10004 | `dist/snowcraft-1.0.4.csgame` | 795,711 | `38185e437bd48b19109712185d5c4575d2cb8142863eb4c8c9c5d84cd262b509` |
| 北京浮生记 | 1.0.1 / 10001 | `dist/beijing-fushengji-1.0.1.csgame` | 5,831,811 | `126fcf6c027ea977c9c3e1d4d01f013d2221efbd2ca91544412f36e4e1b8f2df` |
| 黄金矿工 | 1.0.0 / 10000 | `dist/gold-miner-1.0.0.csgame` | 350,884 | `2abf93f131b509c269d9e2bf6c112eba13ee0c877d0fe302474e46f60c7ed07c` |
| 扫雷 Windows XP版 | 1.0.1 / 10001 | `dist/minesweeper-xp-1.0.1.csgame` | 300,709 | `ec143cbd47a84a2c2000180398272391b3c1dbb759fa19e6afb172afd6a125bb` |
| 纸牌 Windows XP版 | 1.0.0 / 10000 | `dist/solitaire-xp-1.0.0.csgame` | 265,883 | `77d9b94d2f61e35de6f0f8e1e682b3396d82eda412f511ddabd7d7f8ef7f76e4` |
| 蜘蛛纸牌 Windows XP版 | 1.0.0 / 10000 | `dist/spider-solitaire-xp-1.0.0.csgame` | 478,871 | `43f9310f29083e5f4dd79627675a5b83e9cd8e00dce16e50d8354d351cdfdc9d` |

- 扫雷封面附件 `dist/minesweeper-xp-cover.png`，220,663字节，SHA-256 `393bed098a4b5be9d3fb9b7207549cd820d7d5d6c6c600052069d240c6c3f4e4`，沿用原附件地址；纸牌/蜘蛛封面附件为 `dist/solitaire-xp-cover.png`（97,186字节，`794da8b1dcc0b7a8819c2c91b0d58cc82da2082dc0917342623cb21e0411cbca`）与`dist/spider-solitaire-xp-cover.png`（196,216字节，`53de2a8bfb8e6e050af38f3358a6e241e629f19d611c0d2903d404fbbb7b5534`）。三款新目录条目及扫雷封面均为`minLauncherVersionCode=23`。
- 原版来源与素材：北京、SnowCraft、黄金矿工按各自原版记录；扫雷的英文EXE、官方中文MUI/CHM哈希及提取工具见 [MINESWEEPER-XP.md](MINESWEEPER-XP.md)。`games-src/minesweeper-xp/` 含原版素材整目录忽略；`tools/extract-minesweeper-xp-assets.py`、`make-minesweeper-xp-cover.py`、`prepare-minesweeper-xp.py` 与 `tests/minesweeper-xp/`已入库。测试引用被忽略的本地源码，新克隆后须先按工具准备原件才能跑。
- 本地证据目录在工作区外 `qa-*`（如 `qa-minesweeper-ui/`、`qa-web-pause/`、`qa-detail-ui/`、`qa-release/`），不入库。发行密钥与口令仅在仓库外 `D:\童年存档\release-signing\`；Gitee 凭据仅在本地外部文件，禁止打印或提交。GitHub 使用 gh 的非过期 OAuth 登录，凭据不在仓库中。

## 代码地图

| 范围 | 位置 / 入口 |
|---|---|
| 应用入口、导航、页面公共方法 | `app/src/main/java/com/childhoodsave/app/MainActivity.kt` |
| 游戏库、我的游戏、收藏、设置 | `LibraryScreen.kt`、`MyGamesScreen.kt`、`FavoritesScreen.kt`、`SettingsScreen.kt`、`SubPages.kt` |
| 详情页、安装状态与版本信息 | `DetailScreen.kt`、`VersionInfo.kt`（`detailStats`）；未安装可下载显示“可下载版本”，已安装显示实际版本/占用 |
| 封面加载与详情比例 | `GameCovers.kt`（`detailCoverDisplaySize`）、`Ui.kt`；大封面按原图比例，超280dp高时缩窄容器宽度并居中，小缩略图仍CENTER_CROP |
| 公共 UI／主题／文案 | `Ui.kt`、`Motion.kt`、`LauncherLayout.kt`、`SwipeGestures.kt`、`theme/`、`EnText.kt`、`UiText.kt`、`LanguageManager.kt`；顶层滑动仅空白区，已安装行左滑揭示卸载 |
| 包校验、安装、卸载、存档 | `PackageValidator.kt`、`GameInstaller.kt`、`SaveBackup.kt` |
| 通用 Web 宿主暂停 | `WebGameLifecycle.kt`、`GameActivity.kt`；清单声明 `runtime.lifecycle:"host-pause-v1"`，页面同步幂等 `window.__childhoodSetPaused(boolean)` |
| Flash宿主与手势 | `GameActivity.kt`、`app/src/main/assets/ruffle/host.html`、`touch-gestures.js`；SnowCraft专属输入门控 `GameInputPolicy.kt`、`SnowCraftInput.kt` |
| 在线目录、下载、更新 | `Catalog.kt`、`OnlineCatalog.kt`、`UpdateClient.kt`、`UpdateState.kt`、`VerifiedDownload.kt`、`DownloadSource.kt` |
| 更新日志 | `Changelog.kt`、`app/src/main/assets/launcher-changelog.json`、根 `launcher.json`、`tools/prepare-launcher.py`；正式游戏日志由各自manifest提供，纸牌/蜘蛛1.0.0只保留正式条目 |
| 清单/镜像生成 | `tools/prepare-catalog.py`、`prepare-mirror.py`、`prepare-release.py`、`prepare-launcher.py` |
| 当前规则与验收 | `WORKING_RULES.md`、`DEVELOPMENT_STATUS.md`、`RELEASE.md`、`RELEASE-NOTES-0.1.23.md`、`VERIFICATION-GITHUB-0.1.23.md`、`VERIFICATION-GAMES-2026-12-23.md` |
| 扫雷实现（本地忽略源码） | `games-src/minesweeper-xp/game/{engine.js,storage.js,app.js,styles.css,index.html}`、`manifest.json`、`game/assets/`；规则/存读测试 `tests/minesweeper-xp/` |
| 北京浮生记实现 | `games-src/beijing-fushengji/`；说明 [BEIJING-FUSHENGJI-PORT.md](BEIJING-FUSHENGJI-PORT.md) |
| 黄金矿工/SnowCraft | 本地忽略源码加原版 SWF；说明 [GOLD-MINER.md](GOLD-MINER.md)、[SnowCraft.md](SnowCraft.md) |

## 当前验证摘要与限制

- 0.1.23启动器：JVM **74/74通过**；lintDebug与lintRelease各 **0 errors / 8 warnings**；Android14/Pixel_6实测详情按钮、我的游戏左滑、游戏启动/暂停和线上更新到最新通过。历史验收见 [VERIFICATION-GITHUB-0.1.23.md](VERIFICATION-GITHUB-0.1.23.md)。
- 2026-12-23追加数据包：Node **123/123通过**（含新文案契约回归）；纸牌真实浏览器 **83/83**、蜘蛛 **84/84**、蜘蛛音效 **15/15**、扫雷真实页面 **75/75**，均0失败/页面异常。三包仅manifest相对上一版变化，摘要/版本/看点/正式日志通过测试；双平台匿名下载与Android目录更新/安装见 [VERIFICATION-GAMES-2026-12-23.md](VERIFICATION-GAMES-2026-12-23.md)。
- 扫雷：规则/持久化Node **20通过**；桌面Chromium真实触摸 **75/75** 与 Android14 WebView **75/75**；覆盖三档/自定义、首击、计时、和弦、胜负、持久化、200ms标旗、单手双指、菜单、固定帮助/独立搜索、IME和小棋盘边界；音频调用验证 tick/lose/win，无人工听感验收。用户实际试玩确认200ms与成品验收；整套自动化仍是桌面+模拟器，不写成所有实体机矩阵通过。
- `host-pause-v1`：计时探针Android模拟器 **25/25**，实际调试APK覆盖遮罩、HOME、遮罩中再HOME、熄屏/唤醒、重开、退出，未声明旧Web包不调用；正式APK已验证安装、线上目录、下载安装扫雷、启动。本轮未实测正式0.1.21应用内自更新到0.1.22，只验证了干净安装与在线下载安装游戏。
- 详情修复：Android14模拟器实际截图与JVM算法测试验证；用户真机截图发现问题后修复；目前未在所有厂商/大字体情况下穷举。
- GitHub Release API digest与gh下载APK哈希一致，Gitee raw三附件匿名下载哈希一致；GitHub Release大文件的匿名curl在该网络多次超时，边界已记录在验证文档，不伪写成匿名全量下载通过。
- SnowCraft `ACTION_CANCEL→UP` 真机手势导航路径、TalkBack实播、第三方应用实际接收分享、远端CI未做；详见 [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md)。

## 下一步与工作方式

- **0.1.24已确认方向**：把打雪仗部分专用兼容处理移至打雪仗自己的数据包，使启动器更通用。0.1.23尚未迁移；实施前另行确认具体数据包变更。
- 每款新游戏先锁定原件哈希、作者/年份/平台、原文/中文字体与素材来源；Web包复用 `web-js` 和已发布的暂停契约（目录声明最低启动器 code），不把游戏逻辑写进启动器。
- 常规循环：只读调查 → 方案并等待确认 → 本地实现/验证 → 用户验收 → 明确授权后按 RELEASE.md 发布。每次推送后同步 README、INDEX、DEVELOPMENT_STATUS、本交接、对应游戏/契约文档与发布验收；旧档案保留历史标记，不把候选表述留到已发布状态。
- 常用验证：`python -X utf8 tools/prepare-minesweeper-xp.py`；`node --test tests/minesweeper-xp/*.test.mjs`；Gradle用 ASCII `S:\childhood-save` 和JDK17+Android SDK36，正式构建参数见 [RELEASE.md](RELEASE.md)。
