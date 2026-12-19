# 童年存档 · Childhood Save

Android 经典游戏收藏馆与管理启动器。启动器本身不预装游戏，游戏以独立 `.csgame` 数据包安装、启动、更新与卸载；安装后完全离线运行。Flash 游戏由内置的 Ruffle 运行时执行。

**当前发布版本：`0.1.18`（versionCode 19，正式签名）。** 已于 2026-12-19 发布至 GitHub 与 Gitee 镜像；包含 Gitee/GitHub 数据源、自动回退、分享链接/二维码图片、中英双语与 SnowCraft 拖动修复。51 项 JVM 单测通过；`:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过，lint 0 errors / 10 warnings。

- GitHub 仓库：<https://github.com/jiazong-hub/childhood-save>；Release：<https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.18>
- Gitee 国内下载镜像：<https://gitee.com/jiazong-hub/childhood-save-mirror>（只放发行核心文件）
- 0.1.18 发布说明与校验：[docs/RELEASE-NOTES-0.1.18.md](docs/RELEASE-NOTES-0.1.18.md)
- 0.1.18 双平台发布验收（GitHub Release、Gitee 镜像、匿名下载与哈希）：[docs/VERIFICATION-GITHUB-0.1.18.md](docs/VERIFICATION-GITHUB-0.1.18.md)
- 0.1.18 追加验证（数据源、分享与 SnowCraft）：[docs/VERIFICATION-0.1.18-SOURCES.md](docs/VERIFICATION-0.1.18-SOURCES.md)
- SnowCraft 红队拖出/下次点击瞬移的根因与输入层修复（仅 SnowCraft；模拟器复测通过，真机待复验）：[docs/ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md](docs/ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md)
- 历史发布说明与校验（0.1.15）：[docs/RELEASE-NOTES-0.1.15.md](docs/RELEASE-NOTES-0.1.15.md)
- GitHub 发布验证（0.1.15，正式签名 APK、raw 目录/更新清单、真实下载与检查更新）：[docs/VERIFICATION-GITHUB-0.1.15.md](docs/VERIFICATION-GITHUB-0.1.15.md)
- 0.1.15 验收记录（心形统一、完整等比封面、0.1.14 的返回按钮/长按多选/设置精简）：[docs/VERIFICATION-0.1.15.md](docs/VERIFICATION-0.1.15.md)
- 本地调试包为 `dist/childhood-save-0.1.18-debug.apk`（versionName `0.1.18`，调试签名；与正式签名版不能互相覆盖）
- **0.1.16-test / 0.1.17-test 已作废**（封面裁切实验被用户否决；产物已移入 `dist/void/`，文档标记为作废）
- 0.1.14 真机反馈修复（封面、长按多选卸载、设置精简、去重、返回按钮）：[docs/VERIFICATION-0.1.14.md](docs/VERIFICATION-0.1.14.md)
- 0.1.13 验收记录（本地导入闭环、关于/隐私/GPL 页面、简介、字体自适应、动效）：[docs/VERIFICATION-0.1.13.md](docs/VERIFICATION-0.1.13.md)
- 0.1.12 全量复审报告（含未完成项与设置页文案原文）：[docs/AUDIT-0.1.12.md](docs/AUDIT-0.1.12.md)
- 0.1.11 逐项「已实现 / 已实测 / 待实测」：[docs/VERIFICATION-0.1.11.md](docs/VERIFICATION-0.1.11.md)
- 交接与下一步：[docs/HANDOFF_DEEPSEEK.md](docs/HANDOFF_DEEPSEEK.md)；发布步骤：[docs/RELEASE.md](docs/RELEASE.md)

## 当前能力

- 四个一级页面：游戏库 / 我的游戏 / 收藏 / 设置；5 套主题；搜索与平台筛选、列表位置保留。
- `.csgame` v1：ZIP 路径/条目/体积校验 → staging 解压 → 原子切换；SAF 本地导入；同版本重装、拒绝降级、损坏包保留旧版、卸载保留 `saves/<gameId>`。
- 在线目录（手动/首次刷新、离线缓存、封面、简介/看点、包下载、SHA-256 校验与更新）与启动器更新清单（GitHub Releases、APK 大小/SHA-256/标识/版本/签名核对后交系统安装）。0.1.18 正式包已接入 GitHub `catalog.json` 与 `launcher.json`；目录的 SnowCraft 条目含 `coverAsset`、`intro`、`highlights` 与 `download`，未安装时也可显示封面。
- `flash-ruffle`：Ruffle 自托管、WebViewAssetLoader 本地 HTTPS 源、原版 SWF 等比完整舞台、Flash 存档写入 `saves/<gameId>/storage.json`。
- `web-js`：每个游戏 ID 使用隔离的本地 HTTPS 源，支持 localStorage；早期 `file://` 存储不自动迁移。
- 暂停菜单：横竖屏统一为竖排「继续游戏 → 重新开始 → 退出游戏」，居中限宽 360 dp，2 倍字体下已验证三个动作。
- 文案按实际动作显示「下载 / 本地导入 / 开始游戏」（调试内置示例显示「安装示例」）；详情区分「下载大小」与「安装占用」，版本信息列出实际字段；小按钮 48 dp 触控面积 + 水波纹；返回/收藏/底栏有读屏名称与选中态。
- 统一样式任务进度框：下载与本地导入的读取阶段显示百分比并可取消；进入校验/安装阶段后不可取消；失败可重试，旧版本保留。刷新目录与启动器更新共用该组件。
- 详情页「游戏简介」支持可选 `intro` + `highlights`；SnowCraft 1.0.1 资料包补充了第一段来历/时间/背景简介和 3 条看点。1.0 字体为主，1.3/2.0 会自动改为纵向/2+1 统计卡等自适应布局。页面切换、列表、封面、收藏、弹窗、进度条有克制的动效，并尊重系统「移除动画」。
- 设置页含「主题」「检查更新」「关于童年存档」；关于页含开发者「童年的你」、联系邮箱、隐私政策、GPL-3.0 版权与开源许可（可读 GPL/Apache/MIT 全文）；源码地址仅在配置后显示。0.1.18 起，每次冷启动静默检查一次启动器更新与目录：有新版时只在设置行及底栏设置图标显示绿色圆点（不自动下载）；数据包详情在「版本信息」下有「检查更新」入口及绿色更新圆点。使用帮助与本地导入在「我的游戏」并排；存储用量点我的游戏存储卡查看。
- **中英双语（0.1.18）**：设置 → 外观 → 语言可选 跟随系统 / 简体中文 / English，立即切换并持久保存；跟随系统时 `zh*` 用中文、其余用英文。启动器全部界面、对话框、错误、隐私政策/许可/帮助页均随当前语言；数据包与目录语言只跟随启动器。数据格式为兼容扩展：v1 中文字段不变，新增可选 `locales.en`（title/subtitle/description/intro/controls/highlights），缺字段回退中文；规范与生成工具已更新。SnowCraft 1.0.2 增加英文资料（SWF/封面不变）；Demo 1.0.2 同步英文。数据包与目录的英文字段不会被旧启动器识别，旧版继续显示中文基础字段。
- **更新日志与操作说明（0.1.18）**：启动器日志独立保存在 `launcher.json`，并随 APK 在 `assets/launcher-changelog.json` 内置离线快照；设置 → 应用信息 → 「更新日志」断网也能查看。`tools/prepare-launcher.py` 从内置源同步 `launcher.json`（只带到当前 versionCode）。数据包日志只属于各自的 `manifest.json` `changelog`（按 `gameId` 的 versionCode，独立于启动器）；`prepare-catalog.py` 复制展示副本供下载前查看，详情页「更新日志」离线可看。「更新日志」入口在有在线新版时会合并显示线上/目录里的新版本条目。检查启动器或数据包更新的弹窗只显示状态和操作，不再重复日志。Flash 游戏的「操作说明」弹窗末尾追加一条手势说明（右侧边缘保留给拖动、返回键或左边缘滑动暂停、关闭 Ruffle 长按菜单）。2.0x 大字体下这些新入口采用已修复的上下排列。
- **Gitee 数据源与分享（0.1.18）**：设置新增「下载设置 → 数据源」：自动（Gitee 优先）/ Gitee / GitHub，默认自动。catalog 与 launcher 的下载项在 GitHub `url` 之外带 `mirrors.gitee`；自动模式连接超时 4 秒、元数据读取 8 秒，同次操作内失败即回退 GitHub；手动模式不回退，连接失败时提示「切换到另一源并重试」，用户确认才修改设置。切换数据源不要求刷新目录。手动 Gitee 刷新目录后，SnowCraft 的下载和封面可从 Gitee raw 镜像取得，仍做原有大小/SHA-256 校验。设置 → 应用信息 → 「分享」支持发送同时含两条真实链接的文字，或内置 1080×1080 双二维码图片；分享图片只写入应用缓存并通过 FileProvider 发送，不申请存储权限。关于页源码地址仍为 GitHub。右侧边缘系统手势排除只用于 SnowCraft 这一款 Flash 游戏；其它 Flash 游戏不套用该特例。
- **我的游戏入口精简（0.1.18）**：「使用帮助 / 本地导入」不再占卡片下的一整行；改为「已安装游戏」标题右侧的两个 32dp 线性图标按钮（帮助 `?` 圆环 1.2dp；本地导入为打开的文件夹），保持 48dp `TouchDelegate` 热区、水波纹、读屏名称。存储卡首行显示「已安装游戏占用（1款）」，删除底部状态行；卡片与标题、标题与列表的留白进一步收紧，长按多选时图标隐藏，1.5× 字体时长按提示换行。最终设计稿：[design/my-games-card-final.png](design/my-games-card-final.png)。
- 我的游戏默认每行只有「开始游戏」；**长按进入多选**（复选框 + 底部 已选/取消/卸载 + 确认），详情页仍可卸载；Flash 备份/恢复入口暂时下线（代码保留）。

