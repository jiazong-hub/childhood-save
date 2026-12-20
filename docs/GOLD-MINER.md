# 黄金矿工经典 Flash 版 · 本地开发与验证记录

更新：2026-12-20。状态：**已正式发布**：启动器0.1.21 / code22与黄金矿工1.0.0 / code10000随`v0.1.21`同步上线GitHub与Gitee。用户实机体验验收通过后授权发布；双平台清单、匿名下载与线上验收见[VERIFICATION-GITHUB-0.1.21.md](VERIFICATION-GITHUB-0.1.21.md)。

## 1. 范围与原件

- 唯一正式基准是用户提供的 `gold-miner-2003.swf`（工作区 `原始游戏数据/`）。只做这一份 2003 经典 Flash 版，不混入 Windows 商业版、Special Edition 或其他续作，也不使用 `qa-gold-miner/archive-candidates/` 的历史对照文件。
- 原件 298,764 字节，SHA-256 `7671ca6de3fa447c797544c5199d8f59372e6e9b9cfa8b64eaffd55a403c0bc1`，MD5 `1a2c064591d649e063a992771f2e6159`。FWS、SWF5／AVM1、550×400、18 fps、302 帧。
- 作者署名与年代按原件及公开资料记录为 Dan Glover 创作、GameRival 于 2003 年发行；面向玩家的署名仅写客观事实。原版图片、声音、代码、文字及玩法的权利归原作者，不因本项目 GPL 而变为可自由再分发。该风险只留开发侧，不写入玩家文案。
- 原件仅放入被 `.gitignore` 排除的 `games-src/gold-miner/`；测试包在 `local/`、正式发布附件在 `dist/`及GitHub/Gitee，都不随公开源码仓库提交或随 APK 内置。`prepare-gold-miner.py` 对源文件、ZIP 成员与 SWF 逐字节哈希门禁；当前正式发布数据包内 SWF 与用户原件完全一致。

## 2. 本地产物与资料

- 源目录 `games-src/gold-miner/`：`manifest.json`、`cover.png`、`game/gold-miner.swf`。完整中英文标题、副标题、description、intro、三条 highlights、controls、changelog 均为成品文案。2026-12-20正式发布版本为`1.0.0` / code10000；标题使用`{zh-CN, en}`映射，双语更新日志各两条，只写上线与触屏两项主要内容，不含测试或内部重构话术。此前`0.1.0-test`／code1与`0.1.0-test.2`／code2测试包和调试APK仍归档在`local/`，未被静默覆盖；用户已实机试玩确认体验正常。
- 封面直接使用 Ruffle 从原件标题画面输出的完整550×400原版截图：不拉伸、不裁切、不补黑边或背景，保留完整Start、人物、原版操作图和版权行；130,340字节，SHA-256 `816f000e9ea06b1032790e8ab35cf2fd1734904d9fec0f33b7a7939e10e7cba9`。不使用 Android 移植后的 UI 冒充原版封面。详情页按其原始宽高比铺满内容宽度，几乎不再有两侧底色；方形列表缩略图仍会居中裁切为中间400×400，这是小尺寸辅助图的既有装饰规则。早期550×550补边草稿仅留`local/gold-miner-1.0.0-square-cover-draft.csgame`，不进入发布。
- 工具 `tools/prepare-gold-miner.py` 验证字段、英文无中文回退、声明式触屏规则、正式版简短日志、封面、源文件集合、SWF字节并确定性生成 `dist/gold-miner-1.0.0.csgame` 与 `local/gold-miner-release-report.json`。正式发布包350,884字节、3个条目、SHA-256 `2abf93f131b509c269d9e2bf6c112eba13ee0c877d0fe302474e46f60c7ed07c`；另有同内容封面附件`dist/gold-miner-cover.png`。封面调整只改数据包与目录资料，签名APK无需重建或改哈希。
- 原件没有 `SharedObject`／持久分数；数据包 `hasSave:false`，重启不承诺保存金币、关卡或已购道具。音频文件仍由原件播放，未做静音替换。
- 没有新增第三方库、字体或资源；仍使用 APK 已有 Ruffle `0.9.0-nightly.2026.12.12`。触屏桥是自研代码。因此本轮不改第三方法律文案；若未来更换 Ruffle 或改渲染器，必须重跑本记录的像素场景与输入回归并同步第三方账目。

## 3. 触摸手势实现

