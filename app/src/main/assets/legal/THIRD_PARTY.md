# 第三方组件与许可

本页只列随应用分发的通用软件组件。具体游戏的介绍、原版署名、素材与版本历史由各游戏数据包提供。

## 童年存档本身

- 童年存档的源代码与界面以 **GNU General Public License v3.0 (GPL-3.0)** 发布，版权 © 2026 童年的你。
- 完整许可文本见应用内的 GNU GPL v3.0 页及项目仓库根目录 `LICENSE`。
- 本许可不适用于游戏数据包中属于原作者的第三方游戏素材。

## Ruffle（Flash 运行时）

- 版本：`0.9.0-nightly.2026.12.12`（`@ruffle-rs/ruffle` selfhosted 包）
- 许可：MIT 或 Apache-2.0（双许可）
- 随包位置：`assets/ruffle/`
- 用途：Flash（SWF）游戏的兼容运行时。并非所有游戏的运行都使用Ruffle。

## AndroidX

随包运行时组件，均为 Apache License 2.0：

- AndroidX WebKit `1.12.1`：`WebViewAssetLoader`，把应用内资产与游戏目录映射到本地 HTTPS 源。
- AndroidX Core `1.1.0`、Annotation `1.8.1`、Annotation Experimental `1.4.1`、Collection `1.0.0`。
- AndroidX Lifecycle Runtime `2.0.0`、Lifecycle Common `2.0.0`、Arch Core Common `2.0.0`、VersionedParcelable `1.1.0`。

以上是 WebKit 在运行时带入的传递依赖；它们与本项目源码的 GPL-3.0 许可分别适用。

## Kotlin 与 JetBrains

- Kotlin Standard Library `2.2.10`：Apache License 2.0。
- JetBrains Annotations `13.0`：Apache License 2.0（作为 Kotlin 标准库的传递依赖随包）。

## 内嵌原生运行时（Road Rash）

- 引擎库：`libroadrash.so`（`lib/arm64-v8a/`）；原生引擎与游戏数据分离，随启动器 APK 分发。
- 平台依赖：SDL3 `3.4.8`（`libSDL3.so`，zlib 许可）；Android NDK r28 `28.2.13676358` 提供的 LLVM libc++ `libc++_shared.so`（Apache License 2.0 with LLVM Exceptions）。
- 引擎内静态链接：stb v1.26（MIT 或 Public Domain）、FreeType `2.13.3`（FTL）、libjpeg-turbo `3.1.4.1`（IJG / BSD-3-Clause）、Wine Wingdings（LGPL-2.1-or-later）。
- 游戏数据与控件素材由独立 `.csgame` 数据包提供；数据包不包含任何 `.so` 原生库。

## 内嵌原生运行时（Bounce RE）

- 引擎库：`libbounce_android.so`（`lib/arm64-v8a/`），基于 `Xarishark/bounce-re` 提交 `0fddc60`；Bounce RE 源码为 MIT License（Copyright (c) 2026 Zacharias Xenakis）。
- 平台依赖：复用上文 SDL3 `3.4.8`（`libSDL3.so`，zlib 许可）；不依赖 `libc++_shared.so`。
- 原生库静态链接 Rust Standard Library（MIT 或 Apache-2.0）与 Rust crate 依赖；许可清单和全文见 `assets/legal/BOUNCE-RUNTIME-LICENSES.txt`。
- 启动器 APK 与内嵌原生库不包含原版美术、音频、关卡或 JAR；这些游戏资源由独立的 Bounce `.csgame` 数据包随包提供，安装后直接运行。

## 许可证全文

- Apache License 2.0：应用内“Apache License 2.0”页，以及 `assets/legal/APACHE-2.0.txt`。
- Ruffle 的 MIT 许可：应用内“Ruffle MIT License”页，以及 `assets/legal/RUFFLE-MIT.txt`。
- GNU GPL v3.0：应用内“GNU General Public License v3.0”页，以及 `assets/legal/GPL-3.0.txt`。
- 内嵌原生运行时第三方许可：应用内“内嵌原生运行时许可”页，以及 `assets/legal/ROADRASH-RUNTIME-LICENSES.txt`。
- Bounce RE 许可：应用内“Bounce RE 许可”页，以及 `assets/legal/BOUNCE-RUNTIME-LICENSES.txt`。

具体游戏中的原作者名称、游戏素材与作品权利见各自数据包及详情页署名，不列入本软件组件清单。