## 构建

环境要求：JDK 17+、Android SDK 36、Gradle 9.x（已带 wrapper）。本机工具链在 `D:\童年存档\.toolchain\`；构建走 ASCII 映射 `S:\childhood-save`。

```powershell
. 'D:\童年存档\.toolchain\env.ps1'
subst
# 仅当 S: 尚未映射时：subst S: 'D:\童年存档'
Set-Location S:\childhood-save
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug `
  '-PchildhoodVersionCode=19' '-PchildhoodVersionName=0.1.18' --offline
```

- Debug 产物：`app/build/outputs/apk/debug/app-debug.apk`（含 Ruffle 与仅调试用的自研 Demo）。
- Release：`:app:assembleRelease`。正式签名通过环境变量 `CHILDHOOD_RELEASE_KEYSTORE`、`CHILDHOOD_RELEASE_STORE_PASSWORD`、`CHILDHOOD_RELEASE_KEY_ALIAS`、`CHILDHOOD_RELEASE_KEY_PASSWORD` 提供（见 [RELEASE.md](docs/RELEASE.md)）。未配置时产出未签名检查用 APK。
- 正式包用的地址：`-PchildhoodCatalogUrl=https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/catalog.json`、
  `-PchildhoodLauncherUpdateUrl=https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/launcher.json`；
  未配置时相应入口不显示。
