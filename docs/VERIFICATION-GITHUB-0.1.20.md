# 0.1.20 / 北京浮生记1.0.1 / SnowCraft1.0.4 双平台发布验收

日期：2026-12-20（Asia/Shanghai）

结论：**0.1.20双平台正式上线，公开匿名下载哈希与本地最终产物逐项一致；数据包、目录与启动器职责边界已在真实设备与成品上验证。**

## 1. Git与发布位置

- GitHub：`main`与`v0.1.20`标签在发布时为`63651285cc316a49eae0ab78967da9448c17aa9f`；发布后本文档验收提交继续推进`main`，标签不移动。
- [GitHub Release v0.1.20](https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.20)为Latest：`draft=false`、`prerelease=false`、`target_commitish=main`、发布时间`2026-12-20T08:34:44Z`；说明正文2411字符，来自`RELEASE-NOTES-0.1.20.md`。
- Gitee镜像`master`推送到`3b46c235e0fb9a654f2c48fecbbbf473f3c74643`；根`catalog.json`、`launcher.json`与GitHub仓库逐字节一致。
- GitHub旧`v0.1.19`（3资产）、`v0.1.18`（3资产）、`v0.1.15`（5资产）保留。Gitee当前只保留0.1.20对应的APK、北京1.0.1、SnowCraft1.0.4与两张封面；旧APK、北京1.0.0、SnowCraft1.0.3的raw链接实测404。

## 2. 最终附件

GitHub API三平台摘要核验如下；Gitee与GitHub匿名下载到本地的五个文件重算SHA-256均与`dist/`原件相同。

| 文件 | 字节数 | SHA-256 |
|---|---:|---|
| childhood-save-0.1.20.apk | 8,867,099 | `773e2380f0a7853eb894e2fecf4b9e9a817ecab883434eb1ef18a39fadadebc0` |
| beijing-fushengji-1.0.1.csgame | 5,831,811 | `126fcf6c027ea977c9c3e1d4d01f013d2221efbd2ca91544412f36e4e1b8f2df` |
| snowcraft-1.0.4.csgame | 795,711 | `38185e437bd48b19109712185d5c4575d2cb8142863eb4c8c9c5d84cd262b509` |
| cover.png | 411,762 | `a18391e130958adc0f2ca65ec2bec38af44ecd954fff0c01524f2977561b2917` |
| beijing-fushengji-cover.png | 88,888 | `a3dc1ec5f8652425d60418821456f3f045b34404644256c3d1a3d92e5f16c67c` |

匿名下载的公开清单也一致：`catalog.json` 9555字节、SHA-256 `2f31abc88c97a3eae65e499ced0b0ce8c330639182447985e55528c2a50f86b7`；`launcher.json` 6201字节、SHA-256 `c38e11baf891fe7d9e2977edbd79a362d294160d4b456008c0639416ca43698a`。GitHub下载较慢，使用断点续传取得完整字节后重新验哈希。

## 3. 构件与源码核对

- APK：`com.childhoodsave.app`、versionName`0.1.20`、versionCode`21`、非debuggable、发行证书v2指纹`673409a9…ed286`；84项，无`assets/catalog.json`、无`.csgame`/`.swf`，第三方说明不含任何具体游戏名或原版素材。
- 北京1.0.1相对1.0.0仅`manifest.json`变化，其余90项逐字节相同；manifest新增完整六类英文展示字段，版本code10001，双版本日志。
- SnowCraft1.0.4相对1.0.3仅`manifest.json`变化，SWF、封面及条目集合不变；新增手势/返回键/长按说明在基础`controls`与`locales.en.controls`中，版本code10004，追加双语日志。
- clean后JVM **15类59项通过**，含真实发布数据门禁；Lint **0 errors/10 warnings**。`assembleDebug`、signed `assembleRelease`通过。

## 4. 真实Android验证（正式签名包）

1. **覆盖升级**：模拟器原装0.1.19；`adb install -r dist/childhood-save-0.1.20.apk`成功，版本21/0.1.20、非debuggable，设备`sha256sum base.apk`等于`773e2380…ebc0`。原缓存和已安装数据保留。
2. **旧0.1.19兼容当前目录**：下载回已发布的0.1.19、清数据并联网刷新当前根目录后，旧版本显示`Beijing Fushengji`、`Xiao Erhei in Beijing · 40 Days · PC · 2001`及英文SnowCraft条目；设置实际出现`New version available: 0.1.20`。说明北京英文修复可在旧启动器上通过新目录与新数据包获得，数据资料更新不必绑定启动器版本。
3. **真实英文数据**：在0.1.20中导入北京1.0.1后，“我的游戏”显示`Beijing Fushengji / v1.0.1`；英文详情页实际显示英文标题、副标题、完整介绍、三条看点和操作说明；日志弹窗显示1.0.1英文主要改进。除原作者姓名`郭祥昊`为专名外，详情文字无中文回退。截图：`android-online-downloaded-beijing-detail-en.png`、`android-beijing-1.0.1-english-detail-lower.png`等。
4. **SnowCraft说明迁移**：在0.1.20导入1.0.4后显示`v1.0.4`，点开操作说明实际出现数据包中的右侧手势、返回键／左侧滑动暂停和Ruffle长按提示，不依赖已从启动器删除的硬编码。
5. **无缓存空态**：清除应用数据、开启飞行模式后冷启0.1.20，游戏库无任何预置游戏；英文显示`No game catalog yet`及联网刷新／本地导入指引，切简体中文显示`还没有游戏目录`及对应指引。截图为`android-fresh-offline-empty-en.png`、`android-fresh-offline-empty-zh.png`。
6. **联网刷新与离线缓存**：恢复网络后冷启0.1.20，自动从真实公开清单得到SnowCraft1.0.4与北京1.0.1可下载条目；飞行模式再次重启仍可离线浏览缓存目录。
7. **在线下载安装**：全新0.1.20在英文目录中实际点击北京浮生记`Download`，日志`ChildhoodInstall: game=beijing-fushengji phase=VERIFY`→`INSTALL`，随后显示`Installed · Playable offline`；点入详情显示`Installed version 1.0.1`与完整英文介绍。线上取回并校验的是0.1.20 Release的北京1.0.1，不是旧本地包。
8. 最终模拟器已恢复安装0.1.20/code21；网络与飞行模式已恢复关闭。

## 5. 证据位置与限制

QA目录`D:\童年存档\qa-0.1.20`保存构建日志、匿名下载文件与Android截图／UI XML；下载文件在`published/`。Android是API35 Pixel6模拟器，未做其它厂商真机；仍是安装、升级、刷新、下载和英文详情的真实流程，不把它写成所有设备兼容已验证。发布包未含游戏内新增翻译或玩法变化。
