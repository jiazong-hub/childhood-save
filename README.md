# 童年存档 · Childhood Save

Android 经典游戏收藏馆与管理启动器。启动器本身不预装游戏；游戏以独立 `.csgame` 数据包安装、启动、更新与卸载，安装后完全离线运行。Flash 游戏由内置的 Ruffle 运行时执行。

## 当前正式版本

**0.1.22**（versionCode 23，2026-12-21 正式发布，正式发行密钥签名）。

- GitHub Release：<https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.22>
- Gitee 国内镜像：<https://gitee.com/jiazong-hub/childhood-save-mirror>
- 正式 APK：`dist/childhood-save-0.1.22.apk`，8,877,240 字节，SHA-256 `46fc5c0cd0ea7098300e9489b70a6a4970f88a41fe506928ce88d5180e3a4596`
- 新游戏：`minesweeper-xp-1.0.0.csgame`，300,898字节，SHA-256 `a0e696c13d4d10b031f0cf021b525ee48027e0d3cc5e5ab62dda9f76d9f2b92a`；封面`minesweeper-xp-cover.png`，220,663字节，SHA-256 `393bed098a4b5be9d3fb9b7207549cd820d7d5d6c6c600052069d240c6c3f4e4`
- 继续提供：`gold-miner-1.0.0.csgame`、`beijing-fushengji-1.0.1.csgame`、`snowcraft-1.0.4.csgame`及其封面；旧正式版v0.1.21、v0.1.20、v0.1.19、v0.1.18、v0.1.15及资产保留
- 签名证书：`673409a9…ed286`，APK Signature Scheme v2，非debuggable
- 发布说明与校验：[RELEASE-NOTES-0.1.22.md](docs/RELEASE-NOTES-0.1.22.md)；双平台验证：[VERIFICATION-GITHUB-0.1.22.md](docs/VERIFICATION-GITHUB-0.1.22.md)

## 0.1.22 发布内容

- **《扫雷》Windows XP版1.0.0上线**：保留官方简体中文界面、原版美术与声音，三档难度、自定义雷区、首击安全、999秒计时、和弦与最快成绩。触屏轻点翻开或和弦，按住约0.2秒立即标旗，双指缩放平移；需要启动器code23及以上。
- **Web游戏暂停/恢复**：声明`host-pause-v1`的Web游戏在暂停菜单、切后台、熄屏时可靠停表停声，恢复后从原暂停秒数继续；旧Web包与Flash行为不变。
- **详情与小屏适配**：未安装条目显示可下载版本而非“未安装／已安装版本”；详情大封面按真实图片比例适配，不再出现内部留白。另修复小棋盘菜单过大、软键盘弹出时背景棋盘缩小、帮助窗口切换抖动，并把“查找帮助主题”做成独立关键字搜索窗口。

## 0.1.21 发布内容（历史）

- **Flash触屏手势**：启动器新增通用手势桥，可按各数据包声明的键位、可触摸区域与界面特征，把轻点和方向短滑转换为原版方向键；启动器仍不含具体游戏资料或黄金矿工专用坐标、颜色。
- **《黄金矿工》1.0.0上线**：2003经典Flash版，保留完整原件。轻点矿洞下钩、回拉时上滑使用炸药、出钩瞬间左右滑空钩收回；标题、操作说明、全屏菜单和商城按钮保留原版点击。需要启动器code22及以上。
- **完整原版封面与验证**：封面采用完整550×400原版标题画面，不补边；数据包含完整中英文资料和两条精简更新日志。签名0.1.20覆盖升级0.1.21成功并保留已安装游戏；JVM59项、手势Node11项、Chromium真实触摸21项通过，详见发布说明。

## 0.1.20 发布内容与职责调整（历史）

- **启动器不再内置具体游戏资料**：APK中没有任何游戏目录、介绍、翻译、封面或游戏专属操作提示。游戏事实以数据包manifest为唯一来源；可下载游戏由独立更新的在线目录提供；组件职责和最小发布单元见[COMPONENT_BOUNDARIES.md](docs/COMPONENT_BOUNDARIES.md)。
- **离线空状态**：全新安装尚无缓存时游戏库为空，中英文界面均提示联网“刷新目录”或到“我的游戏”本地导入；成功刷新后可离线使用缓存。已安装游戏直接读包内manifest。
- **北京浮生记1.0.1**：补齐英文标题、副标题、长介绍、短描述、三条看点和操作说明；只改manifest，玩法／素材未变。**SnowCraft1.0.4**把原启动器写死的手势提示迁回数据包，只改manifest，SWF与封面未变。
- **第三方组件说明**：应用内静态说明只列随APK分发的软件及版本、许可，覆盖Ruffle、AndroidX运行时组件、Kotlin标准库与JetBrains注解；开发工具、测试依赖及原版游戏内容分开记录。
- **验证**：JVM **15类59项**、Lint **0 errors/10 warnings**通过。真实0.1.19覆盖安装0.1.20；导入北京1.0.1后英文详情、三条看点、操作说明与日志均为真实英文；SnowCraft1.0.4新增说明由包内提供；清数据断网冷启显示中英文空状态。双平台发布验收见[VERIFICATION-GITHUB-0.1.20.md](docs/VERIFICATION-GITHUB-0.1.20.md)。

