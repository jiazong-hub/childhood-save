# 启动器发布构建

> **历史归档**：这是 2026-12-19 0.1.18 发布时归档的旧文档，内容仅用于追溯，不代表当前状态。当前入口见 [../INDEX.md](../INDEX.md)。


正式分发使用 GitHub Releases。源码和 APK 的素材范围见 [素材政策](../ASSET_POLICY.md)。

## 0.1.18 正式发布（2026-12-19，当前版本）

- GitHub Release：<https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.18>；Gitee 镜像：<https://gitee.com/jiazong-hub/childhood-save-mirror>（`master`）。
- 正式签名 APK：`dist/childhood-save-0.1.18.apk`，8,867,984 字节，SHA-256 `96d9f3ebe3ec6d309bb741e52e7f6c0b7e5668813d394e544e1d754855984327`，versionName `0.1.18` / versionCode `19`，非 debuggable，v2，证书 `673409a9…ed286`。
- 附件：`snowcraft-1.0.3.csgame`（797,004 字节，`8129b8d7…0423b9bb`）、`cover.png`（411,762 字节，`a18391e1…6b2917`）；Gitee `files/` 备份同一组与 APK。
- 本版构建参数：`-PchildhoodVersionCode=19 -PchildhoodVersionName=0.1.18`，GitHub/Gitee 源地址与 0.1.15 相同；签名用发行密钥。51 项单测通过，`:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过，lint 0 errors / 10 warnings。
- 清理：GitHub `main` 的 0.1.18-test 提交已移除并恢复到 0.1.15 正式状态 `985f600`，然后提交本正式版 `d46ba0c`；`v0.1.15` Tag/Release 未改，未保留任何测试 Release。发布说明：[RELEASE-NOTES-0.1.18.md](../RELEASE-NOTES-0.1.18.md)；双平台下载与哈希验收：[VERIFICATION-GITHUB-0.1.18.md](../VERIFICATION-GITHUB-0.1.18.md)。

## Gitee 国内镜像（0.1.18 起）

- 仓库：<https://gitee.com/jiazong-hub/childhood-save-mirror>（Public，`master`）；只放 `README.md`、`catalog.json`、`launcher.json`、`files/` 的 APK / `.csgame` / `cover.png`，不放源码或历史包。
- 两个平台的根 `catalog.json` / `launcher.json` **逐字节相同**。Gitee 仓库 URL 形如 `https://gitee.com/jiazong-hub/childhood-save-mirror/raw/master/files/<basename>`；继续保留 GitHub `url` 供旧客户端使用。
- 给清单补镜像：`python tools/prepare-mirror.py`（默认 Gitee raw base 已是本仓库 `files/`，`--base` 可覆盖）。每个 `download` / `coverAsset` 增加 `mirrors.gitee`；不要在 Gitee 上放另一份不同内容。
- 构建时另传 `childhoodGiteeCatalogUrl` 与 `childhoodGiteeLauncherUpdateUrl`（值为本仓库 raw 根的 `catalog.json` / `launcher.json`）。自动顺序 Gitee → GitHub，Gitee 连接超时 4 s、元数据读超时 8 s；手动模式不回退并在连接失败时询问切换。
- 上传时把 `gitee-token.txt` 当口令使用 Gitee HTTPS Git（或 Gitee OpenAPI 写文件）。**令牌只放仓库外**（本机为 `D:\童年存档\.toolchain\gitee-token.txt`），不能写入 `git remote`、脚本、日志或 APK。Gitee Contents API 适合小文件；>1 MB 的 APK/数据包用 `git push` 到 `master`。上传后匿名请求五个 raw 地址，核对字节数和 SHA-256，并确认 `catalog.json`/`launcher.json` 与 GitHub 根文件哈希一致。
- 正式发布新版时，先更新两平台根清单与 `mirrors.gitee` 文件，再创建 GitHub Release 与更新 `launcher.json`；Gitee 的 `launcher.json` 需与新 GitHub 清单一同替换。Gitee 仓库目前还不能代替 GitHub Release 页面。

## 0.1.15 GitHub 正式发布（2026-12-19，历史版本；Release 保留）

- 仓库：<https://github.com/jiazong-hub/childhood-save>（Public，main），Release：<https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.15>。
- 正式签名版：`dist/childhood-save-0.1.15.apk`（Release 资产 `childhood-save-0.1.15.apk`，8,701,916 字节，
  SHA-256 `6d8d807296e9fb24a94d8f59262517a4054acb4f470261d62fddaf16a56f8faf`，versionName 0.1.15 / versionCode 16，
  非 debuggable，v2，证书 `673409a9…ed286`）。数据包附件 `snowcraft-1.0.1.csgame`（796,342 字节，`a4b3be22…c59dec37`）。
