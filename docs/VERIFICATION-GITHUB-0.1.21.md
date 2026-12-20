# 童年存档 0.1.21 · 双平台发布后验收

验收日期：2026-12-20。结论：**GitHub与Gitee双平台正式发布完成，匿名下载产物哈希一致，线上目录、在线安装与更新检查通过。**

## 1. 发布位置与版本

- GitHub Release：<https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.21>，API release id `490004780`，`draft:false`、`prerelease:false`、`published_at:2026-12-20T12:30:55Z`（北京时间20:30:55）。`releases/latest`返回该版本；旧`v0.1.20`、`v0.1.19`、`v0.1.18`、`v0.1.15`仍在。
- Gitee镜像：<https://gitee.com/jiazong-hub/childhood-save-mirror>，`master`由`3b46c23`更新到`0417ae80f909678dcc68198053b0b30e7fd17d72`；清单、新附件与README同步。
- 正式启动器：`0.1.21` / versionCode 22；正式新游戏：黄金矿工`1.0.0` / versionCode 10000。
- 本地正式发布提交：`e065229b143722d0a24a547a57731d3fd8457757`（`Release 0.1.21 with Gold Miner and touch gestures`）；GitHub `main`指向该提交。
- 标签`v0.1.21`是annotated tag，标签对象`e47da84bb2f1f9ea784f906c4ffd4b749d0a8f1b`，解引用`^{}`为发布提交`e065229…`。
- 本轮经用户明确授权后才执行以上远端写入。GitHub OAuth设备登录经用户完成双重验证后重新授权；凭据只存本机系统凭据存储，不在仓库、日志或本文记录令牌。首次推送时本机GitHub入口DNS异常，使用公共DNS核实的官方地址经临时本地CONNECT隧道完成；匿名下载未发送Authorization。

## 2. 附件和目录校验

| 正式附件 | 字节数 | SHA-256 |
|---|---:|---|
| `childhood-save-0.1.21.apk` | 8,871,124 | `0715c01839ca26c85edc4e1c74254b9bd827f24a60064c5b9f767923dfd900a9` |
| `gold-miner-1.0.0.csgame` | 350,884 | `2abf93f131b509c269d9e2bf6c112eba13ee0c877d0fe302474e46f60c7ed07c` |
| `gold-miner-cover.png` | 130,340 | `816f000e9ea06b1032790e8ab35cf2fd1734904d9fec0f33b7a7939e10e7cba9` |

- GitHub Release API三个资产的`state`均为`uploaded`，远端`size`与`digest:sha256:…`与上表一致。资产上传后GitHub计算的摘要独立佐证了本地哈希。
- 匿名经GitHub Release URL下载APK、数据包、封面到`qa-gold-miner/published-0.1.21/github-*`，字节数与SHA-256均与上表一致。APK在入口网络不稳定时断点续传完成；哈希覆盖完整文件，不是局部样本。
- 匿名从Gitee raw下载到`gitee-*`，同样得到上表三个完全相同的大小与SHA-256。Gitee镜像`files/`同时保留SnowCraft1.0.4、北京浮生记1.0.1及原封面，本次以新APK替换仅镜像保留的旧版APK；GitHub旧Release未删除或改写。
- GitHub raw main的`launcher.json` 6,715字节、SHA-256 `1555edc343c5c1d05f0df8667354b893397d6096d199fc47076e7eafef666063`；`catalog.json` 14,420字节、SHA-256 `e7188bc61042d736638903ad33561f92eb6d0f65859286664e195d219cac819b`。匿名下载的GitHub raw、Gitee raw及本地发布文件三处逐字节一致。
- `catalog.json`新增黄金矿工1.0.0/code10000，下载与封面哈希取自上表正式附件，`minLauncherVersionCode:22`，含完整中英文资料及两条精简日志；旧SnowCraft、北京浮生记条目未改。`launcher.json`为0.1.21/code22，日志一条，Gitee路径与最终文件名一致；`prepare-launcher.py --check`通过。
- 正式APK由发行证书v2签名、非debuggable，无嵌入`.csgame`/`.swf`/目录；最终APK哈希自发布前签名构建至上传后一致。封面调整仅影响数据包/目录，无需重建APK。

