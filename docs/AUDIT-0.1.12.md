# 童年存档 · 全量复审报告（0.1.11 → 0.1.12-test）

> **历史记录**：0.1.12 阶段的全量复审档案。 当前规则与状态见 [INDEX.md](INDEX.md)。


审查日期：2026-12-18
范围：全部 Kotlin 源码（20 个文件）、资源、Manifest、构建脚本、既有文档、Release Lint 结果；Android 15 / API 35 Pixel_6 模拟器上的所有页面和主要入口逐项走查。
方法：静态代码阅读 + `:app:lintRelease` + JVM 单测 + `adb`/uiautomator 真实入口操作 + 截图对照。
基线：0.1.11-test（21 单测）→ 复审修复后 **0.1.12-test**（23 单测）。

## 0. 先给结论

**功能面已经形成完整闭环，可进入真机候选；但还不是「成熟到可以直接正式分发」的版本。**

- 模拟器上：库 / 我的游戏 / 收藏 / 设置 / 详情 / 关于 / 暂停菜单 / 所有设置弹窗都能到达，无死页、无崩溃、无未实现占位；导入→启动→暂停→退出→卸载→保留存档，搜索/筛选/收藏/主题切换/备份提示都走通。
- 本轮复审抓出 **1 个真实 UI 回归**（「我的游戏」的「开始游戏」被裁成「开始」），以及 4 个可立即修复的小问题，已在 0.1.12-test 修复并回归。
- **不满足正式成熟分发的原因**：真机完全未验；真实 GitHub 源、真实下载/更新/启动器自更新未联调；公开前素材/许可证审计未完成；隐私/许可/关于文案只是简版，达不到正式隐私政策的要求；没有 UI 自动化测试（UI 回归正是靠人工审计才发现）；`LICENSE` 未定；CI 从未运行且不传版本号。

评级：**可用的 Beta / 预发布**（功能完成度中上，发布就绪度低）。

## 1. 0.1.12-test 构建与回归

| 项 | 结果 |
|---|---|
| `:app:testDebugUnitTest` | **23/23 通过**（新增 `ErrorTextTest` 2 项） |
| `:app:assembleDebug` | 通过；10,010,455 字节；SHA-256 `7193485e377d44e2c03072b7f3af169d9d7c385ab4f69a0d3291566ed3098cb9` |
| `:app:assembleRelease` 无签名 | 通过；8,637,627 字节；SHA-256 `2069df2d77dcb76edc89ca1e201c2462923d61cd003478e3fc57052d7bb1a8e4` |
| `:app:lintRelease` | 通过；0 errors，10 warnings（与 0.1.11 相同） |
| 签名 release 验证包 | 8,641,723 字节；SHA-256 `e7d1294ff759ea747ca3b76d313c328f245e9ad7d38a634e67302641210e547a`；v2 签名；证书 `673409a9…ed286`；仍为 `-test`、无 GitHub 地址，不是发布附件 |
| APK 内容 | debug 只含自研 `demo.csgame`；release 无 `.csgame`/`.swf`；无临时 QA 标记；BuildConfig 的两个源地址为空 |
| 覆盖安装 | 0.1.12-test 覆盖 0.1.11-test（同 debug 签名）后，已装 SnowCraft 1.0.0 仍在；SWF 哈希 `c1621361…7304d` 不变 |

产物：`dist/childhood-save-0.1.12-test-debug.apk`、`dist/childhood-save-0.1.12-test-release-unsigned.apk`、
`dist/childhood-save-0.1.12-test-release-signed.apk`；`dist/childhood-save-launcher-preview-debug.apk` 已更新为 0.1.12。
0.1.11 的旧 APK 仍保留在 `dist/`。

## 2. 页面 / 入口走查表（0.1.12，Android 15 模拟器，字体 1.0）

截图目录：[screenshots/0.1.12](screenshots/0.1.12)。`audit-*` 为本次复审截图。