- 正式包构建参数：`-PchildhoodVersionCode=16 -PchildhoodVersionName=0.1.15`，
  `-PchildhoodCatalogUrl=https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/catalog.json`，
  `-PchildhoodLauncherUpdateUrl=https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/launcher.json`，
  `-PchildhoodSourceUrl=https://github.com/jiazong-hub/childhood-save`；用发行密钥签名。
- 仓库根 `catalog.json`（SnowCraft 1.0.1 在线条目，无 coverAsset）与 `launcher.json`（v0.1.15 更新清单）由 tools 生成后提交；
  提交 `d9e7544`（初始源码，120 文件）+ `45d809e`（两个 JSON）。
- 实测记录：[VERIFICATION-GITHUB-0.1.15.md](../VERIFICATION-GITHUB-0.1.15.md)。待做：正式签名版真机复测、下一版实际启动器更新下载。
- 补图：`v0.1.15` 另有第三附件 `cover.png`（411,762 字节，`a18391e1…6b2917`），catalog 的 SnowCraft 条目带 `coverAsset`
  （commit `7dee1e5`；raw catalog 2072 字节）。未安装时的目录/详情封面来自该附件并经缓存；安装后使用数据包封面。不改 APK。
- 公开仓库未纳入 `docs/screenshots/`、`games-src/snowcraft-remaster/`、`dist/`、`build/`、签名文件；
  `.github/workflows` 因 gh OAuth 无 workflow scope 未推送。**签名密钥/口令/原版 1.0.0 包绝不上传。**

## 0.1.15-test 当前采用基线（2026-12-19 回退确认）

- 用户确认：**0.1.16-test、0.1.17-test 作废**，继续以 **0.1.15-test / versionCode 16** 为当前版本开发。
- 源码封面逻辑已恢复 0.1.15：`fitAspect` 完整等比显示（模拟器 976×525，无放大/裁切）；`heroAspect`/`heroZoom` 已移除。
  重建 debug SHA-256 与已采用 0.1.15 APK **逐字节一致**：`5422b5b6…c668af87f`（10,091,366 字节）；unsigned release
  `8c82b7b3…a9c3e417`（8,697,540 字节）一致。26 项单测、lint 0 errors / 10 warnings。
- 当前产物仍是 `dist/childhood-save-0.1.15-test-debug.apk`（= `childhood-save-launcher-preview-debug.apk`）、
  `dist/childhood-save-0.1.15-test-release-unsigned.apk`（8,697,540 字节）、
  `dist/childhood-save-0.1.15-test-release-signed.apk`（8,701,636 字节，`b0094c40…bc272d49`，v2，证书 `673409a9…ed286`，非发布附件）。
- **0.1.16-test / 0.1.17-test 的 6 个 APK 已移到 `dist/void/`**（不要分发）；其下两节文档保留为作废记录。
  验证与截图：[VERIFICATION-0.1.15.md](../VERIFICATION-0.1.15.md)。

## 【已作废】0.1.17-test 保持 1.85:1 画幅、顶部对齐轻缩放（2026-12-19）

- [VERIFICATION-0.1.17.md](../VERIFICATION-0.1.17.md)：用户澄清要保留 1.85:1 画幅、只是取景上移；0.1.16 的 2.18:1 被取代。
  详情封面 `heroAspect=1.853f, heroZoom=1.175f`：外层 976×526，内部放大 1.175× 顶部对齐、水平居中，
  实测上留白 11px / 下留白 14px（0.1.15 为 11/88），人物完整。26 项单测、debug/release/lint 通过（0 errors / 10 warnings）。
- Debug `dist/void/childhood-save-0.1.17-test-debug.apk`（10,092,342 字节，SHA-256
  `30c60487a24324adbf7a90b4f8e406745ed9211ec11ce71cc487b75f80109833`）；unsigned release 8,698,084 字节
  （`a27fa620ae526ae8151aed870eb481b8d4ab22600a49b3639b8a172e8bb7071e`）；签名验证包 8,702,180 字节
  （`281560b5778387a9c9cc7142584c17a9ce0b0c64a50e48fa8bade8c310810fe4`，v2，证书 `673409a9…ed286`，非发布附件）。
