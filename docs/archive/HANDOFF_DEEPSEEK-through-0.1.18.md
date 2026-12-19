# 童年存档 · DeepSeek Harness 交接

> **历史归档**：这是 2026-12-19 0.1.18 发布时归档的旧文档，内容仅用于追溯，不代表当前状态。当前入口见 [../INDEX.md](../INDEX.md)。


## 当前基线

> **2026-12-19 正式发布：0.1.18 / versionCode 19 已发布至 GitHub Release 与 Gitee 镜像。** 下方两段 `0.1.18-test` 是发布前验证记录，最终 APK 与校验以 [RELEASE-NOTES-0.1.18.md](../RELEASE-NOTES-0.1.18.md) 为准。

- Windows 工作区为 `D:\童年存档`，工程为 `D:\童年存档\childhood-save`。项目是 Kotlin + WebView 的 Android 游戏启动器。Flash 由 Ruffle 运行，游戏以独立 .csgame 导入。**已正式发布 0.1.18（versionCode 19）：<https://github.com/jiazong-hub/childhood-save>（Public，main）；GitHub Release v0.1.18、Gitee 镜像同步；v0.1.15 Release 及资产保留。**
- **0.1.18 正式版（versionCode 19，2026-12-19 发布）包含原 0.1.18-test 候选的全部改动。** 本轮在同一候选上追加：设置 → 下载设置 → 数据源（自动 Gitee 优先 / Gitee / GitHub），元数据 4 s 连接、8 s 读取超时；自动只在本操作回退，手动失败询问是否切换后重试；目录/launcher 下载项支持 `mirrors.gitee`，`VerifiedDownload` 按源顺序重试；设置 → 应用信息 → 分享（双链接文字 + 内置 1080×1080 双二维码图片，FileProvider 缓存分享）。Gitee 公开镜像：<https://gitee.com/jiazong-hub/childhood-save-mirror>，`master`，仅 README、两份清单与 `files/` 三个核心文件。最终候选 signed 8,867,988 字节 `54f21848…c9af7565`、debug 10,282,301 字节 `fd929c58…365235ad`；51 项单测、lint 0/10；模拟器已实测两个手动源、真实断网切换提示、iptables 拦 Gitee 后的 Auto 回退、Gitee 重新下载安装 SnowCraft、链接/图片分享与二维码解码。详见 [VERIFICATION-0.1.18-SOURCES.md](../VERIFICATION-0.1.18-SOURCES.md)。 另已完成「我的游戏」标题右侧 32dp 帮助/本地导入图标（帮助圆环 1.2dp、打开文件夹图标、48dp TouchDelegate 热区；英文提示缩为 Long-press to multi-select，1.5× 字体提示换行；长按多选时隐藏图标），设计稿 `design/my-games-card-final.png`，见同验证文档的 My Games 验收行。
- 用户已验收此前的启动器和《打雪仗》数据包。`D:\童年存档\local\snowcraft.csgame` 是 **1.0.0 原版包**（`DF2EC5…7CD3`，只在本地，未上传）；`local/snowcraft-1.0.1.csgame` 是资料更新包（`a4b3be22…c59dec37`，796,342 字节，1.0.1/10001 + intro + highlights；SWF `C162…304D` 与原版逐字节相同），**已作为 GitHub Release v0.1.15 附件公开**。设备端已装 1.0.1。
- **当前发布版 APK** 为 `dist/childhood-save-0.1.18.apk`（= GitHub Release v0.1.18 资产 `childhood-save-0.1.18.apk`），版本 `0.1.18`，versionCode 19，**正式发行密钥签名**，8,867,984 字节，SHA-256 `96d9f3ebe3ec6d309bb741e52e7f6c0b7e5668813d394e544e1d754855984327`；Gitee `files/childhood-save-0.1.18.apk` 为同一文件。调试测试包 `dist/childhood-save-0.1.18-debug.apk` 另有调试签名；0.1.15 Release 仍保留。
- **40 项单测全部通过**（含新增 i18n/目录本地化 8 项、更新日志 6 项）；`:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过（lint 0 errors / 10 warnings）。正式签名的 0.1.15 release 已发布；0.1.15-test 的 unsigned/signed 验证包仍保留在 dist 里作历史。
- 用户接受系统取消触摸时可能残留拖动状态的边缘情况，该项无需继续修复。右下角角色消失在模拟器未复现，随真机复测记录。Canvas/SVG 重制和第 9 关改动属于历史路线。延用已验收的原版玩法、素材和完整舞台。
- **上一正式版 0.1.15（versionCode 16）保留在 GitHub；0.1.16-test、0.1.17-test 已作废**。0.1.15：完整等比封面（976×525）、矢量心形与底栏同源；0.1.14：矢量返回按钮/长按多选/设置精简/关于去重。GitHub 发布验证见 [VERIFICATION-GITHUB-0.1.15.md](../VERIFICATION-GITHUB-0.1.15.md)（正式签名构建、raw JSON、Release、从 GitHub 下载 1.0.1 并安装启动、检查更新/源代码实测）。0.1.15 功能验收见 [VERIFICATION-0.1.15.md](../VERIFICATION-0.1.15.md)。0.1.16/0.1.17 验收文档已标作废。截图在 `docs/screenshots/0.1.11/`…`0.1.15/`（公开仓库不含截图）。根目录 GPL-3.0 `LICENSE`；仓库外 `D:\童年存档\release-signing\` 是已备份的本机发行密钥（**未上传**）。
- **同一 0.1.18-test / versionCode 19 候选的基础改动**（尚未发布到 GitHub）：右边缘系统手势排除（现已限定为仅 SnowCraft）+ Ruffle `contextMenu:"off"`；设置页「检查更新」移出关于页 + 底栏设置绿点 + 每次进程冷启动一次静默检查（不自动下载、失败不重试）；详情页「版本信息」下「检查更新」（已装且有在线目录时显示，绿点+发现新版本，点按刷新目录并提示，不自动下载）；安装/本地导入成功后静默刷新目录。**新增中英双语**：设置 → 外观 → 语言（跟随系统/简体中文/English，`zh*`→中文，否则英文，立即切换并持久化）；全部界面/对话框/错误/读屏/隐私政策/许可/帮助页用 `tr()`/`trf()` + `EnText.kt`（278 条，无散落语言分支）；数据包与 catalog 使用 v1 向后兼容的 `locales.en` 可选覆盖（缺项回退中文，旧启动器忽略）；`tools/prepare-catalog.py` 原样带出；SnowCraft 1.0.2（10002，只加 `locales.en`，SWF/封面逐字节不变，796,708 字节，`063d1ecc…d0bbb`）、Demo 1.0.2 与内置/在线 catalog 均双语。隐私政策版本 1.0 / 生效日 2026-12-18 不变，只翻译并修正旧界面路径引用。SnowCraft 1.0.2 已作为 v0.1.15 Release 额外附件上传，双语根 catalog 已推送到 main；0.1.18-test APK 仍未发布。（加入更新日志前）signed 8,747,612 字节 `a0a702b8…5e06ae`；当时 34 单测/lint 0 errors / 10 warnings。三语言切换、全页英文、旧 1.0.1 中文回退、本地导入 1.0.2 后英文资料与更新提示清除、1.3/2.0 字体重排。模拟器已实测真实 GitHub 1.0.1→1.0.2 在线升级（英文详情、Up to date，下载 SHA-256 一致）。真机仍需复验手势修复与实际升级。**随后追加更新日志**：启动器内置快照 `assets/launcher-changelog.json` 与在线 `launcher.json`（`tools/prepare-launcher.py` 同步）；数据包 SnowCraft 1.0.3 的 `manifest.json` 自带 1.0.0–1.0.3 日志，`prepare-catalog.py` 复制到 catalog 供下载前显示；设置与详情有离线「更新日志」入口，并在有新版时合并线上/目录日志；检查更新弹窗只显示状态与操作；Flash「操作说明」追加手势说明。新增 `ChangelogTest` 6 项，共 **40 项单测**通过。按真机截图再精简 UI：筛选胶囊 36dp（48dp 热区）、删详情顶部重复更新按钮、设置「关于」、两类检查更新弹窗不重复日志。最终 signed 8,761,432 字节 `75660ffe…0b3c81f6`、debug 10,477,260 字节 `a5306079…59b78297`、SnowCraft 1.0.3 797,004 字节 `8129b8d7…0423b9bb`；1.0.3 已上传 v0.1.15 额外附件、带日志 catalog 已推送 main，0.1.18-test APK 仍未发布。详见 [VERIFICATION-0.1.18.md](../VERIFICATION-0.1.18.md) §8。

**SnowCraft 输入层修复（仅 SnowCraft；模拟器复测通过，真机待复验）：** 红队拖出可见舞台后在黑边松手不复位、下一次点击瞬移，根因是坐标越界 + 只注册 `onRelease` 导致拖动状态残留，不是单靠系统手势排除能解决。`SnowCraftInput.kt` 仅在 `snowcraft` 的 Flash 创建 `SnowCraftWebView`：把舞台外 MOVE/UP 夹回 592×320（右侧 12 舞台像素安全边距），`ACTION_CANCEL` 转成最后有效位置 UP。同一 `input swipe 1320 810 2385 810 800` 的修复前/后复测通过；其它游戏仍用普通 WebView。未改 SWF/1.0.3 数据包。详见 [ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md](../ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md)。

## 已进行

| 范围 | 实现与证据 |
|---|---|
| 游戏管理 | 游戏库、我的游戏、收藏、详情、搜索、平台筛选、本地导入和卸载。模拟器验证过离线导入启动、同版本重装、升级、拒绝降级、损坏包保留旧版、模拟安装中断恢复和卸载保留存档。 |
| 界面 | 公共安全区、键盘避让、底栏反馈和淡入、搜索筛选及列表状态保留。Android 14/15 模拟器已测手势导航、三键导航和模拟开孔，Android 15 设置另测 1.25 倍字体。 |
| 游戏宿主 | Flash 等比显示完整舞台，切后台暂停、返回继续、退出关闭 WebView。两个 Web 包在 Android 15 断网测试中能加载相对脚本、隔离各自数据并在重开后读回。旧 file:// 存储暂未迁移。 |
| **暂停菜单（0.1.11）** | **横竖屏统一为竖排「继续游戏 → 重新开始 → 退出游戏」**，继续游戏主色突出，二者居中且最大宽 360 dp。Android 15 模拟器 2 倍字体：竖屏 Web Demo（继续保留 3 分 / 重开归零 / 退出移除 WebView 页）与横屏原版《打雪仗》（继续同一页且解除 suspend / 重开重新加载回开场 / 退出销毁页面）三个动作均实测；1 倍字体最终包再回归一次。截图 09/13 等。 |
| **动作文案与详情（0.1.11）** | 库/收藏/详情统一 `gameActionLabel()`：已安装→「开始游戏」，有在线下载→「下载」，可本地选包→「本地导入」，debug 内置 Demo→「安装示例」。详情「版本更新日志」改名「版本信息」，弹窗列版本/versionCode、已安装版本、下载大小（.csgame 安装包）与安装占用（解压后游戏文件，不含存档），并在统计卡按状态显示「下载大小」或「安装占用」。实际入口验证：本地导入原版包、在线「下载」安装、在线「更新游戏」、未安装/已安装两种详情。 |
| **触控与读屏语义（0.1.11）** | `actionButton`/`iconButton`/`chip`/`infoRow`/弹窗按钮至少 48 dp 触控面积，有 RippleDrawable 水波纹（透明填充也带显式 mask；按下前后亮度实测有差）。返回图标 `content-desc=返回`，收藏图标按状态为 `收藏 <游戏>`/`取消收藏 <游戏>` 且 `selected` 随状态；底栏容器有名称且选中态正确。uiautomator 语义已验证；**TalkBack 实播未测**。 |
| **进度 / 失败 / 重试（0.1.11）** | 新增 `TaskProgressDialog`，游戏下载、启动器更新下载、手动刷新目录共用。游戏安装阶段 `DOWNLOAD→VERIFY→INSTALL`；仅下载阶段可取消，进入校验/安装后隐藏并停用取消；取消/失败删除临时文件并保留已安装版本。失败弹窗有「重试/取消」。用本地 HTTPS 夹具（临时 debug CA，测试后删除）实测：刷新进度→失败→重试成功；更新下载 20% 取消→仍 1.0.0；损坏包 SHA 失败→旧版仍可启动→修复后重试成功 1.0.1；1.0.3 大包过程中截到「正在下载 67%」「正在安装…」，logcat 有 VERIFY→INSTALL 阶段。最终 APK 已核对无测试 CA/地址残留。 |
| 设置 | 主题、导入与离线帮助、已安装游戏管理、存储用量、清理目录封面、Flash 存档备份恢复、应用版本、版权与隐私。模拟器验证过备份恢复往返、空备份提示、清理封面保留存档及游戏。 |
| 目录与下载 | 首次同步、手动刷新、离线缓存、封面及游戏下载、包校验与更新。本轮用本地 HTTPS 目录验证了首次/手动刷新、错误目录保留旧目录、下载/更新/取消/摘要失败/重试；**真实 GitHub 目录与附件未联调**。 |
| 启动器更新 | 支持 GitHub 清单、应用内下载、大小及 SHA-256 校验，并核对 APK 标识、版本和签名，交 Android 系统确认安装。基线用本地同测试签名 APK 验证过授权页重建后继续安装和覆盖升级。本轮进度框改为共用新组件但**未重新走该入口实测**（需真实 GitHub 发布地址）。 |
| **正式发布准备（0.1.11）** | 本机新建专用发行密钥（仓库外 `D:\童年存档\release-signing\`，证书 SHA-256 `673409a9…ed286`），用它构建并 `apksigner` 验证了签名 release **配置验证包** `dist/childhood-save-0.1.11-test-release-signed.apk`（`d445f992…541d`，v2 签名，非 debuggable，无嵌入游戏）。`prepare-release.py` 用占位 OWNER 生成了模板清单（`build/qa/launcher-template.json`）。**GitHub 仓库/源地址、正式版本号、真机验收仍未完成**。 |
| **全量复审与修复（0.1.12）** | 逐页走查全部页面/入口并给成熟度结论（Beta，未达正式成熟）。修复：我的游戏「开始游戏」被裁成「开始」的 P1 回归、筛选 chip 缺 `selected` 语义、失败弹窗英文原始异常文案（`ErrorText`，2 单测）、关于页缺版本号、我的游戏副标题。复审仍开放：本地导入无进度/有并发缺口、2x 字体下游戏库换行不佳、隐私/许可/关于内容过简、无 UI 自动化、CI 未跑、`LICENSE`/素材审计未做。详见 [AUDIT-0.1.12.md](../AUDIT-0.1.12.md)。 |
| **本地导入 + 内容/字体/动效（0.1.13）** | 本地导入：`READ→VERIFY→INSTALL` 共用进度框/互斥，读取进度百分比可取消，校验/安装不可取消，失败弹窗重试同一 URI，512 MB 上限，临时文件清理；实测 180 MB 读取 39→100%，文本文件失败→替换同 URI 后重试成功 1.0.0→1.0.1，460 MB 读取 20% 取消后旧版仍在，1.0.3 大包截到「正在安装…」。关于页三/四段式重排（开发者童年的你、联系 hello.zkyang@gmail.com、条件显示源码/检查更新、隐私/许可/帮助入口、© 2026）；隐私政策独立 8 节页（2026-12-18 生效/版本 1.0）；版权与开源许可页声明 GPL-3.0 + 游戏内容/第三方组件/泛化致谢/免责声明，并可查看 GPL/Apache/MIT/THIRD_PARTY 全文；根目录 LICENSE=GPL-3.0。详情 `intro` + `highlights`（SnowCraft 1.0.1 资料包=第一段 + 3 看点；旧 1.0.0 回退目录 intro；Demo 1.0.1 更新）；1.0 优先，1.3 可用，2.0 游戏库/详情统计/我的游戏响应式。动效：切页/详情/关于淡入位移、列表错峰、封面淡入、收藏原地轻弹、弹窗进入、进度条平滑、按钮按压、主题淡入；`animator_duration_scale=0` 下全部直接显示；未加触感。详见 [VERIFICATION-0.1.13.md](../VERIFICATION-0.1.13.md)。 |
| **真机反馈修复（0.1.14）** | 详情封面改为按原图宽高比（1184×639）完整显示（976×525 px），不再用 170 dp CENTER_CROP 裁掉顶部绿色人物；我的游戏默认只留「开始游戏」，长按进入多选（复选框/标题已选 N 款/底部 已选N项+取消+卸载/批量确认/返回退出），实测选中 2 款取消、单选卸载 Demo 后重装；设置删掉整个「游戏管理」段（本地导入/管理游戏/备份恢复/刷新入口），存储用量迁移为点我的游戏存储卡；使用帮助移到我的游戏（与本地导入并排），关于页去掉帮助链接、仍保留隐私政策/版权与开源许可；设置只剩 主题 + 关于童年存档。返回按钮改为 `ic_back` 矢量 + 48dp 圆形 CHIP 背景 + ripple + 按压缩放，全部子页统一。详见 [VERIFICATION-0.1.14.md](../VERIFICATION-0.1.14.md)。 |
| **GitHub 发布（2026-12-19）** | 仓库 https://github.com/jiazong-hub/childhood-save（Public main）；首次提交 d9e7544、元数据提交 45d809e；`catalog.json`/`launcher.json` raw 返回 200；Release v0.1.15 附件 `childhood-save-0.1.15.apk`（8,701,916 字节，sha 6d8d…8faf）与 `snowcraft-1.0.1.csgame`（后有第三附件 `cover.png`；catalog commit 7dee1e5 补 `coverAsset`，未安装时目录/详情显示封面，飞行模式重启仍从缓存显示）。模拟器：在线目录刷新→下载→安装 1.0.1→详情→开始游戏→暂停→退出；关于页检查更新经重试返回已是最新；源代码打开 Chrome。详见 [VERIFICATION-GITHUB-0.1.15.md](../VERIFICATION-GITHUB-0.1.15.md)。 |
| **收藏心形统一（0.1.15）** | 用底栏同源的 `ic_nav_favorites` / `ic_nav_favorites_filled` 矢量替换详情页的 `♡︎/♥︎` Unicode 字符；48dp 圆形 CHIP 背景与返回按钮对称；图标 tint 随收藏状态（PRIMARY/TEXT2）、`selected`/`stateDescription`/contentDescription 同步、轻弹与原地更新保持；空收藏引导文案改「点按心形按钮收藏」。截图 `docs/screenshots/0.1.15/detail-heart.png` / `detail-heart-filled.png`。详见 [VERIFICATION-0.1.15.md](../VERIFICATION-0.1.15.md)。 |
| **【已作废】封面裁切均衡（0.1.16）** | 曾被用户否决的封面 2.18:1 裁切实验（976×447）。源码已恢复 0.1.15；文档与截图仅作废记录。详见 [VERIFICATION-0.1.16.md](../VERIFICATION-0.1.16.md)。 |
| **【已作废】封面保持原比例 + 轻缩放（0.1.17）** | 曾被用户否决的 `heroAspect=1.853f, heroZoom=1.175f` 取景实验（1.175×、裁两侧与底部）。源码已恢复 0.1.15；文档与截图仅作废记录。详见 [VERIFICATION-0.1.17.md](../VERIFICATION-0.1.17.md)。 |

## 还需完成与接手顺序

1. **正式签名版真机复测。** 真机已验收 0.1.15-test 调试包 + 1.0.1 数据包；正式签名 0.1.15 已在模拟器验证（见 VERIFICATION-GITHUB-0.1.15.md）。正式版与调试版签名不同，真机替换需先卸载调试版（清应用数据）；其他真机项目（手势/开孔/触屏/音频/前后台/覆盖升级后包存档保留等）沿用之前清单。
2. **启动器自更新实测。** 当前只有 v0.1.15 一个 Release，检查更新只验证到「已是最新」。下次发版用同发行密钥、versionCode > 16 的 APK，走真实 launcher.json → 下载 → 校验 → 系统安装 → 覆盖升级；模拟器网络慢时曾需重试，注意设置合理超时。
3. **公开仓库范围与素材审计。** 公开仓库已排除 docs/screenshots/、games-src/snowcraft-remaster/（含用户 SVG）、dist/、build/、local.properties、签名文件；若以后要公开这些需先审计。`.github/workflows/build.yml` 因 gh OAuth 缺 workflow scope 尚未推送（本地保留；需 `gh auth refresh -h github.com -s workflow` 后补）。
4. **密钥**：发行密钥/口令不在仓库、绝不上传；已离线备份。数据包附件只上传 `snowcraft-1.0.1.csgame`，原版 1.0.0 与 local/ 下素材保留本地。
5. **未做**：TalkBack 实播（按用户决定不列验收）；UI 自动化/CI 未运行；未做正式版本以外的更新下载实测。
6. **开发基线**：后续基于 0.1.15，先确认方案再动手；0.1.16/0.1.17 为作废实验（见各自 VERIFICATION 文档），0.1.15 的封面为完整等比 976×525。

## 构建与参考文档

先读本页、[VERIFICATION-0.1.18.md](../VERIFICATION-0.1.18.md)（候选）、[VERIFICATION-GITHUB-0.1.15.md](../VERIFICATION-GITHUB-0.1.15.md)、[VERIFICATION-0.1.15.md](../VERIFICATION-0.1.15.md)、[VERIFICATION-0.1.14.md](../VERIFICATION-0.1.14.md)、[VERIFICATION-0.1.13.md](../VERIFICATION-0.1.13.md)、[AUDIT-0.1.12.md](../AUDIT-0.1.12.md)、[VERIFICATION-0.1.11.md](../VERIFICATION-0.1.11.md)、[RELEASE.md](RELEASE-through-0.1.18.md)、[CSGAME-v1.md](../CSGAME-v1.md)、[ASSET_POLICY.md](../ASSET_POLICY.md) 和 [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS-through-0.1.18.md)。旧 HANDOFF_CODEX.md、SnowCraftRemaster.md 和旧安装示例含 E 盘路径与重制版信息，以本页的当前基线为准。0.1.16/0.1.17 验收文档已作废，只作历史留档。

构建前加载 D 盘环境脚本。脚本仍引用旧 E 盘映射。用 subst 检查 S 盘是否指向当前 D 盘工程的上级目录，缺失时才建立映射。S 盘若已指向其他工程，先核对后再处理。

```powershell
. 'D:\童年存档\.toolchain\env.ps1'
subst
# 仅在 S: 尚未映射时运行
subst S: 'D:\童年存档'
Set-Location S:\childhood-save
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug '-PchildhoodVersionCode=19' '-PchildhoodVersionName=0.1.18-test' --offline
```

如缺 Gradle 或 Lint 缓存，先获取工具依赖。正式验收另跑 `:app:assembleRelease`、`:app:lintRelease`，检查 APK 资源及签名。目录清单由 `tools/prepare-catalog.py` 从数据包生成，更新清单由 `tools/prepare-release.py` 从签名 APK 生成，具体参数见发布文档。签名构建前先 `. 'D:\童年存档\release-signing\load-release-env.ps1'`（仅本机）。
