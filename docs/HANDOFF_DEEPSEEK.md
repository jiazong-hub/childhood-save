# 童年存档 · DeepSeek Harness 交接

## 当前基线

- Windows 工作区为 `D:\童年存档`，工程为 `D:\童年存档\childhood-save`。项目是 Kotlin + WebView 的 Android 游戏启动器。Flash 由 Ruffle 运行，游戏以独立 .csgame 导入。首版计划通过 GitHub 分发。
- 用户已验收此前的启动器和《打雪仗》原版数据包。原版包位于 `D:\童年存档\local\snowcraft.csgame`，SHA-256 为 `DF2EC58513773504F10021A7A9679050E6136030C7E440DE04DF4E19CFD87CD3`。包内 SWF（`local/snowcraft.swf`，SHA-256 `C16213617BE1E5D4CFE7479447535E84375CBD5ECB7CCDFC987C8FFC9247304D`）与原版逐字节一致。新安装设备在「游戏库 → SnowCraft → 本地导入」选择该包。覆盖升级 APK 会保留原有游戏包。**0.1.13 起另生成 `local/snowcraft-1.0.1.csgame` 资料更新包**（`a4b3be22…c59dec37`，796,342 字节，仅 manifest 变化：1.0.1/10001 + intro + highlights；SWF 与 1.0.0 逐字节相同），原 1.0.0 包保持不动。后续 GitHub 上传 1.0.1；设备端已装 1.0.1。
- **最新测试 APK（当前采用）** 为 `dist/childhood-save-launcher-preview-debug.apk`（同 `dist/childhood-save-0.1.15-test-debug.apk`），版本 `0.1.15-test`，versionCode 16，调试签名，10,091,366 字节，SHA-256 `5422b5b615f0ee8abae3be168cee366b1a6be1ee564a416a45dcb90c668af87f`。还有 `dist/childhood-save-0.1.14-test-debug.apk`、`0.1.13-test-debug.apk`、`0.1.12-test-debug.apk`、`0.1.11-test-debug.apk`、`0.1.10-test-debug.apk` 等旧版。**0.1.16-test / 0.1.17-test 已作废**（封面裁切实验），其 APK 已移到 `dist/void/`，不要分发。
- **26 项单测全部通过**；`:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过（lint 0 errors / 10 warnings）。采用版 0.1.15 无签名 release 为 `dist/childhood-save-0.1.15-test-release-unsigned.apk`（`8c82b7b37879cedd13017093ee335c7e070bc05c5339d1ac44d88c48a9c3e417`，8,697,540 字节）；签名验证包 `dist/childhood-save-0.1.15-test-release-signed.apk`（`b0094c40…bc272d49`，8,701,636 字节，v2 签名，证书 `673409a9…ed286`）仍带 `-test`、无 GitHub 地址，不是发布附件。
- 用户接受系统取消触摸时可能残留拖动状态的边缘情况，该项无需继续修复。右下角角色消失在模拟器未复现，随真机复测记录。Canvas/SVG 重制和第 9 关改动属于历史路线。延用已验收的原版玩法、素材和完整舞台。
- **当前采用 0.1.15-test（versionCode 16）为开发基线；0.1.16-test、0.1.17-test 已作废**。用户确认回到 0.1.15：封面为完整等比显示（976×525，不放大不裁切）；0.1.15 心形统一见 [VERIFICATION-0.1.15.md](VERIFICATION-0.1.15.md)；0.1.14 真机反馈修复见 [VERIFICATION-0.1.14.md](VERIFICATION-0.1.14.md)；0.1.13 见 [VERIFICATION-0.1.13.md](VERIFICATION-0.1.13.md)；0.1.12 全量复审见 [AUDIT-0.1.12.md](AUDIT-0.1.12.md)；0.1.11 见 [VERIFICATION-0.1.11.md](VERIFICATION-0.1.11.md)。封面裁切实验的 [VERIFICATION-0.1.16.md](VERIFICATION-0.1.16.md)、[VERIFICATION-0.1.17.md](VERIFICATION-0.1.17.md) 仅保留为作废记录。截图在 `docs/screenshots/0.1.11/`…`0.1.15/`（0.1.16/17 为作废）。根目录已有 GPL-3.0 `LICENSE`；仓库外 `D:\童年存档\release-signing\` 是已备份的本机发行密钥。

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
| **全量复审与修复（0.1.12）** | 逐页走查全部页面/入口并给成熟度结论（Beta，未达正式成熟）。修复：我的游戏「开始游戏」被裁成「开始」的 P1 回归、筛选 chip 缺 `selected` 语义、失败弹窗英文原始异常文案（`ErrorText`，2 单测）、关于页缺版本号、我的游戏副标题。复审仍开放：本地导入无进度/有并发缺口、2x 字体下游戏库换行不佳、隐私/许可/关于内容过简、无 UI 自动化、CI 未跑、`LICENSE`/素材审计未做。详见 [AUDIT-0.1.12.md](AUDIT-0.1.12.md)。 |
| **本地导入 + 内容/字体/动效（0.1.13）** | 本地导入：`READ→VERIFY→INSTALL` 共用进度框/互斥，读取进度百分比可取消，校验/安装不可取消，失败弹窗重试同一 URI，512 MB 上限，临时文件清理；实测 180 MB 读取 39→100%，文本文件失败→替换同 URI 后重试成功 1.0.0→1.0.1，460 MB 读取 20% 取消后旧版仍在，1.0.3 大包截到「正在安装…」。关于页三/四段式重排（开发者童年的你、联系 hello.zkyang@gmail.com、条件显示源码/检查更新、隐私/许可/帮助入口、© 2026）；隐私政策独立 8 节页（2026-12-18 生效/版本 1.0）；版权与开源许可页声明 GPL-3.0 + 游戏内容/第三方组件/泛化致谢/免责声明，并可查看 GPL/Apache/MIT/THIRD_PARTY 全文；根目录 LICENSE=GPL-3.0。详情 `intro` + `highlights`（SnowCraft 1.0.1 资料包=第一段 + 3 看点；旧 1.0.0 回退目录 intro；Demo 1.0.1 更新）；1.0 优先，1.3 可用，2.0 游戏库/详情统计/我的游戏响应式。动效：切页/详情/关于淡入位移、列表错峰、封面淡入、收藏原地轻弹、弹窗进入、进度条平滑、按钮按压、主题淡入；`animator_duration_scale=0` 下全部直接显示；未加触感。详见 [VERIFICATION-0.1.13.md](VERIFICATION-0.1.13.md)。 |
| **真机反馈修复（0.1.14）** | 详情封面改为按原图宽高比（1184×639）完整显示（976×525 px），不再用 170 dp CENTER_CROP 裁掉顶部绿色人物；我的游戏默认只留「开始游戏」，长按进入多选（复选框/标题已选 N 款/底部 已选N项+取消+卸载/批量确认/返回退出），实测选中 2 款取消、单选卸载 Demo 后重装；设置删掉整个「游戏管理」段（本地导入/管理游戏/备份恢复/刷新入口），存储用量迁移为点我的游戏存储卡；使用帮助移到我的游戏（与本地导入并排），关于页去掉帮助链接、仍保留隐私政策/版权与开源许可；设置只剩 主题 + 关于童年存档。返回按钮改为 `ic_back` 矢量 + 48dp 圆形 CHIP 背景 + ripple + 按压缩放，全部子页统一。详见 [VERIFICATION-0.1.14.md](VERIFICATION-0.1.14.md)。 |
| **收藏心形统一（0.1.15）** | 用底栏同源的 `ic_nav_favorites` / `ic_nav_favorites_filled` 矢量替换详情页的 `♡︎/♥︎` Unicode 字符；48dp 圆形 CHIP 背景与返回按钮对称；图标 tint 随收藏状态（PRIMARY/TEXT2）、`selected`/`stateDescription`/contentDescription 同步、轻弹与原地更新保持；空收藏引导文案改「点按心形按钮收藏」。截图 `docs/screenshots/0.1.15/detail-heart.png` / `detail-heart-filled.png`。详见 [VERIFICATION-0.1.15.md](VERIFICATION-0.1.15.md)。 |
| **【已作废】封面裁切均衡（0.1.16）** | 曾被用户否决的封面 2.18:1 裁切实验（976×447）。源码已恢复 0.1.15；文档与截图仅作废记录。详见 [VERIFICATION-0.1.16.md](VERIFICATION-0.1.16.md)。 |
| **【已作废】封面保持原比例 + 轻缩放（0.1.17）** | 曾被用户否决的 `heroAspect=1.853f, heroZoom=1.175f` 取景实验（1.175×、裁两侧与底部）。源码已恢复 0.1.15；文档与截图仅作废记录。详见 [VERIFICATION-0.1.17.md](VERIFICATION-0.1.17.md)。 |

## 还未进行与接手顺序

1. **真机验收（必须）。** 当前只有 Pixel_6 Android 15 模拟器。装 `0.1.15-test` debug：复验 0.1.15 心形观感 + 0.1.14 长按多选/设置简洁/返回按钮 + 0.1.15 的完整等比封面（976×525）；再走系统栏/手势/开孔、触屏手感与蓄力、音频、前后台、暂停三按钮、「下载/本地导入/开始游戏」文案、同签名覆盖升级后包/收藏/存档保留；按 CSGAME-v1 真机步骤复测右下角角色与系统触摸中断。TalkBack 按项目方决定**不列验收要求**。真机结果补进 VERIFICATION-0.1.15.md。
2. **配置 GitHub 源。** 本机无 GitHub 凭据/仓库，最终 APK 的 `CATALOG_URL`/`LAUNCHER_UPDATE_URL`/`SOURCE_URL` 为空。需项目方确定 OWNER/REPO 与 tag：建公开仓库（先做素材审计）、上传 release APK 与 `snowcraft-1.0.1.csgame` 附件、用 `tools/prepare-catalog.py --download-url` 生成目录、用 `tools/prepare-release.py --repo ... --tag ... --certificate 673409a9…` 生成 `launcher.json`，再用 `-PchildhoodCatalogUrl=… -PchildhoodLauncherUpdateUrl=… -PchildhoodSourceUrl=…` 构建。然后实测真实 GitHub HTTPS（目录、封面、包、APK 更新）。
3. **备份本机发行密钥。** 项目方已于 2026-12-18 确认沿用 `D:\童年存档\release-signing\` 下 0.1.11 新建的密钥、密码与证书指纹（**不在仓库里**；applicationId 保持 `com.childhoodsave.app`）。必须完成离线备份并妥善保管，**不要把密钥/密码写进仓库或发布物**。
4. **正式版本号与发布构建。** 当前仍是 `0.1.15-test` 验证版本。签名 release 验证包不是发布附件（仍带 `-test`、未嵌源地址）。真机与真实 GitHub 验收通过后，再定正式 versionName/versionCode，构建正式签名 APK，按 [RELEASE.md](RELEASE.md) 发布。
5. **公开源码前素材审计。** `docs/screenshots/` 含原版/重制历史截图、`games-src/snowcraft-remaster/game/art-ref/` 为用户提供 SVG（再分发权待确认），另有历史重制引用图。按 [ASSET_POLICY.md](ASSET_POLICY.md) 处理（仅保留有分发权资源/私有仓库），并复核仓库历史。
6. **启动器自更新下载实测。** 新 `TaskProgressDialog` 在 `UpdateClient.download` 的接线未跑实际入口；需配置真实 `childhoodLauncherUpdateUrl` 后用同签名新版 APK 回归下载进度/取消/校验失败与覆盖升级。
7. **0.1.13 已完成的复审开放项**：本地导入进度/并发/重试/上限、2x 字体响应式、隐私/许可/关于/帮助内容、GPL-3.0 LICENSE、动效与视觉打磨。**仍开放**：公开前素材审计、真机、GitHub 源与真实下载、启动器自更新实测、正式版本、UI 自动化/CI 未运行。原始 QA 副本已另存在 `D:\童年存档\qa-0.1.11/`、`qa-0.1.12/`、`qa-0.1.13/`。

## 构建与参考文档

先读本页、[VERIFICATION-0.1.15.md](VERIFICATION-0.1.15.md)、[VERIFICATION-0.1.14.md](VERIFICATION-0.1.14.md)、[VERIFICATION-0.1.13.md](VERIFICATION-0.1.13.md)、[AUDIT-0.1.12.md](AUDIT-0.1.12.md)、[VERIFICATION-0.1.11.md](VERIFICATION-0.1.11.md)、[RELEASE.md](RELEASE.md)、[CSGAME-v1.md](CSGAME-v1.md)、[ASSET_POLICY.md](ASSET_POLICY.md) 和 [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md)。旧 HANDOFF_CODEX.md、SnowCraftRemaster.md 和旧安装示例含 E 盘路径与重制版信息，以本页的当前基线为准。0.1.16/0.1.17 验收文档已作废，只作历史留档。

构建前加载 D 盘环境脚本。脚本仍引用旧 E 盘映射。用 subst 检查 S 盘是否指向当前 D 盘工程的上级目录，缺失时才建立映射。S 盘若已指向其他工程，先核对后再处理。

```powershell
. 'D:\童年存档\.toolchain\env.ps1'
subst
# 仅在 S: 尚未映射时运行
subst S: 'D:\童年存档'
Set-Location S:\childhood-save
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug '-PchildhoodVersionCode=16' '-PchildhoodVersionName=0.1.15-test' --offline
```

如缺 Gradle 或 Lint 缓存，先获取工具依赖。正式验收另跑 `:app:assembleRelease`、`:app:lintRelease`，检查 APK 资源及签名。目录清单由 `tools/prepare-catalog.py` 从数据包生成，更新清单由 `tools/prepare-release.py` 从签名 APK 生成，具体参数见发布文档。签名构建前先 `. 'D:\童年存档\release-signing\load-release-env.ps1'`（仅本机）。