- 真机复验与 GitHub 源仍待完成。

## 【已作废】0.1.16-test 详情封面裁切均衡（2026-12-19）

- [VERIFICATION-0.1.16.md](../VERIFICATION-0.1.16.md)：详情 hero 封面由「完整等比 976×525」改为「2.18:1 顶部对齐、
  只裁底部留白」976×447；内容 bbox 实测上留白 13px / 下留白 107px → 显示后约 11/10px。人物完整。
- 26 项单测、`:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过（0 errors / 10 warnings）。
- Debug `dist/void/childhood-save-0.1.16-test-debug.apk`（10,091,762 字节，SHA-256
  `aacbb79309702f3c5e85672dbb8f712d88e24f11a6331e38fd7cc383a814852b`）；unsigned release 8,697,764 字节
  （`6f1f92dca94dfe581461230497f46047d2e66c33768f6a18c988da8803199a9f`）；签名验证包 8,701,860 字节
  （`4e3074c98b00abe58d6f48b663ca5b104d8993515bd72cea49bd77a4e59393a7`，v2，证书 `673409a9…ed286`，非发布附件）。
- 真机复验与 GitHub 源仍待完成。

## 0.1.15-test 详情收藏心形统一（2026-12-19，当前采用）

- [VERIFICATION-0.1.15.md](../VERIFICATION-0.1.15.md)：详情页收藏按钮从 Unicode `♡︎/♥︎` 改成底栏同源的
  `ic_nav_favorites` / `ic_nav_favorites_filled` 矢量（24dp）+ 48dp 圆形 CHIP 背景 + Ripple/按压缩放；
  读屏名称与 `selected` 状态保持。
- 26 项单测、`:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过（0 errors / 10 warnings）。
- Debug `dist/childhood-save-0.1.15-test-debug.apk`（10,091,366 字节，SHA-256
  `5422b5b615f0ee8abae3be168cee366b1a6be1ee564a416a45dcb90c668af87f`）；unsigned release 8,697,540 字节
  （`8c82b7b37879cedd13017093ee335c7e070bc05c5339d1ac44d88c48a9c3e417`）；签名验证包 8,701,636 字节
  （`b0094c4065fa5c6f239d599f2a20a7751eaa6d6eaad927277f368722bc272d49`，v2，证书 `673409a9…ed286`，非发布附件）。
- 真机复验与 GitHub 源仍待完成。

## 0.1.14-test 真机反馈修复（2026-12-19，历史）

- [VERIFICATION-0.1.14.md](../VERIFICATION-0.1.14.md)：用户真机反馈 5 项修复 —— 详情封面按原图比例完整显示、
  我的游戏长按多选 + 底部卸载栏（默认只留开始游戏）、设置删除游戏管理段（存储用量改为点我的游戏存储卡，
  使用帮助移到我的游戏）、关于页去重、矢量圆形返回按钮。
- 26 项单测通过；`:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过（0 errors / 10 warnings）。
- Debug：`dist/childhood-save-0.1.14-test-debug.apk`（= `childhood-save-launcher-preview-debug.apk`），
  10,401,720 字节，SHA-256 `f00dd854b6191bcc28af74d402fe23a56e9878aec7f6cdb3b44185bd95dd0b0f`；无 QA 标记/地址。
- 未签名 release：8,697,436 字节，SHA-256 `06a768e2d51dc5123a3ef4e02a0d1f6300dadce005c8d4e1d6788b965b32676b`。
- 签名验证包：8,701,532 字节，SHA-256 `9d41192fc2014cb838cb15a68c18ee02be7e0336c53b0516e4ff34f10ee2ec01`，
  v2，证书 `673409a9…ed286`；仍为 `-test`、无源地址，非发布附件。
- **真实 GitHub 源、正式版本号、真机复测仍待完成**（用户需先复验 0.1.14 的真机观感）。

## 0.1.13-test 内容、导入闭环、自适应与动效（2026-12-18，历史）

- [VERIFICATION-0.1.13.md](../VERIFICATION-0.1.13.md)：**26 项单测**通过（新增 `IntroCatalogTest` 3 项）；
  `:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过（0 errors / 10 warnings）。
