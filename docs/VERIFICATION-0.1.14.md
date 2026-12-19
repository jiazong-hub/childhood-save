# 0.1.14-test 真机反馈修复：封面、长按多选卸载、设置精简、关于去重、返回按钮

> **历史记录**：0.1.14 阶段验证档案。 当前规则与状态见 [INDEX.md](INDEX.md)。


日期：2026-12-19
版本：`0.1.14-test` / versionCode 15（debug 签名）
设备验证：Pixel_6 AVD Android 15 / API 35 模拟器（未接真机；本轮问题来自用户真机 0.1.13-test 截图）
上一版：[VERIFICATION-0.1.13.md](VERIFICATION-0.1.13.md)

## 1. 构建结果

| 项 | 结果 |
|---|---|
| `:app:testDebugUnitTest` | **26/26 通过**（无新增业务逻辑改动，未增单测） |
| `:app:assembleDebug` | 10,401,720 字节；SHA-256 `f00dd854b6191bcc28af74d402fe23a56e9878aec7f6cdb3b44185bd95dd0b0f` |
| `:app:assembleRelease`（无签名） | 8,697,436 字节；SHA-256 `06a768e2d51dc5123a3ef4e02a0d1f6300dadce005c8d4e1d6788b965b32676b` |
| `:app:lintRelease` | 通过；0 errors / 10 warnings（无新增） |
| 签名 release 验证包 | 8,701,532 字节；SHA-256 `9d41192fc2014cb838cb15a68c18ee02be7e0336c53b0516e4ff34f10ee2ec01`；v2；证书 `673409a9…ed286`；仍 `-test`，不是发布附件 |

产物：`dist/childhood-save-0.1.14-test-debug.apk`（= `childhood-save-launcher-preview-debug.apk`）、
`dist/childhood-save-0.1.14-test-release-unsigned.apk`、`dist/childhood-save-0.1.14-test-release-signed.apk`。
模拟器最终状态：0.1.14-test；已装 SnowCraft 1.0.1 资料包（SWF 哈希 `c162…304d` 不变）与 Demo 1.0.1；字体 1.0；动画缩放 1。

## 2. 用户真机反馈与修复

### 2.1 游戏详情封面顶部人物被裁掉 → 按原图宽高比完整显示

- 原因：`gameCoverView` 原来是固定 `170 dp` 高 + `CENTER_CROP`。SnowCraft 封面原图 1184×639（1.853:1），
  在 976 px 宽容器里需要 525 px（约 200 dp）高，170 dp 会上下居中裁掉约 40 px，顶部的绿色人物被裁；
  不是图“偏下”，所以把图整体上移反而会更糟。之前的实现见 `AUDIT-0.1.12` 截图。
- 修复：`gameCoverView(..., fitAspect = true)` 详情页使用 `FIT_CENTER`，初始高度改 200 dp；位图加载后
  按 `width × bitmap.h / bitmap.w` 重设容器高度（限制 120–280 dp）。库/我的游戏的小封面仍用 CENTER_CROP。
- 实测（模拟器）：详情封面容器从 976×446 变为 **976×525 px**，原图顶部绿色人物完整显示、比例不变；
  见 [detail-cover-back.png](screenshots/0.1.14/detail-cover-back.png)。

### 2.2 「我的游戏」卸载按钮丑 → 默认模仿游戏库，长按多选 + 底部卸载栏

选择的交互：**长按进入多选，底部出现「已选 N 项 / 取消 / 卸载」**；另在列表标题旁加「长按可多选」提示。
没有采用左滑删除——本应用在全面屏手势上左右边缘是系统返回区，左滑易冲突、可发现性差、对长列表操作也容易误触。

- 默认（非选择）态：每行仅左侧封面+信息、右侧主按钮「开始游戏」，与游戏库一致；「卸载」不再常驻，行高更矮。
  卸载仍可在详情页进行；「使用帮助」与「本地导入」并排成等宽次级按钮放在存储卡下方。
- 选择态：长按任一行 → 标题变「已选择 N 款」，每行左侧出现 CheckBox（选中行有 chip 背景高亮、`selected=true`），
  开始游戏按钮隐藏；点击行切换选中。底部浮条显示「已选 N 项 / 取消 / 卸载」（>=1.5 字体自动改两行）。
  按返回键也会退出选择态（`onBackPressed` 处理），避免直接退出应用。
- 批量卸载：点浮条「卸载」→ 确认弹窗「卸载 N 款游戏？ / 将删除所选 N 款游戏的游戏包，默认保留每个游戏的存档与收藏。」
  → 取消留在选择态；确认后逐个卸载、刷新目录、退出选择态、Toast「已卸载 N 款游戏」。
- 实测（模拟器）：
  - 长按 SnowCraft 行 → 「已选择 1 款」、底部「已选 1 项 / 取消 / 卸载」；
    [mygames-selecting.png](screenshots/0.1.14/mygames-selecting.png)
  - 点示例游戏行 → 「已选择 2 款 / 已选 2 项」；[mygames-selected-2.png](screenshots/0.1.14/mygames-selected-2.png)
  - 底部「卸载」→ 确认弹窗 → 「取消」→ 仍为已选 2 项；再「取消」→ 返回普通列表。
    [uninstall-batch-confirm.png](screenshots/0.1.14/uninstall-batch-confirm.png)
  - 单选示例游戏 → 卸载 → 确认 → 示例游戏从列表消失、剩余 SnowCraft、「已安装 1 款」；随后从游戏库
    「安装示例」重新装回。 [after-uninstall.png](screenshots/0.1.14/after-uninstall.png)
  - 新普通态截图（两行只有「开始游戏」）：[mygames.png](screenshots/0.1.14/mygames.png)