## 0.1.19 发布内容与本地验证（历史）

- **启动器更新**：游戏库只展示目录中已上架条目，手动导入未上架包只留在“我的游戏”；彻底移除自研示例游戏及其全部入口；重写“关于”页的“把小时候还给你”初心文案；封面解码上限由768提高到1600，修复772×680原版截图被降成386×340而模糊的问题；内置目录同步北京浮生记元数据（不含下载URL，在线刷新后取得下载信息）。内置更新日志与根launcher.json均含0.1.19中英文条目。
- **北京浮生记1.0.0**：固定八行经典灰交易台、五列地铁/地面地图与原版五场所、居中开屏/弹窗；封面采用用户772×680原版截图；商品行上限52px，买进/卖出箭头中心分别对准第3/5行；资料馆13卡统一上缘并可点击放大原图、切上一张/下一张、关闭后保持位置；关于/资料馆只保留客观、面向回忆的介绍。关键词统一`小二黑进北京 · 40天 · PC · 2001`，简介补充别名、原作者郭祥昊与早期文字生存定位。
- **验证**：clean后JVM **14类55项**、Lint **0 errors/10 warnings**、debug/signed release构建通过；规则Node **38/38**、五尺寸无溢出、交易箭头0.00px、零位移10次、资料馆全套交互、端到端与固定种子完整40天（21,765,651 / 健康91 / 一般般）通过。实际从正式签名0.1.18覆盖升级0.1.19成功，已安装的北京1.0.0、离线可玩状态与启动均保留。完整记录见[本地验收](docs/VERIFICATION-0.1.19-LOCAL.md)与[双平台发布验收](docs/VERIFICATION-GITHUB-0.1.19.md)。

## 功能

- **页面**：游戏库 / 我的游戏 / 收藏 / 设置四个一级页面；5 套主题。
- **游戏管理**：`.csgame` v1 的校验、staging 解压、原子安装、同版本重装、拒绝降级、失败保留旧版、卸载保留存档；支持系统文件选择器本地导入。
- **在线目录与更新**：缓存目录、封面、简介/看点、下载与 SHA-256 校验；冷启动静默检查更新，新版只用绿点提示，不自动安装；设置可查看完整更新日志。
- **下载源**：自动（Gitee 优先）/ Gitee / GitHub。自动模式连接超时 4 秒、元数据读取 8 秒，失败回退另一源；手动源失败时询问并重试。两平台使用同一份清单，文件大小与 SHA-256 始终校验。
- **双语**：设置 → 外观 → 语言可选 跟随系统 / 简体中文 / English；通用界面、帮助、隐私、许可及正式数据包的完整英文资料随语言显示。
- **分享**：设置 → 应用信息 → 分享可发送双链接文字或 1080×1080 双二维码图片，不申请存储权限。
- **SnowCraft**：当前数据包1.0.4；原版SWF、红队拖出边界后的复位修复、只对SnowCraft保留的右侧系统手势排除均延续。手势与暂停提示由数据包操作说明提供，不写死在启动器。
- **我的游戏**：帮助 / 本地导入为「已安装游戏」标题右侧的 32dp 图标按钮（48dp 触控热区）；存储卡首行显示已安装数量，长按进入多选。

维护、验证与限制以 [DEVELOPMENT_STATUS.md](docs/DEVELOPMENT_STATUS.md) 为准。

## 本地构建

环境要求：JDK 17+、Android SDK 36、Gradle wrapper（仓库自带）。本机工具链在 `D:\童年存档\.toolchain\`；AGP 不接受非 ASCII 工作路径，构建使用 `S:\childhood-save` 映射。

```powershell
. 'D:\童年存档\.toolchain\env.ps1'
subst
# 仅当 S: 尚未映射时：subst S: 'D:\童年存档'
Set-Location S:\childhood-save
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintRelease `
'-PchildhoodVersionCode=20' '-PchildhoodVersionName=0.1.19' --offline
```

- Debug 产物：`app/build/outputs/apk/debug/app-debug.apk`（含 Ruffle；不再附带自研 Demo 或任何游戏数据包，游戏一律来自目录下载或本地导入）。
- Release 正式签名：先加载仓库外的签名环境（`D:\童年存档\release-signing\load-release-env.ps1`），再用发行密钥环境变量构建；未配置时产出未签名的检查用 APK。具体参数与发布步骤见 [RELEASE.md](docs/RELEASE.md)。
- 正式版构建还需传入 GitHub/Gitee 的 `catalog`、`launcher` 地址与 `childhoodSourceUrl`。完整参数以 [RELEASE.md](docs/RELEASE.md) 为准。
- `dist/`、`build/`、`docs/screenshots/`、签名文件不入库。

## 数据包

