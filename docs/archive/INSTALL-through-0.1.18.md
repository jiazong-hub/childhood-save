# 安装与启动

> **历史归档**：这是 2026-12-19 0.1.18 发布时归档的旧文档，内容仅用于追溯，不代表当前状态。当前入口见 [../INDEX.md](../INDEX.md)。


更新：2026-12-12

## 1. 两个文件不是一回事

| 文件 | 是什么 | 能不能直接安装 |
|---|---|---|
| `childhood-save-0.1.0-debug.apk` | 「童年存档」启动器壳 | 能，Android 安装包 |
| `snowcraft-remaster-vector.csgame` | SnowCraft 重制版数据包 | 不能，必须在壳内导入 |

当前架构是“单 APK 壳 + 独立 `.csgame` 数据包”，不是每个游戏一个 APK。

## 2. 安装步骤

1. 安装 `dist/childhood-save-0.1.0-debug.apk`。
2. 打开「童年存档」。
3. 底部进「我的游戏」。
4. 点右上「本地导入」。
5. 选择 `dist/snowcraft-remaster-vector.csgame`。
6. 导入完成后，在「SnowCraft · 重制」卡片点「开始」。

## 3. 旧包优先级

- 安装新 APK **不会覆盖**设备上已安装的 `.csgame`。
- 如果改了游戏但画面没变，先检查游戏详情/包体积，或卸载游戏包后重新导入。
- 彻底清除应用数据：

```powershell
adb shell pm clear com.childhoodsave.app
```

会清 WebView `localStorage` 和已安装包；之后需要重新导入。不要随意在用户真机上执行。

## 4. 当前交付副本

```text
dist/childhood-save-0.1.0-debug.apk
  size   10,201,866
  sha256 00045F055D6677E074F9277F829030038826734F9E28D4F096DF73F0BE35218D

dist/snowcraft-remaster-vector.csgame
  size   997,275
  sha256 A37C01E1B3FFD6626140BA5B21F1CDAA7DCFF933FEA716894540A7A8CD760441
```

## 5. 存档

- SnowCraft 重制版：WebView `localStorage`，键 `snowcraft-save-v1`，保存关卡起点 + BEST。
- 卸载应用会清除；卸载游戏包不清除。
- SnowCraft 原版 Flash：`saves/<gameId>/storage.json`，壳的桥接保存。

## 6. 构建/打包

见 [HANDOFF_CODEX.md](../HANDOFF_CODEX.md)。
注意：AGP 不接受非 ASCII 路径，构建走 `S:\childhood-save`。

## 7. 已知限制

- 当前只有 debug APK，没有 release 签名。
- 只有 Pixel_6 / Android 14 模拟器验收；没有真机。
- 角色动作姿态尚未完成视觉验收（见 [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS-through-0.1.18.md)）。
- 原版 SFX/Credits 帧当前打进了 APK 内置包；公开分发前看 [ASSET_POLICY.md](../ASSET_POLICY.md)。
