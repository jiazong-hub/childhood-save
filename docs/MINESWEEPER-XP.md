# Windows XP 扫雷：正式1.0.0发布与验收记录

状态：**当前正式版1.0.1 / versionCode 10001（2026-12-23更新简介/看点）；1.0.0正式版于2026-12-21发布。需要启动器0.1.22 / code23及以上。** 开发过程使用过 `0.1.0-test.1` 至 `0.1.0-test.5` 本地候选，依次吸收用户反馈；它们均不是发布附件。1.0.0发布结果见[VERIFICATION-GITHUB-0.1.22.md](VERIFICATION-GITHUB-0.1.22.md)，1.0.1文案更新见[VERIFICATION-GAMES-2026-12-23.md](VERIFICATION-GAMES-2026-12-23.md)。

## 交付物

- 正式数据包：`dist/minesweeper-xp-1.0.0.csgame`，300,898 字节，17 个条目，SHA-256 `a0e696c13d4d10b031f0cf021b525ee48027e0d3cc5e5ab62dda9f76d9f2b92a`；独立封面附件 `dist/minesweeper-xp-cover.png`。`dist/` 与素材源码均在 `.gitignore` 中，只本地保留。
- 正式启动器：`dist/childhood-save-0.1.22.apk`，带`host-pause-v1`契约；本地测试候选的调试APK只作历史验证工具，不是发布物。
- 完整报告/截图/原始 JSON：工作区外 `qa-minesweeper-ui/evidence/`；规则引擎测试在 `tests/minesweeper-xp/`。

## 原版来源与中文文字

- 英文原件 `原始游戏数据/Minesweeper-Windows-XP/WINMINE.EXE`，119,808 字节，SHA-256 `bcff89311d792f6428468e813ac6929a346a979f907071c302f418d128eaaf41`。只提取资源，未把 EXE/DLL 放入数据包。
- 微软官方简体中文资源包 `LANGCHS.exe`，下载地址 `http://download.microsoft.com/download/WindowsXPEmbedded/Update/2002/NT5XP/EN-US/LANGCHS.exe`，SHA-256 `dd8919784bbb0750b2289314530bfb424a8e856c6c88e5ea0e18222176d434be`，Authenticode 状态 `Valid`，签名主体 Microsoft Corporation。安装器临时副本已删除，提取的语言文件保存在 `原始游戏数据/Minesweeper-Windows-XP-zh-CN/`。
- `winmine.exe.mui`：4,608 字节，SHA-256 `94d10fab4d8e75031ea11bf17ff1ddfc8fe081fdf38dda547fe327d5d588aace`，用于菜单、对话框、提示等官方简体中文原文。
- `winmine.chm`：15,509 字节，SHA-256 `41e41c1effcb1df29f6af7c1961fd88f0c08e44fe5ea830829749bbdde3e1ee2`，只取其中四篇官方帮助原文到 `game/assets/help/zh-CN.json`。
- 英文 EXE 的 RT_BITMAP 410/411（彩色／单色方格）、420/421（数字）、430/431（表情），以及 WAVE 432/433/434（滴答／胜利／失败）由 `tools/extract-minesweeper-xp-assets.py` 提取。PNG 是原始帧表的无损容器转换，WAV 字节原样复制；离线包里面没有外部字体、脚本或声音依赖。
- 界面文字取官方中文 MUI/CHM 原文，字体族首选 SimSun／宋体并回退同类宋体；测试用 Android 设备没有 Windows SimSun，实际字形使用系统的宋体类回退字体。菜单和对话框为了触屏可读性在 CSS 像素尺寸上做了放大，不声称逐像素复刻 GDI。

## 已实现的内容

实现位于被忽略的 `games-src/minesweeper-xp/`：

