# 0.1.15 GitHub 正式发布验收

> **历史记录**：0.1.15 正式发布验收档案。 当前规则与状态见 [INDEX.md](INDEX.md)。


日期：2026-12-19
仓库：<https://github.com/jiazong-hub/childhood-save>（Public，`main`）
Release：<https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.15>
关联：[VERIFICATION-0.1.15.md](VERIFICATION-0.1.15.md)（0.1.15 功能验收，含 0.1.16/0.1.17 作废记录）

## 1. 发布构建

- 构建命令使用 `childhoodVersionName=0.1.15`、`childhoodVersionCode=16`，正式发行密钥签名；
  `childhoodCatalogUrl / childhoodLauncherUpdateUrl / childhoodSourceUrl` 三项均写入 GitHub 地址。
- `dist/childhood-save-0.1.15.apk`：**8,701,916 字节**，SHA-256
  `6d8d807296e9fb24a94d8f59262517a4054acb4f470261d62fddaf16a56f8faf`；
  `versionName=0.1.15`、`versionCode=16`、非 debuggable；`apksigner` 验证 v2 通过；
  签名证书 `673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`。
- 该构建嵌入了 `SOURCE_URL=https://github.com/jiazong-hub/childhood-save`、
  `CATALOG_URL=https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/catalog.json`、
  `LAUNCHER_UPDATE_URL=https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/launcher.json`。
- 26 项单测通过；`:app:assembleRelease`、`:app:lintRelease` 通过（0 errors / 10 warnings）。
- 初始发布附件两个：`childhood-save-0.1.15.apk`（本地副本 `dist/childhood-save-0.1.15.apk`）与
  `snowcraft-1.0.1.csgame`（796,342 字节，SHA-256 `a4b3be226db7d84b80fb4d7045bf9d2be7af178247cb7e8bdda69dd0c59dec37`）；
  之后为在线目录补图新增第三个附件 `cover.png`（见 §5）。
  没有上传签名密钥、口令、证书私钥、原版游戏素材、`dist/` 里的其他文件、截图或重制目录。

## 2. GitHub 内容

- 首次提交 `d9e7544`「Initial commit: 童年存档 0.1.15 (GPL-3.0)」：120 个文件（源码、文档、tools、design、自研 Demo 等）。
  公开仓库不包含 `docs/screenshots/`、`games-src/snowcraft-remaster/`、`dist/`、`build/`、`local.properties`、签名文件。
  `.github/workflows/build.yml` 因 gh OAuth 默认无 `workflow` scope 未推入（本地保留，未来重新授权后可补）。
- 第二次提交 `45d809e`「Add GitHub release metadata for v0.1.15」：仓库根新增 `catalog.json`、`launcher.json`。
  两个 raw 地址返回 HTTP 200：
  `https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/catalog.json`（1831 字节）、
  `.../launcher.json`（409 字节，Git 存储后换行为 LF；内容一致）。
- `launcher.json`（由 `tools/prepare-release.py` 生成并校验）：
  - `versionCode=16`、`versionName=0.1.15`；
  - `releaseUrl=https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.15`；
  - `download.url=https://github.com/jiazong-hub/childhood-save/releases/download/v0.1.15/childhood-save-0.1.15.apk`，
    `bytes=8701916`、`sha256=6d8d…8faf`。
- `catalog.json`（由 `tools/prepare-catalog.py` 生成）：`schema=1`，一条 `snowcraft`（1.0.1 / versionCode 10001）
  `download.url=.../releases/download/v0.1.15/snowcraft-1.0.1.csgame`、`bytes=796342`、`sha256=a4b3…c37`；
  初始漏了 `coverAsset`（这是未安装时显示占位 `S` 的原因），2026-12-19 已补上（见 §5）。
- GitHub Release `v0.1.15`：各资产的大小与 GitHub 报告的 `sha256` 摘要一致（见上）。

## 3. 实测（模拟器：Pixel_6 AVD，Android 15 / API 35）

先卸载调试签名版 0.1.15-test（签名不同不能覆盖），清空数据后安装正式签名 APK：

1. **启动与目录**：启动后显示内置目录；首次同步/手动「刷新目录」后出现 SnowCraft 的「下载」按钮。
   （模拟器移动网络慢，目录获取需要十几秒；刷新成功后在线条目并入。）
2. **从 GitHub 下载数据包**：点「下载」→「下载 SnowCraft」进度框；第一次直连模拟器移动网络到 16% 后
   读取超时，界面显示「下载失败／网络连接超时，请检查网络后重试」+ 重试/取消（错误处理正常）。
   给模拟器设置宿主代理（测试用 `http_proxy=10.0.2.2:7897`，随后已清除）后点「重试」，数秒内下载完成、
   校验并进入安装；游戏库变为「已安装 · 离线可玩」、按钮「开始游戏」。经过 GitHub Release 重定向的
   `snowcraft-1.0.1.csgame` 下载/校验/安装链路已实测。
