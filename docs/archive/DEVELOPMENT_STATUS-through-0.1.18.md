# 童年存档 · 开发状态盘点

> **历史归档**：这是 2026-12-19 0.1.18 发布时归档的旧文档，内容仅用于追溯，不代表当前状态。当前入口见 [../INDEX.md](../INDEX.md)。


> **2026-12-19 正式发布：0.1.18 / versionCode 19 已发布至 GitHub Release 与 Gitee 镜像。** 下方 `0.1.18-test` 段落是发布前验证记录；正式包、哈希与校验以 [RELEASE-NOTES-0.1.18.md](../RELEASE-NOTES-0.1.18.md) 为准。

盘点日期：2026-12-19（下方历史盘点日期 2026-12-12；0.1.13/0.1.14 均在 12-18~19 交接中）
工作区：`D:\童年存档\childhood-save`
用途：给当前开发者/交接者一个**以源码和构建产物为准**的真实状态，不沿用旧文档里过期的“v0.1 / 未接音效 / 未接存档”等描述。

最新基线、验证与下一批任务见 [DeepSeek Harness 交接](HANDOFF_DEEPSEEK-through-0.1.18.md)。

### 0.1.18-test 追加：Gitee 下载源 + 分享（2026-12-19，同一候选待真机复验）

- 同一 0.1.18-test 候选追加。新增 `DownloadSource.kt`：设置持久化 `download_source`（默认 AUTO）；自动顺序 GITEE→GITHUB，手动只含所选项。`OnlineCatalog` / `UpdateClient` 按序取元数据（连接 4 s、元数据读取 8 s），仅当前操作回退；`VerifiedDownload` 保存 GitHub `url` 与 `mirrors.gitee`，只对 `IOException` 回退下一地址，大小/摘要校验错误不当作连不上。手动源连接失败且用户确认才改设置并重试（`SourceSwitchDialog.kt`）；自动模式不弹切换提示。
- `Catalog`/`UpdateClient.parse` 读取可选 `mirrors`；根 `catalog.json`（SnowCraft 1.0.3 下载/封面）与 `launcher.json`（v0.1.15 APK）新增 `mirrors.gitee`，两个平台文件逐字节相同。`tools/prepare-mirror.py` 可重复补镜像地址；Gitee 镜像 <https://gitee.com/jiazong-hub/childhood-save-mirror> `master` 仅 README、两份清单、0.1.15 APK、SnowCraft 1.0.3、cover。Gitee API token 在仓库外，不入库。
- 右侧边缘系统手势排除仅对 `snowcraft` 的 Flash 游戏启用（`GameInputPolicy.kt` + `GameInputPolicyTest`），其它 Flash 不启用。
- 设置新增「下载设置 → 数据源」，默认显示 `自动（Gitee 优先）`；应用信息在「更新日志」后、「关于」前新增「分享」。`ShareCenter.kt` 文字分享同时含 Gitee/GitHub 真实链接；图片分享把 `res/raw/share_qr_card.png` 写入 cache `shares/` 经 FileProvider 发 `image/png`，需 `ClipData` + 读权限；不新增存储权限。卡片为已确认的 1080×1080 方形版（75,690 字节，`798bb86e…3a275b`），两个 QR 经 zxing-cpp 解码为两个真实地址。
- 本轮最终候选仍是未发布的 **0.1.18-test / versionCode 19**（0.1.18 未发布前不另立 0.1.19），signed `dist/childhood-save-0.1.18-test-release-signed.apk` 8,867,988 字节 `54f21848…c9af7565`（v2，证书 `673409a9…ed286`）；debug 10,282,301 字节 `fd929c58…365235ad`。**51 项单测通过**（含新增 `GameInputPolicyTest`），`:app:assembleDebug :app:assembleRelease :app:lintRelease` 通过，lint 0 errors / 10 warnings。同一 0.1.18-test / 19 早期构建的 signed `75660ffe…` 已被本轮取代；未发布 GitHub Release，线上仍为 0.1.15。
- 模拟器验收：Gitee/GitHub 手动检查更新都真实成功；关闭数据后手动 Gitee 显示「数据源无法连接」→ 恢复网络切 GitHub 并重试成功；临时 root iptables 封 Gitee 三个 IP 后 **Auto 回退 GitHub 成功**；Gitee 刷新目录后卸载 SnowCraft 并从 Gitee raw 重新下载、校验、安装成功；中英分享面板、文字 chooser 双链接、图片 chooser 预览、共享文件哈希一致均通过。根 Gitee/GitHub 的 catalog/launcher 五个文件匿名 raw 实测 200 且哈希匹配。详见 [VERIFICATION-0.1.18-SOURCES.md](../VERIFICATION-0.1.18-SOURCES.md)。 另已完成「我的游戏」标题右侧 32dp 帮助/本地导入图标（帮助圆环 1.2dp、打开文件夹图标、48dp TouchDelegate 热区；英文提示缩为 Long-press to multi-select，1.5× 字体提示换行；长按多选时隐藏图标），设计稿 `design/my-games-card-final.png`，见同验证文档的 My Games 验收行。
- 仍待：真机复验；0.1.18-test 正式发布时替换 Gitee `launcher.json`/APK 与根清单，并保留 0.1.15 旧客户端仍走 GitHub 的兼容 `url`。

- **SnowCraft 输入层修复（仅 SnowCraft；模拟器复测通过，真机待复验）**：红队拖出可见舞台后在右侧黑边松手不复位、下次点击瞬移。根因是坐标越界（舞台 592×320 无右边界）与只注册 `onRelease` 导致拖动状态残留。新增 `SnowCraftInput.kt`：仅当门控为 `snowcraft` 的 Flash 才创建 `SnowCraftWebView`，把舞台外 `MOVE/UP` 夹回 592×320（右侧留 12 舞台像素安全边距），把 `ACTION_CANCEL` 转成最后有效坐标的 `ACTION_UP`；其它游戏不进入该输入层。按同一 `input swipe 1320 810 2385 810 800` 复测：修复前消失/下次点击瞬移；修复后角色完整留在右侧安全边距、正常抛出雪球，下一次点屏不再跳转。未改 SWF 或 1.0.3 数据包。详见 [ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md](../ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md)。

### 0.1.18-test 候选：手势排除尝试 + 更新提醒 + 中英双语（2026-12-19，待真机复验）

