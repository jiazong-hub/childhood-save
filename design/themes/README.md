# 主题系统 · 5 套莫兰迪配色

默认暖米白；在「设置 → 主题」中切换，选择持久化。主题只作用于启动器 UI，游戏画面保持原版。

## 色板

| Token | 暖米白 | 鼠尾草绿 | 雾霾蓝 | 藕荷 | 石墨 |
|---|---|---|---|---|---|
| background | `#F7F4EC` | `#F1F4ED` | `#F1F3F5` | `#F4F1F2` | `#2E3033` |
| card | `#E9DFCA` | `#DDE5D6` | `#DCE3E9` | `#E6DEE2` | `#3A3D41` |
| primary | `#665A44` | `#5C6E55` | `#566875` | `#6F5F68` | `#C7A97F` |
| onPrimary | `#FFFFFF` | `#FFFFFF` | `#FFFFFF` | `#FFFFFF` | `#2B241C` |
| text | `#443B2C` | `#3B4337` | `#38414A` | `#443C41` | `#E9E5DE` |
| textSecondary | `#665F50` | `#5B6551` | `#58636C` | `#665B62` | `#B6A99A` |
| chip | `#ECE6D9` | `#E4E9DE` | `#E3E9EE` | `#ECE5E9` | `#3F4246` |
| divider | `#E2DACB` | `#DBE3D5` | `#DCE3E9` | `#E4DBE0` | `#474A4E` |
| success | `#5F7057` | `#55654D` | `#54655C` | `#56674F` | `#9DB38C` |
| navIdle | `#B7AA92` | `#A9B39F` | `#A6B0B8` | `#B9AAB3` | `#6F6C66` |

石墨采用「深炭灰 + 暖铜褐」点缀，避免灰绿。

## 文件

- `preview.html` / `preview.png`：5 套色板效果图
- `logo-contrast.png`：Logo 在石墨 / 暖米白背景上的对比图（待确认）
- 代码：`app/src/main/java/com/childhoodsave/app/theme/ThemePalette.kt`

## 实现要点

- `ThemePalette` 数据类 + `Themes.ALL` 5 套预设
- `ThemeManager` 用 SharedPreferences 持久化，默认 `warm`
- 切换后 `recreate()`，当前 Tab 通过 `onSaveInstanceState` 保留
- 深色主题：状态栏/导航栏图标反色；对话框使用自定义 `showThemedDialog`，不依赖系统浅色样式
- 游戏画面不套主题；游戏内暂停菜单跟随主题