`.csgame` 是 ZIP：根目录有 `manifest.json`，运行文件在 `game/`，可选封面、简介、更新日志与英文资料。规范见 [CSGAME-v1.md](docs/CSGAME-v1.md)。

- SnowCraft 当前数据包：`snowcraft-1.0.3.csgame`，797,004 字节，SHA-256 `8129b8d7201b4cd2a6322af7ff173d85210bc6ea7b9b4b7e7c42d5520423b9bb`。
- 可在游戏库同步在线目录后直接下载，也可用「我的游戏 → 本地导入」安装本地包。
- 1.0.1–1.0.3 的 SWF 与原版一致，改的只是资料、日志与封面引用，未改玩法。

## 目录结构

```text
app/                            Android 应用（Kotlin + WebView）
  src/main/java/...             界面、目录、安装器、下载、更新、分享、语言
  src/main/assets/              内置 catalog、更新日志快照、Ruffle
  src/main/res/                 图标、字符串、分享卡
  src/test/java/...             JVM 单测（当前 55 项）
tools/                          数据包、目录、清单镜像的生成与检查脚本
docs/                           规则、状态、发布说明、技术规范与历史档案
dist/                           本地构建与发布副本（不入库）
```

## 文档导航

先读：

1. [WORKING_RULES.md](docs/WORKING_RULES.md) — 强制工作规则：方案先行、没有授权不推送、小问题成批、正式版授权与验证要求。
2. [PLAYER_FACING_COPY.md](docs/PLAYER_FACING_COPY.md) — **全项目玩家可见文案规范**：所有游戏与启动器只客观署名原作者和移植方，授权／发布风险只留本地开发文档。
3. [DEVELOPMENT_STATUS.md](docs/DEVELOPMENT_STATUS.md) — 当前基线、已验证范围、已知限制、下一步。
4. [HANDOFF_DEEPSEEK.md](docs/HANDOFF_DEEPSEEK.md) — 简洁交接与代码地图。
5. [RELEASE.md](docs/RELEASE.md) — 正式发布手册与检查清单。
6. [INDEX.md](docs/INDEX.md) — 全部文档与历史档案的索引。
7. [RUNTIME-STRATEGY.md](docs/RUNTIME-STRATEGY.md) — 运行环境依赖策略：小环境可内置，大环境随游戏包或独立下载（已确认方向，尚未实施）。
8. [BEIJING-FUSHENGJI-PORT.md](docs/BEIJING-FUSHENGJI-PORT.md) — 第二款游戏的正式移植实现、验证与历史开发记录。
9. [GOLD-MINER.md](docs/GOLD-MINER.md) — 第三款游戏的经典Flash版原件、通用触屏桥、声明式区域/场景适配与验证。

本版资料：

- [RELEASE-NOTES-0.1.21.md](docs/RELEASE-NOTES-0.1.21.md)：启动器0.1.21与黄金矿工1.0.0的正式附件、SHA-256与版本说明。
- [VERIFICATION-GITHUB-0.1.21.md](docs/VERIFICATION-GITHUB-0.1.21.md)：GitHub/Gitee清单一致、匿名下载、覆盖升级、线上目录与更新检查验收。
- [GOLD-MINER.md](docs/GOLD-MINER.md)：原件锁定、通用手势引擎、声明式数据包配置、真实触屏及验收边界。
- [RETROSPECTIVE-0.1.18.md](docs/RETROSPECTIVE-0.1.18.md)：从0.1.15到0.1.18的开发复盘（历史）。

其他规范与历史记录统一从 [INDEX.md](docs/INDEX.md) 进入。

## 素材与许可

- 应用源代码与界面以 GNU GPL v3.0 发布；Copyright © 2026 童年的你，见 [LICENSE](LICENSE)。
- 原版 SnowCraft 的 SWF、素材与数据包版权归原作者；不在源码仓库与启动器 APK 内分发。GPL 不适用于这些第三方内容。
- Ruffle 与其它组件见 [THIRD_PARTY.md](THIRD_PARTY.md)。公开仓库的范围与再分发限制见 [ASSET_POLICY.md](docs/ASSET_POLICY.md)。

## 协作提醒

- **先确认方案再执行；没有用户明确指示，不推送 GitHub / Gitee，也不创建 Tag、Release 或改镜像。**
- 小问题集中在一个批次里处理，不为单个小改起版本或发布。
- 新增游戏、修改玩家可见资料、升级运行时或第三方组件前，必须逐项完成[新增游戏与资料完整性门禁](docs/NEW_GAME_CHECKLIST.md)：双语展示字段不得依赖中文回退，第三方账目和许可说明随实际依赖同步，并在真实成品上验证。
- 组件按[职责边界](docs/COMPONENT_BOUNDARIES.md)独立更新：启动器不内置任何具体游戏资料，数据包是游戏事实来源，在线目录由其生成；数据或目录能修的修正不连带升启动器。
- 详细规则见 [WORKING_RULES.md](docs/WORKING_RULES.md)。
