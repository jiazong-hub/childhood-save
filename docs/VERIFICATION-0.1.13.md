# 0.1.13-test 验收记录：本地导入闭环、关于/隐私/GPL 页面、游戏简介、字体自适应与动效

> **历史记录**：0.1.13 阶段验证档案。 当前规则与状态见 [INDEX.md](INDEX.md)。


日期：2026-12-18
工程：`D:\童年存档\childhood-save`（构建使用 `S:\childhood-save`）
测试机：Pixel_6 AVD，Android 15 / API 35，1080×2400，420 dpi，手势导航；字体默认 1.0（另测 1.3 / 2.0），未连接真机
版本：`0.1.13-test` / versionCode 14，调试签名
上一版本：[AUDIT-0.1.12.md](AUDIT-0.1.12.md)（全量复审）

## 1. 构建与产物

| 项 | 结果 |
|---|---|
| `:app:testDebugUnitTest` | **26/26 通过**（新增 `IntroCatalogTest` 3 项；含 ErrorText 2、VersionInfo 4 等） |
| `:app:assembleDebug` | 通过；10,381,374 字节；SHA-256 `3e0bf8d2112b6bee60cafba30e3cfefc9f7b8b11a7f094861f7c671e473f9aec` |
| `:app:assembleRelease`（无签名） | 通过；8,692,872 字节；SHA-256 `8dd459e5efe1fb604d60a8f6bd02adbc7b9e2005c128bdd2acc074358ffd946d` |
| `:app:lintRelease` | 通过；0 errors，10 warnings（无新增 warning） |
| 签名 release 验证包 | 8,696,968 字节；SHA-256 `9767156b761a0e9b78ab989c1f7601d972c58ce3d663308264d77c4e5e192da4`；v2；证书 `673409a9…ed286`；仍为 `-test`、无 GitHub 源地址，不是发布附件 |
| APK 内容 | debug：`assets/catalog.json`、自研 `demo.csgame`、`assets/legal/*`、Ruffle；release：无 `.csgame`/`.swf`，含 `assets/legal/*`；无 QA 标记 |
| 最终设备状态 | 清数据安装 0.1.13-test 后从「游戏库 → 本地导入」导入 **SnowCraft 1.0.1 资料包**；manifest 1.0.1/10001，SWF 哈希仍 `c1621361…7304d`；字体 1.0、动画缩放 1；环境已清理 |

`dist/` 中新增：`childhood-save-0.1.13-test-debug.apk`（= `childhood-save-launcher-preview-debug.apk`）、
`childhood-save-0.1.13-test-release-unsigned.apk`、`childhood-save-0.1.13-test-release-signed.apk`。
另新增本地数据包 `dist/snowcraft-1.0.1.csgame`（同 `D:\童年存档\local\snowcraft-1.0.1.csgame`）。

## 2. 本版已实现并实测

### 2.1 本地导入：与在线下载同一等级

实现（`GameInstaller.installFromUri`、`MainActivity.importLocal`）：

- 本地导入和在线下载共用 `installing` 互斥；已有任务时再次点「本地导入 / 下载」会提示「已有游戏正在安装」，不产生并发。
- 复用 `TaskProgressDialog`：`READ`（正在读取所选文件…，带百分比，可取消）→ `VERIFY`（正在校验安装包…，隐藏并停用取消）→
  `INSTALL`（正在安装…，不可取消）。新增 `InstallPhase.READ`。
- 读取时按块检查取消，读阶段失败/取消会删除 staging 临时文件，**已安装版本不动**。
- 读取大小上限 512 MB（与包解压上限一致）；读阶段同时统计大小并节流上报（每 128 KB / 结束）。
- 失败弹窗「导入失败」+ 友好原因 +「重试 / 取消」；「重试」复用上一次选择的 URI（授权仍在时直接重试，无需重新选文件）。
- 成功 Toast「已导入 / 已重新导入 游戏名 版本」，切回「我的游戏」并刷新占用；结束后关闭进度框。
- 回调全部回到主线程并作 `isDestroyed / isFinishing` 防护。

