# 童年存档 0.1.23

正式发布：2026-12-23。启动器 `0.1.23 / versionCode 24` 于当日发布；同日后续在同一 Release 追加发布《纸牌》Windows XP版 `1.0.0`、《蜘蛛纸牌》Windows XP版 `1.0.0`和《扫雷》Windows XP版 `1.0.1`，并更新在线目录。**本次没有因数据包更新而重新发布或改动启动器APK。**

启动器验收见 [VERIFICATION-GITHUB-0.1.23.md](VERIFICATION-GITHUB-0.1.23.md)；追加数据包的双平台验收见 [VERIFICATION-GAMES-2026-12-23.md](VERIFICATION-GAMES-2026-12-23.md)。

## 启动器 0.1.23（versionCode 24）

- **顶层页面滑动切换与宽屏适配**：在游戏库、我的游戏、收藏、设置的空白处左右滑动即可切页，页面按手势方向平滑进入；手机保持竖屏，平板宽屏使用左侧导航并可按横竖屏调整布局。
- **操作区精修**：游戏库、我的游戏与详情页改用清晰的图标操作，并保留原有按钮占位；在“我的游戏”向左滑动已安装游戏即可露出与开始按钮对齐的卸载按钮。
- **保留浏览位置**：旋转屏幕或系统重建页面后，当前游戏详情、帮助等子页面与返回历史仍保留，不再直接回到首页。

## 同日追加发布的游戏数据包

- **纸牌 Windows XP版 1.0.0（versionCode 10000）**：Windows XP经典克朗代克纸牌正式上架。保留原版牌面、绿色牌桌与12种牌背，支持翻一张或三张、标准式／维加斯式计分、计时与撤销，并适配手机触摸操作。新简介与看点介绍纸牌本身的玩法与原版核心特色；封面使用当前无框画面重拍。
- **蜘蛛纸牌 Windows XP版 1.0.0（versionCode 10000）**：Windows XP经典蜘蛛纸牌正式上架。两副牌十列，单色、双色、四色三档难度，收齐八组同花色K到A顺组获胜；保留经典牌面、绿色牌毡、发牌、计分与音效，支持提示、撤销、保存进度和战况统计。新简介与看点更简洁；封面使用当前无框画面重拍。
- **扫雷 Windows XP版 1.0.1（versionCode 10001）**：更新游戏简介与看点，更清楚介绍扫雷的数雷推理玩法、首次点击安全处理、三档难度、自定义雷区、最快成绩与原版画面声音；游戏内容和规则未变。

三款均提供完整中英文资料。根据组件职责边界，本次只发布数据包与在线目录，启动器保持0.1.23/code24。三款都声明通用`host-pause-v1`，目录要求最低启动器versionCode 23。

## 发布范围与附件

`v0.1.23` Release 现有以下附件；旧正式版及其资产保留：

| 附件 | 本地路径 | 字节数 | SHA-256 |
|---|---|---:|---|
| childhood-save-0.1.23.apk | `dist/childhood-save-0.1.23.apk` | 8,904,464 | `ade3af49824604b186102c281a55a6f3917a6991148eaabc6274a43d24a44b3c` |
| solitaire-xp-1.0.0.csgame | `dist/solitaire-xp-1.0.0.csgame` | 265,883 | `77d9b94d2f61e35de6f0f8e1e682b3396d82eda412f511ddabd7d7f8ef7f76e4` |
| spider-solitaire-xp-1.0.0.csgame | `dist/spider-solitaire-xp-1.0.0.csgame` | 478,871 | `43f9310f29083e5f4dd79627675a5b83e9cd8e00dce16e50d8354d351cdfdc9d` |
| minesweeper-xp-1.0.1.csgame | `dist/minesweeper-xp-1.0.1.csgame` | 300,709 | `ec143cbd47a84a2c2000180398272391b3c1dbb759fa19e6afb172afd6a125bb` |
| solitaire-xp-cover.png | `dist/solitaire-xp-cover.png` | 97,186 | `794da8b1dcc0b7a8819c2c91b0d58cc82da2082dc0917342623cb21e0411cbca` |
| spider-solitaire-xp-cover.png | `dist/spider-solitaire-xp-cover.png` | 196,216 | `53de2a8bfb8e6e050af38f3358a6e241e629f19d611c0d2903d404fbbb7b5534` |

扫雷封面附件未变，仍为 `minesweeper-xp-cover.png`，220,663字节，SHA-256 `393bed098a4b5be9d3fb9b7207549cd820d7d5d6c6c600052069d240c6c3f4e4`，目录继续使用原附件地址。SnowCraft 1.0.4、北京浮生记1.0.1、黄金矿工1.0.0的包体、封面与下载地址不变。

根 `launcher.json` 未变，指向 `v0.1.23/childhood-save-0.1.23.apk`、8,904,464字节、SHA-256 `ade3af…b3c`。根 `catalog.json` 现有六款游戏：扫雷指向 `v0.1.23/minesweeper-xp-1.0.1.csgame`；新增纸牌与蜘蛛纸牌的 `1.0.0` 下载及无框封面附件地址；三款新条目均有Gitee镜像URL。目录SHA-256 `c344015f95ef2958f1195010f971ce6b5e18bfa7e3d66bd118ac918519f8e0ed`。

## 验证摘要

- 启动器最终构建此前已验收：JVM **18个测试类74项通过**，lintDebug与lintRelease各 **0 errors / 8 warnings**；APK 89条目，无`.csgame`/`.swf`/内置目录，v2发行签名证书 SHA-256 `673409a9…ed286`。
- 三款正式数据包与各自上一版相比只有`manifest.json`变化；游戏代码、规则与包内素材未改。三包均无`original/`目录，ZIP CRC通过；正式版本/日志/中英文简介与看点由新回归测试核对。
- Node全仓库 **123/123通过**；纸牌真实浏览器 **83/83**、蜘蛛 **84/84**、蜘蛛音效 **15/15**、扫雷桌面真实页面 **75/75**；0页面/脚本异常。
- 双平台附件上传、匿名下载哈希、目录一致性及Android实际目录刷新/更新结果记录在[VERIFICATION-GAMES-2026-12-23.md](VERIFICATION-GAMES-2026-12-23.md)。未做新的真机/厂商WebView或TalkBack实播；浏览器自动化为桌面Edge，Android实测为Pixel_6 Android14模拟器。

## 协议职责

启动器0.1.23继续保持不内置任何游戏目录、介绍、翻译、封面或下载链接；游戏事实来自数据包和由manifest生成的在线目录。SnowCraft专属运行兼容处理仍是既有技术例外，将在后续0.1.24迁移到其自己的数据包，本版未实施。