### 2.3 设置里的「游戏管理」整段移除；存储用量移到我的游戏

- 删除设置中的：本地导入、存储用量、备份 Flash 存档、恢复 Flash 存档、管理已安装游戏（以及配置后才出现的
  刷新游戏目录）。理由：本地导入与管理已安装游戏在「我的游戏」已有；备份/恢复入口目前无实际使用场景，
  功能代码（SaveBackup 及单测）先保留但不暴露入口，日后若需要将按用户要求并入「我的游戏」。
- **存储用量**保留但迁移：点「我的游戏」顶部存储卡（卡上新增「查看用量 ›」）→ 打开原来的存储用量弹窗
  （含已安装包/存档/缓存/目录封面大小与清理目录封面）。`showStorageUsage` 改为按调用时的 tab 校验，不再只认设置页。
- 列表滚动保存/恢复兼容 `我的游戏` 外层 FrameLayout：新增 `findScrollView` 递归查找。
- 现在设置只有「外观 → 主题」「应用信息 → 关于童年存档」。截图：[settings.png](screenshots/0.1.14/settings.png)
  （副标题同步改为「外观与应用信息」）。
- 实测：点存储卡弹出 存储用量；点「关于童年存档」仍打开新版关于；「设置」里已无本地导入/隐私/版权/检查更新条。

### 2.4 「应用信息」只留关于；「使用帮助」移到我的游戏

- 设置页删除「导入与离线游玩」「版权与开源许可」「隐私政策」重复行；只保留「关于童年存档」。
  关于页内的隐私政策、版权与开源许可入口照旧（并去掉我们在 0.1.13 里额外加的「使用帮助」行，避免重复）。
- 「我的游戏」新增与「本地导入」等宽的「使用帮助」次级按钮（在存储卡下面）；点击打开原「导入与离线游玩」独立页
  （5 节：获得游戏/导入数据包/离线游玩/备份与恢复存档/关于原版内容）。截图：
  [help-from-mygames.png](screenshots/0.1.14/help-from-mygames.png)、[storage-from-card.png](screenshots/0.1.14/storage-from-card.png)
- 实测：从我的游戏点「使用帮助」→ 帮助页打开 → 点左上角新返回按钮 → 回到我的游戏。

### 2.5 返回按钮：从「←」字符换成矢量图标 + 可见圆形按钮

- 原因：原名 `iconButton("←", "返回")` 是透明背景的 TextView，虽然 48dp 有点击区和水波纹，但视觉上只是
  一根字符箭头、没有可感知的按钮边界，用户觉得没有反馈。
- 修复：新增 `res/drawable/ic_back.xml`（Material arrow_back 矢量）与 `Context.backButton()`：
  48×48dp 圆形 `Palette.CHIP` 背景（可见的 tonal 按钮），居中 24dp 箭头（`Android: contentDescription=返回`），
  Ripple 水波纹 + 按下 0.97 缩放 80ms。详情、关于、隐私、许可、GPL/Apache/MIT 全文、帮助页所有返回位置统一替换。
  截图左上可见圆形返回按钮：[detail-cover-back.png](screenshots/0.1.14/detail-cover-back.png)
- 实测：uiautomator 中返回节点为 FrameLayout 126×126 px、`desc=返回`、clickable；点按可从详情回列表、
  从帮助页回我的游戏、从 GPL 全文回许可页；视觉上与标题/收藏不在同一“文字感”。
- 另把 `formatSize` 的小于 1KB 值从 `0.0 KB` 改为 `N B`（存储用量显示更自然）。

## 3. 本轮未做 / 待复测

| 项 | 状态 |
|---|---|
| **真机复测** | 上述修复只在模拟器验证；需用户把 0.1.14-test 装到真机，确认封面、长按多选、设置/关于去重、返回按钮观感 |
| 真机其余项 | 仍待：系统栏/手势/开孔、触屏手感、音频、前后台、覆盖升级、原版《打雪仗》完整回归（沿用上轮清单） |
| GitHub 接入 | 仍未配置（无仓库/凭据）；`childhoodSourceUrl`、`childhoodLauncherUpdateUrl`、`childhoodCatalogUrl` 为空；源码地址/检查更新显示开关已就绪 |
| 启动器自更新、真实 GitHub 下载 | 未联调 |
| TalkBack | 按用户决定不测试、不列发布要求 |
| 公开前素材审计 | `docs/screenshots/` 历史图、`games-src/snowcraft-remaster/game/art-ref/` 用户 SVG 的分发权仍需处理；`LICENSE` 已定 GPL-3.0 |
| 未适配的组合 | 选择态在 2 倍字体下有做两行操作条代码，未逐屏截图；需要真机再确认 |

## 4. 截图索引

`docs/screenshots/0.1.14/`：`detail-cover-back.png`（封面完整 + 圆形返回）、`mygames.png`、`mygames-selecting.png`、
`mygames-selected-2.png`、`uninstall-batch-confirm.png`、`after-uninstall.png`、`storage-from-card.png`、
`help-from-mygames.png`、`settings.png`。

原始 dump/截图在 `build/qa/v14-*.txt|png`、`build/qa/shots/v14-*`；外部副本后续同步到 `D:\童年存档\qa-0.1.14\`。