实测（Android 15 模拟器，全部走真实「我的游戏 → 本地导入 → 系统文件选择器」入口）：

| 场景 | 结果 |
|---|---|
| 正常读取进度 | 180 MB 测试文件读取中截到「导入数据包 / 正在读取所选文件… 39%」→「… 100%」→ 校验失败（随机内容不是 ZIP）。[reading-39](screenshots/0.1.13/import-reading-39.png)、[reading-100](screenshots/0.1.13/import-reading-100.png) |
| 失败与旧版保留 | 选入文本文件 `qa-bad.csgame` → 弹窗「导入失败／文件不是有效的数据包／已安装的游戏不会受影响。」+ 取消/重试；当时已装 SnowCraft 1.0.0 仍在、仍可启动。[import-failure-retry](screenshots/0.1.13/import-failure-retry.png) |
| 重试成功（真实升级） | 保持弹窗，把同一路径文件替换为 `snowcraft-1.0.1.csgame` 后点「重试」→ 成功导入 1.0.1；「我的游戏」显示 `v1.0.1 · 安装占用 834.6 KB`；SWF 哈希不变。之后再从本地导入 1.0.3（4000 个占位文件的 QA 包）验证完成。 |
| 读取阶段可取消 | 460 MB 测试文件（`qa-huge.csgame`，随机内容）：选入后截到「正在读取所选文件… 20%」+ 按钮「正在取消…」[import-cancelling](screenshots/0.1.13/import-cancelling.png)；取消后回到「我的游戏」，仍是 1.0.1、没有失败弹窗；`files/staging` 为空；无 VERIFY/INSTALL 阶段日志 → 取消没有进入校验/安装，旧版保留。[import-after-cancel](screenshots/0.1.13/import-after-cancel.png) |
| 安装阶段 UI | 1.0.3 QA 大包（4000 条目）读取后在逐帧截图抓到「正在安装…」→ 成功 Toast「已导入 snowcraft 1.0.3」→ 我的游戏 `v1.0.3 · 安装占用 891.7 KB`。[import-installing](screenshots/0.1.13/import-installing.png) |
| 互斥（代码审查 + 入口未逐一并发实测） | `importLocal` / `install` 共用 `installing`；`pickFile()` 在安装中提示并返回。由于进度框非取消不可关闭，正常 UI 下无法再触发第二个入口；静态路径已核对。 |

说明：`正在校验安装包…` 仍只有极短可见时间（大量小文件时也只在毫秒级），未抢到该文字的截图；`ChildhoodImport` 日志与
校验失败弹窗证实该阶段存在。原版 1.0.0 与 1.0.1 的 SWF 哈希在全部本地导入/取消/失败/重试后保持
`c16213617be1e5d4cfe7479447535e84375cbd5ecb7ccdfc987c8ffc9247304d`。

### 2.2 「关于」「隐私政策」「版权与开源许可」「导入与离线游玩」升级

**关于**（设置 → 关于童年存档；`SubPages.aboutPageView`）：

- 三段式：品牌区（Logo / 童年存档 / CHILDHOOD SAVE / slogan / 版本胶囊 `版本 0.1.13-test · build 14`）→
  意图卡（「把小时候还给你」+ 一段定位）→ 信息卡（开发者 / 联系邮箱 / 条件显示源代码 / 条件显示检查更新）→
  法律卡（隐私政策 / 版权与开源许可 / 使用帮助）→ 底部 `© 2026 童年的你` 与游戏内容版权声明。
- 开发者：**童年的你**；联系邮箱：**hello.zkyang@gmail.com**（点击用 `mailto:` 打开邮件应用，无邮件应用时弹窗给出邮箱）。
- 「源代码」和「检查更新」分别只在 `BuildConfig.SOURCE_URL`（新增 Gradle 属性 `childhoodSourceUrl`）与
  `BuildConfig.LAUNCHER_UPDATE_URL` 非空时显示；未配置时不出现死入口。设置里的旧「检查更新」行已移入关于页。
