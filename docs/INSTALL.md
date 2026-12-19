# 安装与启动

最后更新：2026-12-19
当前正式版：**0.1.18 / versionCode 19**

## 1. 两个文件不是一回事

| 文件 | 是什么 | 怎么用 |
|---|---|---|
| `childhood-save-0.1.18.apk` | 「童年存档」启动器 | 在 Android 上安装为应用 |
| `snowcraft-1.0.3.csgame` | SnowCraft 游戏数据包 | 不能直接安装，在启动器里下载或导入 |

架构是「一个启动器 APK + 独立 `.csgame` 数据包」，不是每个游戏一个 APK。启动器不预装游戏。

## 2. 安装启动器

1. 从 [GitHub Release v0.1.18](https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.18) 或 [Gitee 镜像](https://gitee.com/jiazong-hub/childhood-save-mirror) 下载 `childhood-save-0.1.18.apk`。
2. 在 Android 上允许浏览器/文件管理器安装未知来源应用，然后安装并打开「童年存档」。
3. 已有 0.1.15 或其他正式签名旧版时，可直接覆盖升级并保留数据；调试签名包与正式签名包不能互相覆盖，切换前备份需要保留的存档，卸载可能清除应用数据。

APK 校验值见 [RELEASE-NOTES-0.1.18.md](RELEASE-NOTES-0.1.18.md)。

## 3. 安装 SnowCraft

任选一种：

- **在线下载**：在启动器「游戏库」刷新目录后打开 SnowCraft，点「下载」。下载地址优先按设置使用 Gitee 或 GitHub，下载后校验大小与 SHA-256。
- **本地导入**：先把 `snowcraft-1.0.3.csgame` 放到手机可通过系统文件选择器访问的位置，再在「游戏库 → SnowCraft → 本地导入」或「我的游戏 → 本地导入（打开的文件夹图标）」选择它。文件会先校验再安装。
- 安装完成后，在「我的游戏」点「开始游戏」。安装后的游戏可离线运行。

## 4. 升级与数据

- 安装新 APK 不会覆盖已安装的 `.csgame` 数据包。
- 目录中有新版数据包时，在游戏详情里检查/更新；本地包可重新导入。
- 卸载游戏包默认保留 `saves/<gameId>` 与收藏；卸载启动器或执行 `pm clear` 会清掉应用数据，请先确认是否需要备份。
- 不要对用户真机随意执行清除应用数据或卸载；这些操作会丢失本地存档、已安装包与设置。
- Flash 存档由启动器管理；不同游戏的存档按 `gameId` 分开。

## 5. 调试与构建

- 普通用户只装正式 APK 即可，不需要构建。
- 开发者构建命令与环境见 [README](../README.md)；正式签名与发布见 [RELEASE.md](RELEASE.md)。
- Debug 包只用于本地调试，可能包含自研 Demo；不要分发给普通用户，也不要把调试签名与正式签名混装。
