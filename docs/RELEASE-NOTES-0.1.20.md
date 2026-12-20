# 童年存档 0.1.20

正式发布：2026-12-20。启动器与数据包仍分别版本化；本次同时包含启动器通用职责调整、北京浮生记资料修订和SnowCraft操作说明迁移。

## 启动器 0.1.20（versionCode 21）

- **启动器不再内置任何具体游戏资料**：APK不再携带游戏目录、介绍、翻译、封面、版本历史或游戏专属操作说明。游戏资料由各自数据包维护，在线目录从数据包生成，可独立更新。
- **无缓存首启有明确指引**：全新安装且尚未成功刷新目录、或没有缓存时，游戏库显示空状态，提示联网后点“刷新目录”，也可从“我的游戏”本地导入数据包；成功刷新后目录可离线浏览。
- **第三方组件说明更新**：按实际随包分发的软件列出Ruffle、AndroidX运行时组件、Kotlin标准库及JetBrains注解的版本与许可；开发工具、测试依赖和原版游戏内容不再混入玩家可见的软件组件清单。

游戏内容、翻译与目录修正不再要求同步升启动器；本次发布0.1.20是因为可执行文件内的通用职责、目录快照和内置说明发生了变化。后续纯数据修订按[组件职责边界](COMPONENT_BOUNDARIES.md)走最小发布单元。

## 北京浮生记 1.0.1（versionCode 10001）

- 补齐英文标题、副标题、游戏介绍、三条看点与操作说明。英文界面下的游戏详情不再回退到中文资料。
- 仅修改manifest中的版本、多语言资料与版本日志；玩法、数值、图片、声音和游戏内文本未改；91项中其余文件逐字节保持不变。

## SnowCraft 1.0.4（versionCode 10004）

- 原启动器里写死的手势提示迁回数据包操作说明：屏幕右侧边缘留给游戏拖动，按返回键或从左侧边缘向内滑动打开暂停菜单，长按空白处不再弹出Ruffle菜单。
- 仅修改manifest中的操作说明、版本与日志；SWF和封面逐字节保持不变，未改玩法。

## 附件校验

| 文件 | 字节数 | SHA-256 |
|---|---:|---|
| childhood-save-0.1.20.apk | 8,867,099 | `773e2380f0a7853eb894e2fecf4b9e9a817ecab883434eb1ef18a39fadadebc0` |
| beijing-fushengji-1.0.1.csgame | 5,831,811 | `126fcf6c027ea977c9c3e1d4d01f013d2221efbd2ca91544412f36e4e1b8f2df` |
| snowcraft-1.0.4.csgame | 795,711 | `38185e437bd48b19109712185d5c4575d2cb8142863eb4c8c9c5d84cd262b509` |
| cover.png（SnowCraft在线目录封面） | 411,762 | `a18391e130958adc0f2ca65ec2bec38af44ecd954fff0c01524f2977561b2917` |
| beijing-fushengji-cover.png（北京在线目录封面） | 88,888 | `a3dc1ec5f8652425d60418821456f3f045b34404644256c3d1a3d92e5f16c67c` |

封面文件内容未变，本次作为v0.1.20 Release附件与在线目录同Tag提供。旧v0.1.19、v0.1.18、v0.1.15 Release、标签和资产保留。

正式APK为`com.childhoodsave.app`、versionName`0.1.20`、versionCode`21`，非debuggable，APK Signature Scheme v2通过；签名证书SHA-256为`673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`。APK 84项，不含`assets/catalog.json`、具体游戏介绍、`.csgame`或`.swf`。

## 验证摘要

- clean后JVM：**15类59项通过**，0失败／错误／跳过。新增真实数据门禁读取实际根目录与北京manifest，检查六类英文资料、逐条中英日志、目录与manifest同源、启动器不含游戏目录或游戏专属文案、第三方声明版本与实际依赖一致。
- `assembleDebug`、signed `assembleRelease`、`lintRelease`通过；Lint **0 errors / 10 warnings**。
- 正式签名覆盖0.1.19→0.1.20成功，安装APK哈希与交付文件一致。在0.1.20内实际导入北京1.0.1后，英文详情页标题`Beijing Fushengji`、英文副标题、完整介绍、三条看点、操作说明与1.0.1日志均真实显示；除原作者专名外无中文回退。实拍证据在QA目录的`android-beijing-1.0.1-english-detail*.png/xml`。
- 实际导入SnowCraft1.0.4后，“操作说明”弹窗显示新增的手势、返回键暂停与Ruffle长按说明，证明提示来自数据包而非启动器硬编码。
- 清空应用数据并断网冷启动0.1.20，游戏库不显示任何预置游戏；英文和中文界面分别显示明确的空目录提示与导入指引。联网刷新后的真实线上目录与下载验收记录见[VERIFICATION-GITHUB-0.1.20.md](VERIFICATION-GITHUB-0.1.20.md)。
