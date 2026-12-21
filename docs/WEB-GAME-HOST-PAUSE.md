# Web 游戏宿主暂停／恢复契约（host-pause-v1）

日期：2026-12-20。状态：**已随启动器0.1.22 / versionCode 23于2026-12-21正式发布**；验证记录见[VERIFICATION-GITHUB-0.1.22.md](VERIFICATION-GITHUB-0.1.22.md)。

## 1. 原因与边界

现有 `GameActivity` 对 `web-js` 只调用 `WebView.onPause()/onResume()`，不向页面发出暂停／恢复通知；Android 的 `WebView.onPause()` 文档明确说它不会暂停 JavaScript。返回键的启动器暂停菜单也没有通知普通 Web 页面。因此计时型 Web 游戏不能依赖现有宿主可靠停表。

本能力是启动器通用代码，不含任何具体游戏名称、规则、坐标、颜色或计时实现。游戏是否暂停自己的时钟、输入和声音，由声明支持契约的页面负责。没有声明的旧包完全走原路径。

## 2. 数据包声明

在 `manifest.json` 的 `runtime` 中显式声明：

```json
"runtime": {
  "id": "web-js",
  "entry": "game/index.html",
  "lifecycle": "host-pause-v1"
}
```

- 仅 `web-js` 可声明；`lifecycle` 若出现，必须是字符串 `host-pause-v1`。
- 新启动器的 `PackageValidator` 接受上述值，并拒绝未知值及 Flash 上的声明。
- 旧启动器会忽略未知字段，所以声明了契约的新游戏在**旧启动器**上不会被暂停。正式上架时必须把目录条目的 `minLauncherVersionCode` 设为实际包含本能力的新启动器版本；在此之前没有已确定的新版本号。手工导入不能由旧 APK 阻止。
- 未声明 `lifecycle` 的现有 Web 包和全部 Flash 包不调用新契约。

## 3. 页面契约

页面在加载时提供幂等函数：

```js
window.__childhoodSetPaused = function (paused) {
  if (typeof paused !== 'boolean') return false;
  // 同步停止/恢复自己的游戏时钟、输入和声音。
  return true;
};
```

- `true`：暂停；`false`：恢复。宿主在页面完成后会同步一次当前状态，因此初次加载可能收到一次 `false`。
- 函数必须**同步**应用状态并返回布尔 `true` 表示成功；重复暂停或重复恢复仍应返回 `true`，不能重复扣时、重复动作或重新启动声音。
- 暂停时页面不能靠墙钟把暂停期间的毫秒数在恢复后一次性补进游戏计时。恢复后从暂停前的秒数继续。
- 音乐、计时滴答和音效由页面在接到暂停时自行停止；宿主不会代替游戏实现音效策略。
- 宿主调用后检查返回值。`missing`、`rejected`、`error` 或无法识别只记录 `GameHost` 警告，不另行伪造一个游戏暂停状态；声明了契约的成品必须通过真实成品验证。

## 4. 宿主调用时点

`WebGameLifecycle.kt` 只判断声明、合成挂起状态和解析确认结果；`GameActivity.kt` 在以下位置调用：

- 页面加载完成：同步当前状态（前台正常时发送 `false`）。
- 应用退到后台、启动器遮罩打开、正在结束：只要 `!foreground || paused || finishing`，发送 `true`。
- 页面所在 Activity 恢复且遮罩已关闭：“继续游戏”或关闭遮罩后发送 `false`。
- 遮罩显示时再切后台／锁屏：继续发送 `true`；回到前台时因遮罩仍开着，不会提前恢复。
- “重新开始”：不向旧的已暂停页面补发恢复，销毁旧页并加载新页面；新页从初始状态开始。
- “退出游戏”：不向页面补发恢复；旧页面结束后不进入运行态。
- Flash 分支保持原有 `window.__childhoodSetPaused` 调用方式，不要求 manifest 声明；旧 Web 分支不调用。

## 5. 本次实现文件

