# SnowCraft 红队右侧拖出、松手后不释放与下次点击瞬移：复现、根因与修复

> **历史记录**：0.1.18 发布时的专项分析档案；问题修复与边界仅适用于当时验证的 SnowCraft。 当前规则与状态见 [INDEX.md](INDEX.md)。


日期：2026-12-19
状态：**已复现并修复（启动器端，仅 SnowCraft）；模拟器复测通过，真机手势导航待复验。**

## 结论

这不是单纯的 Android 返回手势问题。即使 adb 注入的拖动没有触发系统返回、没有 `ACTION_CANCEL`，也能复现：

1. **拖出可见舞台后的松手没有结束游戏内拖动。** SnowCraft 的 RedSnowDudie 只注册 `onRelease`，它只在指针在角色命中区内松手时触发；指针落在舞台外/黑色 letterbox 后松手，`redrelease()` 不执行，`adobesucksmouseisdownflag` 与 `dragdudie` 仍为 true。
2. **下一次按下/移动会被旧拖动状态继续消费。** 旧角色的 `frameloop()` 每帧仍执行 `_x = stage._xmouse; _y = stage._ymouse`，并再经过 `checkline()`，所以它会从屏外突然跳到新指针被约束后的位置；视觉上就是“瞬移/下一击跟过去”。
3. **坐标约束本身没有上/右边界。** `checkline(592,0,0,320,…,1)` 只保证 `x >= 592 - 1.85*y`（红队所在斜线右侧），没有把 x 限制在舞台宽度 0..592；Ruffle 在 showAll letterbox 区域仍会把屏幕坐标换算到舞台外（实测到 x≈627，大于 592），所以角色可以被拖到右边界外。

当前 `setSystemGestureExclusionRects` 是启动器层的缓解，但**不是充分修复**。模拟器上用 adb 输入绕过系统返回手势仍会出现同样故障，说明必须同时处理舞台外松手与坐标边界。本次修复在启动器输入层完成，未修改 SWF 或数据包。

## 修复前复现（Android 15 模拟器 emulator-5586，SnowCraft 1.0.3）

画面 2400×1080；Ruffle `scale: "showAll"`，可见舞台约 x=264..2265（宽约 2002，对应 SWF 592×320），两侧是黑色留边。

| 操作 | 结果 |
|---|---|
| 从红队角色处 `input swipe 1320 810 2385 810 800`（终点在右侧黑边，舞台坐标约 x=627）松手 | 被拖的红队角色不可见，停在舞台外；未抛出雪球、未复位。截图 `snowcraft-drag-out-release.png`。 |
| 随后 `input tap 900 400`（左侧、舞台坐标约 x=188） | 之前消失的角色突然出现在斜线边界（约舞台 x=592-1.85*118≈374）并出现蓄力条；即旧拖动状态还在，跟随新指针并被 checkline 推回边界。截图 `snowcraft-next-tap-teleport.png`。 |
| 新开一局，把同一红队角色拖到可见舞台边缘内 `input swipe 1320 810 2190 810 800` 后松手 | 松手正常生效，出现雪球并命中；再次点屏不会出现旧角色瞬移。截图 `snowcraft-stage-edge-release.png`、`snowcraft-stage-edge-next-tap.png`。 |

adb `input` 注入不触发系统返回手势，因此测试 A 的故障不是由系统手势取消产生。真机上系统边缘返回可能仍是另一种触发 `pointercancel` 的来源，会与本题叠加；但现在已能证明不必依赖它也能复现。

截图在 `docs/screenshots/0.1.18-sources/`（本地证据，不入公开仓库）。

## 代码依据

反编译源码在 `D:\童年存档\local\scripts\scripts\__Packages\com\iconnicholson\onehammer\`：

- `RedSnowDudie.as:31-32`：只绑定了 `dudiemc.onPress = redpress`、`dudiemc.onRelease = redrelease`；没有 `onReleaseOutside` 或全局鼠标抬起兜底。
- `RedSnowDudie.as:124-134`：`mouserelease()` 是唯一清除 `adobesucksmouseisdownflag` / `dragdudie` 并调用 `throwball()` 的入口。
- `RedSnowDudie.as:180-187`：拖动态每帧把 `_x/_y` 设为 `stage._xmouse/_ymouse`，再调用 `checkline(592,0,0,320,x,y,1)`。
- `ASnowDudie.as:47-67`：`checkline` 仅做 `if (x < _loc1_) x = _loc1_`；没有 `x <= 592` 或 y 的范围限制。`_loc1_ = 592 - y*592/320`，所以当 y 正常、x 大于 592 时不会被夹回舞台。
- 舞台尺寸由 SWF 头确认为 592×320；`host.html` 使用 `scale: "showAll"`，输入坐标仍可落到舞台外。

## 已实施的修复（仅 SnowCraft）

- `GameInputPolicy.kt` 的 `needsSnowCraftRightEdgeExclusion(gameId, isFlash)` 门控继续要求 `isFlash && gameId == "snowcraft"`。
- 只有该门控为真时，`GameActivity` 才创建 `SnowCraftWebView`（`SnowCraftInput.kt`）；其他游戏仍使用普通 `WebView`，不会进入该输入层。
- 该输入层按 view 尺寸和 `showAll` 比例计算 SnowCraft 的 592×320 舞台矩形。
  - 仅当 `ACTION_DOWN` 落在舞台内时记录本次拖动；黑边/其它区域的触摸不被改写。
  - 拖动开始后，`ACTION_MOVE`/`ACTION_UP` 的单指针坐标夹回舞台；右侧再留 12 个舞台像素安全边距，避免角色中心到 592 时被舞台裁掉半个身子。
  - `ACTION_CANCEL`（例如系统手势截走触摸）改为在最末有效钳制坐标补发 `ACTION_UP`，让 Ruffle 交付 mouseUp、SnowCraft 的 `onRelease` 清除拖动状态。
- 没有修改 SWF 或 SnowCraft 1.0.3 数据包；辅助的右侧系统手势排除仍只在 SnowCraft 保留。操作说明中的手势提示也只对 SnowCraft 显示。

## 修复后复测（干净构建的 0.1.18-test / 19）

| 操作 | 结果 |
|---|---|
| 与修复前相同：`input swipe 1320 810 2385 810 800` 后松手 | 被拖的红队角色停在舞台内最右侧安全位置，**完整可见**，并正常抛出雪球；截图 `snowcraft-fixed-after-drag.png`。 |
| 随后 `input tap 900 400` | 红队保持在右侧，不再瞬移/跟随新指针；截图 `snowcraft-fixed-after-next-tap.png`。 |
| 单元测试 | 51 项 JVM 单测通过；新增 `SnowCraftStageBounds` 的横屏/竖屏舞台计算与夹取测试。lint 0 errors / 10 warnings。 |

说明：adb 输入不触发 Android 系统返回手势，所以 `ACTION_CANCEL → ACTION_UP` 的桥接不能靠上述复现直接触发；其坐标与事件路径已由实现覆盖，真机的手势导航下仍待复验。若真机出现双触发或其它异常，应回到此输入层检查。

## 后续仍可选的更彻底方案

- 如果真机系统手势仍截断触摸或桥接不够，只给 SnowCraft 数据包的新版本补 `onReleaseOutside`/全局鼠标抬起，并给红队移动加 x 上界；这会改 SWF，必须升数据包版本，不能原地改 1.0.3。
- 持续回归：拖出舞台、拖到舞台边缘、下一击、返回键暂停、真机手势导航、设备旋转/不同宽高比、多指触摸。
