# 0.1.15-test：详情收藏心形统一为底栏矢量图标

> **历史记录**：0.1.15 测试与验收档案。 当前规则与状态见 [INDEX.md](INDEX.md)。


> **当前采用基线（2026-12-19 用户确认）**：0.1.16-test / 0.1.17-test 已作废，回到 0.1.15-test 并继续基于该版开发。
> 源码已恢复 0.1.15 的完整等比封面；0.1.16/17 的产物移到 `dist/void/`，其验收文档只保留为作废记录。
> **GitHub 发布**：本版本已作为正式签名的 **0.1.15（versionCode 16）** 发布到
> <https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.15>；发布构建与 GitHub 实测见
> [VERIFICATION-GITHUB-0.1.15.md](VERIFICATION-GITHUB-0.1.15.md)。

日期：2026-12-19
版本：`0.1.15-test` / versionCode 16（debug 签名）
来源：用户真机反馈「游戏详情右侧的心形看起来有点窄、有点奇怪，没有下面导航按钮里的我的收藏舒服」

## 修改

- 详情页收藏按钮原先用 Unicode 字符 `♡︎ / ♥︎`；现改为与底栏「收藏」完全相同的 24dp 矢量图标：
  `ic_nav_favorites`（未收藏）/ `ic_nav_favorites_filled`（已收藏）。
- 外层改为 48dp 圆形 `Palette.CHIP` 背景按钮，与左侧新的圆形返回按钮对称；保留 Ripple、按压缩放、`selected`、
  `stateDescription`、按状态变化的 `contentDescription`（收藏 SnowCraft / 取消收藏 SnowCraft）与收藏心形轻弹。
- 空收藏页引导文案从「点按 ♡ 收藏」改为「点按心形按钮收藏」。
- 收藏切换不再整页重建（0.1.13 起的原地更新）；本轮仍沿用。

## 验证（Android 15 模拟器）

- 26 项单测通过；`:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过（0 errors / 10 warnings）。
- 详情页截图（未收藏，与底栏图标同形）：[detail-heart.png](screenshots/0.1.15/detail-heart.png)；
  点按后变为实心心形：[detail-heart-filled.png](screenshots/0.1.15/detail-heart-filled.png)。
- uiautomator：未收藏时 126×126 px、`desc=收藏 SnowCraft`、clickable；点按后 `desc=取消收藏 SnowCraft`、`selected=true`；
  再点恢复。底栏「收藏」图标与详情心形同源矢量。
- 详情封面仍为 976×525 px 的完整原图比例（未回退）；返回按钮仍为圆形矢量按钮。

## 产物

| 文件 | 字节数 | SHA-256 |
|---|---:|---|
| `dist/childhood-save-0.1.15-test-debug.apk`（= `childhood-save-launcher-preview-debug.apk`） | 10,091,366 | `5422b5b615f0ee8abae3be168cee366b1a6be1ee564a416a45dcb90c668af87f` |
| `dist/childhood-save-0.1.15-test-release-unsigned.apk` | 8,697,540 | `8c82b7b37879cedd13017093ee335c7e070bc05c5339d1ac44d88c48a9c3e417` |
| `dist/childhood-save-0.1.15-test-release-signed.apk`（验证包，非发布附件） | 8,701,636 | `b0094c4065fa5c6f239d599f2a20a7751eaa6d6eaad927277f368722bc272d49` |

签名 release 验证包为 v2 签名，证书仍为 `673409a9…ed286`，带 `-test` 且无 GitHub 源地址，不是发布附件。
模拟器最终状态：0.1.15-test；SnowCraft 1.0.1 资料包（SWF `c162…304d`）与 Demo 1.0.1 已安装；字体 1.0、动画缩放 1。

## 仍待

用户真机复验 0.1.15 的心形/返回按钮观感；其余待办同 [VERIFICATION-0.1.14.md](VERIFICATION-0.1.14.md)：
真机完整验收、GitHub 源/真实下载与自更新、公开前素材审计、正式版本号。

## 2026-12-19 回退复核（0.1.16/0.1.17 作废后）

- 用户确认 0.1.16/17 的封面裁切实验作废，当前版本回到 **0.1.15-test / versionCode 16**。
- 源码已恢复 `gameCoverView(..., fitAspect = true)`（`FIT_CENTER`，加载后按原图比例设容器高），移除 `heroAspect`/`heroZoom`；
  `DetailScreen` 恢复 `gameCoverView(game, 16f, fitAspect = true)` + 初始 `200 dp` 高。
- 重建 debug 与已采用 0.1.15 APK **逐字节一致**：10,091,366 字节、SHA-256 `5422b5b6…c668af87f`；unsigned release 亦一致
  （`8c82b7b3…a9c3e417`）。26 项单测、lint 0 errors / 10 warnings。
- 模拟器已覆盖安装 0.1.15-test（保留 SnowCraft 1.0.1、Demo 1.0.1 与存档），详情封面 dump 为 **976×525 px**，
  完整等比、无放大/无上下/无左右裁切：见 [detail-cover-reverted.png](screenshots/0.1.15/detail-cover-reverted.png)。
- `dist/childhood-save-launcher-preview-debug.apk` 已指回 0.1.15；0.1.16/17 的 6 个 APK 在 `dist/void/`（勿分发）。
- 0.1.15 后续的小版本号尚未定；重新动工前先在本页记录改动。

## GitHub 正式签名发布（2026-12-19）

- 正式签名包（versionName `0.1.15`、versionCode 16、非 debuggable、v2 签名、证书 `673409a9…ed286`）：
  `dist/childhood-save-0.1.15.apk`，8,701,916 字节，SHA-256 `6d8d807296e9fb24a94d8f59262517a4054acb4f470261d62fddaf16a56f8faf`。
- 已上传到 GitHub Release `v0.1.15`：`childhood-save-0.1.15.apk` 与 `snowcraft-1.0.1.csgame`；
  仓库 `main` 含 `catalog.json` / `launcher.json`，源码提交 `d9e7544`、元数据提交 `45d809e`。
- 模拟器实测正式签名版：在线目录同步后 SnowCraft 显示「下载」，通过 GitHub Release 地址下载安装 1.0.1；
  详情显示已安装 1.0.1、可启动并退出（暂停菜单正常）；关于页显示版本 0.1.15·build 16、源代码、检查更新；
  检查更新返回「当前版本 0.1.15 已是最新版本。」；源代码打开 Chrome。
- 正式签名版真机复测、以及下一版本的真实启动器升级下载仍待做；详见
  [VERIFICATION-GITHUB-0.1.15.md](VERIFICATION-GITHUB-0.1.15.md)。