- `app/src/main/java/com/childhoodsave/app/WebGameLifecycle.kt`：契约常量、声明识别、挂起条件、调用脚本与确认结果解析。
- `app/src/main/java/com/childhoodsave/app/GameActivity.kt`：按生命周期时点调用，仅对声明的 Web 包启用。
- `app/src/main/java/com/childhoodsave/app/PackageValidator.kt`：校验 `runtime.lifecycle`。
- `app/src/main/java/com/childhoodsave/app/EnText.kt`：未知生命周期错误文案。
- `app/src/test/java/com/childhoodsave/app/WebGameLifecycleTest.kt`、`PackageValidatorTest.kt`：单测。
- 本地 QA 位于仓库外 `D:\童年存档\qa-web-pause\`；夹具是两个合成的计时探针，不含任何游戏资料，也不进入 APK 或数据包目录。

## 6. 本地验证结果

### 构建与自动测试

- 最终调试构建命令带齐全五项目录／更新／源码 URL 参数，版本标识仅为 `0.1.21-test.pause` / code 22（不是新正式版）。
- `:app:testDebugUnitTest :app:lintDebug :app:assembleDebug`：单测 **63 通过、0 失败、0 错误、0 跳过**；Lint **0 errors、10 warnings**（既有警告）。新增 4 项测试含 3 项生命周期、1 项包校验。
- 最终本地 APK：`qa-web-pause/childhood-save-0.1.21-test.pause-debug.apk`，10,286,357 字节，SHA-256 `8df41e586f5db07a954acbc8de19c76046b5a1d7957bbca92bd65b8c55e8acc0`。真实安装后 `/data/app/.../base.apk` 的 SHA-256 与之相同；v2 验签通过，签名者为 Android Debug，不是正式发行包。
- aapt2：`com.childhoodsave.app`、versionName `0.1.21-test.pause`、versionCode 22。APK 无 `.csgame`、`.swf`、`assets/catalog.json`；dex 中五个正式 URL 均在，无 `host-pause-probe` 夹具字样。没有重建/覆盖正式 0.1.21 APK。

### 真实 Android WebView

环境：项目 Pixel_6 AVD，Android 14 / API 34，1080×2400，420 dpi，无窗口模拟器。最终 APK 实际安装；通过真实启动器“本地导入”导入夹具并点 Play。

声明 `host-pause-v1` 的计时探针，自动验证 **25/25 通过**（`qa-web-pause/validation-run.json`、`validation-run-final-apk.log`）：

| 场景 | 关键实测 |
|---|---|
| 正常前台 | 活动计时 +1217 ms，墙钟 +1217 ms |
| 返回键启动器遮罩 | 等待 2209 ms，活动计时 6240→6240 ms；`pause` 钩子恰调用一次；继续后活动 +1412 ms / 墙钟 +1412 ms；含暂停等待的整体墙钟 +4010 ms、活动 +1758 ms，未补计暂停段 |
| 直接切 HOME | 等待 1870 ms，活动计时 8042→8042 ms；回原 GameActivity 后活动 +1217 ms / 墙钟 +1217 ms |
| 遮罩打开时再 HOME，再回来 | 活动计时 10004→10004 ms（墙钟 +3041 ms）且保持遮罩；点继续后恢复一次 |
| 熄屏／唤醒 | 熄屏等待 1612 ms，11130→11130 ms；唤醒后活动 +1213 ms / 墙钟 +1213 ms |
| 遮罩中“重新开始” | 会话 16→17、计时从 0 重新增长；旧会话最后事件无 `resume`，有页面卸载，新页正常 |
| 遮罩中“退出游戏” | GameActivity 离开，重新打开为会话 18；旧会话最后为 paused/idempotent，从未恢复；持久日志跨退出仍在 |

同时测试了**未声明** `lifecycle` 但页面里恰好也存在同名函数的探针：在遮罩期间 `pauseCalls=0`、`resumeCalls=0`，活动计时 1933→2682→4057 ms 继续增长（`qa-web-pause/legacy-final-apk.log`）。这证明宿主是严格按声明启用，而不是见函数名就调用；旧 Web 包行为未被改变。重叠生命周期可能重复发送 `true`，夹具以幂等方式处理。

Web 契约只在页面完成加载后开始发送；重新加载前会把就绪状态置回false，由新页面 `onPageFinished` 按当时的真实前台／遮罩状态补同步。最终一轮清空日志后的实测没有“未确认”告警；页面未就绪时不会再被误记为游戏拒绝暂停。

## 7. 验证边界与发布后状态

- 这是**通用宿主能力**验证，不是扫雷成品本身的技术验收；扫雷的规则、界面、触摸和资料实现见 [MINESWEEPER-XP.md](MINESWEEPER-XP.md)。本节保留发布前验证时的原始描述。
- 只验证 Android 14 的该模拟器 WebView。其他 Android／厂商 WebView、真机省电策略、电话中断、多窗口未实测；不能把这些写成全平台通过。
- 后续发布已由用户确认启动器 `0.1.22 / versionCode 23`；正式签名包已纳入本能力，扫雷目录设置 `minLauncherVersionCode:23`。
- 扫雷数据包使用支持本能力的启动器后声明 `lifecycle: "host-pause-v1"`；正式构建的安装、停表、恢复与声停验证汇总见 [VERIFICATION-GITHUB-0.1.22.md](VERIFICATION-GITHUB-0.1.22.md)。
