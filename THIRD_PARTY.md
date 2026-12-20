# 第三方组件与许可

## 童年存档本身

- 童年存档的源代码与界面以 **GNU General Public License v3.0 (GPL-3.0)** 发布，版权 © 2026 童年的你。
- 完整许可文本：仓库根目录 `LICENSE`；应用内 `版权与开源许可` 页面也可查看。
- 本许可不适用于游戏数据包中属于原作者的第三方游戏素材。


## Ruffle（Flash 运行时）

- 版本：`0.9.0-nightly.2026.12.12`（`@ruffle-rs/ruffle` selfhosted 包）
- 许可：MIT 或 Apache-2.0（双许可）
- 位置：`app/src/main/assets/ruffle/`
  - `ruffle.js`
  - `ruffle_web_bg.ASQHSTSI.wasm`（SIMD 版本）
  - `LICENSE_MIT`、`LICENSE_APACHE`
- 官网：https://ruffle.rs

## AndroidX WebKit

- 版本：`1.12.1`
- 许可：Apache License 2.0
- 用途：`WebViewAssetLoader`，把 APK 内资产和游戏目录映射到本地 https 源。

## FFDec / JPEXS Free Flash Decompiler

- 版本：`26.6.0`（仅作为本地分析工具使用，不随 APK 分发）
- 许可：GPLv3
- 用途：提取/检查 SWF、导出帧、去除测试用 Protect 标签。

## SnowCraft 原版内容

- SnowCraft © Nicholson NY / iconnicholson。
- 原版 SWF 不进入本仓库，也不随 APK 发布；仅由使用者在本地导入自己的数据包。
- 仓库内只包含启动器代码和第三方运行时。

## 北京浮生记原版内容（本地候选，未发布）

- 参考来源：[chrisguo/beijing_fushengji](https://github.com/chrisguo/beijing_fushengji)，作者郭祥昊／Guoly；本地快照提交 `c57351d`。
- 原仓库 `license.txt` 为 GNU GPL v2 文本，源码另有历史 `All rights reserved` 头与若干第三方界面辅助类的各自声明；原图、音、文字无逐项授权清单。
- 本地候选只作技术验证，公开分发/上架前须确认许可兼容与全部素材权利。候选包内原样附带 `game/licenses/LICENSE-GPL-2.0.txt` 与 `PORT-NOTICE.md`；不得把该候选误称为原作者官方 Android 版。
