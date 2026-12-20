# 童年存档 · Childhood Save

Android 经典游戏收藏馆与管理启动器。启动器本身不预装游戏；游戏以独立 `.csgame` 数据包安装、启动、更新与卸载，安装后完全离线运行。Flash 游戏由内置的 Ruffle 运行时执行。

## 当前正式版本

**0.1.18**（versionCode 19，2026-12-19 正式发布，正式发行密钥签名）。

- GitHub Release：<https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.18>
- Gitee 国内镜像：<https://gitee.com/jiazong-hub/childhood-save-mirror>
- 正式 APK：`dist/childhood-save-0.1.18.apk`，8,867,984 字节，SHA-256 `96d9f3ebe3ec6d309bb741e52e7f6c0b7e5668813d394e544e1d754855984327`
- 附件：`snowcraft-1.0.3.csgame`、`cover.png`（校验值见 [0.1.18 发布说明](docs/RELEASE-NOTES-0.1.18.md)）
- 签名证书：`673409a9…ed286`，APK Signature Scheme v2
- 旧正式版 `v0.1.15` 的 GitHub Release 与全部原资产保留；当前 Gitee 镜像只放 0.1.18 的核心文件

## 待发布正式构建（本地已生成，尚未上传）

**2026-12-20：启动器 0.1.19 / versionCode 20 与《北京浮生记》1.0.0 / versionCode 10000 的本地正式构建已完成，等待发布授权；尚未推送 GitHub／Gitee，线上仍是 0.1.18。**

- 启动器 APK：`dist/childhood-save-0.1.19.apk`，**8,868,484 字节**，SHA-256 `cc6492d3b940a9c1b5e3c7ceb8b4d379d6ac13c33d237ad81936b2acb9091e21`；发行证书签名、v2、非debuggable，lint 0 errors / 10 warnings。
- 北京浮生记数据包：`dist/beijing-fushengji-1.0.0.csgame`，**5,831,008 字节**，SHA-256 `7ee6ba58ebee0eee341f76f1df356572902e00c82551a244b7c1be79073db203`；91项，运行与资料馆素材校验通过。
- 在线目录封面附件：`dist/beijing-fushengji-cover.png`，88,888字节，SHA-256 `a3dc1ec5f8652425d60418821456f3f045b34404644256c3d1a3d92e5f16c67c`；原版PC截图原样，不作修改。
- 启动器更新：游戏库只展示目录已上架条目，本地导入未上架包仅在“我的游戏”；移除自研示例游戏及其全部入口；重写“关于”的初心文案；封面解码上限768→1600，修复772×680截图被降成386×340的模糊问题；内置目录同步北京浮生记元数据（不含下载URL，在线刷新后取得下载信息）。
- 北京浮生记1.0.0：固定八行经典灰交易台、五列地铁/地面地图与原版五场所、居中开屏/弹窗；**封面采用用户772×680原版截图**；商品行上限52px、买进/卖出箭头中心分别对准第3/5行；资料馆13卡统一上缘并可点击放大原图、切上一张/下一张、关闭后保持位置；关于/资料馆只保留客观、面向回忆的介绍。关键词统一`小二黑进北京 · 40天 · PC · 2001`，简介补充别名、原作者郭祥昊与早期文字生存定位。
- 发布元数据已在本地准备：`launcher.json`（20/0.1.19、最终APK字节数/SHA/URL、3条更新日志）、根`catalog.json`（SnowCraft + 北京浮生记1.0.0、封面附件及Gitee镜像、北京最低启动器20）、内置`catalog.json`和`launcher-changelog.json`。正式说明见 [RELEASE-NOTES-0.1.19.md](docs/RELEASE-NOTES-0.1.19.md)。
- 验证：clean后JVM **14类55项**、Lint **0 errors/10 warnings**、debug/release构建通过；签名证书`673409a9…ed286`、APK版本20/0.1.19非debuggable；规则Node **38/38**、五尺寸无溢出、交易箭头0.00px、零位移10次、资料馆全套交互、端到端与固定种子完整40天（21,765,651 / 健康91 / 一般般）通过。**正式签名包覆盖升级已实测**：0.1.18正式版（code19）中先导入北京1.0.0，`adb install -r`升级到0.1.19（code20）成功，已安装的北京1.0.0、离线可玩状态与启动均保留；升级后内置目录可见SnowCraft及北京浮生记。尚未执行的是远端上传、匿名下载哈希及0.1.19上线后的线上更新提示。

