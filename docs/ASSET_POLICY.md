# 素材与再分发边界

更新：2026-12-12  
用途：避免把原版游戏素材/第三方组件误公开分发。

## 1. 本地原版素材（不应直接公开）

| 素材 | 位置 | 说明 |
|---|---|---|
| SnowCraft 原版 SWF | `local/snowcraft.swf` | 原版 Flash 游戏，版权归 Nicholson NY |
| SnowCraft Flash 数据包 | `local/snowcraft.csgame` | 含原版 SWF |
| SnowCraft 原版音效 | `local/orig-sounds/`、`local/snowcraft-remaster-audio/` | 13 段 MP3 |
| SnowCraft 原版 Credits 帧 | `games-src/snowcraft-remaster/game/credits/376.png`–`420.png` | 原版 `titles` 画面 |
| Bounce Tales JAR | `local/bounce-tales.jar` | 原版 J2ME 游戏 |
| J2ME-Loader APK | `local/j2me-loader.apk` | 第三方 Apache-2.0 应用 |

## 2. APK 构建输入

- 旧版重制包已从 Android 资源目录移至工作区 `local/snowcraft-remaster-previous-embedded.csgame`，仅供本地留档。
- 自研 Demo 位于 `app/src/debug/assets/`。正式版的游戏库只展示目录资料和用户导入的包。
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
| J2ME-Loader | Apache-2.0 | 仅基线，未集成；`docs/M3.md` |
| AndroidX WebKit | Apache-2.0 | Gradle 依赖 |

保留 `THIRD_PARTY.md` 和 Ruffle 许可文件；发布时不要删除。

## 5. 公开仓库前检查

```text
[ ] 正式 APK 不含嵌入游戏包，仓库历史资源已独立核对
[ ] local/ 是否被 .gitignore 排除
[ ] 原版 SWF/JAR 是否未入库
[ ] 用户提供的 SVG 是否有再分发许可
[ ] THIRD_PARTY.md / Ruffle LICENSE 是否保留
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