- `game/engine.js`：不依赖 DOM 的纯规则引擎；支持 MSVC `srand/rand` 序列、三档预设、自定义夹取、布雷、首击、空白扩散、旗／问号、和弦、计时、胜负。
- `game/storage.js`：`localStorage` 设置与三档英雄榜；损坏数据回退，名称清洗。
- `game/app.js`、`styles.css`、`index.html`：原版风格窗口、真实位图、LED、表情、菜单、官方帮助阅读、自定义／英雄榜／姓名输入对话框。
- 响应式界面分层：计数器、笑脸、棋盘窗口仍可随棋盘放大；**顶部菜单栏和下拉菜单不进入棋盘缩放层**，以设备 CSS 像素显示。文字 14–15 px、项目高 28 px、下拉宽 232–236 px；游戏菜单左对齐，帮助菜单相对整条菜单栏右对齐。9×9 放大时菜单不再放大成半屏或越出左右边缘。
- IME 视口守卫：只有 `visualViewport` 因输入法从原高度缩短、宽度基本不变且对话框内输入框有焦点时，保持键盘弹出前的稳定的宽高、缩放比例和居中位置。输入值只存在表单元素里；`data`、规则引擎和设置仍是旧盘。点“确定”后才按新宽高重建；键盘收起后解除守卫并按真实视口重新适配。
- 帮助目录：四篇官方 CHM 正文仍是原文，但阅读器外框尺寸固定（桌面/Android 高度均560 CSS px，宽度分别328px/约379.21px）；切换任一主题只换活动按钮、正文和正文滚动位置，外框位置与宽高不变。正文区域独立滚动，底部“确定”固定。
- 查找帮助主题：与目录阅读器分离的独立窗口，标题“查找帮助主题”，提供搜索输入框、实时过滤的匹配主题列表、匹配数量和点选结果打开对应正文；例如输入“计时器”只匹配“扫雷玩法”，点击后打开该官方主题。空查询列四题，无匹配有明确空态并可关闭。搜索界面及提示是触屏适配自有的，不冒称官方 MUI 原文。
- manifest 使用 `web-js`、`runtime.lifecycle: host-pause-v1`、`hasSave:false`；中英文资料真实完整，三条看点，`changelog` 双语。关键词行为 `WinMine · 数雷推理 · PC · 2001`。

### 规则核对

- 三档：初级 9×9/10、中级 16×16/40、高级 30×16/99；自定义范围 9–30 × 9–24，雷数 10 至 `(宽−1)×(高−1)`（最大 667），无效输入夹到范围。设置没有扩大到旧规格之外的宽／高。
- 首击安全：首击是雷时，按该 EXE 观察到的行为在左上 `(宽−1)×(高−1)` 区域逐行找第一个非雷位置迁移。迁移后的首击仍是普通安全格，不保证空白大片展开。最大密度时若该区域全是雷，首击为不改盘面的无操作。
- 计时从首次有效翻开安全格时显示 1 开始；插旗不启动计时；到 999 封顶并停表；胜／负停表。
- 和弦计数只看旗，不看问号；旗数不匹配只显示按下预览不改盘面。**错误旗若恰好凑够数字也会触发和弦并踩雷**——这不是 bug，是保留的原版风险，规则测试和页面流程均覆盖。
- 胜利须翻开所有安全格；自动给未标雷插旗；仅内置三档检查最快成绩，严格小于旧记录才提示留名；取消留名不更新。记录、设置存本机，进行中的棋局不保存；重开／重载回到新盘。
- 旗规则：默认关闭原版“标记(?)”，长按在空白↔旗切换；菜单可开启原版问号循环（空白→旗→问号→空白），再关闭恢复默认。颜色切换使用原版单色位图；声音默认关闭，菜单开启后播放原版滴答、胜利、失败音效。

## 触控与宿主契约

- **200 ms 到达阈值立即提交**，来自用户真机多轮实际取舍，不是自动测试选出的最优值。单指轻点（松手早于阈值）翻开或对已翻开数字和弦；已翻开数字即使长按也按和弦，不会变旗。
- 第一指可按压预览／和弦预览；阈值到达立即标旗并更新计数；松手不再重复提交。移动出初始格、第二指加入、系统取消只取消尚未提交的候选，已落的旗保留。
- 单指不平移盘面；两指只缩放（1–5 倍）和平移，范围夹在适屏范围内，新开一局回适屏。两指迟加入可能留下一面已提交的旗，是用户接受“误标旗比误翻严重性低”的已知取舍；若以后真机反馈干扰放大流程，只需改提交时机，不动 200 ms。
- `window.__childhoodSetPaused(boolean)` 同步返回 `true`，非布尔返回 `false`，重复调用幂等。暂停清掉未提交手势、停止计时器间隔与声音；恢复从原剩余秒数继续，不补算墙钟时间。已提交的棋局不变。
- `window.__childhoodMinesweeper.snapshot()` 仅只读提供本地 QA 状态，无改盘接口。

## 本轮实测结果（2026-12-20）