## 功能

- **页面**：游戏库 / 我的游戏 / 收藏 / 设置四个一级页面；5 套主题。
- **游戏管理**：`.csgame` v1 的校验、staging 解压、原子安装、同版本重装、拒绝降级、失败保留旧版、卸载保留存档；支持系统文件选择器本地导入。
- **在线目录与更新**：缓存目录、封面、简介/看点、下载与 SHA-256 校验；冷启动静默检查更新，新版只用绿点提示，不自动安装；设置可查看完整更新日志。
- **下载源**：自动（Gitee 优先）/ Gitee / GitHub。自动模式连接超时 4 秒、元数据读取 8 秒，失败回退另一源；手动源失败时询问并重试。两平台使用同一份清单，文件大小与 SHA-256 始终校验。
- **双语**：设置 → 外观 → 语言可选 跟随系统 / 简体中文 / English；界面、帮助、隐私、许可页与数据包可选英文字段随语言显示。
- **分享**：设置 → 应用信息 → 分享可发送双链接文字或 1080×1080 双二维码图片，不申请存储权限。
- **SnowCraft**：SnowCraft 1.0.3 数据包；本次修复红队拖出舞台后松手复位、下次点击瞬移的问题，并关闭 Ruffle 长按菜单、只给 SnowCraft 保留右侧系统手势排除。未改 SWF、玩法或数据包。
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
8. [BEIJING-FUSHENGJI-PORT.md](docs/BEIJING-FUSHENGJI-PORT.md) — 第二款游戏的本地候选实现、验证与待决授权（本地开发记录）。

本版资料：

- [RELEASE-NOTES-0.1.18.md](docs/RELEASE-NOTES-0.1.18.md)：正式附件、SHA-256 与版本说明。
- [RETROSPECTIVE-0.1.18.md](docs/RETROSPECTIVE-0.1.18.md)：从 0.1.15 到 0.1.18 的开发复盘。
- [VERIFICATION-GITHUB-0.1.18.md](docs/VERIFICATION-GITHUB-0.1.18.md)：GitHub Release、Gitee 镜像、签名与匿名下载验收。
- [VERIFICATION-0.1.18-SOURCES.md](docs/VERIFICATION-0.1.18-SOURCES.md)、[VERIFICATION-0.1.18.md](docs/VERIFICATION-0.1.18.md)、[ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md](docs/ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md)：本版发布前验证档案。

其他规范与历史记录统一从 [INDEX.md](docs/INDEX.md) 进入。

## 素材与许可

- 应用源代码与界面以 GNU GPL v3.0 发布；Copyright © 2026 童年的你，见 [LICENSE](LICENSE)。
- 原版 SnowCraft 的 SWF、素材与数据包版权归原作者；不在源码仓库与启动器 APK 内分发。GPL 不适用于这些第三方内容。
- Ruffle 与其它组件见 [THIRD_PARTY.md](THIRD_PARTY.md)。公开仓库的范围与再分发限制见 [ASSET_POLICY.md](docs/ASSET_POLICY.md)。

## 协作提醒

- **先确认方案再执行；没有用户明确指示，不推送 GitHub / Gitee，也不创建 Tag、Release 或改镜像。**
- 小问题集中在一个批次里处理，不为单个小改起版本或发布。
- 详细规则见 [WORKING_RULES.md](docs/WORKING_RULES.md)。