数据包`manifest.touch`直接声明全部游戏特有规则：`schemaVersion:1`、`tapKey:"ArrowDown"`、`swipeKeys`（up／left／right，不设down）、`playfield:{x:0,y:68,width:550,height:332}`、`sceneProbe:{x:5,y:22,rgb:[255,208,52],tolerance:40}`。这些都是code2迁移后的数据包事实；启动器中旧的黄金矿工`tap-swipe-arrows-v1` profile及键位、区域、采样点、颜色已经删除，不再作为备用或第二来源。未声明`touch`的其他Flash游戏不安装手势层。

通用`touch-gestures.js`只提供：受控schema解析与范围校验、默认手势阈值（12 CSS px轻点容差、24 px滑动距离、主轴占优1.25、450 ms最长轻点）、指针状态机、Ruffle `showAll`坐标换算、画布RGB探针的通用比较与合成箭头派发。坐标、颜色、键位、矿洞矩形均不在启动器源码中；两个不同游戏若声明不同配置，引擎按各自数据执行。`GameActivity`把manifest中该对象序列化后经`touchConfig`查询参数交给真实SWF的`host.html`，查询值上限4096字符；`host.html`用`JSON.parse`后交给通用验证器。格式错误、未知版本、越界矩形、非法键或颜色会使手势层返回空并静默禁用手势，不影响原版点击。

| 触摸 | 发给原版 | 约束 |
|---|---|---|
| 矿洞游玩区单指轻点 | `ArrowDown` 一次 | 手指抬起时确认；位移≤12 CSS px、持续≤450 ms；按下即派发 |
| 向上短滑 | `ArrowUp` 一次 | 位移达到24 CSS px且纵轴占优；手指序列结束后的下一任务派发 |
| 向左短滑 | `ArrowLeft` 一次 | 同上，横轴占优；原版自己决定是否处于可空钩收回的极短阶段 |
| 向右短滑 | `ArrowRight` 一次 | 同上；空钩收回效果相同 |
| 向下短滑 | 无 | 只消费该次手势，不退化成轻点 |
| 斜向模糊移动 | 无 | 位移超过12 px所以不是轻点；继续移动达到明确主轴后可触发滑动，不重复派发 |

实现补充：只处理主触点 `touch`／`pen`，鼠标仍走桌面语义；第二根手指按下会取消当前候选，两指快速点不会下钩。一次触摸序列最多触发一次；`pointercancel` 不会补发方向键。滑动在识别时阻止默认手势，但普通轻点不拦截原版 Ruffle 的原生触摸→鼠标点击。

派发是 `window.dispatchEvent(new KeyboardEvent(...))` 的成对 keydown/keyup，带 `key/code/keyCode/which`；原件的按键处理器不改。轻点同步派发是为了不增加下钩延迟，滑动在触点结束后派发，避免 Ruffle 在指头尚按住时忽略方向键。合成事件是该内置 Ruffle 版本接受的桥接方式，不是公开的稳定发送键 API；升级 Ruffle 必须重测真实原件。

### 为什么不是双击或捏合

双击炸药容易误耗有限库存，也会与下钩的即时性冲突；左右键在原版是同一空钩动作，捏合需要双手且比短滑慢。单指方向短滑与原版方向键对应，不增加常驻虚拟按键，保持原版画面完整。

### 原版真实时序（实测校准）

- 原件有隐藏的左右键处理，只挂在下钩后尚未夹物的抓取阶段；一旦 `hitTest` 夹住物品就切到回拉阶段，左右键失效，并启用 `↑` 炸药处理器。
- 因此空钩收回必须紧跟下钩：浏览器真实触摸在轻点后约40 ms开始两次移动的短滑能成功；Android 在 `input tap` 后设备侧间隔120 ms再执行80 ms滑动也成功，左、右均回到绞盘且 Money 仍为 `$0`。
- 若慢悠悠地滑到已经夹住轻金块，原版会按正常回拉计分，这不是方向键映射错误。不要等待观察钩爪下降再慢慢滑；操作说明必须写“出钩瞬间立即左右滑”。
- 两次由 `adb` 合成的触点首尾只隔约2 ms时，第二触点甚至早于第一次轻点的下一任务派发，右滑实测被原版当成未取消而抓到金块；之后把轻点改为同步派发。真实玩家不可能做到2 ms换指，公布的最低回归条件是设备侧120 ms间隔。短于该间隔或极端卡顿不作为保证值。

### 炸药证据的边界