3. **详情与启动**：SnowCraft 详情显示「已安装版本 1.0.1」、简介与看点；「开始游戏」进入 `GameActivity`，
   返回键出现统一暂停菜单（继续游戏/重新开始/退出游戏），退出回到 `MainActivity`。
4. **关于页**：显示「版本 0.1.15 · build 16」、新出现的「源代码」与「检查更新 当前版本 0.1.15」入口。
   点「源代码」打开 Chrome（首次启动页）；返回 App 正常。
5. **检查更新**：第一次请求 raw.githubusercontent.com 抛出 `网络连接超时`（模拟器网络慢），「检查失败」弹窗
   提供重试；点「重试」成功返回「检查更新／当前版本 0.1.15 已是最新版本。」。
6. **收尾**：清除测试代理，回到游戏库；正式版 0.1.15 与已从 GitHub 安装的 SnowCraft 1.0.1 保持可用；
   字体 1.0、动画缩放 1。截图在本地 `docs/screenshots/0.1.15/`（公开仓库排除截图），
   例如 `github-library-installed.png`、`github-detail-1.0.1.png`、`about-github-entries.png`、
   `check-update-up-to-date.png`、`github-download-progress.png`、`official-final-library.png`。

## 4. 待验证 / 说明

- **正式签名版真机复测**未做：真机已验收的是 0.1.15-test 调试包与 1.0.1 数据包；正式版在模拟器验证。
  真机上需先卸载调试包再装正式签名版（会清应用数据）。
- **真实启动器升级下载**（`versionCode` 从 16 升到 17 的实际 GitHub 覆盖升级）未实测：当前只有 v0.1.15
  一个 Release，因此「检查更新」只验证到已是最新版本 + 本地 `launcher.json` 解析。下一版可用同流程验证。
- 模拟器网络对 GitHub 较慢，目录/检查更新有首次超时后重试成功的记录；是网络环境所致，应用显示了正确错误与重试。
- 公开仓库时未包含 `docs/screenshots/` 与 `games-src/snowcraft-remaster/`；相关文档链接在本仓库内不可用。
- TalkBack 按项目决定不测试；GitHub Actions workflow 尚未推送（需额外 `workflow` scope）。

## 5. 在线目录封面补图（2026-12-19）

**问题**：未安装 SnowCraft 时，游戏库和详情页只显示占位 `S`。原因是发布时 `catalog.json` 没有 `coverAsset`；
按产品分工，在线目录应带封面+介绍+下载信息，安装后的数据包则带自己的 manifest 与 `cover.png` 供离线显示。

- 从已公开的 `snowcraft-1.0.1.csgame` 内提取 `cover.png`（与包内/原图逐字节相同）：
  **411,762 字节，SHA-256 `a18391e130958adc0f2ca65ec2bec38af44ecd954fff0c01524f2977561b2917`**；
  作为 `v0.1.15` 的第三个 Release 附件 `cover.png` 上传（未改动原有两个附件）。
- 用 `tools/prepare-catalog.py … --cover-url https://github.com/jiazong-hub/childhood-save/releases/download/v0.1.15/cover.png`
  重新生成 `catalog.json`，SnowCraft 条目新增 `coverAsset {url, bytes=411762, sha256=a183…2917}`；
  提交 `7dee1e5`「Add SnowCraft catalog coverAsset for v0.1.15」推送 main。当前 raw catalog 为 2072 字节。
- 这一步不改 APK、不改 versionName/versionCode；0.1.15 早已支持在线目录 `coverAsset`，远程刷新目录即可生效。

**模拟器实测（0.1.15 正式签名 APK，测试用宿主代理后已清除）**：

1. `pm clear` 后启动，在线目录自动同步成功：未安装的 SnowCraft 列表行显示真实封面（占位 `S` 消失），
   按钮为「下载」；见 `v20-02-uninstalled-cover.png`。
2. 进入未安装详情页：封面同样显示，统计项「未安装 / 下载大小 777.7 KB」，下方简介/看点正常；
   见 `v20-03-uninstalled-detail-cover.png`。
3. 开启飞行模式后重启应用（在线目录 + 目录封面都来自本机缓存）：未安装条目仍显示封面与「下载」；
   见 `v20-04-offline-cached-cover.png`。
4. 关闭飞行模式后点「下载」：从 GitHub Release 下载/校验/安装 1.0.1 成功，游戏库变为「已安装 · 离线可玩」，
   详情显示「已安装版本 1.0.1」且封面沿用包内 `cover.png`；见 `v20-05…`、`v20-06…`。
5. 收尾清掉测试代理并重启：游戏库仍正常（SnowCraft 1.0.1 已安装，封面缓存与安装状态保持）；
   `v20-07-final-offline-state.png`。截图存本地 `docs/screenshots/0.1.15/`（公开仓库排除截图）。