- Gitee 镜像元数据用 `-PchildhoodGiteeCatalogUrl=https://gitee.com/jiazong-hub/childhood-save-mirror/raw/master/catalog.json`、
  `-PchildhoodGiteeLauncherUpdateUrl=https://gitee.com/jiazong-hub/childhood-save-mirror/raw/master/launcher.json`；
  不配置时自动模式只使用 GitHub。`tools/prepare-mirror.py` 给现有清单补 Gitee 镜像地址。
- 关于页源码地址用 `-PchildhoodSourceUrl=https://github.com/jiazong-hub/childhood-save`；未配置时不显示该行。

## 数据包与本地原版包

规范见 [docs/CSGAME-v1.md](docs/CSGAME-v1.md)。`.csgame` 是 ZIP，根目录有 `manifest.json`，运行文件在 `game/`，可选封面与说明。
源码仓库与启动器 APK 不包含游戏数据；SnowCraft 1.0.1 数据包作为 v0.1.15 的 GitHub Release 附件分发
（`snowcraft-1.0.1.csgame`，SHA-256 `a4b3be22…c59dec37`）。0.1.18配套 SnowCraft 1.0.3
（`dist/snowcraft-1.0.3.csgame`，797,004 字节，SHA-256 `8129b8d7…0423b9bb`；1.0.2 的 `locales.en` + 1.0.3 的 `changelog`，SWF/封面不变），
可在「我的游戏 → 本地导入」安装。1.0.3 数据包已作为 v0.1.15 Release 的额外附件上传（不替换原资产），带 changelog 的双语 catalog 已更新到 main。游戏库同步在线目录后可直接点「下载」；
也可以用「游戏库 → SnowCraft → 本地导入」或「我的游戏 → 本地导入」安装已有的数据包。

## 目录结构

```text
app/                         Android 应用（Kotlin）
  src/main/java/...          活动、界面、安装器、目录、更新、对话框
  src/main/assets/           catalog.json、ruffle/（运行时）
  src/main/res/              图标、Logo、字符串
  src/debug/assets/          仅调试的自研 demo.csgame
  src/test/java/...          JVM 单测（当前 51 项，含 i18n、目录本地化、更新日志、数据源/镜像、分享卡尺寸与 SnowCraft 输入边界）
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
