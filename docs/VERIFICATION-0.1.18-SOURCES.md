# 0.1.18 验证记录：双源、分享、SnowCraft 修复与我的游戏 UI

> **历史记录**：0.1.18 发布前验证档案，最终发布验证见 VERIFICATION-GITHUB-0.1.18.md。 当前规则与状态见 [INDEX.md](INDEX.md)。


日期：2026-12-19
状态：**0.1.18 已于 2026-12-19 正式发布（versionCode 19）**。以下保留发布前 0.1.18-test 候选的验证记录；正式 APK、附件哈希与发布链接见 [RELEASE-NOTES-0.1.18.md](RELEASE-NOTES-0.1.18.md)。

## 范围

- 设置 → 下载设置 → 数据源：自动（Gitee 优先）/ Gitee / GitHub。
- catalog、launcher 的下载项新增 `mirrors.gitee`；自动模式短超时回退，手动模式不回退并提示切换。
- Gitee 公开镜像仓库：<https://gitee.com/jiazong-hub/childhood-save-mirror>，默认分支 `master`。
- 设置 → 应用信息 → 分享：双链接文字和内置 1080×1080 双二维码分享卡。
- 关于页源代码地址仍指向 GitHub，未改。
- 右侧边缘系统手势排除只对 `gameId == "snowcraft"` 的 Flash 游戏启用；其它 Flash 游戏不再套用这个特例。
- SnowCraft 红队拖出后松手不复位、下次点击瞬移的输入层修复：详见 [ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md](ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md)。
- 「我的游戏」把「使用帮助 / 本地导入」从卡片下方的整行描边按钮，改为「已安装游戏」标题右侧的两个 32dp 圆形图标按钮；本地导入使用“打开的文件夹”图标。

## 产物与清单

| 产物 | 字节 | SHA-256 |
|---|---:|---|
| `dist/childhood-save-0.1.18-test-release-signed.apk` | 8,867,988 | `54f21848d78fc6a998f1862e39fc9257c2647630b9b95d30e896ab1bc9af7565` |
| `dist/childhood-save-0.1.18-test-debug.apk` | 10,282,301 | `fd929c5877747fe83b68238ebba8c10d23521e4c7f46eb2272aa96ca365235ad` |
| `catalog.json` / Gitee 同名文件 | 4,144 | `6cc767e213e8199df3bc3848b6f7f381ab407bdca1981105ac3e7068f751299c` |
| `launcher.json` / Gitee 同名文件 | 1,069 | `5e29e270510ce4748e4aa4488e20143fdc88b5da4acd50bddce3da7efba3f458` |
| `app/src/main/res/raw/share_qr_card.png` | 75,690 | `798bb86e6395b9ef9f186de79868d3bba4960f6c53a2d7239e2346ef437a275b` |

- versionName `0.1.18-test`，versionCode 19。签名包用发行证书 `673409a9…ed286`，`apksigner verify` 显示 v2 有效、1 个签名者、非调试（构建走发行签名配置）。
- **51 项 JVM 单测通过**（原 40 + 镜像/选源 6 + 分享卡 1 + SnowCraft 手势范围 1 + 舞台边界计算 3）；`:app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintRelease` 通过，lint 0 errors / 10 warnings。
- `BuildConfig` 新增 `GITEE_CATALOG_URL`、`GITEE_LAUNCHER_UPDATE_URL`，Gradle 参数为 `childhoodGiteeCatalogUrl`、`childhoodGiteeLauncherUpdateUrl`；既有 GitHub URL 参数未变。

### Gitee 镜像内容

- `README.md`：简短镜像说明，指向 GitHub 源码与 GPL-3.0；首次写入通过 Gitee API，后续镜像文件由 `git push` 提交。
- `catalog.json`、`launcher.json`：与 GitHub 根目录文件逐字节一致；Gitee 提交 `5ff6bbd`。
- `files/childhood-save-0.1.15.apk`：8,701,916 字节，`6d8d8072…a56f8faf`（当前正式版）。
- `files/snowcraft-1.0.3.csgame`：797,004 字节，`8129b8d7…0423b9bb`。
- `files/cover.png`：411,762 字节，`a18391e1…1b2917`。
- 匿名 raw 访问已实测：上述五个文件 HTTP 200，字节数与 SHA-256 均匹配。
- Gitee API 凭据仅保存在仓库外 `D:\童年存档\.toolchain\gitee-token.txt`（repo-scoped；有效期由用户延长），不在 Git 或 APK 中。

## 实现

