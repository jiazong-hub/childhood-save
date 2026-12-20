# 开发交接

最后更新：2026-12-20
当前正式版：**0.1.21 / versionCode 22**

**0.1.21 / versionCode 22与《黄金矿工》1.0.0 / code10000已于2026-12-20双平台发布**。本轮启动器新增通用触屏手势引擎，数据包声明键位、矿洞区域与HUD探针；详见[RELEASE-NOTES-0.1.21.md](RELEASE-NOTES-0.1.21.md)、[GOLD-MINER.md](GOLD-MINER.md)、[VERIFICATION-GITHUB-0.1.21.md](VERIFICATION-GITHUB-0.1.21.md)。下面更早候选/展示修订/0.1.20等段落为历史过程。

这是一份面向后续接手者的简洁入口。旧的逐日交接和测试过程已归档到 [archive/HANDOFF_DEEPSEEK-through-0.1.18.md](archive/HANDOFF_DEEPSEEK-through-0.1.18.md)。

## 开始前先读

1. [WORKING_RULES.md](WORKING_RULES.md) — 强制规则，优先级最高。
2. [COMPONENT_BOUNDARIES.md](COMPONENT_BOUNDARIES.md) — **0.1.20起启动器不内置游戏资料**；数据包唯一来源、目录生成物、按最小发布单元修复与兼容规则。
3. [NEW_GAME_CHECKLIST.md](NEW_GAME_CHECKLIST.md) — **新增游戏／资料变更／运行时与依赖升级的强制门禁**：原版证据、完整双语、第三方账目、真实成品验收。
4. [PLAYER_FACING_COPY.md](PLAYER_FACING_COPY.md) — **全项目强制文案规范**：所有游戏和启动器面向玩家只写客观原作署名、移植分工与游戏内容；授权／发布风险只在内部开发文档。
5. [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md) — 当前基线、已验证范围、已知限制。
6. [RELEASE.md](RELEASE.md) — 正式发布步骤与确认清单。
7. [RETROSPECTIVE-0.1.18.md](RETROSPECTIVE-0.1.18.md) — 早期开发复盘与已定的教训。

**默认只做本地工作。没有用户明确要求，不推送 GitHub/Gitee，不建 Tag/Release，不上传清单或文件。需要改东西前先给方案并等待确认。**

## 基线与产物

