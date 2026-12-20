# 童年存档 0.1.21

正式发布：2026-12-20。启动器与数据包分别版本化；本次包含启动器0.1.21通用触屏能力，以及新游戏《黄金矿工》1.0.0。用户实机体验验收通过后授权发布；双平台发布后验收见 [VERIFICATION-GITHUB-0.1.21.md](VERIFICATION-GITHUB-0.1.21.md)。

## 启动器 0.1.21（versionCode 22）

- Flash 游戏新增可选触屏手势支持：根据数据包提供的键位与区域，将轻点和方向短滑转换为原版方向键；具体操作由各游戏数据包说明。

这是通用运行时能力，启动器不内置黄金矿工的标题、介绍、封面、键位、矿洞坐标或颜色。旧游戏未声明 `touch` 时行为不变。

## 黄金矿工 1.0.0（versionCode 10000）

- 经典 2003 Flash 版《黄金矿工》上线：摆动钩爪抓取金块、钻石与福袋，限时达成每关目标。
- 支持手机横屏触控：轻点下钩，回拉时上滑使用炸药，出钩瞬间左右滑可空钩收回。

数据包保留用户提供原件，SWF 逐字节未改；采用完整原版标题画面制作封面，含完整中英文资料。没有存档，`hasSave:false`。旧 0.1.20 不识别触屏配置，发布后的目录条目设置 `minLauncherVersionCode:22`。

## 发布清单

以下文件是本次正式发布的最终附件。归档副本位于忽略目录的`dist/`，正式原件已上传到GitHub Release并同步到Gitee镜像；它们不随公开源码仓库提交：

| 附件 | 本地路径 | 字节数 | SHA-256 |
|---|---|---:|---|
| childhood-save-0.1.21.apk | `dist/childhood-save-0.1.21.apk` | 8,871,124 | `0715c01839ca26c85edc4e1c74254b9bd827f24a60064c5b9f767923dfd900a9` |
| gold-miner-1.0.0.csgame | `dist/gold-miner-1.0.0.csgame` | 350,884 | `2abf93f131b509c269d9e2bf6c112eba13ee0c877d0fe302474e46f60c7ed07c` |
| gold-miner-cover.png | `dist/gold-miner-cover.png` | 130,340 | `816f000e9ea06b1032790e8ab35cf2fd1734904d9fec0f33b7a7939e10e7cba9` |

发布标签 `v0.1.21`。根 `launcher.json` 和 `catalog.json` 指向本次附件：启动器为`v0.1.21/childhood-save-0.1.21.apk`，黄金矿工条目为`v0.1.21/gold-miner-1.0.0.csgame`和`gold-miner-cover.png`，Gold Miner下载要求启动器code≥22。旧SnowCraft、北京浮生记条目及其GitHub旧附件地址保持不动。Gitee镜像同步本次清单与附件。

黄金矿工封面采用完整550×400原版标题画面，保留原始比例，不补黑边或背景；详情页可完整铺展，方形列表小图按现有规则居中裁切。该调整仅改变数据包内封面、独立封面附件及目录哈希，不改启动器代码，故签名APK仍为8,871,124字节、SHA-256 `0715c01839ca26c85edc4e1c74254b9bd827f24a60064c5b9f767923dfd900a9`，无需重建。

以上附件已通过GitHub Release与Gitee raw匿名下载校验；根`launcher.json`、`catalog.json`已从两平台公开可用。详细结果见[VERIFICATION-GITHUB-0.1.21.md](VERIFICATION-GITHUB-0.1.21.md)。

## 发布验证摘要

- 原件仍是298,764字节、SHA-256 `7671ca6de3fa447c797544c5199d8f59372e6e9b9cfa8b64eaffd55a403c0bc1`；正式包内SWF逐字节相同。
- 数据打包门禁通过，正式manifest是1.0.0/code10000，双语玩家日志各2条、只写主要上线与触控信息。
- Node手势/配置测试11/11、真实Chromium触摸回归21/21通过；Gradle clean后的JVM单测59项通过、0失败/错误/跳过。
- signed `assembleRelease`与`lintRelease`通过；LintRelease 0错误、10条既有警告。
- `aapt2`确认`com.childhoodsave.app`、0.1.21/code22、非debuggable；`apksigner`确认APK Signature Scheme v2通过，发行证书SHA-256为`673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`；独立`prepare-release.py`验证通过。
- 正式APK共85个条目，无`.csgame`／`.swf`／`assets/catalog.json`，内嵌通用触摸桥与当前源一致；五个服务地址CDN/更新/源码属性已配置为正式值，不再含测试版本名。
- 真实Android模拟器：正式签名0.1.20→0.1.21直接覆盖升级成功，升级前导入的黄金矿工1.0.0仍在；正式签名0.1.21启动后通过数据包`touchConfig`运行，真实触摸下钩、快速左／右滑空钩收回、Money保持$0，HUD Exit不发合成键。详见[GOLD-MINER.md](GOLD-MINER.md)及`qa-gold-miner/release-*`证据。

## 发布范围

本次发布启动器`childhood-save-0.1.21.apk`、新游戏`gold-miner-1.0.0.csgame`及目录封面`gold-miner-cover.png`，标签`v0.1.21`；根`launcher.json`与`catalog.json`指向新标签资产。旧SnowCraft、北京浮生记条目及其已发布附件保持可用。GitHub与Gitee匿名下载、清单一致性及线上更新结果记录在[VERIFICATION-GITHUB-0.1.21.md](VERIFICATION-GITHUB-0.1.21.md)。

本次已直接验证正式签名升级、关键触屏、双平台匿名下载、线上目录、在线重装与更新检查。全30关／特殊奖励、不同厂商WebView多点行为与设备音频没有逐项走完，不把它们写成已通过。
