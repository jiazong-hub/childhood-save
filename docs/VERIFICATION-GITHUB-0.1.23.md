# 童年存档 0.1.23 双平台发布验收

验收日期：2026-12-23。发布提交 `de4fdc31da4af43442cfbe6ce5cf8e86e235cc2e`；annotated tag `v0.1.23` 对象 `970c142c9f1fdb9a3f070179f1531fee391e3f47`，peel 到发布提交。GitHub [`v0.1.23`](https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.23)为 Latest、非草稿、非预发布（API `published_at=2026-12-23T08:38:30Z`）；旧 v0.1.22 及更早 Release 保留。Gitee 镜像 `master` 为 `da3cd652837ea2f43bb59485e0434911217d7dc4`。

## 1. 正式附件

| 附件 | 字节数 | SHA-256（本地、GitHub Release API digest、公开下载一致） |
|---|---:|---|
| childhood-save-0.1.23.apk | 8,904,464 | `ade3af49824604b186102c281a55a6f3917a6991148eaabc6274a43d24a44b3c` |

- GitHub Release v0.1.23 只有一个资产 `childhood-save-0.1.23.apk`，`state=uploaded`，大小8,904,464，digest `sha256:ade3af…b3c`，与本地正式原件相同；正文与 `docs/RELEASE-NOTES-0.1.23.md` 一致。
- 匿名 `curl -L` 下载 GitHub Release APK：首次尝试超时（150秒、仅收163,131字节），按`--retry 2`重试后成功，最终字节数8,904,464、SHA-256一致。
- `gh release download v0.1.23 --pattern childhood-save-0.1.23.apk` 本次遇到 release-assets CDN `net/http: TLS handshake timeout` 退出1；该边界如实保留，不等于附件缺失，GitHub API digest与匿名curl整文件结果均已通过。
- Gitee raw 匿名下载 APK 成功，字节数8,904,464、SHA-256一致。Gitee按默认镜像规则替换旧镜像APK为0.1.23并保留四款正式游戏附件；旧GitHub v0.1.22 Release 的三个原资产（APK、扫雷包、封面）仍为`uploaded`。

## 2. 清单、分支与镜像

- GitHub `main` 为 `de4fdc31da4af43442cfbe6ce5cf8e86e235cc2e`；`refs/tags/v0.1.23`指向annotated tag对象`970c14…e3f47`，peel到同一提交；`git ls-remote --heads origin`仅`main`，远端没有临时测试分支/Tag。旧正式Tag保留。
- GitHub raw `main/launcher.json`/`main/catalog.json`与Gitee raw `master/`同名文件均匿名拉取成功，四处内容分别逐字节相同：
  - `launcher.json`：9,861字节，SHA-256 `3c29ee3746be2c5e5d4cc8330175fd79a8af5c2b46578adfb822f7cd1cca781b`；
  - `catalog.json`：20,714字节，SHA-256 `a082b70ca43f52ef9c43b6b0e2c94745b3be30f373b6fa07bb5b884e1dad8d5b`（与0.1.22时相同）。
- 根 `launcher.json`：versionCode24、versionName0.1.23，releaseUrl与下载URL指向`v0.1.23/childhood-save-0.1.23.apk`，bytes/sha256与附件一致；Gitee镜像URL指向`files/childhood-save-0.1.23.apk`。changelog共7条，最新0.1.23中英文各3条，与APK内嵌`assets/launcher-changelog.json`相同。
- Gitee镜像工作副本提交`da3cd65`；镜像APK与dist正式原件逐字节相同，`launcher.json`与仓库根相同，`catalog.json`未变。镜像保留SnowCraft、北京浮生记、黄金矿工、扫雷四款当前附件；旧0.1.22镜像APK按规则被新APK替换（其GitHub Release原资产未动）。
- `tools/prepare-launcher.py --check`输出`ok: launcher 0.1.23 has 7 changelog entries`；`tools/prepare-mirror.py`刷新9个Gitee镜像URL；`tools/prepare-release.py`从签名APK生成的version/url/bytes/sha256与根清单一致。

