# 童年存档 · Childhood Save

Android 经典游戏收藏馆与管理启动器。启动器本身不预装游戏，游戏以独立 `.csgame` 数据包安装、启动、更新与卸载；安装后完全离线运行。Flash 游戏由内置的 Ruffle 运行时执行。

**当前发布版本：`0.1.15`（versionCode 16，正式签名）。** 26 项 JVM 单测通过；`:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过。

- GitHub 仓库：<https://github.com/jiazong-hub/childhood-save>；Release：<https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.15>
- 发布说明与校验：[docs/RELEASE-NOTES-0.1.15.md](docs/RELEASE-NOTES-0.1.15.md)
- GitHub 发布验证（正式签名 APK、raw 目录/更新清单、真实下载与检查更新）：[docs/VERIFICATION-GITHUB-0.1.15.md](docs/VERIFICATION-GITHUB-0.1.15.md)
- 0.1.15 验收记录（心形统一、完整等比封面、0.1.14 的返回按钮/长按多选/设置精简）：[docs/VERIFICATION-0.1.15.md](docs/VERIFICATION-0.1.15.md)
- 本地调试包仍为 `dist/childhood-save-0.1.15-test-debug.apk`（versionName `0.1.15-test`，调试签名；与正式签名版不能互相覆盖）
- **0.1.16-test / 0.1.17-test 已作废**（封面裁切实验被用户否决；产物已移入 `dist/void/`，文档标记为作废；当前采用并继续基于 0.1.15 开发）
- 0.1.14 真机反馈修复（封面、长按多选卸载、设置精简、去重、返回按钮）：[docs/VERIFICATION-0.1.14.md](docs/VERIFICATION-0.1.14.md)
- 0.1.13 验收记录（本地导入闭环、关于/隐私/GPL 页面、简介、字体自适应、动效）：[docs/VERIFICATION-0.1.13.md](docs/VERIFICATION-0.1.13.md)
- 0.1.12 全量复审报告（含未完成项与设置页文案原文）：[docs/AUDIT-0.1.12.md](docs/AUDIT-0.1.12.md)
- 0.1.11 逐项「已实现 / 已实测 / 待实测」：[docs/VERIFICATION-0.1.11.md](docs/VERIFICATION-0.1.11.md)
- 交接与下一步：[docs/HANDOFF_DEEPSEEK.md](docs/HANDOFF_DEEPSEEK.md)；发布步骤：[docs/RELEASE.md](docs/RELEASE.md)

## 当前能力

- 四个一级页面：游戏库 / 我的游戏 / 收藏 / 设置；5 套主题；搜索与平台筛选、列表位置保留。
- `.csgame` v1：ZIP 路径/条目/体积校验 → staging 解压 → 原子切换；SAF 本地导入；同版本重装、拒绝降级、损坏包保留旧版、卸载保留 `saves/<gameId>`。
- 在线目录（手动/首次刷新、离线缓存、封面、简介/看点、包下载、SHA-256 校验与更新）与启动器更新清单（GitHub Releases、APK 大小/SHA-256/标识/版本/签名核对后交系统安装）。0.1.15 正式包已接入 GitHub `catalog.json` 与 `launcher.json`；目录的 SnowCraft 条目含 `coverAsset`、`intro`、`highlights` 与 `download`，未安装时也可显示封面。
- `flash-ruffle`：Ruffle 自托管、WebViewAssetLoader 本地 HTTPS 源、原版 SWF 等比完整舞台、Flash 存档写入 `saves/<gameId>/storage.json`。
- `web-js`：每个游戏 ID 使用隔离的本地 HTTPS 源，支持 localStorage；早期 `file://` 存储不自动迁移。
- 暂停菜单：横竖屏统一为竖排「继续游戏 → 重新开始 → 退出游戏」，居中限宽 360 dp，2 倍字体下已验证三个动作。
- 文案按实际动作显示「下载 / 本地导入 / 开始游戏」（调试内置示例显示「安装示例」）；详情区分「下载大小」与「安装占用」，版本信息列出实际字段；小按钮 48 dp 触控面积 + 水波纹；返回/收藏/底栏有读屏名称与选中态。
- 统一样式任务进度框：下载与本地导入的读取阶段显示百分比并可取消；进入校验/安装阶段后不可取消；失败可重试，旧版本保留。刷新目录与启动器更新共用该组件。
- 详情页「游戏简介」支持可选 `intro` + `highlights`；SnowCraft 1.0.1 资料包补充了第一段来历/时间/背景简介和 3 条看点。1.0 字体为主，1.3/2.0 会自动改为纵向/2+1 统计卡等自适应布局。页面切换、列表、封面、收藏、弹窗、进度条有克制的动效，并尊重系统「移除动画」。
- 设置仅有「主题」与「关于童年存档」；关于页含开发者「童年的你」、联系邮箱、隐私政策、GPL-3.0 版权与开源许可（可读 GPL/Apache/MIT 全文）；源码地址与检查更新仅在其地址配置后显示。使用帮助与本地导入在「我的游戏」并排；存储用量点我的游戏存储卡查看。
- 我的游戏默认每行只有「开始游戏」；**长按进入多选**（复选框 + 底部 已选/取消/卸载 + 确认），详情页仍可卸载；Flash 备份/恢复入口暂时下线（代码保留）。