| 验证 | 结果 |
|---|---|
| 规则引擎 `node --test tests/minesweeper-xp/engine.test.mjs` | 15/15 |
| 持久化 `storage.test.mjs` | 5/5 |
| Edge headless Chromium 360×760 CSS、DPR3，真实 CDP 触摸 | 75/75，0 页面异常 |
| Android 14 / API34 Pixel_6 AVD 的调试启动器 → GameActivity → WebView，412×915 CSS、DPR2.625 | 75/75，0 页面异常 |

两者用同一套 CDP `Input.dispatchTouchEvent` 驱动安装后的页面；Android 端是通过“我的游戏 → 本地导入”真实导入后再启动，不是开发服务器。

页面套件覆盖：初始布局与中文菜单、自然轻点、阈值前松手、200 ms 保持时松手前已插旗、再长按清旗、移动取消及无迟到动作、双指捏合与缩放保持、放大后单指移出格取消、双指平移、三档／自定义夹取、问号可选循环、彩色／单色、声音开关、官方帮助四题、宿主暂停钩子幂等与计时冻结、真实和弦匹配与不匹配、踩雷失败与停表、逐格点完所有安全格获胜、留名、刷新后记录保留、重置成绩并持久化、关于／退出提示、全程零未捕获异常。新增两项小棋盘菜单检查：360 CSS 宽下游戏菜单实测232×320 CSS px、范围x=2..234；帮助菜单236×128 CSS px、范围x=124..360，均在屏内。Android 412 CSS 宽下为232×320（x=2..234）与236×128（x≈176..412），同样未越界。

IME 修复专项（两端同套件，新增3项）：专家盘打开自定义框，表单改成“高10、宽12、雷20”并聚焦宽度输入，再在保持宽度不变的情况下把可视视口高度缩至400 CSS px。桌面360宽时缩放 `fit` 前后均为0.728744939271255，格宽均为11.659918785095215 CSS px；Android 412宽时 `fit` 前后均为0.8343937059163082，格宽均为13.350298881530762 CSS px。两端 `imeGuard=true`、引擎仍是30×16/99、设置仍是30/16/99、对话框仍打开；恢复视口高度后守卫解除但仍未提交输入，点确定才得到12×10/20。Android 真实系统软键盘测试另行执行：Pixel_6 AVD 的 AOSP 键盘为覆盖式，不改变 `visualViewport`（915.05→915.05）；真实 `mInputShown=true` 下在宽度框输入，值从9变92，而引擎仍9×9/10、`fit=2.608800574194027`、格宽41.74081039428711 CSS px、棋盘窗口宽411.1966552734375 均完全不变（`qa-minesweeper-ui/evidence/android-ime-fixed-report.json`、`android-ime-fixed.png`）。这证明真实输入法与真实触摸路径，同时用“同宽仅减高”的模拟覆盖了用户手机上会缩小视口的键盘模式。

帮助修订专项（两端同套件，新增6项）：目录打开后切到“扫雷玩法”，与初始“扫雷”概述的外框完全相同（桌面328×560 CSS px；Android约379.21×560 CSS px）；点击“查找帮助主题”得到有输入框、无目录选项的独立窗口，初始4个主题；输入“计时器”后只剩“扫雷玩法”，点结果打开包含计时器说明的官方正文；无效关键字显示0条和“没有找到匹配的主题”。搜索窗口与帮助阅读器截图见 `qa-minesweeper-ui/evidence/*-360-help-search.png` 与 `*-360-help.png`。

布局实测完整适屏（含边框）：

| 盘面 | 桌面360 CSS 宽格宽 | Android实际412 CSS 宽格宽 |
|---|---:|---:|
| 初级 | 36.46 px | 41.74 px |
| 中级 | 21.33 px | 24.43 px |
| 高级 | 11.66 px | 13.35 px |

高级盘在小屏仍偏小，需要双指放大；这是触控实验已知事实，不宣称无须放大即可准确操作。

另外的真实组件结果：

- 调试阶段本地导入卡片及升级导入确认显示 `Minesweeper (Windows XP)`、`v0.1.0-test.5`、Playable offline（正式发布版由目录下载验证）。当前启动器语言为英文，因此卡片标题是 manifest 的真实英文标题；`test.2` 时已在英文详情页确认无标题专家盘胜利真实截图封面显示正常（`qa-minesweeper-ui/evidence/android-test2-details.png`，封面之后未变）。
- 按设备返回键：原生 `Game paused` 遮罩出现，页面快照 `paused:true`、无活动指针；点 `Resume game` 后 `paused:false`，盘面仍是同一局。原生遮罩截图为 `qa-minesweeper-ui/evidence/android-native-pause.png`。
- Android 上开声音后实际页面调用播放：滴答多次（首格计时起点、每秒）、`lose.wav`、`win.wav` 各进入 `HTMLMediaElement.play()`，无媒体异常。模拟器以 `-no-audio` 运行且测试静音，只证明调用和接线，不等同人耳听感验收。
- 横屏旋转后页面重排，整扇窗口在横屏内可见，再转回竖屏正常；没有新开一局或改变规则。