- 用户真机反馈：拖红队到最右侧边缘后角色消失、下次点按跟过来；长按空白处弹出无用菜单。
- 改动均在启动器：`GameActivity.excludeRightEdgeFromBackGesture()` 用 `setSystemGestureExclusionRects`
  排除右侧 200dp（保留左侧返回手势作暂停）；`host.html` 的 Ruffle 配置 `contextMenu:"off"` 关闭长按菜单。
  不改数据包、SWF 或玩法。
- 本地候选 `0.1.18-test` / versionCode 19（尚未发布到 GitHub）：`dist/childhood-save-0.1.18-test-release-signed.apk`
  8,703,516 字节，SHA-256 `a5788b6a…158061e5`，与 0.1.15 同发行密钥，可直接覆盖 0.1.15 保留数据。
- 模拟器：修前 0.1.15 长按能复现 Ruffle 菜单；0.1.18-test 长按不再出现；返回键仍打开暂停菜单；
  logcat/dumpsys 确认 `mSystemGestureExclusion=SkRegion((1875,0,2400,1080))`。26 单测、lint 0/10。
- 仍待真机：拖红队到右边缘是否不再消失/粘连、左边缘滑动是否能打开暂停菜单（adb 注入手势不触发系统手势，模拟器无法验证）。
  详见 [VERIFICATION-0.1.18.md](../VERIFICATION-0.1.18.md)。
- **更新提醒（同候选）**：设置页新增「检查更新」（从关于页移出，当前绿点+发现新版本），底栏设置图标绿点；
  每次进程冷启动一次静默检查（失败不重试，不自动下载）；详情「版本信息」下新增「检查更新」行（绿点+发现新版本，
  点按刷新目录并提示，不自动下载）；安装/本地导入成功后静默刷新一次目录。`UpdateState` 为进程级；
  已移除旧「仅首次安装后自动刷新目录」门槛。模拟器实测：真实 GitHub 检查返回已是最新；本机缓存模拟 1.0.2 时
  详情出现绿点；临时 gist 模拟启动器 0.1.19 时设置行与底栏出现绿点；冷启动自动刷新可清除过期更新状态。
  加入更新日志前的候选 signed 8,747,612 字节 `a0a702b8…5e06ae`（已被 §7 更新日志最终版取代）；见 VERIFICATION-0.1.18.md §5–7。
- **中英双语（同候选）**：`LanguageManager` 存 system/zh/en，设置 → 外观 → 语言；`tr()`/`trf()` + `EnText.kt` 278 条英文覆盖全部 UI/对话框/错误/读屏/法律帮助页；隐私版本 1.0 与生效日期 2026-12-18 不变，只翻译并修正旧入口引用。`Catalog` 读取 v1 兼容 `locales.en`（缺字段回退中文），`prepare-catalog.py`/规范/示例已更新；SnowCraft 1.0.2（10002，仅加 locales.en，SWF/封面不变，796,708 字节 `063d1ecc…d0bbb`）、Demo 1.0.2、内置 catalog 双语；根 catalog 双语已推送 main；SnowCraft 1.0.2 已作为 v0.1.15 Release 的额外附件上传（原 APK 未动），0.1.18-test APK 仍未发布。34 项单测全部通过（新增 I18nTest 3、CatalogLocalizationTest 5）；lint 0/10。模拟器实测：系统 en-US 初始英文→手动中文→English→跟随系统，全英文 About/Privacy/License/主题/语言/存储/离线错误/暂停菜单；本地导入 1.0.2 后英文资料与 Up to date；1.3/2.0 英文排版（大字体 infoRow/搜索区/底栏自适应、My games 小标题上下排列）。真实 GitHub 在线升级也已实测（1.0.1 → 1.0.2，英文详情/Up to date）。最终产物见 VERIFICATION-0.1.18.md §6.3。
- **更新日志与 Flash 手势说明（最终候选）**：`ChangelogEntry` 解析共用；两套日志互相独立——启动器 `launcher.json` + APK 内置 `assets/launcher-changelog.json`（`tools/prepare-launcher.py` 同步，当前内置 0.1.18-test/19 + 0.1.15/16；在线仍是 0.1.15/16 一条）；数据包 `manifest.json` 的 `changelog` 随包安装，并由 `prepare-catalog.py` 复制到 catalog 供下载前展示。设置「更新日志」、详情「更新日志」断网可看并在有新版时合并线上/目录日志；检查更新弹窗只显示状态/版本/操作；Flash 操作说明追加中英手势说明（右侧边缘保留、左边缘/返回键暂停、关闭 Ruffle 长按菜单）。SnowCraft 1.0.3（10003，+changelog，797,004 字节 `8129b8d7…0423b9bb`）、Demo 1.0.3 已更新；1.0.3 已上传 v0.1.15 额外附件、带日志 catalog 已推送。新增 ChangelogTest 6 项，共 40 项单测通过。**随后按真机 UI 反馈精简**：筛选胶囊视觉 36dp/触控 48dp（TouchDelegate）、详情顶部重复的更新按钮删除、设置改「关于」、启动器与数据包检查更新弹窗都不再重复日志（更新日志入口合并线上/目录新版条目）。最终 signed 8,761,432 字节 `75660ffe…0b3c81f6`、debug 10,477,260 字节 `a5306079…59b78297`，待真机复验。

### 0.1.15 GitHub 正式发布（2026-12-19，最新）

- 仓库：<https://github.com/jiazong-hub/childhood-save>（Public，main）；首次提交 `d9e7544`（120 文件），
  `catalog.json`/`launcher.json` 提交 `45d809e`；Release：<https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.15>。
- 正式签名版 **0.1.15 / versionCode 16**：`dist/childhood-save-0.1.15.apk` 8,701,916 字节，SHA-256
  `6d8d807296e9fb24a94d8f59262517a4054acb4f470261d62fddaf16a56f8faf`，v2，证书 `673409a9…ed286`；
  内嵌 GitHub source/catalog/launcher 三地址；26 单测、lint 0/10。Release 资产只有该 APK 与 `snowcraft-1.0.1.csgame`。