## 3. 构建、测试与签名

- 最终签名候选以0.1.23/code24及五项正式目录/更新/源码URL执行`clean :app:testDebugUnitTest :app:lintDebug :app:lintRelease :app:assembleDebug :app:assembleRelease --offline`（发行签名环境在仓库外加载）：成功。
- JVM **18个测试类74项通过，0失败/错误/跳过**；lintDebug与lintRelease各 **0 errors / 8 warnings**（既有警告类别：默认Locale、SetJavaScriptEnabled、allowBackup、ObsoleteSdkInt与单色自适应图标提示等）。
- APK **89条目**；无`.csgame`、`.swf`或`assets/catalog.json`；内嵌更新日志含0.1.23三条中英文摘要。
- aapt2：包名`com.childhoodsave.app`、versionCode24、versionName0.1.23、非debuggable；apksigner：APK Signature Scheme v2通过，发行证书 SHA-256 `673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`。
- 0.1.23候选的Android14/Pixel_6实际页面验收：未安装详情下载按钮从126×126px小方块恢复为976×126px整行占位；已安装详情Play `[52,1398][829,1524]`、Uninstall `[855,1398][1028,1524]`（约66×48dp、间距10dp）；宽主按钮点击成功启动纸牌并显示/恢复暂停菜单；宽卸载与左滑卸载均打开正确确认框。左滑揭示宽度48dp、去掉大色底，约34dp慢速滑动可打开，卸载按钮`[912,808][1017,913]`与下方Play同列；无FATAL/ANR。细节记录在本地`qa-launcher-023/FINAL-READINESS-0.1.23.md`，不随公开仓库提交。

## 4. 正式签名APK安装与线上更新

- 在Pixel_6 Android14模拟器（此前已有本地验收安装数据）用官方0.1.22签名APK保留数据降回code23：`adb install -r -d dist/childhood-save-0.1.22.apk`成功，`dumpsys package`为0.1.22/code23；“我的游戏”仍有2款已安装游戏（数据保留）。
- 官方0.1.22启动后连接新线上清单：设置页出现`New version available: 0.1.23`；点击后弹窗显示`Update available`、`Current version: 0.1.22. Update available: 0.1.23, download 8.5 MB.`。验证了旧正式版能由真实线上`launcher.json`发现新版本。
- 未点击弹窗内“Download update”做应用内下载安装；选择“Not now”后用`adb install -r dist/childhood-save-0.1.23.apk`覆盖升级，成功。`dumpsys package`确认versionCode24 / versionName0.1.23；设备`/data/app/.../base.apk`实读SHA-256为`ade3af…b44b3c`，与正式原件一致。
- 升级后“我的游戏”仍显示已安装2款（版本与安装占用保留）。打开设置点击Check for updates，弹出`Version 0.1.23 is up to date.`；无FATAL EXCEPTION/ANR。截图/UI dump在本地`qa-launcher-023/release0122-*`、`release0123-*`。
- 范围与边界：本轮为Android14模拟器验收，未把自动化或模拟器结果写成所有实体机/厂商WebView通过；本轮未实测弹窗里的应用内下载更新流程，只实测了真实线上发现更新+ADB覆盖安装+线上检查最新。0.1.23仅发布启动器，未发布游戏数据包，四款已发布游戏保持原样。

## 5. 发布后文档

当前状态入口 [README.md](../README.md)、[RELEASE.md](RELEASE.md)、[DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md)、[HANDOFF_DEEPSEEK.md](HANDOFF_DEEPSEEK.md)、[INDEX.md](INDEX.md)已指向0.1.23；[RELEASE-NOTES-0.1.23.md](RELEASE-NOTES-0.1.23.md)为本轮正式说明。0.1.22及更早保留为历史档案。下一步已确认方向是0.1.24将打雪仗部分专用兼容处理迁至其数据包，本版未实施。