## 构建

环境要求：JDK 17+、Android SDK 36、Gradle 9.x（已带 wrapper）。本机工具链在 `D:\童年存档\.toolchain\`；构建走 ASCII 映射 `S:\childhood-save`。

```powershell
. 'D:\童年存档\.toolchain\env.ps1'
subst
# 仅当 S: 尚未映射时：subst S: 'D:\童年存档'
Set-Location S:\childhood-save
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug `
  '-PchildhoodVersionCode=16' '-PchildhoodVersionName=0.1.15-test' --offline
```

- Debug 产物：`app/build/outputs/apk/debug/app-debug.apk`（含 Ruffle 与仅调试用的自研 Demo）。
- Release：`:app:assembleRelease`。正式签名通过环境变量 `CHILDHOOD_RELEASE_KEYSTORE`、`CHILDHOOD_RELEASE_STORE_PASSWORD`、`CHILDHOOD_RELEASE_KEY_ALIAS`、`CHILDHOOD_RELEASE_KEY_PASSWORD` 提供（见 [RELEASE.md](docs/RELEASE.md)）。未配置时产出未签名检查用 APK。
- 正式包用的地址：`-PchildhoodCatalogUrl=https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/catalog.json`、
  `-PchildhoodLauncherUpdateUrl=https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/launcher.json`；
  未配置时相应入口不显示。
- 关于页源码地址用 `-PchildhoodSourceUrl=https://github.com/jiazong-hub/childhood-save`；未配置时不显示该行。

## 数据包与本地原版包

规范见 [docs/CSGAME-v1.md](docs/CSGAME-v1.md)。`.csgame` 是 ZIP，根目录有 `manifest.json`，运行文件在 `game/`，可选封面与说明。
源码仓库与启动器 APK 不包含游戏数据；SnowCraft 1.0.1 数据包作为 v0.1.15 的 GitHub Release 附件分发
（`snowcraft-1.0.1.csgame`，SHA-256 `a4b3be22…c59dec37`）。游戏库同步在线目录后可直接点「下载」；
也可以用「游戏库 → SnowCraft → 本地导入」或「我的游戏 → 本地导入」安装已有的数据包。

## 目录结构

```text
app/                         Android 应用（Kotlin）
  src/main/java/...          活动、界面、安装器、目录、更新、对话框
  src/main/assets/           catalog.json、ruffle/（运行时）
  src/main/res/              图标、Logo、字符串
  src/debug/assets/          仅调试的自研 demo.csgame
  src/test/java/...          JVM 单测（当前 26 项）
games-src/demo/              自研 Web Demo 源码
games-src/snowcraft-remaster/  历史重制源码（当前路线暂停，不随 release 构建；公开仓库未纳入）
tools/                       打包、目录/清单生成脚本
docs/                        交接、验收、规范、历史记录；screenshots/
dist/                        本地构建/交付副本（不入库）
```

## 素材与许可边界

- **本应用源代码、界面与自研示例游戏以 GNU General Public License v3.0 (GPL-3.0) 发布**，Copyright © 2026 童年的你；见根目录 [LICENSE](LICENSE)。GPL 不适用于游戏中属于原作者的第三方素材。
- 仓库不包含原版 SWF、原版数据包或重制包；release 构建拒绝 `src` 非 debug 资源目录内的 `.csgame`/`.swf`。
- Ruffle 许可与第三方组件见 [THIRD_PARTY.md](THIRD_PARTY.md)。
- **公开仓库暂未纳入** `docs/screenshots/` 的历史截图和 `games-src/snowcraft-remaster/`（含用户提供 SVG）；详见 [docs/ASSET_POLICY.md](docs/ASSET_POLICY.md)。因此这些文档链接在 GitHub 上不可用，属正常现象。
- 发行密钥在本机仓库外 `D:\童年存档\release-signing\`，未入库；用户已确认并已备份。