- Debug：`dist/childhood-save-0.1.13-test-debug.apk`（= `childhood-save-launcher-preview-debug.apk`），
  10,381,374 字节，SHA-256 `3e0bf8d2112b6bee60cafba30e3cfefc9f7b8b11a7f094861f7c671e473f9aec`；
  资产含自研 Demo、`assets/legal/*`、Ruffle；无原版 SWF/包、无 QA 信任/地址；`CATALOG_URL`/`LAUNCHER_UPDATE_URL`/`SOURCE_URL` 均空。
- 未签名 release（检查用）：8,692,872 字节，SHA-256 `8dd459e5efe1fb604d60a8f6bd02adbc7b9e2005c128bdd2acc074358ffd946d`；
  无 `.csgame`/`.swf`，含 `assets/legal/*`。
- 用已确认发行密钥的签名验证包：8,696,968 字节，SHA-256 `9767156b761a0e9b78ab989c1f7601d972c58ce3d663308264d77c4e5e192da4`、
  v2、证书 `673409a9…ed286`；仍 `-test` 且无源地址，不是发布附件。
- 内容/许可：仓库根 `LICENSE` 为 GPL-3.0；`THIRD_PARTY.md` 已注明本应用 GPL-3.0；`assets/legal/` 含
  GPL-3.0、Apache-2.0、Ruffle MIT、THIRD_PARTY 文本。**新增 Gradle 属性 `childhoodSourceUrl`** 控制关于页「源代码」行
  （空则不显示）；「检查更新」从设置移到关于页，仅在 `childhoodLauncherUpdateUrl` 配置后显示。
- 数据包：新增 `dist/snowcraft-1.0.1.csgame`（= `local/snowcraft-1.0.1.csgame`，`a4b3be22…c59dec37`，SWF 同原版），
  `intro`、`highlights` 等 manifest 新可选字段见 CSGAME-v1.md；原 `snowcraft.csgame` 1.0.0 原样保留。
- **真实 GitHub 源、正式版本号与真机验收仍待完成；GPL 分发时需同时提供对应源代码（公开仓库后满足）。**

## 0.1.12-test 复审修复（2026-12-18，历史）

- [AUDIT-0.1.12.md](../AUDIT-0.1.12.md) 为全量复审报告。23 项单测通过（新增 `ErrorTextTest` 2 项）；
  `:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过（0 errors / 10 warnings）。
- Debug：`dist/childhood-save-0.1.12-test-debug.apk`（= `childhood-save-launcher-preview-debug.apk`），
  10,010,455 字节，SHA-256 `7193485e377d44e2c03072b7f3af169d9d7c385ab4f69a0d3291566ed3098cb9`；
  只含自研 Demo，无 QA 信任/地址，BuildConfig 源地址为空。
- 未签名 release（检查用）：`dist/childhood-save-0.1.12-test-release-unsigned.apk`，8,637,627 字节，
  SHA-256 `2069df2d77dcb76edc89ca1e201c2462923d61cd003478e3fc57052d7bb1a8e4`。
- 用已确认的发行密钥签名的验证包：`dist/childhood-save-0.1.12-test-release-signed.apk`，8,641,723 字节，
  SHA-256 `e7d1294ff759ea747ca3b76d313c328f245e9ad7d38a634e67302641210e547a`，v2 签名，
  证书仍为 `673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`；仍为 `-test`、未配置源地址，
  不是发布附件。
- 修复：我的游戏「开始游戏」裁切（P1）、筛选 chip `selected` 读屏语义、底层异常友好文案、关于页版本号、
  我的游戏副标题。**真实 GitHub 源、正式版本号与真机验收仍待完成**。

## 0.1.11-test 验证记录（2026-12-18）

- `:app:testDebugUnitTest` 21/21 通过；`:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease`
  通过（0 errors / 10 warnings）。明细与逐项实测见 [VERIFICATION-0.1.11.md](../VERIFICATION-0.1.11.md)。
- Debug 预览：`dist/childhood-save-0.1.11-test-debug.apk`（= `childhood-save-launcher-preview-debug.apk`），
  10,258,881 字节，SHA-256 `b432231904a614d28f23cfdc6eda0360af09fc9869308fe622c01eac87c86752`；
  调试证书 SHA-256 `8cfe6e0a…420e3`。仅含自研 `demo.csgame`，无原版 SWF/包，无临时 HTTPS 信任或地址。
- 未签名 release（检查用）：`dist/childhood-save-0.1.11-test-release-unsigned.apk`，8,636,383 字节，
  SHA-256 `ac6caa9491dea42eb70cf3fe7025078b37b2aca7a5c89d614f25c16c9a5c9669`；`.csgame`/`.swf` 条目 0。
- 本机发行签名：已在仓库外新建 `D:\童年存档\release-signing\childhood-release.p12`（PKCS12，RSA 4096，
  别名 `childhood-save`，证书 SHA-256
  `673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`）。密码只在仓库外的
  `load-release-env.ps1`；构建前 dot-source 它设置 `CHILDHOOD_RELEASE_*` 四个变量。**请确认并离线备份；
  若项目方已有既定发行密钥，以既有密钥为准。**
- 用该配置构建的签名验证包 `dist/childhood-save-0.1.11-test-release-signed.apk`（8,640,479 字节，
  SHA-256 `d445f992e318a2170595abf76e7513236cd3c8819973b5f797f18e2495d9541d`）通过
  `apksigner verify --verbose --print-certs`（v2 签名，1 个签名者），不可调试，无嵌入游戏。
  **它仍是 `-test` 版本、未嵌 GitHub 源地址，只是签名配置验证包，不是发布附件。**
- `tools/prepare-release.py` 已用该签名包 + 新证书生成占位 OWNER 的模板（`build/qa/launcher-template.json`）；
  发布前须换成真实 `OWNER/REPO`、tag、附件文件名。**GitHub 仓库/凭据/正式源地址、正式版本号、真机验收仍待完成**；
  当前没有可公开发布的 APK/清单。

## 本地构建

先加载工作区 `.toolchain/env.ps1`，再进入 ASCII 映射路径 `S:\childhood-save`，执行：

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleRelease
```

