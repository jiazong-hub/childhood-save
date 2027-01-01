# 第三方组件与许可

本页上半部分是随APK分发的通用软件清单，应与应用内同名说明及实际依赖一致；下半部分是仅在开发侧保留的原版内容记录，不进入启动器。

## 随APK分发的第三方软件

### Ruffle（Flash 运行时）

- 版本：`0.9.0-nightly.2026.12.12`（`@ruffle-rs/ruffle` selfhosted 包）
- 许可：MIT 或 Apache-2.0（双许可）
- 位置：`app/src/main/assets/ruffle/`
  - `ruffle.js`
  - `ruffle_web_bg.ASQHSTSI.wasm`（SIMD 版本）
  - `LICENSE_MIT`、`LICENSE_APACHE`
- 用途：Flash（SWF）游戏的兼容运行时。并非所有游戏都使用Ruffle。

### AndroidX

以下均为 Apache License 2.0，版本以release运行时依赖树为准：

- AndroidX WebKit `1.12.1`：直接依赖，`WebViewAssetLoader`将APK资产和游戏目录映射到本地HTTPS源。
- AndroidX Core `1.1.0`、Annotation `1.8.1`、Annotation Experimental `1.4.1`、Collection `1.0.0`、Lifecycle Runtime `2.0.0`、Lifecycle Common `2.0.0`、Arch Core Common `2.0.0`、VersionedParcelable `1.1.0`：WebKit带入的运行时传递依赖。

### Kotlin 与 JetBrains

- Kotlin Standard Library `2.2.10`：Apache License 2.0，随release运行时打包。
- JetBrains Annotations `13.0`：Apache License 2.0，Kotlin标准库的传递依赖。

### 内嵌 Road Rash 原生运行时

- 位置：`app/src/main/jniLibs/arm64-v8a/libroadrash.so`（Road Rash 原生移植引擎；构建与更新流程见内部开发记录，不随公开仓库分发）；`libSDL3.so` 与 SDLActivity 类由 `app/libs/SDL3-3.4.8.aar` 提供；`libc++_shared.so` 来自 Android NDK `28.2.13676358`。
- SDL3 `3.4.8`：zlib 许可。
- LLVM libc++：Apache License 2.0 with LLVM Exceptions；完整 LLVM NOTICE 随许可文本一并分发。
- `libroadrash.so` 静态链接：stb v1.26（MIT 或 Public Domain）、FreeType `2.13.3`（FTL）、libjpeg-turbo `3.1.4.1`（IJG / BSD-3-Clause）、Wine Wingdings（LGPL-2.1-or-later）。Wine Wingdings 的字体源文件位于 Road Rash 移植仓库的 `third_party/wine-fonts/`。
- Android 构建不启用 `RR_NET_TRANSPORT`，因此 libdatachannel、libjuice、usrsctp、plog、OpenSSL 不随启动器分发。
- 许可全文：`app/src/main/assets/legal/ROADRASH-RUNTIME-LICENSES.txt`，以及应用内“内嵌原生运行时许可”页。

### 内嵌 Bounce RE 原生运行时

- 位置：`app/src/main/jniLibs/arm64-v8a/libbounce_android.so`（Bounce RE 原生移植引擎，基于 [Xarishark/bounce-re](https://github.com/Xarishark/bounce-re) 提交 `0fddc60`；本仓库使用的提交为本地开发分支）；SDL3 与 `libSDL3.so` 复用上文的 SDL3 `3.4.8` / `SDL3-3.4.8.aar`，不新增平台运行库。
- Bounce RE 源码：MIT License，Copyright (c) 2026 Zacharias Xenakis。原生库静态链接 Rust Standard Library（MIT 或 Apache-2.0，Copyright 各 Rust 贡献者）及 Rust crate 依赖（Cargo.lock 锁定版本的 MIT / Apache-2.0 / BSD / zlib / Unicode 等许可）。
- 游戏数据与 JAR：Bounce RE 本身不含任何原版资源；玩家在首次游玩时用系统文件选择器导入自己的 `Bounce.jar`，文件只保存在应用私有存储 `files/saves/<gameId>/`，不随 APK 或 `.csgame` 外壳分发。
- 许可全文与 Rust 依赖清单：`app/src/main/assets/legal/BOUNCE-RUNTIME-LICENSES.txt`，以及应用内“Bounce RE 许可”页。

### 许可文本位置

- Apache License 2.0：`app/src/main/assets/legal/APACHE-2.0.txt`，APK内同路径及Ruffle的`LICENSE_APACHE`。
- Ruffle MIT：`app/src/main/assets/legal/RUFFLE-MIT.txt`及`assets/ruffle/LICENSE_MIT`。
- 项目GPL-3.0：`LICENSE`及`app/src/main/assets/legal/GPL-3.0.txt`。
- 内嵌原生运行时第三方许可：`app/src/main/assets/legal/ROADRASH-RUNTIME-LICENSES.txt`（包含 SDL3、LLVM libc++、stb、FreeType、libjpeg-turbo、Wine Wingdings 的完整许可文本）。
- Bounce RE 运行时许可：`app/src/main/assets/legal/BOUNCE-RUNTIME-LICENSES.txt`（Bounce RE MIT、Rust Standard Library 版权声明、Rust crate 许可文本、SDL3 zlib 文本）。

## 开发与测试工具（不随APK分发）

- FFDec / JPEXS Free Flash Decompiler `26.6.0`：GPLv3；仅本地静态分析SWF，不进入APK或游戏数据包。
- JUnit `4.13.2`：EPL 1.0；仅JVM单元测试使用。
- org.json `20231013`：Public Domain；仅JVM单元测试使用。

## 仅在开发侧保留的原版内容记录

以下不是本项目自研软件，也不是随APK分发的第三方开源库。玩家可见署名只写客观事实，授权风险只在内部文档记录。

### SnowCraft 原版内容

- SnowCraft © Nicholson NY / iconnicholson。
- 原版SWF、素材与数据包版权归原作者；不进入源码仓库或启动器APK，由官方数据包独立发布。
- 原版素材权利记录以[ASSET_POLICY.md](docs/ASSET_POLICY.md)及相关移植记录为准。

### 北京浮生记原版内容

- 原作者郭祥昊／Guoly；参考公开历史源码[chrisguo/beijing_fushengji](https://github.com/chrisguo/beijing_fushengji)，本地快照提交`c57351d`。
- 原仓库`license.txt`为GNU GPL v2文本，源码另有历史`All rights reserved`头及若干第三方界面辅助类声明；原图、音、文字无逐项授权清单。风险只在内部跟踪，不能写成玩家可见授权状态。
- 由童年存档制作独立`web-js`竖屏移植；已发布1.0.0及后续资料修订版本。最终游戏数据包不附带开发授权附件；不得把它误称为原作者官方 Android 版。