- 截图：[about](screenshots/0.1.13/about.png)、[about-bottom](screenshots/0.1.13/about-bottom.png)

**隐私政策**（设置 → 隐私政策）：独立可滚动文字页，顶部「生效日期：2026 年 12 月 18 日 · 版本 1.0」，8 个小节：
我们收集的信息 / 仅保存在你设备上的信息 / 联网情形 / 权限与文件访问 / 信息的保存、删除与卸载 / 未成年人 /
第三方服务 / 政策的更新与联系。正文与最终批准的草案一致（纯本地、无账号无广告无统计 SDK、列出 INTERNET 与
REQUEST_INSTALL_PACKAGES 用途、卸载与数据删除、联系邮箱）。截图：[privacy-policy](screenshots/0.1.13/privacy-policy.png)

**版权与开源许可**：

- 5 节：GPL-3.0 版权与许可声明（`Copyright © 2026 童年的你`、源代码/自研示例/数据包规范文档以 GPL-3.0 发布）/
  游戏内容归属与不隶属声明（含侵权联系邮箱）/ 第三方开源组件（Ruffle MIT 或 Apache-2.0；AndroidX WebKit Apache-2.0）/
  **泛化致谢**（不点名任何厂商/作者）/ 免责声明。
- 页底四个按钮可读全文：`GNU GPL v3.0 许可证全文`（35,149 字节的官方 GPL-3.0 文本）、`Apache License 2.0 全文`、
  `Ruffle MIT License 全文`、`第三方组件说明`（更新后的 THIRD_PARTY.md）。均已从 `assets/legal/` 实测打开，
  首屏显示 GPL 标题；页面内文本可选择复制。截图：[license-top](screenshots/0.1.13/license-top.png)、
  [license-buttons](screenshots/0.1.13/license-buttons.png)、[gpl-text](screenshots/0.1.13/gpl-text.png)
- 仓库根目录新增 `LICENSE`（GNU GPL v3.0），`THIRD_PARTY.md` 增加「童年存档本身」版权与 GPL 说明；
  `assets/legal/THIRD_PARTY.md` 同源更新。

**导入与离线游玩**（帮助）：从原来的小弹窗升级为独立页，5 节：获得游戏 / 导入数据包 / 离线游玩 / 备份与恢复存档 /
关于原版内容；从设置行或关于页的「使用帮助」均可进入。文档内容与新的本地导入进度/取消/重试能力一致。

导航：新子页用 `SubPage` + 历史栈（`openSubPage` / `goBackSubPage`），从关于进入隐私/许可/帮助，再进入许可证全文，
返回键逐级回到关于/设置；底栏切换会清空子页栈。全部实际点过并按返回验证。

### 2.3 游戏简介扩写（intro + highlights）

- `GameInfo` 新增 `intro: String`、`highlights: List<String>`；`Catalog.parse` 读取目录 JSON 的可选字段，
  `Catalog.load` 对已安装包优先用 manifest 的 `intro/highlights`，缺省回退到目录 listing（旧 1.0.0 包也能立即显示
  新版简介）；旧字段 `description` 仍保留为短摘要。`highlights` 会 trim、去空、最多 6 条。
- 详情页「游戏简介」：优先 `intro`（无则 `description`，再无「暂无简介。」），行距 1.4；下方有「看点」标题与 `· 看点`
  小条目；不再只有一段话。截图：[final-detail-intro](screenshots/0.1.13/final-detail-intro.png)