| 页面 / 入口 | 实测结果 | 发现 |
|---|---|---|
| 游戏库 | 列表、封面、标题/副标题/状态、开始游戏/本地导入/安装示例按钮；搜索 "snow" 只剩 SnowCraft；搜索 "zzz" 出现「没有匹配的游戏／试试其他关键词或平台」；清空恢复；切到设置再回来查询词和结果保留；筛选 Demo 后只剩示例游戏，切页回来仍保留 | 搜索/筛选状态保持正常；**筛选 chip 没有 `selected` 语义（已修）** |
| 搜索 + 键盘 | 键盘弹出时底栏隐藏、布局避让；输入 "snow" 结果正确；返回键收键盘后底栏回来。[13](screenshots/0.1.12/audit-13-search-keyboard.png) | 无 |
| 游戏详情（SnowCraft） | 封面、年份/已安装版本/安装占用统计卡、开始游戏、卸载、简介、操作说明、存档、原作者、版本信息；四个说明弹窗文字正确；滚动到达底部 [18](screenshots/0.1.12/audit-18-detail-1x.png) | 无阻断；「关于」为 Demo 时显示「原作者 未知」+「原版内容版权归原作者所有」文案不贴合自研包（低） |
| 收藏 | 空态「还没有收藏／在游戏详情页点按 ♡ 收藏」；在详情点收藏后按钮变 ♥ 且 `selected=true`，`取消收藏 SnowCraft` 读屏名；收藏页「已收藏 1 款游戏」并列出卡片；取消后恢复空态 [17](screenshots/0.1.12/audit-17-favorites-one.png) | 无 |
| 我的游戏 | 存储卡「已安装游戏占用 834.2 KB / 已安装 1 款 · 离线可玩」；已安装行显示版本/安装占用/离线可玩；开始游戏、卸载（确认弹窗，取消正常）；本地导入按钮 | **「开始游戏」被裁成「开始」（已修，见 §3）**；副标题「下载、更新与本地存档」与实际页面不完全相符（已改为「已安装游戏与本地存档」） |
| 设置 - 外观 | 主题弹窗 5 个主题、当前「已选」、说明文字；切到雾霾蓝后界面重建、设置 tab 保留；再切回暖米白 [10](screenshots/0.1.12/audit-10-theme-picker.png)、[11](screenshots/0.1.12/audit-11-settings-blue-theme.png) | 正常 |
| 设置 - 主题/存储/备份/恢复/管理 | 存储用量弹窗；无存档点备份提示「无法备份存档／没有可备份的 Flash 存档」；恢复打开系统文件选择器、返回可取消；管理已安装游戏跳到我的游戏 tab | 存储/存档为 0 时显示「—」而非「0 B」（低） |
| 设置 - 导入与离线游玩 | 弹窗全文见 §4 | 文案简略；可补 `.csgame` 获取来源 |
| 设置 - 关于 | 关于页见 §4；0.1.12 新增「版本 0.1.12-test」[23](screenshots/0.1.12/audit-23-about-0.1.12.png) | 缺许可证入口、构建号/反馈渠道等 |
| 设置 - 版权与开源许可 | 弹窗全文见 §4 | 只有摘要，无完整许可文本/第三方清单入口（中） |
| 设置 - 隐私说明 | 弹窗全文见 §4 [05](screenshots/0.1.12/audit-05-privacy.png) | 作为「隐私政策」过于简略（中/高） |
| 设置 - 刷新目录 / 检查更新 | 最终包中不存在（无源地址）；在 0.1.11 的本地 HTTPS 构建里刷新目录的进度/失败/重试已实测；检查更新只在有清单 URL 时出现 | 真实 GitHub 未测（见 §5） |
| 暂停菜单 | 0.1.11 已实测横竖屏 2x 字体三个动作；0.1.12 未改暂停菜单。最终包 1x 冒烟：三按钮同序、退出回 MainActivity | 真机未验 |
| 下载 / 更新进度 | 0.1.11 本地 HTTPS 已实测：下载百分比、取消、SHA 失败保留旧版、重试成功、安装阶段、刷新失败重试；0.1.12 只改了错误文案翻译 | 友好错误文案仅单测；未重跑 HTTPS UI。启动器自更新进度框仍未实跑 |

## 3. 本轮修复（0.1.12-test）

| 级别 | 问题与证据 | 修复 | 回归 |
|---|---|---|---|
| **P1** | **「我的游戏」的「开始游戏」被裁成「开始」**。竖排 `LinearLayout` 默认给第一个子 View `MATCH_PARENT`，被同列较窄的「卸载」按钮限制为 172 px（应为 250 px）。uiautomator 文本是完整的「开始游戏」，但截图只显示「开始」，[audit-02-mygames](screenshots/0.1.12/audit-02-mygames.png)、[crop](screenshots/0.1.12/audit-mygames-crop.png)。这是 0.1.11 把文案从「开始」改为「开始游戏」时引入的回归 | 两个按钮都显式 `WRAP_CONTENT`，按内容宽度居中 | 0.1.12 截图 [22](screenshots/0.1.12/audit-22-mygames-0.1.12.png)、[crop](screenshots/0.1.12/audit-mygames-crop-0.1.12.png)：按钮 250×126 px，四个字完整 |
| **P1** | 筛选 chip 虽然有选中配色，但 `selected=false`，读屏读不到当前筛选（uiautomator 验证） | `chip()` 设置 `isSelected = selected` | 点 Demo 后 uiautomator：全部 false、Flash false、Demo true，clickable true |
| **P2** | 失败弹窗直接显示底层英文/机器文本：刷新失败出现 `End of input at character 27 of {"schema":1,…}`；超时会是 `Read timed out` | 新增 `ErrorText.friendlyErrorMessage()`，覆盖超时、无法连接、SSL、JSON、ZIP、文件不存在；业务中文消息保留原文。接到 install/refresh/import/save backup/check update/download failure 的文案 | `ErrorTextTest` 2 项通过（23/23）；**未再搭 HTTPS 夹具重看 UI** |
| **P2** | 关于页没有版本号；设置里才有 | 关于页新增「版本 0.1.12-test」 | 截图 [23](screenshots/0.1.12/audit-23-about-0.1.12.png) 与 dump 验证 |
| **P3** | 我的游戏副标题「下载、更新与本地存档」与页面实际功能不符（更新在详情页） | 改为「已安装游戏与本地存档」 | dump 验证 |

