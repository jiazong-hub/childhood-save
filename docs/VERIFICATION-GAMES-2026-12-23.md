# 童年存档 · 2026-12-23 追加正式游戏数据包双平台验收

验收日期：2026-12-23。范围：在已发布的 `v0.1.23` Release 追加《纸牌》Windows XP版1.0.0、《蜘蛛纸牌》Windows XP版1.0.0、《扫雷》Windows XP版1.0.1，并更新根 `catalog.json` 至六款游戏。**本次未重新发布、重新签名或改动启动器APK（保持0.1.23 / code24）**。启动器发布验收见 [VERIFICATION-GITHUB-0.1.23.md](VERIFICATION-GITHUB-0.1.23.md)。

## 1. 正式产物

| 附件 | 版本 / versionCode | 字节数 | SHA-256（本地与公开下载一致） |
|---|---|---:|---|
| `solitaire-xp-1.0.0.csgame` | 1.0.0 / 10000 | 265,883 | `77d9b94d2f61e35de6f0f8e1e682b3396d82eda412f511ddabd7d7f8ef7f76e4` |
| `spider-solitaire-xp-1.0.0.csgame` | 1.0.0 / 10000 | 478,871 | `43f9310f29083e5f4dd79627675a5b83e9cd8e00dce16e50d8354d351cdfdc9d` |
| `minesweeper-xp-1.0.1.csgame` | 1.0.1 / 10001 | 300,709 | `ec143cbd47a84a2c2000180398272391b3c1dbb759fa19e6afb172afd6a125bb` |
| `solitaire-xp-cover.png` | 无框重拍封面 | 97,186 | `794da8b1dcc0b7a8819c2c91b0d58cc82da2082dc0917342623cb21e0411cbca` |
| `spider-solitaire-xp-cover.png` | 无框重拍封面 | 196,216 | `53de2a8bfb8e6e050af38f3358a6e241e629f19d611c0d2903d404fbbb7b5534` |

扫雷封面未变：`minesweeper-xp-cover.png`，220,663字节，SHA-256 `393bed098a4b5be9d3fb9b7207549cd820d7d5d6c6c600052069d240c6c3f4e4`，沿用旧地址。与本批上一版（扫雷1.0.0、纸牌test.24、蜘蛛test.27）相比，三款新包均只有`manifest.json`变化，游戏代码/规则/包内素材不变；ZIP CRC通过，无`original/`目录。纸牌82条目、蜘蛛70条目、扫雷17条目。

## 2. 发布位置与公开校验

- 源码提交 `9a9bef082033065660600bf358e5b1a9b7a544c4`（main）包含正式包测试/工具、目录、README与发布说明；既有`v0.1.23` Tag仍为`de4fdc3`，未移动Tag，未重发启动器。
- GitHub Release [`v0.1.23`](https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.23)保持Latest；追加后共6个资产：原启动器APK + 三款数据包 + 两张纸牌封面。Release API逐一确认`state=uploaded`、大小和`digest`与上表/启动器原件一致；Release正文已更新为包含追加发布的说明。
- 根 `catalog.json`：**六款**游戏，`32,457`字节，SHA-256 `c344015f95ef2958f1195010f971ce6b5e18bfa7e3d66bd118ac918519f8e0ed`。旧SnowCraft、北京浮生记、黄金矿工条目完全未动；扫雷更新为1.0.1/code10001及新包；新增纸牌与蜘蛛纸牌1.0.0/code10000。三款新条目`download.minLauncherVersionCode=23`，均声明`host-pause-v1`。三款新下载地址/新封面指向`v0.1.23`追加附件，13个Gitee镜像URL已刷新。
- `launcher.json` 未变（SHA-256 `3c29ee3746be2c5e5d4cc8330175fd79a8af5c2b46578adfb822f7cd1cca781b`），启动器版本/APK/更新内容未变。
- GitHub raw `main/catalog.json`与Gitee raw `master/catalog.json`匿名下载均为32,457字节、哈希一致、逐字节等于本地；Gitee镜像提交`48f86e249ab26a9cb91a25f713196078b36c9c30`。
- 匿名下载GitHub Release的五个新增附件以及Gitee raw的五个新增/替换附件：逐项字节数/SHA-256与正式文件一致。Gitee镜像现保留六款当前正式包及对应封面，旧的`minesweeper-xp-1.0.0.csgame`镜像文件已由1.0.1替换（GitHub旧Release原附件保留）。