- 原版 `DefineButton2_295` 只在 `/:stick >= 1` 时扣1、播放 throw 并前进；`↑` 仅在回拉阶段挂载。手势桥已证明上滑只派发一次 `ArrowUp`，未夹物时会忽略。
- 因正常第一关初始库存为0，另建**仅QA目录**的 `candidate-goldminer-qa-inventory.swf`。它不改仓库或数据包原件：只把 Up 守卫引用的既有非零数值变量暂代库存、缩短限时并调低目标，使短时间能观察 Up 和成功商店。QA 副本 SHA-256 `8e687d3fc6c5e44670eb2c710f178d4b30a07d0a13d23296c78f57a84c6f9772`，绝不打包。
- 高频派发原桥的合成 `ArrowUp` 后逐帧截图看到引信燃烧、火焰／星爆、首件抓住的小金块消失、Money 保持 `$0`（未发生正常回拉应得的 `$50`）并恢复空钩。声明式重构后的逐帧联系表是 `qa-gold-miner/qa-inventory/burst-contact-sheet-refactor.jpg`，单帧 `burst-frame-04.png`可见红色炸药贴近被夹金块，`burst-frame-05.png`可见爆炸亮点及物品消失。它验证了 Up 能被原版处理器接受并产生爆炸动作，**不等于**在未改原件上完成了“进店购买1个炸药→真实库存减1→使用”的全链路。该采购/消耗全链路仍是正式发布前待办；静态代码明确原处理器的消耗逻辑未被替换。

## 4. 区域、场景与跨屏坐标

宿主不是用屏幕宽高的固定百分比或某一台手机的像素。Ruffle `metadata.width/height` 给原件舞台550×400，画布 `getBoundingClientRect()` 给真实 CSS 画布矩形，按 `showAll` 的等比居中公式求：

`scale = min(canvas.width / stage.width, canvas.height / stage.height)`，`contentLeft = (canvas.width − stage.width × scale) / 2`，`contentTop` 同理；触摸 `clientX/Y` 先减画布矩形原点，再减黑边并除以 `scale`，得到原版逻辑舞台坐标。绘制像素采样则再把逻辑坐标映射到 `canvas.width/height` backing pixels（DPR 可不同）。

Android Pixel 6 API35 真机态（软件模拟器）实测：物理2400×1080、density420、DPR2.625；WebView 受左侧 display cutout 影响，页面可见 CSS 仅866.2857×412.1905、窗口屏幕 X偏移128物理px，画布 backing 2273×1081。逻辑舞台实际从物理x≈521到≈2009居中显示。代码读取 DOM 的真实画布矩形，因此不硬编码128或2400；同套代码在浏览器844×390、960×720、915×412@2.625、800×360@2、640×360@2.5、720×1280@2均得到正确的逻辑坐标。

- **矿洞可操作区**：逻辑x∈[0,550]、y∈[68,400]。y<68的整条HUD（Money／Goal、矿工、Exit Level、Time／Level）不是手势区；x超出舞台的Ruffle黑边也不是。逻辑边界来自原件550×400画面实测：黄色HUD、暗分隔线、矿洞从约y=68起；不是随手机屏幕变化的像素常量。
- **场景判定**：只有当前确实是原版采矿界面才接受手势。读画布逻辑坐标(5,22)的HUD底色，实测原件游戏态 RGB≈(255,208,52)，通道容差40、alpha≥240；明确为其他场景则不派发任何方向键，也不拦截普通触摸。探针坐标远离文字、按钮与矿工；黑边、标题、失败、广告/提交分数、成功商店的样本都判为非矿洞。读不到画布或异常时返回 false，宁可不启用也不乱发键。
- 标题轻点Start／Instructions、局内点Exit Level、失败后的Play Again、成功商店的Next Level在测试中均保留原生 Ruffle 鼠标语义；在标题和商店单击不会产生合成ArrowDown，Exit Level没有误下钩。

场景判定绑定当前打包的 Ruffle Canvas 2D渲染及原件HUD画面，不是通用OCR，也没有对游戏业务做修改。已验证的界面是原件的标题、第一关采矿、退出后的失败提示、失败后的升级广告页、达到目标后的商店、点Next Level后的第二关采矿；未逐一走完所有30关及可能的特殊奖励动画。如果以后换Ruffle版本/渲染器、修改SWF、改缩放算法或HUD外观，必须重跑场景与边界回归；不能静默沿用本结论。

## 5. 接入点与兼容边界