## 4. 设置页文案原文（0.1.12，uiautomator 读取）

### 4.1 隐私说明（设置 → 隐私说明；标题「隐私说明」）

> 无需注册账号。收藏、已安装游戏和存档保存在本机。
> 导入时仅访问你选中的文件。在线目录、封面、下载和更新需要联网。已安装游戏支持离线启动。

### 4.2 关于（设置 → 关于童年存档；页面标题「关于」）

> 童年存档
> Childhood Save
> 童年已存档，快乐可继续。
> 版本 0.1.12-test
> 上次游戏，二十年前
> 是否读取童年存档？
> 童年存档是一个 Android 经典游戏收藏馆与管理启动器。游戏以独立数据包安装，安装后完全离线运行。
> 游戏离线运行 · 无广告 · 无账号

### 4.3 版权与开源许可（设置 → 版权与开源许可；标题「版权与开源许可」）

> 游戏素材版权归各自权利人。SnowCraft 原作者为 Nicholson NY。
> Flash 运行时 Ruffle 使用 MIT 或 Apache-2.0 许可证。

### 4.4 导入与离线游玩（设置 → 导入与离线游玩；标题同名）

> 在「我的游戏」选择「本地导入」，打开已有的 .csgame 文件。导入完成后即可开始游戏。
> 更新启动器后，可继续使用已有的游戏包。部分游戏的本地存档可在设置里单独备份。

### 4.5 其他相关文案

- 主题弹窗：「主题」/「只改变启动器配色，游戏画面保持原版。」
- 操作说明（SnowCraft）：「按住红队角色可拖动并蓄力，松手投掷雪球；击倒本关所有绿队角色即可过关。」
- 存档说明（SnowCraft）：「本游戏没有存档，退出即结束本局。\n这不是数据丢失，是原版规则如此。」
- 版权信息（SnowCraft）：「Nicholson NY\n原版内容版权归原作者所有，仅用于本地个人收藏与游玩。」
- 卸载确认：「卸载 SnowCraft」/「将删除游戏包，默认保留存档与收藏。」
- 存储用量（当前无存档/缓存）：「已安装游戏包  834.2 KB／独立游戏存档  —／应用缓存  —（含目录封面 —）」

### 4.6 对「隐私说明 / 关于」的审查意见

**隐私说明**目前只算「数据说明摘要」，如要正式公开分发，建议升级为可定位的隐私政策：补充生效日期/版本、运营者/联系方式、权限用途（INTERNET；REQUEST_INSTALL_PACKAGES 仅用于启动器自更新）、保存期限与删除方式（卸载 App 会清除应用数据；卸载游戏包保留哪些数据）、是否收集设备信息/崩溃日志（当前没有）、外部链接（GitHub 发布页）会离开应用、未成年人/变更通知等；并在「关于」或设置中提供稳定入口。
**关于页**目前是品牌/调性页，缺版本（已补）、许可全文入口、反馈/源码地址等。**版权与开源许可**只有一句摘要；Ruffle 的 MIT/Apache 文本实际在 APK `assets/ruffle/` 内，但用户不可见；THIRD_PARTY.md（含 AndroidX WebKit）未进 APK。正式发布前建议做「开源许可」页面并核对 NOTICE。

## 5. 未修复 / 待验证（按优先级）

