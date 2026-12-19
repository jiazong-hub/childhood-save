# 底部导航图标 · 最终方案

- **游戏库**：三条等长、同粗细的实心短条；选中深色填充 `#665A44`，未选中浅色填充 `#B7AA92`。
- **我的游戏 / 收藏 / 设置**：选中实心 `#665A44`，未选中线框 `#746C5C`。
- 第 4 项已由「关于」改为「设置」，图标为齿轮（`ic_nav_settings`）。

## 文件

| 文件 | 用途 |
|---|---|
| `preview.html` / `preview.png` | 最终方案预览（含选中 / 未选中两态） |
| `app-nav-strip.png` | 四个 Tab 选中态实机截图拼接 |
| `.../drawable/ic_nav_library_filled.xml` | 游戏库三条（两种状态共用，仅 tint 不同） |
| `.../drawable/ic_nav_games.xml` / `_filled.xml` | 我的游戏 · 手柄 |
| `.../drawable/ic_nav_favorites.xml` / `_filled.xml` | 收藏 · 心形 |
| `.../drawable/ic_nav_about.xml` / `_filled.xml` | 已废弃（原「关于」信息圈，改为设置齿轮） |
| `.../drawable/ic_nav_settings.xml` / `_filled.xml` | 设置 · 齿轮 |

## 规格

- 24×24dp viewBox；手柄/心形/信息圈线宽 1.8，圆头圆角
- 游戏库短条：宽 4.2、长 13.4、间距 0.8，两态完全一致
- 颜色由 `ImageView.imageTintList` 在代码里设置，图标本身为黑色
- 游戏库未选中色 `#B7AA92` 可在 `Ui.kt` 的 `Palette.NAV_LIGHT` 调整