- 仓库：`D:\童年存档\childhood-save`；构建路径：`S:\childhood-save`（AGP 不接受中文路径，环境加载与映射见 [README](../README.md)）。
- 正式 APK：`dist/childhood-save-0.1.21.apk`，8,871,124字节，SHA-256 `0715c01839ca26c85edc4e1c74254b9bd827f24a60064c5b9f767923dfd900a9`；非debuggable，发行证书v2。内置通用`touch-gestures.js`和`launcher-changelog.json`。
- GitHub Tag/Release：`v0.1.21`；旧`v0.1.20`/`v0.1.19`/`v0.1.18`/`v0.1.15`标签、Release与附件保留。Gitee镜像`master`同步当前核心文件与清单。
- 本地非发布构建与历史测试包留在`local/`等忽略目录，**不得分发**。
- 《黄金矿工》当前正式1.0.0/code10000，`dist/gold-miner-1.0.0.csgame`，350,884字节、SHA-256 `2abf93f131b509c269d9e2bf6c112eba13ee0c877d0fe302474e46f60c7ed07c`、3项（未改原件SWF、原生550×400封面、manifest）。源码`games-src/gold-miner/`被忽略仅本地保留；触屏规则在`manifest.touch`，启动器不含游戏键位/坐标/颜色。封面附件`dist/gold-miner-cover.png`，130,340字节，SHA-256 `816f000e9ea06b1032790e8ab35cf2fd1734904d9fec0f33b7a7939e10e7cba9`。
- 《北京浮生记》当前正式1.0.1/code10001，`dist/beijing-fushengji-1.0.1.csgame`，**5,831,811字节、SHA-256 `126fcf6c027ea977c9c3e1d4d01f013d2221efbd2ca91544412f36e4e1b8f2df`、91项**；相对1.0.0仅manifest变化，补全六类英文资料、升版并加1.0.1双语日志。源码`games-src/beijing-fushengji/`，移植说明见[BEIJING-FUSHENGJI-PORT.md](BEIJING-FUSHENGJI-PORT.md)。封面仍是用户原版PC截图772×680，SHA-256 `a3dc…6c67`。
- 《SnowCraft》当前正式1.0.4/code10004，`dist/snowcraft-1.0.4.csgame`，**795,711字节、SHA-256 `38185e437bd48b19109712185d5c4575d2cb8142863eb4c8c9c5d84cd262b509`、3项**；相对1.0.3仅manifest变化，把原启动器硬编码的手势/暂停/Ruffle长按提示迁入`controls`及英文翻译；SWF、封面和玩法未变。
- 启动器`app/src/main/assets/catalog.json`已删除，内置目录为空；`Catalog.load`从在线缓存与已安装manifest合并。空目录首启已有中英文提示，不允许再恢复内置游戏资料。
- 2026-12-20展示修订：`make-redesign-cover.py`的移植截图封面已作废，勿再用；封面源为`games-src/beijing-fushengji/cover.png`（用户原图副本），`prepare`复制到包根，校验器要求SHA等于`a3dc…`且不得退回蓝稿。资料馆卡片已改为原生`<button class="archive-card">`，整卡点开`.archive-viewer`；支持按钮/方向键上一张下一张、Esc/关闭按钮/遮罩关闭，背景`dialog.inert`+焦点陷阱，关闭恢复原卡片焦点及滚动；测试`browser-redesign5-archive.mjs`。卡片按钮必须保持flex-column顶部对齐（仅display:block会在同行等高时把短内容卡片垂直居中导致图片上缘下移），顶距实测统一9px。行高上限52px，新增`--gap-map-top/--gap-lower`随lvh增长，390/360×800实测行高50/46px、下方间距约9–12px；360×640仍36px。
- 获用户确认修复启动器游戏库：手动导入但未上传目录的包只应出现在“我的游戏”。改动 `Catalog.kt`（`GameInfo.catalogListed`、`Catalog.libraryGames`）和 `LibraryScreen.kt`（用目录成员）；已装且目录有同id仍正常显示。`MyGamesScreen`/详情仍用统一列表。JVM新增2项目录归属测试。验收构建必须按 RELEASE.md传全五个线上目录/更新URL参数；漏传会令 `OnlineCatalog.configured=false`，首页隐藏“刷新目录”且冷启动不刷新目录（首版debug包犯过，已修正）。模拟器实修版已验证导入后游戏库无北京、我的游戏有、刷新目录存在、冷启动更新时间戳，可正常启动。
- 2026-12-20正式化清理（本地未发布）：自研示例游戏已彻底移除，内置目录只有SnowCraft；`games-src/demo/`、`app/src/debug/assets/demo.csgame`、`GameInfo.builtin`与`installBuiltin`链/“安装示例”翻译及测试旧夹具均已删除；`tools/pack-game.py`必须显式传`<game-id>`并输出`local/`。不要再恢复demo条目或把游戏包写入debug assets。关于页`LegalContent.ABOUT_INTENT`保留标题和首句，后续改为童年快乐/初心的中英文新稿，隐私说明不挪进关于初心。该阶段debug验收包已被后续构建覆盖（勿据旧哈希使用，最新包与哈希见下条）。真实模拟器：游戏库仅SnowCraft与All/Flash、Refresh catalog可见、我的游戏保留北京，设置→关于中英文新稿已实拍。JVM53项通过。
- 发行密钥/口令：`D:\童年存档\release-signing\`；Gitee Token：`D:\童年存档\.toolchain\gitee-token.txt`。两者只在仓库外，禁止打印或入库。

## 代码地图

| 范围 | 位置 / 入口 |
|---|---|
| 应用入口、页面切换、公共 `add`/`addHeader` | `app/src/main/java/com/childhoodsave/app/MainActivity.kt` |
| 我的游戏（含标题图标与存储卡） | `MyGamesScreen.kt`、`titleIconButton`；两个矢量：`res/drawable/ic_help_outline.xml`、`ic_folder_open_line.xml` |
| 游戏库 / 收藏 / 详情 / 设置 / 子页面 | `LibraryScreen.kt`、`FavoritesScreen.kt`、`DetailScreen.kt`、`SettingsScreen.kt`、`SubPages.kt` |
| 公共 UI、配色、圆角/水波纹、按压反馈 | `Ui.kt`、`Motion.kt`、`theme/` |
| .csgame 导入、安装、卸载、存档 | `GameInstaller.kt`、`PackageValidator.kt`、`SaveBackup.kt` |
| 目录、更新检查与更新状态 | `Catalog.kt`、`OnlineCatalog.kt`、`UpdateClient.kt`、`UpdateState.kt`、`VerifiedDownload.kt` |
| 数据源选择、手动切换与回退 | `DownloadSource.kt`、`SourceSwitchDialog.kt`、`VerifiedDownload.kt` |
| 中英双语与错误文案 | `LanguageManager.kt`、`EnText.kt`、`UiText.kt`、`res/values*/strings.xml` |
| 启动器/数据包更新日志 | `Changelog.kt`、`assets/launcher-changelog.json`、根 `launcher.json`、`tools/prepare-launcher.py` |
| 分享文字/二维码/FileProvider | `ShareCenter.kt`、`res/raw/share_qr_card.png`、`res/xml/update_paths.xml` |
| 游戏宿主 | `GameActivity.kt`、`assets/ruffle/host.html` |
| **SnowCraft 专属门控与输入修复** | `GameInputPolicy.kt`（只有 SnowCraft 创建 `SnowCraftWebView`）、`SnowCraftInput.kt`（舞台内夹取 / CANCEL→UP）；其它游戏用普通 WebView |
| 清单与镜像生成 | `tools/prepare-launcher.py`、`prepare-mirror.py`、`prepare-catalog.py`、`prepare-release.py` |
| 发布元数据 | 根 `catalog.json`、`launcher.json`；内置 `app/src/main/assets/launcher-changelog.json` |
| 当前规则与验收证据 | `WORKING_RULES.md`、`DEVELOPMENT_STATUS.md`、`VERIFICATION-GITHUB-0.1.18.md`、`RELEASE-NOTES-0.1.18.md` |
| **北京浮生记规则/触屏界面** | `games-src/beijing-fushengji/game/js/rules.js`、`data.js`、`app.js`；`game/index.html`、`styles.css` 为单屏经典灰主界面/七段数码/灰弹窗；纯规则 Node 测试 `tests/beijing-fushengji/rules.test.mjs` |
| **启动器目录归属修复** | `Catalog.kt` 的 `GameInfo.catalogListed`/`Catalog.libraryGames`、`LibraryScreen.kt` 过滤；`CatalogTest.kt` 新增本地导入不进游戏库、已列入目录的已安装游戏仍显示两项测试 |
| **北京浮生记打包与校验** | `tools/prepare-beijing-fushengji.py`、`tools/verify-beijing-fushengji-package.py`；产地在工作区 `local/` |

SnowCraft 的触摸/手势/输入类改动保持严格 `gameId == "snowcraft"` 门控，并同时补 `GameInputPolicyTest` 或相应边界单测；不要推广到所有 Flash 游戏。

## 日常流程

1. 收到需求 → 只读调研 → 写方案（目标、范围、不做、验证、风险）→ 等待确认。
2. 得到确认 → 本地修改 → 跑相关测试/构建/lint/模拟器验收 → 本地提交（如需要）。
3. 批次未结束不推送；不因为每个小修就升版本。多个小问题等用户一起定下一正式版。
4. 用户明确要求正式发布后，按 [RELEASE.md](RELEASE.md) 更新版本、构建、Release、Gitee 镜像和最终核对。
5. 遇到需要扩大范围、改版本或触碰远端时先停下确认。

## 验证与构建入口

```powershell
. 'D:\童年存档\.toolchain\env.ps1'
subst
# 仅当 S: 未映射时：subst S: 'D:\童年存档'
Set-Location S:\childhood-save
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintRelease `
  '-PchildhoodVersionCode=19' '-PchildhoodVersionName=0.1.18' --offline
```