正式发布时以 Gradle 参数传入递增的 `childhoodVersionCode`、展示版本 `childhoodVersionName`、`childhoodCatalogUrl`、`childhoodLauncherUpdateUrl`、`childhoodGiteeCatalogUrl`、`childhoodGiteeLauncherUpdateUrl` 和 `childhoodSourceUrl`。HTTPS 清单字段见 [开发状态](DEVELOPMENT_STATUS-through-0.1.18.md)。

签名读取环境变量 `CHILDHOOD_RELEASE_KEYSTORE`、`CHILDHOOD_RELEASE_STORE_PASSWORD`、`CHILDHOOD_RELEASE_KEY_ALIAS` 和 `CHILDHOOD_RELEASE_KEY_PASSWORD`。四项齐备时生成已签名的发布 APK。未配置时生成未签名构建，仅供检查。保存正式密钥的离线备份，后续 GitHub 发行版沿用该密钥。

## 分发前验证

1. 用 SDK 构建工具的 `apksigner verify --verbose --print-certs` 检查 APK，记录签名证书 SHA-256 和 APK 文件 SHA-256。
2. 查看 APK ZIP 条目。运行时和目录资料可以嵌入，原版游戏由使用者本地导入。
3. 在测试设备验证首次安装、原版包导入、离线游玩、设置和退出，以及同签名 APK 的覆盖升级。测试升级前后的游戏、收藏与存档。
4. 用实际 HTTPS 目录测试缓存、下载失败与重试、包校验和版本更新。实际发布地址由项目方确定。上传 APK 与对应的版本说明后，更新静态清单。

## 从签名 APK 生成更新清单

使用 SDK 构建工具和 Python 3.11 或以上版本。将 APK 按发布附件的最终文件名放好，再运行：

```powershell
python tools/prepare-release.py dist/childhood-save.apk --repo OWNER/REPO --tag v1.0.0 --certificate RELEASE_CERT_SHA256 --out dist/launcher.json
```

`RELEASE_CERT_SHA256` 填发行证书指纹。工具读取 APK 的版本、字节数及文件摘要，并验证签名归属、调试标志和嵌入游戏条目。它只生成本地清单。GitHub 附件文件名和标签需与生成的下载地址一致。

## 当前验证记录

- `:app:testDebugUnitTest`、`:app:assembleDebug`、`:app:assembleRelease` 和正式构建 Lint 检查通过。
- 检查 APK ZIP 条目，未签名正式构建包含 Ruffle 和目录，游戏包和 SWF 条目为零。debug 构建只含自研 Demo 数据包。
- 用 Android 默认测试签名生成版本号 2 的正式构建，通过 `apksigner verify`。在 Android 14 模拟器覆盖版本号 1 后，已导入的原版 SnowCraft 仍在游戏库，并能打开游戏画面。此样本仅用于签名配置和升级验证。