- 模拟器实测（Android 15）：全新装正式版 → 目录刷新出现 SnowCraft「下载」→ GitHub Release 下载/校验/安装 1.0.1 →
  详情已安装版本 1.0.1 → 开始游戏 → 暂停菜单 → 退出；关于页有源代码、检查更新；检查更新经重试返回
  「当前版本 0.1.15 已是最新版本。」。模拟器网络偶发慢/超时，重试后成功。详见 [VERIFICATION-GITHUB-0.1.15.md](../VERIFICATION-GITHUB-0.1.15.md)。
- 公开仓库未纳入 `docs/screenshots/`、`games-src/snowcraft-remaster/`、`dist/`、`build/`、签名文件；
  `.github/workflows` 因 gh OAuth 缺 workflow scope 未推送。**未上传**签名密钥/口令/原版 1.0.0 包。
- 待做：正式签名版真机复测；下一版本真实启动器升级下载实测；素材审计后再决定是否公开历史截图/重制目录。
- **封面补图（2026-12-19）**：初始 catalog 漏了 `coverAsset`，未安装条目只显示占位 `S`；已从 1.0.1 数据包提取
  `cover.png`（411,762 字节，`a18391e1…6b2917`）作为 v0.1.15 Release 第三附件上传，并重新生成 catalog
  （commit `7dee1e5`，raw 2072 字节）补上 `coverAsset`。模拟器实测：未安装列表/详情显示封面 → 飞行模式重启仍从缓存显示 →
  下载安装 1.0.1 后使用包内封面。不改 APK/版本号。详见 VERIFICATION-GITHUB-0.1.15.md §5。

### 0.1.15-test 为当前采用基线（2026-12-19 回退确认）

- 用户明确：**0.1.16-test、0.1.17-test 作废**，回到 **0.1.15-test（versionCode 16）** 并继续基于该版开发。
- 源码已恢复 0.1.15 的封面逻辑：`gameCoverView(..., fitAspect = true)` + `FIT_CENTER`，加载后按原图 1184×639
  设容器高（模拟器实测 **976×525**，完整等比、无放大/无上下/无左右裁切）；移除 `heroAspect` / `heroZoom`。
- 回退后重建验证：debug `10091366` 字节、SHA-256 `5422b5b615f0ee8abae3be168cee366b1a6be1ee564a416a45dcb90c668af87f`
  （与已采用 0.1.15 APK 逐字节一致）；unsigned release 8,697,540 字节、`8c82b7b3…a9c3e417`（与 0.1.15 一致）；26 项单测、
  lint 0 errors / 10 warnings。
- `dist/childhood-save-launcher-preview-debug.apk` 已指回 0.1.15；0.1.16/17 的 6 个 APK 已移到 `dist/void/`（只留历史，勿分发）。
  模拟器已覆盖安装 0.1.15-test，SnowCraft 1.0.1 与 Demo 1.0.1、存档均保留；封面 dump = 976×525。
- 0.1.15 的矢量心形、0.1.14 的返回按钮/长按多选/设置精简都在；当前验收文档 [VERIFICATION-0.1.15.md](../VERIFICATION-0.1.15.md)。

### 【已作废】0.1.17-test 保持 1.85:1 画幅、顶部对齐轻缩放（2026-12-19）

见 [VERIFICATION-0.1.17.md](../VERIFICATION-0.1.17.md)。用户澄清要保留 0.1.15 的 1.85:1 画幅比例、只把取景往上提。
0.1.16 的 2.18:1 被取代。`gameCoverView(heroAspect=1.853f, heroZoom=1.175f)`：外层 976×526；内部图放大 1.175×、
顶部对齐、水平居中裁掉底部留白与两侧约 14.9%；实测上留白 11px、下留白 14px（0.1.15 为 11/88）。
当时 APK（已作废）`dist/void/childhood-save-0.1.17-test-debug.apk`（=`childhood-save-launcher-preview-debug.apk`），
`0.1.17-test`/versionCode 18，10,092,342 字节，SHA-256 `30c60487…f80109833`；26 项单测、lint 0/10。
unsigned release 8,698,084 字节（`a27fa620…e8bb7071e`）；签名验证包 8,702,180 字节（`281560b5…810810fe4`）。
仍待真机复验与 GitHub 接入。

### 【已作废】0.1.16-test 详情封面裁切均衡（2026-12-19）

见 [VERIFICATION-0.1.16.md](../VERIFICATION-0.1.16.md)。用户真机复验指出 0.1.15 的完整等比封面「上留白少于下留白」：
实测原图 1184×639，内容 y=13..531（上留白 13px、下 107px）。详情 hero 改为 **2.18:1、顶部对齐、只裁底部**：
外层 976×447，内部图保持 525 高顶部对齐，底部约 78px 被裁；上/下留白约 11/10px，人物完整且无拉伸。
`gameCoverView(..., heroAspect=2.18f)` 取代 `fitAspect`。
当时 APK（已作废）`dist/void/childhood-save-0.1.16-test-debug.apk`（=`childhood-save-launcher-preview-debug.apk`），
`0.1.16-test`/versionCode 17，10,091,762 字节，SHA-256 `aacbb793…3a814852b`；26 项单测、lint 0/10。
unsigned release 8,697,764 字节（`6f1f92dc…3199a9f`）；签名验证包 8,701,860 字节（`4e3074c9…59393a7`）。
仍待真机复验与 GitHub 接入。

### 0.1.15-test 详情收藏心形统一（2026-12-19，当前采用版验收）

见 [VERIFICATION-0.1.15.md](../VERIFICATION-0.1.15.md)。用户真机反馈详情页心形「有点窄」；已换成与底栏「收藏」同源的
`ic_nav_favorites` / `ic_nav_favorites_filled` 24dp 矢量，48dp 圆形 CHIP 背景（与返回按钮对称），
保留 Ripple/按压缩放/选中态/读屏描述/轻弹。空收藏引导改「点按心形按钮收藏」。
**最新 APK** `dist/childhood-save-0.1.15-test-debug.apk`（=`childhood-save-launcher-preview-debug.apk`），
`0.1.15-test`/versionCode 16，10,091,366 字节，SHA-256 `5422b5b6…68af87f`；26 项单测、lint 0/10。
unsigned release 8,697,540 字节（`8c82b7b3…a9c3e417`）；签名验证包 8,701,636 字节（`b0094c40…bc272d49`）。
仍待真机复验与 GitHub 接入。

### 0.1.14-test 真机反馈修复（2026-12-19，历史）