## 3. 文案与版本

- 按用户确认稿重写三款manifest的 `description`、`intro`、`highlights` 以及 `locales.en` 对应字段。简介聚焦游戏自身规则与特色，移除了原件版本、字体/语言包、固定牌距、整桌滚动等实现/兼容说明；这些仍保留在未改动的 `controls` 操作说明。
- 扫雷：1.0.1 / code10001；保留已发布1.0.0的日志并新增“更新游戏简介与看点”的1.0.1中英文日志。纸牌、蜘蛛纸牌：转正式1.0.0 / code10000，清除了内部的0.1.0-test.*旧日志，manifest只保留一条正式发布中英文日志；各三条确认看点逐条写入。
- 根目录由 `tools/prepare-catalog.py` 从三款正式包manifest生成/合并、再`tools/prepare-mirror.py`刷新。新测试`tests/release-copy.test.mjs`锁定三款正式版本、正式日志范围和已确认的中英文看点；全仓库Node **123/123通过（0失败）**。
- 最终包源码回归：纸牌真实浏览器 **83/83**、蜘蛛 **84/84**、蜘蛛音效 **15/15**、扫雷真实桌面页面 **75/75**，均0失败/页面异常。测试对象为正式包同一`games-src`内容（本批只有manifest变化）。启动器JVM仍为此前发布的**74/74**、lint各0 errors/8 warnings；本次没有改启动器源码/APK。

## 4. Android实际目录与更新验收（Pixel_6 / Android14模拟器）

正式签名启动器0.1.23 / code24（未改动）上执行：

- 冷启动先显示旧缓存四款；点击Refresh catalog后真实线上目录显示**六款**，新增纸牌与蜘蛛纸牌并被识别为已安装（旧test.24/test.27数据仍在），扫雷条目仍在线。目录缓存来自新`catalog.json`。
- 已安装纸牌详情下半部显示`New version available: 1.0.0`；点击Check for updates出现`Current version: 0.1.0-test.24. Update available: 1.0.0.`；点击Update game通过真实Gitee镜像下载更新成功，详情变为Installed version `1.0.0`、大小292.2 KB及新英文简介。蜘蛛同样从`0.1.0-test.27`提示/更新到正式`1.0.0`、大小581.7 KB，显示新英文简介。
- 未安装的扫雷在目录点击Download，经真实Gitee镜像下载安装成功；状态变`Installed · Playable offline`，详情显示`1.0.1`与新英文简介/看点。中文界面切换后，游戏库显示六款中文资料；纸牌详情显示新中文简介与全部三条确认看点（英文界面此前已实际显示对应英文）。
- 三款安装后从设备`/data/user/0/.../files/games/<id>`用root tar逐文件与正式包比对：扫雷**17/17**、纸牌**82/82**、蜘蛛**70/70**一致，无缺失/多余；设备manifest版本、版本码、看点与正式包相同。
- 从更新后的扫雷1.0.1详情点击Play，进入GameActivity并显示原版扫雷界面；系统返回出现Launcher pause menu，无FATAL EXCEPTION/ANR。纸牌/蜘蛛正式包的浏览器全量回归通过；本次没有在所有实体机逐款完整试玩。
- 证据在本地`qa-launcher-023/games-release-*`、`release-downloads-games/`、`qa-card-games/*/formal1.0.0-*.log`、`qa-minesweeper-ui/formal1.0.1-desktop-qa.log`，不随仓库提交。

## 5. 边界与收口

- 桌面浏览器自动化使用Edge headless；Android实测为模拟器。未做新真机/厂商WebView、TalkBack实播或所有实体机完整试玩。
- 本轮只追加数据包及目录，没有新Tag、没有重新发布启动器，不改既有正式APK/旧版本数据包。0.1.24的SnowCraft兼容迁移未开始。