正式签名构建先加载仓库外 `D:\童年存档\release-signing\load-release-env.ps1`；完整 flags、版本要求与发布校验只在 [RELEASE.md](RELEASE.md) 维护，不在此重复一份。

## 交接时仍应知道

- 0.1.18 是当前唯一 Latest；`v0.1.15` 旧 Release 是兼容保留，不是当前版本。
- 0.1.18-test 的测试提交已从公开 `main` 清除；本地有备份分支 `backup/pre-0.1.18-cleanup`，不要推送。
- **封面解码与买卖箭头对齐修订（2026-12-20，本地未发布）**：`GameCovers.MAX_DECODED_SIDE`768→**1600**（772×680若超768会被sample=2变成386×340再放大发糊）；抽出`GameCovers.sampleSizeFor`并新增`GameCoversTest`两项边界测试，JVM **14类55项**通过。封面仍是用户原版PC截图规范化副本772×680、原样未改，如后续获得更高原始截图可再替换。`styles.css`交易中列`--trade-verb-h:15px`、`--trade-arrow-h:39px`，`.deal-actions`padding-top和gap改为`--row-h`公式：箭头中心五尺寸对齐第3/5行误差0.00，390×844按钮组买进y174.64–231.64、卖出y273.64–330.64，不超出账本且不重叠。QA`browser-redesign6-measure.mjs`带断言通过；`redesign6-*.log`记录布局/端到端/40天全过。**最新验收APK**：`local/childhood-save-0.1.18-cover-clarity-debug.apk`（10,282,225字节，SHA-256 `c8552e1d8da25dd10ff66eb1f2406d85c2477c8570ce3247974cf07a16b05356`，0.1.18/code19，debug签名，不发布；此前的`release-cleanup`/`library-fix`文件已覆盖为同一最新构建）。Android实装：详情封面明显更清晰；主界面买进箭头正对第3行、卖出正对第5行，真机触摸第3行选中再点箭头仍打开居中数量面板。最新游戏包SHA-256 `7ee6ba58ebee0eee341f76f1df356572902e00c82551a244b7c1be79073db203`、5,831,008字节。
- **游戏元数据关键词规范（2026-12-20最终）**：`CSGAME-v1.md`新增「展示关键词行规范」——中文名称(别名) · 核心玩法/标志性规则 · 原作平台 · 原版公开发行年份；用带空格` · `，平台只写原作，年份为原版公开发行年，版本/移植/金额不进入。北京manifest用`小二黑进北京 · 40天`、`PC`、`2001`；最终显示`小二黑进北京 · 40天 · PC · 2001`。旧值`40 天，北京，两千元`/`PC / Android 触屏移植`/year2000作废。`小二黑进北京`核实为早期流传别名（原v1.2.2仅见默认玩家名小二黑；外部归档tech51、2006论坛初版/后续文件名互证）；年份2001依据公开资料，2000只是灵感起点。别名为“又名”，主标题仍北京浮生记；简介已补早期文字生存与郭祥昊原作。包校验硬核对metadata/四段格式并输出keywordLine；Android实拍`metadata-android-detail.png`确认。最终包5,831,008字节 SHA `7ee6ba58…`。
- 北京浮生记最新修订已随0.1.19正式发布并通过规则/浏览器/Android模拟器回归：固定八行零位移、高度再平衡（商品行实测50/36/46/52/52，地图54/36/50/54/54，服务68/50/64/68/68，下方留白增至约9–12px）、居中开屏/弹窗、保护带、用户原版截图封面、精简开屏、怀旧资料馆导语与卡片放大浏览均已落实；买进/卖出箭头中心按行高正对第3/5行，启动器封面解码上限1600不再误降772截图。启动器游戏库只显示目录成员。授权风险只留本地开发文档，不在启动器/数据包显示。已知限制见 [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md) 与 [BEIJING-FUSHENGJI-PORT.md](BEIJING-FUSHENGJI-PORT.md)。
- 做文档修改时，先看 [INDEX.md](INDEX.md) 的状态列；`docs/archive/`、`VERIFICATION-*`、`ANALYSIS-*`、`AUDIT-*`、`M*.md` 多数是历史证据，不代表当前状态。