- `app/src/main/assets/ruffle/touch-gestures.js`：纯通用引擎；无游戏名、无黄金矿工键位或布局常量。舞台边界在读取Ruffle元数据时再次校验；元数据在异步load完成前尚未就绪时，attach可先初始化，真正触点读取时会重新取元数据并在无效时返回false。
- `app/src/main/assets/ruffle/host.html`：加载自研通用引擎；仅当查询参数`touchConfig`有值时在Ruffle加载成功后解析安装；给`#stage`设`touch-action:none`。
- `app/src/main/java/com/childhoodsave/app/GameActivity.kt`：只把数据包`touch`对象经URL编码传给本地HTTPS源；不再识别或硬编码具体游戏profile。包内没有启动器专用目录数据或具体游戏资料。
- `tests/gold-miner/touch-gestures.test.mjs`：11项纯Node测试，覆盖不同长宽比/DPR的同比例映射、由配置驱动的边界与探针、各类位移与对角、长按、抵消、一次派发、取消、键码、声明式键位改写，以及19种缺字段/错类型/越界/非有限值等非法配置拒绝；还静态断言启动器源码没有旧profile、游戏名、固定颜色或旧布局常量。
- 本能力是启动器通用代码新增，**0.1.20 / code21不认识 `touch`**；正式发布启动器为`0.1.21`/code22，上线目录的黄金矿工条目设置`minLauncherVersionCode=22`。启动器、游戏包、目录三份发布元数据与签名附件随`v0.1.21`同步上线；旧启动器在线刷新后会被最低版本门槛阻止下载新游戏，不会误装成无法触控的版本。

## 6. 实际验证记录（均在2026-12-20）