原始证据：`qa-minesweeper-ui/evidence/desktop-results.json`、`android-results.json`、`android-audio-probe.json`；桌面与 Android 截图 `desktop-360-*.png`、`android-desktop-360-*.png`，含新增的 `*-small-game-menu.png`、`*-small-help-menu.png`；日志在 `qa-minesweeper-ui/*game-qa.log`。

## 已知取舍与剩余验证边界

1. **不是原 EXE 的字节复刻**：按已锁定的 XP 行为做洁净的 Web 实现；触摸没有鼠标右键和“左右同按”，用长按与轻点数字替代。原版双键和弦的精确按键时序不复刻，保留的是可观察的结果规则。
2. `标记(?)` 默认关闭是唯一主动改的默认行为；可从原游戏菜单恢复完整三态循环。问号在首版属于次要操作。
3. 游戏内“退出”不直接关闭 WebView（`web-js` 无宿主退出桥）；会提示用系统返回键打开启动器的暂停菜单再退出。帮助的四篇正文来自官方 CHM；目录与独立关键字搜索的界面和交互属于本移植的触屏适配，不是 Windows 帮助查看器原样复刻。“使用帮助”置灰。关于和退出提示为适配后的对话框，不冒称微软 MUI 原文。
4. 声音默认关闭与原版注册表默认一致；真实WebView调用已核对，但模拟器静音运行，未做人耳音质验收；振动未实现且无权限。200 ms由用户多次实机试玩后确定，完整成品也已由用户验收并正式发布；开发中的整套自动化和截图仍来自桌面Chromium与Pixel_6模拟器，不写成所有实体机、厂商WebView或长期疲劳测试均通过。
5. 封面 `cover.png` 已改为**当前实际运行游戏的未加工截图**：用真实触摸事件完成一局专家盘后、在关闭留名框的状态截取整个菜单与游戏窗口。实测翻开381个安全格、自动标出99面雷旗、计时23秒、胜利墨镜笑脸；没有叠加标题、标语、边框或新画元素。封面1440×949、220,663字节，SHA-256 `393bed098a4b5be9d3fb9b7207549cd820d7d5d6c6c600052069d240c6c3f4e4`。它是本数据包运行截图，不冒称原版 Windows 程序截图。`tools/make-minesweeper-xp-cover.py` 现在只安装并核验该原始截图，不再生成宣传图。
6. 已正式发布：扫雷 `1.0.0 / code10000`，启动器 `0.1.22 / code23`，GitHub Release `v0.1.22` 与Gitee镜像已上线；发布后安装、线上目录与哈希验收见 [VERIFICATION-GITHUB-0.1.22.md](VERIFICATION-GITHUB-0.1.22.md)。`games-src/minesweeper-xp` 含原版素材故整目录忽略；单元测试引用该本地源码，在工作区外克隆后须先按工具脚本准备素材才能运行。

## 复现命令

```powershell
python -X utf8 tools/extract-minesweeper-xp-assets.py
python -X utf8 tools/make-minesweeper-xp-cover.py
D:\童年存档\.toolchain\node\node.exe --test tests/minesweeper-xp/*.test.mjs
python -X utf8 tools/prepare-minesweeper-xp.py
```

浏览器与 Android 页面套件在 `D:\童年存档\qa-minesweeper-ui\run-game-qa.mjs`，桌面模式需本地静态服务在 `127.0.0.1:8765`；Android 模式需调试 APK、ADB 转发 `tcp:9224` 和已打开的扫雷页面。该 QA 脚本/证据不入库。


## 1.0.1 文案更新（2026-12-23）

扫雷Windows XP版在1.0.0正式版之后发布1.0.1 / code10001：仅重写manifest的中英文简介、短描述与看点，让说明更聚焦扫雷本身与原版核心玩法；游戏代码、规则、操作说明、美术、声音和封面未改。同步目录中的下载地址/大小/SHA-256；详细发布与验收见[RELEASE-NOTES-0.1.23.md](RELEASE-NOTES-0.1.23.md)与[VERIFICATION-GAMES-2026-12-23.md](VERIFICATION-GAMES-2026-12-23.md)。