用户真机验收 0.1.13 后发现 5 个体验问题，逐项修复见 [VERIFICATION-0.1.14.md](../VERIFICATION-0.1.14.md)。

- **最新测试 APK**：`dist/childhood-save-launcher-preview-debug.apk`（同
  `dist/childhood-save-0.1.14-test-debug.apk`），`0.1.14-test` / versionCode 15，10,401,720 字节，
  SHA-256 `f00dd854…5dd0b0f`。26 项单测通过；debug / unsigned release / lintRelease 通过（0 errors，10 warnings）。
  签名验证包 `dist/childhood-save-0.1.14-test-release-signed.apk`（`9d41192f…ee2ec01`，8,701,532 字节，v2，证书
  `673409a9…ed286`，非发布附件）。
- 修复：**详情封面**改按原图 1184×639 比例完整显示（976×525，不再裁掉顶部绿色人物）；**我的游戏**默认只留
  「开始游戏」，长按进入多选（复选框、已选 N 款、底部 已选N项/取消/卸载、批量确认、返回退出）；**设置**删除整段
  「游戏管理」（本地导入/管理已安装游戏/备份恢复/刷新入口），**存储用量**移到点「我的游戏」存储卡，
  **使用帮助**移到我的游戏与本地导入并排，关于页去掉帮助链接；**设置只剩「主题」和「关于童年存档」**；
  **返回「←」字符**换成 `ic_back` 矢量 + 48dp 圆形 CHIP 背景 + ripple + 按压缩放的 `backButton()`，详情/关于/法律页
  统一。另 `formatSize` 小于 1KB 显示 `N B`。
- 实测（模拟器）：长按 SnowCraft→已选1→点示例游戏→已选2→卸载弹窗→取消→取消选择；单选示例游戏→卸载→
  游戏列表刷新→重新安装示例；存储卡→存储用量弹窗；使用帮助页 → 新返回按钮回我的游戏；详情封面顶部完整、
  圆形返回按钮可见且 desc=返回。**真机还需要用户复验这些修复**。
- 仍待：用户真机复测 0.1.14；GitHub 仓库/凭据/source/update/catalog 地址；真实 GitHub 下载与自更新；公开前
  素材审计；正式版本号；`备份/恢复 Flash 存档` 目前无 UI 入口（代码/单测保留，日后再并入我的游戏）。

### 0.1.13-test 内容、导入闭环、自适应与动效（2026-12-18，历史）

逐项验收与截图见 [VERIFICATION-0.1.13.md](../VERIFICATION-0.1.13.md)。

- **最新测试 APK**：`dist/childhood-save-launcher-preview-debug.apk`（同
  `dist/childhood-save-0.1.13-test-debug.apk`），`0.1.13-test` / versionCode 14，10,381,374 字节，
  SHA-256 `3e0bf8d2…73f9aec`。**26 项单测**通过；debug / unsigned release / lintRelease 通过（0 errors，10 warnings）。
  无签名 release `dist/childhood-save-0.1.13-test-release-unsigned.apk`（`8dd459e5…fd946d`）；签名验证包
  `dist/childhood-save-0.1.13-test-release-signed.apk`（`9767156b…192da4`，v2，证书 `673409a9…ed286`，非发布附件）。
- **本地导入补齐**：`READ→VERIFY→INSTALL` 与在线同级的 `TaskProgressDialog` 进度/取消/重试；共用 `installing`
  互斥；读取超 512MB 拒绝；取消/失败清理 staging；实测 180MB 39→100% 读取、失败→同 URI 重试成功 1.0.0→1.0.1、
  460MB 20% 取消后旧版仍在、1.0.3 大包截到「正在安装…」。
- **内容**：关于页重排（开发者「童年的你」、hello.zkyang@gmail.com、条件显示源码/检查更新、隐私/许可/帮助入口、
  © 2026）；**隐私政策**独立 8 节页（2026-12-18 生效，版本 1.0）；**版权与开源许可**声明 GPL-3.0、游戏内容归属、
  第三方组件、泛化致谢、免责声明，并可看 GPL/Apache/MIT/THIRD_PARTY 全文；仓库根新增 **GPL-3.0 LICENSE**；
  帮助改独立页；旧小弹窗全部替换为正式文字页。
- **游戏简介**：新增可选 `intro` + `highlights`（v1 兼容、旧包回退）。SnowCraft 新建 **1.0.1 资料更新包**
  （`local/snowcraft-1.0.1.csgame`，`a4b3be22…c59dec37`，SWF 不变）只加第一段简介 + 3 看点；1.0.0 原包未动。
  Demo 1.0.1 同步更新；`prepare-catalog.py` 携带新字段；`IntroCatalogTest` 3 项。
- **字体与动效**：1.0 优先；1.3 可用；≥1.5 时游戏库/我的游戏行改竖排、详情统计卡改 2+1 行，2.0 实测无标题断词。
  新增 `Motion.kt`：切页/详情/关于位移淡入、列表错峰、封面淡入、收藏原地轻弹、弹窗进入、进度平滑、按钮按压缩放、
  主题淡入；`animator_duration_scale=0` 下全部跳过且功能正常；**未加触感**。
- **按项目方决定**：TalkBack 不测试、不列发布要求；沿用本机新密钥（已备份）和 applicationId `com.childhoodsave.app`。
- **仍待**：真机验收；GitHub 仓库/凭据及 `CATALOG_URL`/`LAUNCHER_UPDATE_URL`/`SOURCE_URL` 配置；真实 GitHub 下载/
  自更新；公开前素材审计（历史截图、用户 SVG）；正式版本号；UI 自动化/CI。设备最终为 0.1.13-test + SnowCraft
  1.0.1 资料包（SWF `c162…304d` 不变），字体 1.0、动画缩放 1。

### 0.1.12-test 全量复审（2026-12-18，历史）

全量复审报告（逐页走查、已修/未修问题、设置页隐私/关于原文、成熟度评估）见
[AUDIT-0.1.12.md](../AUDIT-0.1.12.md)。

- **结论**：功能面完整闭环（库/我的游戏/收藏/设置/详情/关于/暂停/所有设置弹窗均可达且可用），
  达到可进入真机候选的 **Beta**；未达到正式成熟分发（真机、真实 GitHub 源、隐私与许可、素材审计、
  UI 自动化、LICENSE、CI 未运行）。