- `DownloadSource.kt`：`DownloadSource`（AUTO/GITEE/GITHUB）、偏好读写（`download_source`，默认 AUTO）、`GITEE → GITHUB` 的自动顺序；手动模式只含所选项。
- `OnlineCatalog.refresh` / `UpdateClient.readRelease`：按顺序尝试配置的元数据地址；连接/读超时 4 s / 8 s，每次操作内失败即试下一个。`OnlineCatalog.readHttps` 的 HTTP 错误改为 `IOException`，供连通性识别。
- `VerifiedDownload`：保存各数据源地址；`writeTo` 只对 `IOException` 回退下一地址；大小/摘要校验失败不切换，不掩盖完整性问题。`GameInstaller`、`GameCovers`、`UpdateClient.download` 传入当前源顺序。
- `Catalog` / `UpdateClient.parse`：读取可选 `mirrors` 对象；`gitee` 地址必须 HTTPS。缺省 `mirrors` 的旧清单仍只走 GitHub。
- `SourceSwitchDialog.kt`：仅手动模式且错误是连接类 `IOException` 时提示「当前数据源 X 无法连接。是否切换到 Y 并重试？」；用户确认才改设置并重试；自动失败不会弹这个框。
- `SettingsScreen`：外观后新增「下载设置」段与「数据源」行；「应用信息」中「更新日志」后、「关于」前新增「分享」行。
- `ShareCenter.kt`：文字分享带 Gitee 与 GitHub 两个真实链接；图片分享将内置 `res/raw/share_qr_card.png` 写入 `cacheDir/shares/`，通过 `FileProvider`（新增 `cache-path shared-images`）发送 `image/png`，带 `ClipData` 与读权限；不申请存储权限。卡片为已确认的 1080×1080 方形版，Gitee 显示 `gitee.com/jiazong-hub/childhood-save-mirror`，GitHub 显示 `github.com/jiazong-hub/childhood-save`。
- `EnText.kt` 补齐下载源/分享相关的英文，并把 Flash 手势说明改为仅对 SnowCraft 展示；`launcher-changelog.json` 把本轮改动合并进 `0.1.18-test/19` 中英日志。
- `SnowCraftInput.kt`：只有 `needsSnowCraftRightEdgeExclusion(gameId, isFlash)` 为真时 `GameActivity` 才创建 `SnowCraftWebView`，其它游戏使用普通 `WebView`。按 `showAll` 比例把 592×320 舞台映射到 WebView；拖动从舞台内开始后，单指针 `MOVE/UP` 夹回舞台（右侧留 12 舞台像素安全边距）；`CANCEL` 转为最后有效位置的 `UP`，让 SnowCraft 的 `onRelease` 清掉拖动状态。`ACTION_DOWN` 在舞台外不改写。未修改 SWF / 1.0.3 数据包。
- `MyGamesScreen.kt`：移除整行 `使用帮助 / 本地导入` 按钮；标题行改为「已安装游戏 + 帮助图标 + 本地导入图标 + 弹性空白 + 长按提示」。按钮视觉 32dp，外层 48dp `TouchDelegate` 热区；`?` 圆环线宽 1.2dp，文件夹用 `ic_folder_open_line.xml` 且未使用下载箭头。长按多选状态不显示这两个图标；`fontScale >= 1.5` 时长按提示换到下一行。英文提示缩为 `Long-press to multi-select` 以适配这一行。
- 按真机反馈分两轮收紧标题留白。第一轮：存储卡底边距 10dp → 8dp，标题区上 10dp → 6dp、下 8dp → 4dp。最终第二轮：存储卡首行改为「已安装游戏占用（{0}款）」（英文为 `Installed games size ({0})`），删除底部「已安装 1 款 · 离线可玩」一行；存储卡底边距 8dp → 4dp，标题区上边距 6dp → 4dp、下边距 4dp → 2dp。中文 1080×2400 实测「已安装游戏」文字顶 753 → 676、「SnowCraft」文字顶 904 → 822（其中卡片减高来自删行）；字号、图标、热区、列表行和状态行本身均未变。
- `design/my-games-card-final.png` 是用户确认的 v8 设计稿（不是运行截图）。

## 模拟器验收（Android 15，emulator-5586）