- 设置支持通过 Android 文件选择器备份及恢复 Flash 本地存档，覆盖已有存档前会确认。模拟器已验证恢复测试备份后再次导出得到相同内容，以及无存档时在打开选择器前提示。备份范围为启动器管理的 Flash 存档。14 项单测通过。

## 启动器更新清单

```json
{
  "launcher": {
    "versionCode": 2,
    "versionName": "0.2.0",
    "releaseUrl": "https://github.com/OWNER/REPO/releases/tag/v0.2.0",
    "download": {
      "url": "https://github.com/OWNER/REPO/releases/download/v0.2.0/childhood-save.apk",
      "bytes": 10000000,
      "sha256": "<替换为实际 APK 的 64 位十六进制 SHA-256>"
    }
  }
}
```

填入实际文件大小与摘要。应用检查附件与发布页属于同一 GitHub 仓库，下载后检查应用标识、版本和签名。Android 安装权限由用户授权并由系统确认安装。省略 `download` 时只打开发布页。

已通过清单校验单测和正式构建。在 Android 14 模拟器将本地测试 APK 放入更新缓存后，验证了版本不匹配被拒绝、同测试证书的 APK 通过校验、首次授权安装、系统确认覆盖安装、版本号 3 升到 4，以及已导入 SnowCraft 在升级后保留。本地测试从更新缓存开始，正式 GitHub HTTPS 请求和下载仍待联调。

目录游戏条目可提供 `coverAsset`，字段为 HTTPS `url`、`bytes` 和 `sha256`，每张封面最大 2 MiB。封面按需下载并校验，再写入设备缓存。用户已导入游戏时优先展示包内封面。Android 14 模拟器已验证在飞行模式且关闭 Wi-Fi 时，未安装的测试条目可以显示预置缓存封面。

### 本地 HTTPS 下载联调

使用 Android 14 模拟器与临时 HTTPS 源，用自研 Web 测试包实际验证了目录刷新、封面下载、首次安装和启动。错误 SHA-256 的升级包被拒绝，旧版仍可启动。修正摘要后成功升级。非法目录版本被拒绝，上一份有效缓存保留。测试完成后移除临时信任资源及地址，重建并检查调试与正式 APK。

本地发布工具已验证可从测试签名的正式 APK 生成版本、字节数和 SHA-256 一致的清单，未签名 APK 和证书不匹配的 APK 会被拒绝。

设置的存储用量已支持清理目录封面。模拟器已验证通过设置操作清理测试封面后，独立存档文件保持原值，已导入 SnowCraft 的 SWF 哈希仍等于原版。

配置目录源后，首次启动会在后台同步，游戏库也有直接刷新入口。临时 HTTPS 联调已分别确认首次启动和界面手动刷新发出请求，应用收到目录并显示新增条目。刷新硬失败时继续使用现有本地目录与缓存。

### Android 15 屏幕适配回归

Pixel 6 Android 15/API 35 模拟器使用测试 APK `0.1.6-test`。在手势导航、三键导航、模拟双开孔以及 1.25 倍字体下核对标题和底栏边界，游戏库和设置均可操作。搜索时键盘出现会临时收起底栏，关闭键盘后底栏恢复。另通过系统文件选择器导入已验收的原版 SnowCraft 并启动，安装后 SWF 的 SHA-256 与验收基线一致。用户实际手机仍待复测。

Android 15 模拟器断网验证两份 Web 测试游戏通过各自的本地 HTTPS 源读取相对脚本。游戏 A 写入的 localStorage 未被游戏 B 读到，A 重开后读回原值。缺失资源返回本地 404。原版 SnowCraft 通过更新宿主重新启动通过。早期 `file://` Web 存储没有自动迁移，当前已验收的 SnowCraft 不使用该存储。

Android 15 模拟器使用本地同签名 APK 复测安装权限流程。打开系统设置后强制重建 Launcher Activity，在模拟器设置测试授权并返回，系统安装器成功打开。确认后从版本号 9 更新到 10。测试授权已清除。

### 从数据包生成目录

用 Python 3.11 或以上版本运行 `python tools/prepare-catalog.py 路径.csgame`，可生成一条目录清单。它从包内读取名称、资料和版本。具备公开分发权时，可选用 `--download-url` 和 `--cover-url` 指定已托管的附件地址。工具自动填写原包和包内封面的字节数与 SHA-256。它只输出 JSON，封面地址应指向与包内封面完全相同的文件。

已用验收基准 SnowCraft 核对生成结果。省略地址时只生成目录资料。本地验证不涉及公开分发游戏内容。