- **最新测试 APK**：`dist/childhood-save-launcher-preview-debug.apk`（同
  `dist/childhood-save-0.1.12-test-debug.apk`），`0.1.12-test` / versionCode 13，10,010,455 字节，
  SHA-256 `7193485e…098cb9`。23 项单测通过；debug / unsigned release / lintRelease 通过（0 errors，10 warnings）。
  无签名 release `dist/childhood-save-0.1.12-test-release-unsigned.apk`（`2069df2d…1a8e4`）；签名验证包
  `dist/childhood-save-0.1.12-test-release-signed.apk`（`e7d1294f…0e547a`，v2，证书 `673409a9…ed286`，非发布附件）。
- **本轮修复**：我的游戏「开始游戏」被「卸载」挤窄裁成「开始」的 P1 UI 回归（显式 WRAP 后 250×126 px 四字完整）；
  筛选 chip 加 `isSelected` 读屏语义；新增 `ErrorText.friendlyErrorMessage()` 把
  `End of input at character 27…` / `Read timed out` 等底层异常变成中文提示（`ErrorTextTest` 2 项）；关于页加
  「版本 0.1.12-test」；我的游戏副标题改「已安装游戏与本地存档」。覆盖安装 0.1.12 后保留 SnowCraft 1.0.0，
  SWF 哈希 `c162…304d` 不变。
- **复审开放项**：真机验收；真实 GitHub 目录/下载/更新/自更新；公开前素材与 LICENSE 审计；本地导入无进度框/
  无 busy 锁/只 Toast 失败（代码审查发现）；2 倍字体下游戏库标题断词（可用但不精致）；TalkBack 实播未做；
  隐私/许可/关于文案过简；无 UI 自动化；CI 从未运行且不传版本号；SDK/方向等 lint 10 warnings。
- **用户已确认**：沿用 2026-12-18 新建的发行密钥并已备份；applicationId 保持 `com.childhoodsave.app`。

### 0.1.11-test 启动器可用性收口（2026-12-18，历史记录，已被 0.1.12 复审取代）

逐项「已实现 / 已实测 / 待实测」、截图和原始证据索引见 [VERIFICATION-0.1.11.md](../VERIFICATION-0.1.11.md)。

- **当时测试 APK**：`dist/childhood-save-0.1.11-test-debug.apk`（已被 0.1.12 取代；仍保留在 dist），
  `0.1.11-test` / versionCode 12，10,258,881 字节，SHA-256 `b4322319…7c86752`；调试签名 8cfe…20e3。
  21 项单测通过，debug / release / lintRelease 通过（lint 0 errors，10 warnings）。无签名 release 不含游戏包/SWF。
- **已完成并实测**：横竖屏统一竖排暂停菜单（继续游戏 → 重新开始 → 退出游戏，居中限宽 360 dp，继续为主色）
  在 Android 15 模拟器 2 倍字体下用竖屏 Web Demo 和横屏原版《打雪仗》分别验证三个动作；库/详情按钮改为
  「下载 / 本地导入 / 开始游戏」（debug 示例为「安装示例」）；详情「版本信息」与「下载大小 / 安装占用」分离；
  48 dp 触控面积 + 水波纹按压反馈；返回/收藏/底栏的读屏名称与选中态；统一样式任务进度框（游戏下载、
  启动器更新下载、手动刷新），安装阶段拆为 DOWNLOAD→VERIFY→INSTALL，下载阶段可取消，校验/安装不可取消，
  失败弹窗可重试，旧版本保留。用本地 HTTPS 夹具实际测试了刷新失败/重试、下载取消、SHA 失败保留旧版并
  可启动、修复后重试成功；原版 SWF 哈希全程不变。
- **正式发布准备**：本机仓库外新建专用发行密钥 `D:\童年存档\release-signing\childhood-release.p12`，证书
  SHA-256 `673409a9…ed286`；签名 release 验证包 `dist/childhood-save-0.1.11-test-release-signed.apk`
  （`d445f992…541d`，v2 签名，非 debuggable，无嵌入游戏）通过 `apksigner` 验证；`prepare-release.py` 用占位
  OWNER 生成模板通过。**密钥尚未公开发布，需项目方确认并离线备份**。
- **待实测 / 未完成**：真机（无实体设备）；TalkBack 实播；真实 GitHub 目录/封面/包/APK 下载与源地址
  （无仓库/凭据，最终 APK 源地址为空）；启动器自更新下载的新进度框；正式版本号；公开源码素材审计
  （历史截图、用户提供 SVG）；真机右下角/触摸中断复测。
- 模拟器收尾状态：Pixel_6 Android 15 已装最终 0.1.11-test debug，清数据后从「本地导入」重新导入原版
  SnowCraft 1.0.0（SWF 哈希 `c162…304d` 不变），字体比例 1.0，临时 HTTPS 信任与地址已移除。

### SnowCraft 原版数据包验收（2026-12-14）

- 用户确认原版数据包 `local/snowcraft.csgame` 通过验收。包 SHA-256 为 `DF2EC58513773504F10021A7A9679050E6136030C7E440DE04DF4E19CFD87CD3`。
- 包内 `game/movie.swf` 与本地原始 SWF 逐字节一致。包内另含封面和启动器安装说明，操作说明已纠正玩家控制红队。
- 该验收覆盖原版数据包。启动器在线下载、在线更新和公开分发资格分别确认。后续并行推进新数据包开发与启动器改进，优先以此包做安装到启动的回归验证。

### 启动器第二阶段回归（2026-12-14）