- `tools/prepare-catalog.py` 现在会把 manifest 的 `intro` / `highlights` 带进目录 JSON；`docs/CSGAME-v1.md` 字段表已补这两个可选字段。
- **SnowCraft 1.0.1 资料更新包**：`D:\童年存档\local\snowcraft-1.0.1.csgame`（并复制到 `dist/`），
  796,342 字节，SHA-256 `a4b3be226db7d84b80fb4d7045bf9d2be7af178247cb7e8bdda69dd0c59dec37`；
  相对 1.0.0 只改 manifest：`version 1.0.1`、`versionCode 10001`，新增 `intro`（**只保留已确认的第一段**）与 3 条 `highlights`；
  包内 `game/movie.swf` 与 1.0.0 逐字节相同（`c162…304d`）。**1.0.0 原包未改动**（`DF2E…7CD3`、796,100 字节）。
  原 `local/snowcraft.csgame` 继续作为原版回归基准；后续上传 GitHub 用 1.0.1。
- **Demo 1.0.1**（仅 debug）：manifest 增加 intro/highlights/description/author（童年的你）/subtitle/platform/year 并
  bump 到 1.0.1/10001；`app/src/debug/assets/demo.csgame` 重新打包（2,055 字节）；内置 `catalog.json` 两个条目同步
  1.0.1/10001 并带新增字段。
- 单测：`IntroCatalogTest` 3 项通过（读取 intro/highlights、trim/去空/上限 6、旧条目的回退字段）。
- 实测：用旧 1.0.0 包时详情页已显示新简介/看点（目录回退，[detail-1.0.0-fallback-intro](screenshots/0.1.13/detail-1.0.0-fallback-intro.png)）；
  导入 1.0.1 后由包内字段显示同样内容；导入 1.0.3（QA 填充包）后详情显示「版本 1.0.3…」状态正常。

### 2.4 字体：1 倍优先、1.3/2.0 自适应

- 不增加 App 内字号切换，跟随系统 `fontScale`；测试值由 `adb settings put system font_scale` 临时设置，已恢复 1.0。
- **1.0** 是主要打磨目标：0.1.13 的新页面、简介和动效均以 1.0 验收；无裁切/重叠。
- **1.3**：游戏库保持三列横排（标题 432 px、按钮 298 px），元信息自然换行两行；[library-1.3x](screenshots/0.1.13/library-1.3x.png)
- **2.0** 响应式改动：
  - `gameRow`（游戏库/收藏）在 `fontScale ≥ 1.5` 时改为「封面+信息在上、全宽按钮在下」的竖排布局；标题不再断成
    `SnowCraf/t`。[library-2x](screenshots/0.1.13/library-2x.png)
  - 详情统计卡在 `≥1.5` 时改为 2 + 1 两行（发行年份/已安装版本 一行，安装占用/下载大小另起整行），不再把「已安装版本」
    「891.7 KB」挤成多行。[detail-2x](screenshots/0.1.13/detail-2x.png)
  - 「我的游戏」已安装行在 `≥1.5` 时改为信息在上、「开始游戏 + 卸载」在下；不再压窄标题/版本行。[mygames-2x](screenshots/0.1.13/mygames-2x.png)
  - 设置、关于、隐私/许可页本来就是纵向结构，2.0 下可滚动不裁切（关于截图 [about-2x](screenshots/0.1.13/about-2x.png)）。
  - 所有弹窗/进度框延续 0.1.11 的竖排/滚动策略（fontScale ≥1.3 时按钮竖排，最大 360dp 宽）。

### 2.5 动效与视觉打磨（无触感反馈）

新增 `Motion.kt`：统一缓动 `PathInterpolator(0.2,0,0,1)`、时长 80–220 ms，`ValueAnimator.areAnimatorsEnabled()` 为 false
时全部跳过；**未加任何震动/触感反馈**。

- 底栏切页：内容淡入 + 6dp 上移 190ms；选中图标 0.88→1 回弹 220ms。
- 进入详情 / 关于 / 隐私 / 许可：淡入 + 22dp 水平位移 220ms；子页返回为反方向 16dp。
- 游戏库首次/切页入场：前 5 行错开 26ms 淡入上移 200ms（搜索/筛选实时输入时不重播）。
- 封面：占位图到实际图片 180ms 淡入（`fadeInImage`）。
- 收藏：心形 1→1.16→1（100 + 150ms），**原地更新图标/颜色/描述/选中态，不再整页重建**（同时避免滚动位置被重置）。
- 弹窗 / 进度框：`animateDialogIn` 0.98→1 + 6dp 上浮 + 淡入 180ms；进度条用 `setProgress(value, true)` 平滑推进；
  阶段切换文案淡入。