| 项目 | 结果 |
|---|---|
| 设置页新段落与顺序 | 英文、中文均显示：外观 → 下载设置 → 应用信息；数据源摘要随设置更新。 |
| 数据源选择器 | 自动（Gitee 优先）/ Gitee / GitHub 三项，选择后重建设置页并持久保留。 |
| 手动 Gitee | 真实请求 Gitee `launcher.json`，返回「当前版本 0.1.18-test 已是最新版本」。 |
| 手动 GitHub | 真实请求 GitHub raw `launcher.json`，同样返回已是最新。 |
| 手动源断网 | 关闭模拟器数据后 Gitee 手动检查弹出「数据源无法连接 / 当前数据源 Gitee 无法连接。是否切换到 GitHub 并重试？」；恢复网络后点「切换到 GitHub 并重试」成功，设置页摘要随之变为 GitHub。 |
| 自动回退 | 临时用 root `iptables OUTPUT REJECT` 拦截 Gitee 的三个 IP 的 TCP 443；自动模式检查仍成功（只能来自 GitHub）；同一规则下 Gitee 手动模式弹出切换提示。随后删除全部规则并恢复 Auto。 |
| Gitee 目录刷新 | 手动 Gitee 刷新后，`online-catalog.json` 含 Gitee 的 `download.mirrors.gitee` 与 `coverAsset.mirrors.gitee`。 |
| Gitee 数据安装 | 手动 Gitee 下卸载 SnowCraft；从目录点「下载」→ 从 Gitee raw 镜像下载 → 校验、安装成功，回到「Installed · Playable offline」。 |
| 分享面板 | 中英文均有「分享链接」「分享二维码图片」「取消」。 |
| 链接分享 | 系统文字分享预览显示 Gitee 与 GitHub 两个真实链接；英文/中文文案各测一次。 |
| 二维码图片分享 | 系统「Sharing image」选择器显示真实图片预览；从 `/data/data/…/cache/shares/childhood-save-share-card.png` 拉出的文件 75,690 字节，SHA-256 与打包 PNG 相同。 |
| 二维码内容 | 用 `zxing-cpp` 解码分享卡：恰有 2 个 QR，内容分别为 `https://gitee.com/jiazong-hub/childhood-save-mirror`、`https://github.com/jiazong-hub/childhood-save`。 |
| SnowCraft 拖动修复（前） | 2400×1080 横屏；`input swipe 1320 810 2385 810 800` 后红队消失，`tap 900 400` 出现瞬移（见分析文档的修复前截图）。 |
| SnowCraft 拖动修复（后） | 干净构建的 0.1.18-test/19 上同一串输入：松手后角色位于右侧安全边距内、完整可见并抛出雪球；随后点 (900,400) 所有红队位置不再跳变。见 `snowcraft-fixed-after-drag.png`、`snowcraft-fixed-after-next-tap.png`。 |
| SnowCraft 专属门控 | `needsSnowCraftRightEdgeExclusion` 与 `GameInputPolicyTest`：只有 `snowcraft` 的 Flash 创建专用 WebView/手势排除；普通 Web/其它 Flash 不进入该逻辑。舞台边界的横竖屏计算另有 3 个单测。 |
| 我的游戏 · 图标入口（中文） | 存储卡片保持原样且不再有按钮；「已安装游戏」右侧 32dp 帮助问号与打开文件夹图标，右端「长按可多选」保留；标题/图标/提示同排。见 `my-games-icons-zh.png`。 |
| 我的游戏 · 图标入口（英文） | 缩短提示为 `Long-press to multi-select` 后同排无截断；内容描述 `Help`、`Local import` 可见。见 `my-games-icons-en.png`。 |
| 我的游戏 · 热区 | 点击可见圆外但在 48dp 外槽内的位置（帮助 x=400,y=780；导入 x=530,y=800）分别打开帮助页和系统文件选择器，证明 `TouchDelegate` 生效。 |
| 我的游戏 · 大字体 / 多选 | 1.5× 字体时「长按可多选」移到下一行、标题与图标对齐，无重叠；长按进入多选后显示「已选择 1 款」且两个图标隐藏。见 `my-games-icons-zh-font150.png`、`my-games-select-mode.png`。 |
| 我的游戏 · 卡片与留白最终版 | 卡片首行显示「已安装游戏占用（1款）」、底部不再显示「已安装 1 款 · 离线可玩」；标题上方/下方进一步收紧。中文/英文最终截图已更新为 `my-games-icons-zh.png`、`my-games-icons-en.png`；第二次改动后再次确认无截断。 |
| 最终模拟器状态 | 语言 Follow system，数据源 Auto（Gitee 优先），SnowCraft 1.0.3 已安装，0.1.18-test/19 已覆盖安装；测试用 root、代理、iptables 规则均已恢复。 |

本地截图：`docs/screenshots/0.1.18-sources/`（不入公开仓库）。关键文件：`settings-new-rows-zh.png`、`settings-source-picker-en.png`、`gitee-manual-check-ok.png`、`gitee-manual-offline-prompt.png`、`auto-fallback-github.png`、`share-dialog-zh.png`、`share-link-chooser-en.png`、`share-qr-chooser.png`、`gitee-game-reinstall-result.png`、`my-games-icons-zh.png`、`my-games-icons-en.png`、`my-games-icons-zh-font150.png`、`my-games-select-mode.png`。

## 尚未完成 / 边界

- 0.1.18 已正式发布：GitHub Release v0.1.18、Gitee 镜像清单与 APK 已更新；v0.1.15 Release 及资产保留。
- 未真机复验；模拟器的系统分享选择器只验证了发给系统的 Intent/图片预览，没有实际发送到第三方应用。SnowCraft 的 `ACTION_CANCEL→UP` 兜底由 adb 输入不触发系统返回手势，未在模拟器直接走到；需要真机手势导航确认，输入坐标夹取与松手复位已实测。
- 自动回退通过防火墙拦截 Gitee 实测；手动源失败通过断网实测。未单独测试「手动源部分中断（连上后读失败）」与所有下载错误分支；核心路径覆盖。
- 旧 0.1.15 客户端没有数据源设置，仍只读 GitHub；首次换 Gitee 需手动安装新版。