| 验证 | 结果与证据位置 |
|---|---|
| 原件分析 | FFDec只读脚本与SWF时间线；原有哈希保持 `7671…c0bc1`；仅QA副本有改动 |
| Node手势单测 | 重构后11/11通过；`qa-gold-miner/refactor-unit.log`；其中通用引擎与宿主/Activity静态边界测试确认启动器不含黄金矿工常量 |
| Python包门禁 | 正式发布前`prepare-gold-miner.py`通过，3条目ZIP再由脚本读回校验；`local/gold-miner-release-report.json`是本地构建报告（其中`published:false`表示打包脚本本身不发布；实际上线验收见[VERIFICATION-GITHUB-0.1.21.md](VERIFICATION-GITHUB-0.1.21.md)） |
| Gradle JVM单测 | 正式发布前clean后`:app:testDebugUnitTest`通过，现有59项0失败／错误／跳过；`qa-gold-miner/release-build.log`；`ChangelogTest`已核对最新启动器日志code22，真实目录资料门禁也覆盖新增黄金矿工双语条目 |
| Gradle构建/Lint | 第二个候选`:app:testDebugUnitTest :app:lintDebug :app:assembleDebug`一次成功；Lint 0错误、11条既有警告（与首个候选同类，无新增手势桥警告）。本地调试名`0.1.21-test.2`/code22（不作为发行版本）；归档APK `local/childhood-save-0.1.21-test.2-debug.apk`为10,282,389字节，SHA-256 `c04032dd2262ccf6d9bfa68efb77abfd900ffb26bf18673a53bea050f71fc0c0`；APK内`host.html`和`touch-gestures.js`均与当前源逐字节一致，未嵌入任何`.csgame`／`.swf`或`assets/catalog.json`。 |
| Chromium真实触摸回归 | 重构后再次在844×390 CSS、DPR2移动仿真得到21/21 PASS，0 Ruffle运行时异常；`qa-gold-miner/refactor-integration.log`及更新后的`gesture-integration/`截图。测试页面URL只传数据包`touch`配置；覆盖Start、两指不误触、下划无键、上滑只ArrowUp、轻点仅ArrowDown、快速左右滑各派发对应键且画面收回、Money保持0、HUD排除、Exit原生退出、失败页原生Play Again回标题并再次Start、5种视口尺寸同场景识别 |
| 时序证据 | `qa-gold-miner/gesture-timing.log`及截图：浏览器在延后40/100/180ms后发两段短滑；`gesture-integration/`最终版快速左右滑画面。Android `android-left-gap120-2.png`、`android-right-gap120-2.png`显示空钩收回、Money$0 |
| Android真实安装运行 | 模拟器Pixel6 API35、2400×1080、DPR2.625、左侧cutout。首个code1包曾在同一模拟器从系统选择器导入并展示原版封面、英文详情和Play（历史证据`android-detail-en.png`等）。重构后安装`0.1.21-test.2`调试版，再经「Local import」导入`gold-miner-0.1.0-test.2.csgame`；`refactor-mygames.xml`及`android-refactor-imported.png`确认我的游戏显示`v0.1.0-test.2 · Installed size 419.9 KB`与Play，离线可启动。 |
| Android真实触摸桥（重构后） | WebView DevTools URL实际为`...&touchConfig=<编码后的完整manifest对象>`，不再有`touchProfile`；`refactor-*`/`android-refactor-*`证据。真实触摸Start原生进入；`input tap`下钩后设备侧sleep120ms＋80ms swipe：`android-refactor-left-log.json`记录pointerType=touch、合成ArrowDown→ArrowLeft（pointerdown相隔约136ms），`android-refactor-left.png`见钩已收回、Money$0；`android-refactor-right-log.json`记录ArrowDown→ArrowRight且`android-refactor-right.png`同样Money$0。HUD物理(1711,81)点Exit只有原生pointerdown无合成键（`android-refactor-exit-log.json`为空keys），`android-refactor-exit.png`显示原版失败提示。该行是正式发布前通用桥重构的调试验收；正式签名结论见下方及[双平台发布验收](VERIFICATION-GITHUB-0.1.21.md)。 |
| 成功商店与QA炸药 | 声明式重构后仅隔离QA副本在Chromium重跑：正常夹取不取消→时间结束显示成功商店；`shopActiveAtMine=false`，真实触摸Next Level转回第二关采矿且`activeAt=true`、日志只有最初的ArrowDown而无新增合成键。证据 `qa-gold-miner/refactor-shop.log`与`qa-shop-refactor/`的商店、第二关截图。同一最终QA副本高频上滑重录见`refactor-burst.log`和`burst-contact-sheet-refactor.jpg`；原件与交付包都不是这些QA字节，见上节限制。 |
| 正式签名release | `clean :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintRelease --offline`五项网络URL参数齐全，一次成功；LintRelease 0错误、10条既有警告。`dist/childhood-save-0.1.21.apk`为8,871,124字节、SHA-256 `0715c01839ca26c85edc4e1c74254b9bd827f24a60064c5b9f767923dfd900a9`；aapt2确认`com.childhoodsave.app`、versionName0.1.21、versionCode22、非debuggable；apksigner确认v2通过，证书SHA-256 `673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`。`prepare-release.py`独立校验通过；85条目，无`.csgame`／`.swf`／`assets/catalog.json`；dex内五个CDN/源码URL均为正式地址，无旧测试版本名；内嵌host／通用手势JS／日志与源逐字节一致。 |
| Android正式升级与真实触摸 | QA模拟器先卸载debug测试包，装回正式签名`0.1.20/code21`，经系统选择器导入正式发布的`gold-miner-1.0.0.csgame`，我的游戏显示`v1.0.0`。随后直接`adb install -r dist/childhood-save-0.1.21.apk`覆盖成功，版本22/0.1.21，已装Gold Miner 1.0.0和Play仍在（`release-before-upgrade.xml`、`release-after-upgrade.xml`、`release-after-upgrade.png`），证明正式签名升级与数据保留。正式签名0.1.21启动后DevTools URL仍为数据包完整`touchConfig`；真实触摸Start→轻点下钩→120ms后左／右滑分别记录ArrowDown→ArrowLeft／ArrowRight，`release-left.png`／`release-right.png`见空钩回到绞盘、Money$0；HUD点Exit无合成键（`release-left-log.json`、`release-right-log.json`、`release-exit-log.json`）。正式发布包英文详情实际显示1.0.0、完整英文资料，见`release-detail-en.png`／`release-detail.xml`。上线后已从线上镜像重新安装，新封面成品及在线验收见[VERIFICATION-GITHUB-0.1.21.md](VERIFICATION-GITHUB-0.1.21.md)。 |

## 7. 上线与验收边界

- 用户确认本地实机体验正常，随后明确授权推送。正式发布范围为`childhood-save-0.1.21.apk`、`gold-miner-1.0.0.csgame`、`gold-miner-cover.png`；GitHub main/Tag/Release与Gitee镜像清单、附件同步，根`launcher.json`／`catalog.json`已上线，匿名下载与线上结果记录在[VERIFICATION-GITHUB-0.1.21.md](VERIFICATION-GITHUB-0.1.21.md)。
- 本次已直接验证正式签名、0.1.20→0.1.21覆盖升级与数据保留、导入后的真实触屏和关键流程。完整全30关／特殊奖励、设备音频与不同厂商WebView多点行为没有逐项走完；不把关键流程通过写成所有硬件和全部关卡已验收。
- 若继续采用手势，评估极短空钩窗口下的可发现性和成功率；说明必须强调“出钩瞬间立即短滑”，但不要为了成功率擅自改为虚拟按键或取消原版的左右隐藏操作。
