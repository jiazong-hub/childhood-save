# 素材与再分发边界

更新：2026-12-20
用途：避免把原版游戏素材/第三方组件误公开分发。**本文件及同类授权／再分发记录仅留在本地开发侧，供项目内部把关；不得把这些状态措辞复制到玩家可见的启动器、游戏简介、关于或数据包文案。面向玩家的署名与文字遵守 [PLAYER_FACING_COPY.md](PLAYER_FACING_COPY.md)。**

## 1. 本地原版素材（不应直接公开）

| 素材 | 位置 | 说明 |
|---|---|---|
| SnowCraft 原版 SWF | `local/snowcraft.swf` | 原版 Flash 游戏，版权归 Nicholson NY |
| SnowCraft Flash 数据包 | `local/snowcraft.csgame` | 含原版 SWF |
| SnowCraft 原版音效 | `local/orig-sounds/`、`local/snowcraft-remaster-audio/` | 13 段 MP3 |
| 黄金矿工2003经典Flash原件 | `原始游戏数据/gold-miner-2003.swf`（本机工作区） | 用户提供的唯一开发基准；SHA-256 `7671ca6d…c0bc1`；版权归原作者，对外分发须经确认 |
| 黄金矿工本地源、测试包与正式发布附件 | `games-src/gold-miner/`、`local/gold-miner-0.1.0-test*.csgame`、`local/childhood-save-0.1.21-test*-debug.apk`、`dist/gold-miner-1.0.0.csgame`、`dist/gold-miner-cover.png` | 原样包含上述SWF；路径均被忽略。测试包只作历史；dist正式附件随v0.1.21发布，但不入源码库、不进APK |
| SnowCraft 原版 Credits 帧 | `games-src/snowcraft-remaster/game/credits/376.png`–`420.png` | 原版 `titles` 画面 |
| Bounce Tales JAR | `local/bounce-tales.jar` | 原版 J2ME 游戏 |
| J2ME-Loader APK | `local/j2me-loader.apk` | 第三方 Apache-2.0 应用 |

### 北京浮生记历史本地候选记录（已正式发布，以下为发布前留档）

> 当前状态：北京浮生记已正式发布，最新数据为1.0.1（随启动器0.1.20）；本小段保留发布前素材风险与staging记录，不是当前“未发布”状态。源码与正式附件分布见[BEIJING-FUSHENGJI-PORT.md](BEIJING-FUSHENGJI-PORT.md)。

- 参考源码/素材快照：工作区 `.toolchain/refs/beijing-fushengji`（作者 chrisguo 的 v1.2.2 PC 源码，含 `license.txt` GPLv2 文本、`res/`、`sound/`、帮助等），不在公开仓库中。
- 历史发布前记录的候选/staging及图片/音频副本放在工作区 `local/beijing-fushengji-*`（已忽略）；正式发布的数据包与目录见根`catalog.json`。
- 原版 16 个被逻辑引用的 WAV 逐字节进入候选；其余原版未引用 WAV 与旧稿只进候选内只读资料馆，不接入游戏事件。旧玩家 `score.txt` 与损坏榜不随包分发。

## 2. APK 构建输入

- 旧版重制包已从 Android 资源目录移至工作区 `local/snowcraft-remaster-previous-embedded.csgame`，仅供本地留档。
- 自研 Demo 已作为早期开发产物移除（源码、调试数据包、内置目录条目及安装分支均不再存在）。构建不内嵌任何游戏数据包，游戏只来自目录下载或用户本地导入。
- 正式构建会拒绝非调试资源目录内的 `.csgame` 和 `.swf`。验证 APK 时还应查看 ZIP 条目。
- 开源前仍需审查仓库内历史截图、引用图与其他游戏资源的分发权。APK 通过素材检查只覆盖 APK 构建输入。

## 3. 用户提供的角色 SVG

- 来源：`E:\童年存档\原始游戏数据\game_character_8_views`
- 已在游戏内使用：`03_right.svg` 的侧视版本 + 红队配色/镜像 + pose 变体。
- 这批 SVG 的再分发权利由提供者决定；公开仓库前要确认。
- 若公开，建议替换为自制/授权素材，或只保留“如何生成”的脚本与说明。

## 4. 第三方组件

| 组件 | 许可 | 位置/说明 |
|---|---|---|
| Ruffle | MIT / Apache-2.0（见其 NOTICE） | `app/src/main/assets/ruffle/`，`THIRD_PARTY.md` |
| AndroidX WebKit、Core、Annotation、Collection、Lifecycle等运行时组件 | Apache-2.0 | Gradle直接与传递依赖，实际版本见根`THIRD_PARTY.md` |
| Kotlin Standard Library、JetBrains Annotations | Apache-2.0 | release运行时传递依赖，实际版本见根`THIRD_PARTY.md` |
| J2ME-Loader | Apache-2.0 | 仅历史基线，未集成、不随APK或数据包分发；见`docs/M3.md` |

保留根`THIRD_PARTY.md`、APK内`assets/legal/THIRD_PARTY.md`、`LegalContent.kt`摘要及对应许可文件；随APK的软件清单与版本须在每次依赖变化时同次更新。原版游戏内容署名归各数据包manifest，不写入启动器静态软件清单；内部权利风险仍按本文件记录。

## 5. 公开仓库前检查

```text
[ ] 正式 APK 不含嵌入游戏包，仓库历史资源已独立核对
[ ] local/ 是否被 .gitignore 排除
[ ] 原版 SWF/JAR 是否未入库
[ ] 黄金矿工的本源目录是否仍被忽略，QA改字节副本是否仅留在 qa-gold-miner/ 且未进入数据包
[ ] 用户提供的 SVG 是否有再分发许可
[ ] THIRD_PARTY.md / Ruffle LICENSE 是否保留
[ ] 启动器未内置任何具体游戏目录、翻译、封面或专属说明
[ ] 实际运行时直接／传递依赖和Ruffle版本与各份第三方说明一致
[ ] 如果移除素材，重新打包并验证游戏仍可运行（音频回退/占位）
```

## 6. 本地复现所需素材

如果你只是本地开发，保留：

- `local/snowcraft.swf`
- `local/orig-sounds/`
- `local/snowcraft-remaster-audio/`
- `local/snowcraft-remaster-vector.csgame`
- `local/snowcraft-original-assets.zip`
- `local/snowcraft-character-frames.zip`
- `local/bounce-tales.jar`
- `E:\童年存档\原始游戏数据\game_character_8_views`

不要把它们提交到公开仓库。