## 3. 自动门禁与发布前证据

- 用户已实机试玩并确认体验正常；发布前完成正式签名release、0.1.20→0.1.21直接覆盖升级与已安装数据保留、真实Android触摸下钩/快速左右空钩收回及HUD原生Exit。
- 数据包正式门禁通过：原件未改、550×400封面完整写入包、正式manifest双语六类资料、玩家日志各2条且无测试措辞。
- `clean :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintRelease --offline`成功：JVM59项0失败/错误/跳过；LintRelease 0 errors/10 warnings；Node手势/配置11项通过；真实Chromium触摸回归21项通过。详见[GOLD-MINER.md](GOLD-MINER.md)与[RELEASE-NOTES-0.1.21.md](RELEASE-NOTES-0.1.21.md)。
- 依赖与Ruffle版本未新增或升级，第三方法律文案无需变化；本轮只是自研通用触摸桥和游戏数据调整。

## 4. 正式线上成品验收

在Pixel6 API35模拟器（2400×1080、DPR2.625、屏幕左开孔）安装正式签名`childhood-save-0.1.21.apk`，设置中实际显示`Current version 0.1.21`。

1. **线上目录刷新**：在Library点`Refresh catalog`后实际返回三个目录条目；`Gold Miner`显示真实标题、`Gold Miner · Claw mining · Flash · 2003`副标题与`Installed · Playable offline`。证据`qa-gold-miner/publish-online-library-installed.png`、`publish-refresh.xml`。
2. **在线下载与安装**：为排除QA本地旧副本干扰，在模拟器卸载此前导入的黄金矿工；Library显示`Not installed`与`Download`。数据源为默认`Auto (Gitee first)`，点击Download后应用自动从镜像获取附件并安装，界面转为`Installed · Playable offline`，无需本地文件。证据`publish-library-notinstalled.xml`、`publish-online-download.xml`、`publish-online-library-installed.png`。
3. **真实新封面成品**：从线上重新安装后打开详情，实际显示完整550×400原版横图，几乎铺满内容宽度，无上下黑边和大片两侧底色；版本`1.0.0`，安装占用`423.3 KB`（新封面比旧补边草稿大，解压占用相应增加），下方完整英文介绍。证据`qa-gold-miner/publish-detail-new-cover.png`与`publish-detail-new-cover.xml`。此图是发布后正式流程的真实截图，不是本地设计模拟图。
4. **运行**：从在线安装后的详情点`Play`，实际进入`GameActivity`并显示完整原版标题/操作图/版权行。证据`qa-gold-miner/publish-online-download-play.png`。该线上重装包对应的正式附件哈希已由两平台匿名下载核对；同一APK哈希的真实触屏回归在发布前已完成，本次在线重装后只复验到原版标题页，没有重复整套触摸用例。新封面正式包的详情成品见上一项。
5. **更新检查**：Settings → `Check for updates`实际弹出`Version 0.1.21 is up to date.`。证据`qa-gold-miner/publish-update-check.png`、`publish-update.xml`。

## 5. 验收边界

- 已直接通过：签名与哈希、两平台匿名下载、清单逐字节一致、线上目录与在线重装、新封面成品、官方线上更新检查、旧版覆盖升级与关键手势。
- 没有逐项走完全部30关/特殊奖励、设备音频与更多厂商WebView多点行为；不把这些写成全部通过。既有已发布游戏内容未改，继续由旧Release提供。
- 本记录与正式发布提交分开：先推送`e065229`及标签并完成附件/Gitee上线，再将验收结果作为文档提交推送；标签仍指向`e065229`，不为纯验收文档改写标签。追溯时以远端main最新文档提交及`v0.1.21`标签提交分别核对。