- 按钮按下：可点主按钮/图标按钮/弹窗按钮 0.97 缩放 80ms → 130ms 恢复（保留原有 Ripple 水波纹）。
- 主题切换：`recreate()` 后 `overridePendingTransition(fade_in, fade_out)` 交叉淡入。
- 实测：以上交互在 0.1.13 构建上全部点过；`animator_duration_scale=0`（关闭动画）状态下重新启动、切设置、开主题
  弹窗、切换主题均正常显示与操作（回到 `1` 后主题切换也正常）；无残留不可见页面。
- 其他小打磨：存储/备份为 0 时显示 `0 B` 而非 `—`；我的游戏副标题/关于文案更新。

## 3. 待实测 / 未完成（与上轮相同的外部条件）

| 项 | 状态 |
|---|---|
| 真机验收 | **未做**：仍只有 emulator-5586，没有实体设备；系统栏/手势/开孔、触屏手感、音频、前后台、覆盖升级、原版《打雪仗》完整回归待真机 |
| GitHub 源与真实下载 | **未配置**：本机无 GitHub 凭据/仓库；最终 APK 的 `CATALOG_URL`、`LAUNCHER_UPDATE_URL`、`SOURCE_URL` 均为空。需要项目方提供仓库地址后再配置；源码地址/检查更新入口已写好条件显示 |
| 启动器自更新 | 新 `TaskProgressDialog` 的启动器更新接线未在真实源上实跑；待 GitHub 配置后用真实清单/APK 回归 |
| TalkBack | 按用户决定**不列入测试/发布要求**；已有语义（返回/收藏/选中态等）保留 |
| 公开前素材/许可审计 | `LICENSE` 已定为 GPL-3.0 且 `THIRD_PARTY.md` 已补；但 `docs/screenshots/` 历史截图与 `games-src/snowcraft-remaster/game/art-ref/` 用户提供 SVG 的分发权仍需在公开仓库前审计/处理；历史重制目录也不应随公开源码直接放出 |
| 触感反馈 | 按用户要求未加 |
| 正式版本号 | 未定；当前仍是 `0.1.13-test`；真机与真实 GitHub 通过后再定正式 versionName/versionCode |

## 4. 证据索引

- 新截图：`docs/screenshots/0.1.13/`（about, privacy-policy, license-top, license-buttons, gpl-text,
  import-reading-39/100, import-installing, import-failure-retry, import-cancelling, import-after-cancel,
  library-1.3x, library-2x, detail-2x, mygames-2x, about-2x, final-library, final-detail-intro 等）。
- 原始 QA 目录：`build/qa/` 与外部副本 `D:\童年存档\qa-0.1.12\`（0.1.12 复审）；本轮 QA 截图在
  `build/qa/shots/v13-*`、`build/qa/v13-*.txt`。**注意 `build/` 在 Gradle clean 时会被清掉**；长期归档请复制
  `build/qa` 到仓库外（本轮已另存 `D:\童年存档\qa-0.1.13\`）。
- 关键 dump：`v13-about.txt`、`v13-privacy-top.txt`、`v13-license-top.txt`、`v13-gpl-top.txt`、
  `v13-import-failure.txt`、`v13-after-retry-import.txt`、`v13-library-2x.txt`、`v13-detail-2x-new.txt` 等。
- `LICENSE`（GPL-3.0）在仓库根目录；`app/src/main/assets/legal/` 有 GPL/Apache/MIT/THIRD_PARTY 四份文本；
  `docs/CSGAME-v1.md` 已补 `intro`/`highlights` 字段说明。