- 本地安装加入同版本重装提示、降级拒绝、解包完整性检查及安装中断恢复。模拟器已完成离线导入启动、升降级、损坏包、重装、卸载保留存档，以及 Flash 前后台和横屏比例回归。
- 用户接受系统取消触摸后可能残留拖动状态的边缘情况。真机上的右下角操作仍待验证。详细结果见 [第二阶段启动器本地回归](../CSGAME-v1.md#第二阶段启动器本地回归)。

用户确认当前启动器和 SnowCraft 原版包通过验收，作为启动器首个成熟版本的开发基线。

### 正式发布构建

- 原版游戏供用户本地导入。旧重制包已移出 APK 的资源树，自研 Demo 仅随 debug 构建。正式构建加入嵌入包检查。
- 版本号和 GitHub 服务地址可通过 Gradle 参数设置。正式签名读取环境中的密钥配置，同一发行渠道后续使用同一签名密钥。
- 正式密钥、GitHub 目录与发布源仍待配置。参见 [发布构建](RELEASE-through-0.1.18.md)。

### SnowCraft 当前开发方向（2026-12-13）

- 当前版本以原版 SWF 为准，通过 Ruffle 等比放大，保留原始像素质感、动画、关卡和游戏机制。
- 全屏柔化、FXAA、SMAA 和 2× 超采样均完成画质样片评估，当前版本停止这条画质试验路线。
- 下一批工作集中在 Android 横屏比例和触屏体验。先核验窄屏、长屏及开孔安全区的完整舞台，再验证拖动、原版蓄力、松手投掷和中断触摸后的恢复。保留原版操作节奏。
- 高清重制保留为后续项目。当前 Canvas 重制的姿态和第 9 关属于历史开发记录，暂停验收。后续重制以原版画面和玩法为验收基准。

---

## 0. 事实基线

| 项目 | 当前事实 |
|---|---|
| 仓库状态 | **没有 `.git` 目录**，不是 git 仓库；无法给出 commit |
| APK | 交付副本 `dist/childhood-save-0.1.0-debug.apk`，10,201,866 字节（约 9.7 MB），构建时间 2026-12-12 22:34；`app/build` 已在清理时删除，重新构建会生成 `app/build/outputs/apk/debug/app-debug.apk` |
| 内置重制包 | `app/src/main/assets/snowcraft-remaster.csgame`，997,275 字节，77 个条目 |
| 包内素材 | 13 个原版音频、45 张 Credits 帧、14 个 art-ref SVG（基础/侧视/10 个姿态） |
| 单测 | 9/9 通过（`PackageValidatorTest`） |
| 构建 | `BUILD SUCCESSFUL`，Android Gradle Plugin 9.2.1，compileSdk 36 |
| 应用版本 | `versionCode 1` / `versionName 0.1.0`（**与文档中的 v1.4 不一致，发布前要统一**） |
| 模拟器 | Pixel_6 / Android 14；只做过模拟器验证，未上真机 |
| 文档状态 | `docs/SnowCraftRemaster.md` 的标题/部分内容已过期；以本文件为准 |

当前源码/包是“能构建、能启动”的；但设备上是否还残留旧安装包，取决于你是否导入过新的 `.csgame`。详见交接文档的“旧包优先级”。

---

## 1. 项目结构

```text
childhood-save/
  app/                         Android 壳（Kotlin，程序化 View）
    src/main/java/com/childhoodsave/app/
      MainActivity.kt          壳导航/游戏库/详情/导入/启动
      GameActivity.kt          独立进程 WebView 宿主、Ruffle、暂停菜单
      GameInstaller.kt         .csgame 安装/staging/原子切换
      PackageValidator.kt      ZIP 校验 + 单测
      Catalog.kt               内置目录 + 已安装包合并
      *Screen.kt               游戏库/我的游戏/收藏/设置
      theme/ThemePalette.kt    5 套主题
    src/main/assets/
      catalog.json
      demo.csgame              自研示例包
      snowcraft-remaster.csgame
      ruffle/                  Ruffle 运行时
  games-src/
    snowcraft-remaster/        Canvas 重制源码
      manifest.json
      game/index.html
      game/style.css
      game/game.js
      game/art-ref/            侧视 SVG + poses
      game/credits/            376–420 原版 Credits 帧
  tools/
    pack-game.py               web-js 包打包
    pack-flash.py              Flash 包打包
    build.ps1                  构建入口
  docs/                        交付/里程碑文档
  local/                       本地原版素材、旧包、验证产物（不入库）
```

### 运行时分流

- `web-js`：`game/index.html` 在 WebView 中运行；重制版属于这个运行时。
- `flash-ruffle`：Ruffle + SWF；SnowCraft 原版属于这个运行时。
- J2ME：**没有集成运行时**，只有外部 J2ME-Loader 基线。

---

## 2. 已完成

### 2.1 壳（M1）

按 `docs/M1.md` 和源码，已完成：

- 游戏库 / 我的游戏 / 收藏 / 设置 四个一级页面。
- 5 套主题：暖米白、鼠尾草绿、雾霾蓝、藕荷、石墨；持久化。
- 内置 `catalog.json` + 已安装包合并。
- 游戏详情、收藏。
- `.csgame` ZIP 校验：路径穿越、重复条目、解压体积；staging 解压 + 原子切换。
- SAF 本地导入。
- 独立进程 `GameActivity` + 全屏 WebView。
- 暂停菜单：继续 / 重新开始 / 退出。
- 卸载游戏保留 `saves/<gameId>`。
- 版本检查入口（更新源未配置）。
- 示例包 `demo`。

### 2.2 SnowCraft 原版（M2 / flash-ruffle）

`docs/SnowCraft.md` 记录为 **v1.0 可交付（模拟器验收通过）**：

- Ruffle `0.9.0-nightly.2026.12.12`，Canvas2D，自托管、离线。
- SWF 441,752 字节，592×320，CWS v8。
- 本地导入 `.csgame`（约 0.8 MB，本地生成，不进入仓库）。
- 完整对局、触屏拖拽/投掷、暂停/继续/重开/退出、后台恢复。
- Flash 存档：暂停/退出导出到 `saves/<gameId>/storage.json`，启动回填；按游戏隔离。
- 已做飞行模式离线、音频活动、帧耗时约 17ms 等模拟器验收。

**注意**：原版包和 SWF 只在 `local/`，不在仓库。

### 2.3 SnowCraft 重制（web-js / Canvas）

源码：`games-src/snowcraft-remaster/`；当前包：`app/src/main/assets/snowcraft-remaster.csgame`。

已实现：

- 逻辑世界 592×320，全屏自适应，左右延展背景，不拉伸游戏区。
- 红队 3 人 / 每人 2 血；绿队 3 血；拖动红队、按住蓄力、松手投掷。
- 经典模式（默认）：
  - 红队固定向左上、绿队固定向右下投掷；
  - 红队 20fps 帧物理：`xmov/ymov`、力度衰减、无效球、落地；
  - 绿队 `ballingFrames` / `cockingFrames` 20fps 计数；
  - 30×30 命中框；
  - 原版计分 + 30 分钟时间奖励。
- 触屏辅助模式：
  - 瞄准线、弹道预览、纵向辅助；
  - 作为可选项保留，不是默认。
- 精确关卡数据：
  - 9 关，绿队人数：3 / 5 / 7 / 9 / 12 / 12 / 12 / 12 / **50**；
  - 红队固定起点 `(450,200)/(420,260)/(310,250)`，从 `(+200,+100)` 走位入场；
  - 绿队每关使用原版 `[startx,starty,endx,endy]`；
  - 第 9 关按原版 50 个随机目标生成，前 12 个调整起点。
- 原版 SFX：**13 段 MP3**（不是 12）：
  - throw / longthrow / hit1 / kids1..3 / birds / splat / halaluja / laugh / laugh2 / intro / step。
  - 已打进 APK 内置 `.csgame`，不依赖本地音频包也能响。
- 存档：
  - `snowcraft-save-v1` 存 `level`、`best`、`completed`；
  - 继续 LEVEL n / 新游戏；
  - 存在 WebView `localStorage`，应用内持久。
- Credits：
  - 使用原版 `titles` sprite 的 376–420 帧；
  - 45 张 PNG，放在 `game/credits/`。
- 开场/流程：
  - Seasons Greetings 简化开场；
  - `LEVEL N CLEAR` / `Happy Holidays` / 再来一局。
- 角色美术：
  - 用户提供了 8 视角 SVG（`E:\童年存档\原始游戏数据\game_character_8_views`）；
  - 游戏使用 `03_right.svg` 作为侧视基础；
  - 红队配色版 + 镜像；
  - 由 SVG 分组变换生成 `walk1/walk2/charge/throw/hit` 姿态；
  - 源文件在 `game/art-ref/`，姿态在 `game/art-ref/poses/`。

### 2.4 J2ME（M3）

- 只做了外部基线：J2ME-Loader 1.9.1（Apache-2.0）+ Bounce Tales JAR。
- 已验证菜单、Chapter 1、虚拟键盘。
- **没有**单 APK 集成、没有 `.csgame` J2ME 运行时、没有 RMS 存档映射。
- 方案与风险记录在 `docs/M3.md`，当前选择待定。

---

## 3. 未完成 / 已知问题

### P0：角色动作还没有最终视觉验收

这是当前最需要人工确认的部分。

- 现在游戏用**侧视 SVG**，并由 SVG 分组变换生成动作。
- 姿态 SVG 已生成并打包，但**没有在模拟器里可靠截到最终动作图验证**；模拟器 UI 入口多次跳到错误页面/Launcher，不能据此宣称“动作已验收”。
- 走路的鞋子/袖子变换、蓄力/投掷的手臂旋转、受击的变形都可能出现关节错位。
- 8 个角度只用了 `03_right` 一个视角；其余 7 个未接入。
- 没有原版动作分解帧；目前是“侧视静态 SVG + 部件变换”，不是原版逐帧动作。

**结论：角色本体的清晰度已由用户 SVG 解决；动作质量仍未验收。**

### P0：第 9 关正式难度未真人通关

- 原版数据是 50 个绿队，已保留，没有为通关削减人数。
- 测试构建（红队 999 血、绿队 1 血、自动贴近投掷）已全清 50 人，进入 `Happy Holidays`，SCORE 2300。
- 正式红队 2 血没有真人完整通关证据。
- 当前判断：难度来自原版 50 人数据，不应擅自改；需要真人实测/拍板。

### P1：绿队 AI/物理仍有近似

- 绿队 20fps `balling/cocking` 已接入；
- 随机走位边界已改为 `0–500 / 0–300`；
- 但原版 `checkline(610,0,0,340)` 的多边形/边界钳制还没有逐点复刻；
- 红队蓄力是时间累积，不完全等于原版 meter 帧；
- 雪球碰撞检查顺序、命中后的 down/recover 细节仍有近似。

### P1：存档只存在 WebView localStorage

- 保存关卡起点 + BEST，符合“只保存关卡起点”的要求；
- 没有壳的 web-js 存档桥（Flash 有 `storage.json` 桥）；
- 应用卸载会清空；
- 没有导出/导入、没有云同步；
- “卸载游戏包保留存档”对 web-js 不成立（存档在应用 WebView 数据里）。

### P1：包更新/旧包优先级

- 安装 APK 不会覆盖设备上已安装的 `.csgame`；
- 旧包会继续被加载，导致“我明明换了 APK，画面还是旧的”；
- 需要在「我的游戏」导入新 `.csgame`，或卸载旧游戏包/清应用数据；
- 这是真实存在的交付陷阱，交接时必须保留此说明。

### P1：原版素材的版权/分发边界

- 原版 SFX（13 段 MP3）和 Credits 帧（45 张原版画面）现在被**打进了 APK 内置 `.csgame`**；
- `.gitignore` 只忽略源码目录 `games-src/snowcraft-remaster/game/audio/`，**没有保护 `app/src/main/assets/snowcraft-remaster.csgame` 里的音频/画面**；
- 如果这个仓库公开，等于分发了原版音效和 Credits 画面；
- 原版 SWF/JAR 仍在 `local/`，未入库；
- 需要决定：本地私有构建 vs 公开仓库去掉原版音频/画面，或换成可分发素材。

### P1：没有 release/真机验收

- 只有 debug APK；没有 release keystore/签名；
- 只在 Pixel_6 / Android 14 模拟器测试；
- 没有真机触控延迟、音频、120Hz、不同比例/折叠屏验收；
- 模拟器截图/UI 自动化多次出现入口错位，不能把“截图成功”当作完整 UI 回归。

### P2：文档过期

- `docs/SnowCraftRemaster.md` 标题仍是 `v0.1`，正文有“无存档、无音效、Credits 未接入、第一关之外近似”等已过期描述；
- `README.md` 的版本/特性也与当前源码不完全一致；
- 以本文件和源码为准，交接后应统一重写/删旧段落。

### P2：工程/发布基础

- **没有 `.git` 仓库**，没有 commit、分支、PR、CI 本地运行证据；
- `.github/` 有 workflows 目录，但当前工作区不是 git 仓库，未见运行结果；
- 没有单元测试覆盖 JS/Canvas/UI；只有 `PackageValidatorTest` 9 项；
- `local/` 有大量历史包（audio/clean/full/final/vector），容易误导入旧包；
- `versionName 0.1.0` 与文档 `v1.4` 不一致；
- 根目录曾有 `ui_tmp.xml` 测试残留（本次已清理）。

---

## 4. 当前阻塞点

1. **动作视觉验收**：没有可靠截图证据；需要真机/模拟器手动进游戏，逐姿态看关节。
2. **第 9 关真人难度**：正式 2 血没有通关证据；不能靠自动测试替代。
3. **原版素材再分发**：音效/Credits 已进 APK，公开仓库前必须做取舍。
4. **真机**：没有真机，触控/音频/性能结论有限。

这些不是“代码卡死”，而是**验收/素材/决策**问题；代码可以继续改，但不能声称已经完成。

---

## 5. 可复现的验证记录

### 构建

```powershell
Set-ExecutionPolicy -Scope Process Bypass -Force
. E:\童年存档\.toolchain\env.ps1
Push-Location S:\childhood-save
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --console=plain
Pop-Location
```

本次结果：

- `BUILD SUCCESSFUL`
- 单测 9/9
- APK `app/build/outputs/apk/debug/app-debug.apk` 约 9.7 MB

### 包内容

`app/src/main/assets/snowcraft-remaster.csgame`：

- 77 个条目
- `game/audio/` 13 个 MP3
- `game/credits/` 45 张 PNG
- `game/art-ref/` 14 个 SVG（含 10 个 pose）

### 已有截图证据

| 主题 | 文件 |
|---|---|
| 原版 SnowCraft 对局/结算 | `docs/screenshots/27`–`34` |
| 重制版全屏/瞄准/命中 | `43`、`44` |
| 重制版结算 | `48` |
| 精确关卡/50 人 | `68`、`69`、`73` |
| 原版 Credits 动画 | `85` |
| 侧视/参考图角色 | `87`、`93`、`96` |

注意：`73` 是测试构建（红 999 / 绿 1 / 自动贴近）的全清证据，不是正式 2 血通关。
清理时已删除错误截图（My Games / Downloads / Launcher 等），因此**没有可用的姿态验收截图**；这不改变“姿态未验收”的结论。

---

## 6. 零散历史待办（2026-12-12）

1. **先做视觉验收**：在真机/正确模拟器入口进入游戏，逐一看 walk1/walk2/charge/throw/hit；修 SVG 关节。
2. **第 9 关真人试玩**：保留原版 50 人，记录是否能打过；如果打不过，先确认是操作问题还是原版难度，不要先改数据。
3. **统一版本/文档**：把 `versionName`、`SnowCraftRemaster.md`、README 统一到真实状态。
4. **处理素材边界**：公开仓库前移除/替换原版 SFX 与 Credits 帧，或明确仓库为私有。
5. **补 web-js 存档桥/导出**：如果要求卸载应用不丢，需把 localStorage 导出到 `saves/<gameId>`。
6. **真机验收**：触控、音频、比例、性能。
7. 之后再考虑 J2ME 单 APK / 北京浮生记。

---

## 7. 2026-12-12 清理记录

已删除：

- 旧/重复 `.csgame`：`snowcraft-remaster-audio/clean/full/final`、`sotest.csgame`；
- 测试脚本：`remaster-*.js`（自动测试/存档种子/直接胜利等）；
- 测试图像/中间产物：`frames*`、`svg*`、`sprite-png`、`clean-frames`、`character-frames-png`、`snowcraft-cropped`、`red-vt*`、`refsvg*`、`poses*`、`sideboth*`、`single-*` 等；
- 旧 Ruffle 下载目录、`npm-cache`、`orig-assets/sprites` 等缓存；
- 错误截图：My Games / Downloads / Launcher / 黑屏等（79、82–84、89–90、94–95、97–98 中的错误项）；
- Gradle 缓存：`.gradle`、`.kotlin`、`build`、`app/build`（APK 先复制到 `dist/`）。

保留：

- `games-src/` 源码；
- `app/src/main/assets/snowcraft-remaster.csgame` 当前内置包；
- `local/snowcraft.swf`、`snowcraft.csgame`、`snowcraft-remaster-vector.csgame`、`snowcraft-remaster-audio/`、`orig-sounds/`、`snowcraft-original-assets.zip`、`snowcraft-character-frames.zip`、`bounce-tales.jar`、`j2me-loader.apk`；
- `dist/` 交付 APK/数据包；
- 文档和有效截图。

## 8. 当前“完成度”一句话

- 壳：**完成**
- SnowCraft 原版：**完成（模拟器）**
- SnowCraft 重制：**可玩 RC；玩法/音效/存档/Credits 已接，动作视觉与第 9 关真人验收未完成**
- 美术：**角色本体已换用户提供的侧视 SVG；动作姿态未验收**
- J2ME：**未集成**
- M4 北京浮生记：**未开始**
- 发布：**debug APK，未签名 release，无 git 仓库**

### 第二阶段启动器完善

- 启动器公共布局按状态栏、导航栏与开孔安全区适配，搜索键盘出现时收起应用底栏。游戏库支持实际搜索和平台筛选，切换页面保留筛选条件和列表位置。
- 设置提供主题、本地导入、已安装游戏管理、存储用量、当前版本、版权和隐私说明。在线入口仅在构建时配置对应地址后显示。
- 在线目录使用 `-PchildhoodCatalogUrl=https://…/catalog.json`，目录格式为 `{"schema":1,"games":[...]}`。可下载条目在基础资料中增加 `download` 对象，包含 `url`、`bytes`、`sha256` 和可选 `minLauncherVersionCode`。条目的 `versionCode` 必须与包内一致。有效目录写入本地缓存，已安装游戏优先展示包内资料。
- 启动器使用 `-PchildhoodLauncherUpdateUrl=https://…/launcher.json` 检查更新。清单提供版本、GitHub 发布页和可选下载信息。配置下载时，应用内校验 APK 的大小、SHA-256、应用标识、版本及签名，再交给 Android 系统安装。
- 目前没有配置正式 HTTPS 目录和 GitHub 发布地址。测试覆盖目录缓存合并、搜索、键盘和设置。实际 HTTPS 下载、签名升级和用户手机上的系统栏布局仍待验收。