| 级别 | 项 | 说明 / 建议 |
|---|---|---|
| P0 | 真机验收 | 无实体设备；系统栏/手势/开孔、触控手感、音频、前后台、暂停三动作、覆盖升级、TalkBack 实播、右下角与触摸中断复测都无非模拟器证据 |
| P0 | 真实 GitHub 源 | 无仓库/凭据，最终 APK 两个源地址空；真实目录/封面/包/APK/自更新未联调；`build/qa/launcher-template.json` 仍占位 |
| P0 | 公开前素材 + 许可证 | `LICENSE` 未定；`docs/screenshots/` 历史截图（原版/重制）、`games-src/snowcraft-remaster/game/art-ref/` 用户提供 SVG 分发权待确认；历史记录需审计；`README` 里仍有指向历史重制的说明 |
| P1 | 本地导入流程缺口 | 代码审查：`onActivityResult` 的导入线程无 `installing` 锁（可与在线安装/二次导入并发）、无进度框、失败只 Toast 且无重试；`installFromUri` 先把整个 URI 拷到 staging 才校验 ZIP（无拷贝大小上限），且成功后回调缺 `isDestroyed` 守卫。建议与在线下载共用 TaskProgressDialog、加锁/取消/重试与大文件上限 |
| P1 | TalkBack 实播 | 语义（content-desc / selected / 48dp）已验证；未开 TalkBack 逐页听；没有 heading 语义；进度阶段播报未实听 |
| P2 | 2 倍字体非游戏页 | 暂停菜单 2x 已验；本次看 2x 游戏库：`SnowCraft` 断成 `SnowCraf/t`、元信息 4–5 行、封面被文字挤压（[20](screenshots/0.1.12/audit-20-library-2x.png)）；设置页 2x 可用但需滚动（[21](screenshots/0.1.12/audit-21-settings-2x.png)）。需要真正的大字体/宽屏自适应布局 |
| P2 | 隐私/许可/关于内容 | 见 §4.6；正式发布前必须补，不能把三句摘要当隐私政策 |
| P2 | 自动化与 CI | 只有 23 项 JVM 单测，无 instrumentation/UI 自动化；本次裁切回归就是人工审计才发现；`.github/workflows/build.yml` 未运行、不传 versionCode/VersionName（默认会构建 1 / 0.1.0）、未跑 lint、无签名 secrets 配置 |
| P2 | 错误/提示一致性 | 已做友好文案的映射；但仍有 Toast-only 的失败（本地导入、未授权安装）、刷新自动失败完全无提示（设计如此）；建议统一入口 |
| P3 | 小体验项 | 存储/备份空值时显示「—」不是「0 B」；`formatSize` 默认 Locale（lint DefaultLocale）；关于页未展开完整许可；没有应用内更新日志/CHANGELOG；`src/debug` 的 Demo 条目在 release 隐藏但 `catalog.json` 仍含它（无害） |
| P3 | Android 未来兼容 | Lint 10 warnings：主界面锁定 portrait（Android 16 大屏会被忽略）、`allowBackup` 缺 `dataExtractionRules`、自适应图标缺 monochrome、SDK 检查冗余、JS 警告为游戏必需；`targetSdk 35`，未在 Android 16 上验证 |
| P3 | 文档/许可 | README 声称的「历史重制路线」需与素材审计一起收口；无 LICENSE；无正式 CHANGELOG |

## 6. 成熟度评估

| 维度 | 评价 | 说明 |
|---|---|---|
| 功能完整度 | 8.5 / 10 | 主要用户旅程闭环：导入/下载→启动→暂停→退出→卸载；搜索/筛选/收藏/主题/备份/存储/关于均可用 |
| UI 一致性 | 7.5 / 10 | 5 套主题统一；页面有清晰分区/层级；0.1.12 修掉裁切；2x 字体与大屏响应仍需打磨 |
| 健壮性 | 6.5 / 10 | 包/ZIP/哈希校验、原子安装、保留旧版、降级拒绝、错误文案部分统一；本地导入路径与错误处理仍有缺口；真实网络未验 |
| 无障碍 | 6 / 10 | 48 dp、水波纹、返回/收藏名称与状态、底栏语义已做；TalkBack 实播未验；无 heading；2x 布局有瑕疵 |
| 发布就绪 | 3 / 10 | 无真实 GitHub 源/仓库、无正式版本与正式签名附件、真机未验、许可证/隐私/素材审计未完成、CI 未运行 |
| 可维护性 | 5.5 / 10 | 代码小、结构清晰；无 UI 自动化；无 git 仓库；文档较全但新旧混杂；lint 有 10 条 warning |

**结论：**「能装、能玩、功能齐」的 Beta 已经成立；「成熟、可正式分发」还不成立。建议顺序：
真机验收 → 补本地导入缺口/2x 适配 → 隐私与许可页面 → 建 GitHub 仓库与素材审计 → 正式版本/源地址/真实下载更新 → 真机与 GitHub 全链路复验后发布。

## 7. 本轮复审的原始证据

- 全部 0.1.12 截图：`docs/screenshots/0.1.12/`；0.1.11 验收图：`docs/screenshots/0.1.11/`。
- UI dump / QA 日志：`build/qa/`（`audit-*.txt`、`audit-*.png`），副本 `D:\童年存档\qa-0.1.11\`。
- 复审修复代码：`MyGamesScreen.kt`、`Ui.kt`、`SettingsScreen.kt`、`ErrorText.kt`、`MainActivity.kt`、`UpdateClient.kt`、`ErrorTextTest.kt`。
