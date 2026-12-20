# 0.1.19 / 北京浮生记1.0.0 本地发布构建验收

日期：2026-12-20
性质：**双平台发布前的本地正式构建验收**。发布与匿名下载／真实线上更新验收随后完成，见 [VERIFICATION-GITHUB-0.1.19.md](VERIFICATION-GITHUB-0.1.19.md)。

## 1. 最终产物

| 文件（`dist/`） | 版本 | 字节数 | SHA-256 |
|---|---|---:|---|
| childhood-save-0.1.19.apk | 0.1.19 / code20 | 8,868,484 | `cc6492d3b940a9c1b5e3c7ceb8b4d379d6ac13c33d237ad81936b2acb9091e21` |
| beijing-fushengji-1.0.0.csgame | 1.0.0 / code10000 | 5,831,008 | `7ee6ba58ebee0eee341f76f1df356572902e00c82551a244b7c1be79073db203` |
| beijing-fushengji-cover.png | 在线目录封面附件 | 88,888 | `a3dc1ec5f8652425d60418821456f3f045b34404644256c3d1a3d92e5f16c67c` |

数据包工作副本`local/beijing-fushengji-1.0.0.csgame`与`dist/`附件逐字节一致；包内`manifest.json`为1.0.0/code10000，含1.0.0中文、英文更新日志；91项。

正式APK由仓库外发行签名环境构建（凭据未入仓库、日志或截图）。`apksigner verify --print-certs`：v2为true，1个签名者，证书SHA-256=`673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`。`aapt2 dump badging`：`com.childhoodsave.app`、versionCode20、versionName0.1.19、minSdk28、targetSdk35，无`application-debuggable`。

APK 85项，ZIP CRC通过；无`.csgame`/`.swf`嵌入；无Demo资源；内置`launcher-changelog.json`最新为`(20,0.1.19)`，中英文各5条；内置`assets/catalog.json`包含SnowCraft 1.0.3与北京浮生记1.0.0（种子条目无下载地址，联网刷新后取得在线下载信息）。

## 2. 最终发布元数据

- `launcher.json`：versionCode20、versionName0.1.19；GitHub下载URL为`.../releases/download/v0.1.19/childhood-save-0.1.19.apk`；bytes8,868,484、SHA-256`cc6492d3…1e21`；Gitee镜像同文件名；更新日志3条（20/19/16），中英文各有新版本内容。`tools/prepare-launcher.py --check`通过。
- 根`catalog.json`：SnowCraft保持1.0.3/10003与既有v0.1.18资产URL；新增北京浮生记1.0.0/10000，`小二黑进北京 · 40天`、PC、2001、简介/看点/操作/更新日志；下载URL指向`v0.1.19/beijing-fushengji-1.0.0.csgame`（bytes5,831,008、SHA7ee6…b203、minLauncherVersionCode20）；`coverAsset`指向`v0.1.19/beijing-fushengji-cover.png`（bytes88,888、SHAa3dc…6c67）。`tools/prepare-mirror.py`为5个资产设置Gitee镜像URL，均以`files/`同basename。
- SnowCraft资产本次未改、未重传，旧正式资产URL仍有效。Gitee上传时已新增/替换`files/childhood-save-0.1.19.apk`、`files/beijing-fushengji-1.0.0.csgame`、`files/beijing-fushengji-cover.png`并同步清单，详见[双平台发布验收](VERIFICATION-GITHUB-0.1.19.md)。

## 3. 自动化与真实包回归

- `clean :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintRelease --offline`加入确认版本参数及五项URL，**构建成功**；JVM **14类55项通过，0失败/错误/跳过**（`ChangelogTest`候选versionCode基线更新为20；`GameCoversTest`验证封面采样边界）。
- Lint：**0 errors / 10 warnings**；警告类型为既有DefaultLocale2、ObsoleteSdkInt2、MonochromeLauncherIcon2、LockedOrientationActivity、DiscouragedApi、SetJavaScriptEnabled、DataExtractionRules各1。
- 规则Node：**38/38**；五尺寸响应式均无页面溢出；交易箭头中心对第3/5行五尺寸误差均0.00px；零位移测试10次互换/买卖前后一致、开屏/菜单/榜单/设置/文档/资料馆/数量窗中心偏差0px；完整40天最终21,765,651、健康91、称号一般般，刷新后榜持久化。
- 资料馆专项：13卡上缘统一9px、全部图片加载、390与360×640大图/按钮在屏内，点击/下一张/方向键/Tab陷阱/Esc/关闭/遮罩/滚动焦点保持与原声试听通过。
- 端到端：买卖与卖出、静音、银行、两套地图、同站不过日、帮助、资料馆原声均通过，无JS异常。
- Android真机式升级：模拟器安装**正式签名0.1.18**（code19，非debuggable）→系统文件选择器导入北京1.0.0（VERIFY→INSTALL）→`adb install -r dist/childhood-save-0.1.19.apk`成功；升级后versionCode20/0.1.19、非debuggable，安装APK SHA实读`cc6492d3…1e21`。升级后“我的游戏”保留北京浮生记`v1.0.0`、6.2MB、离线可玩，点Play进入GameActivity。升级后库可见SnowCraft与已安装北京浮生记，关键词行与新平台筛选PC显示正常。截图为`release-android-upgraded-library.png`、`release-android-upgraded-mygames.png`、`release-android-upgraded-game-splash.png`。

## 4. 发布后已补做的验收与仍存限制

- 随后已完成：GitHub main/v0.1.19标签与Release、Gitee master与镜像文件、匿名下载两平台清单/附件的逐字节哈希、正式0.1.19真实线上“已是最新”、全新安装后在线目录与实际下载安装北京浮生记；结果见[双平台发布验收](VERIFICATION-GITHUB-0.1.19.md)。
- 完整40天仍是桌面真实包/WebView等效触摸模拟；Android只跑了关键安装/升级/启动/线上更新与下载验收。未做真机厂商WebView、TalkBack实播、超大系统字号、人耳听音。
- 当前模拟器留在全新正式签名0.1.19，并经线上目录实际下载安装了北京浮生记1.0.0。
