# 0.1.19 / 北京浮生记1.0.0 双平台发布验收

日期：2026-12-20（Asia/Shanghai）
结论：**GitHub 与 Gitee 双平台正式上线完成，公开匿名下载哈希与本地最终产物逐项一致。**

## 1. GitHub

- `main`已从`237d170`推送到发布提交`c505a1a1027fd30d1de3e49e9dcd64dce57ca75b`；`v0.1.19`标签指向同一提交。`v0.1.15`、`v0.1.18`旧标签未移动。
- [GitHub Release v0.1.19](https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.19)已创建：`draft=false`、`prerelease=false`、`target_commitish=main`、发布时间`2026-12-20T06:03:55Z`；`GET /releases/latest`返回`v0.1.19`，为Latest。说明正文来自`docs/RELEASE-NOTES-0.1.19.md`（2887字符）。
- GitHub API返回的三项资产均为`uploaded`，名称、大小、SHA-256摘要与本地一致：

| 资产 | 字节数 | GitHub digest SHA-256 |
|---|---:|---|
| childhood-save-0.1.19.apk | 8,868,484 | `cc6492d3b940a9c1b5e3c7ceb8b4d379d6ac13c33d237ad81936b2acb9091e21` |
| beijing-fushengji-1.0.0.csgame | 5,831,008 | `7ee6ba58ebee0eee341f76f1df356572902e00c82551a244b7c1be79073db203` |
| beijing-fushengji-cover.png | 88,888 | `a3dc1ec5f8652425d60418821456f3f045b34404644256c3d1a3d92e5f16c67c` |

- 旧Release保留：`v0.1.18`仍有旧APK、cover.png、SnowCraft1.0.3；`v0.1.15`仍有旧APK、cover.png、SnowCraft1.0.1/1.0.2/1.0.3。未删改旧资产。

## 2. Gitee 镜像

- 镜像仓库`master`由`469830b`推送到`28bdccac74c6c179a714471b9f4d400a15b08fae`；`git ls-remote`与本地提交一致，本地工作树与`origin/master`同步。
- `catalog.json`、`launcher.json`从根仓库逐字节复制；与原文件SHA-256一致：`catalog.json`=`23559b678431ad73418f60eb2e188f5766b159b82d7c05631e35901bd369ff7a`，`launcher.json`=`dbef972148635d395c0655b258df15416dccc429eb56d7e6dd1d374b2d57a4ec`。
- 镜像`files/`现包含：`childhood-save-0.1.19.apk`、`beijing-fushengji-1.0.0.csgame`、`beijing-fushengji-cover.png`，并保留仍在线上目录引用的SnowCraft1.0.3与其旧封面`cover.png`。旧`files/childhood-save-0.1.18.apk`按镜像只保留当前正式APK的惯例移除，Gitee raw实测返回404；GitHub旧Release资产仍保留。
- 镜像README已更新为0.1.19、v0.1.19 Release链接和当前文件列表。

## 3. 匿名下载逐项核对

使用`curl --location --fail`不携带任何Authorization／Token，从公开URL下载至本地`qa-beijing-fushengji/published-0.1.19/`；GitHub下载网络较慢，经断点续传取得完整字节后重算哈希。GitHub raw与Gitee raw的两份清单分别与根仓库同名文件逐字节相同。两平台下载的APK、北京数据包、北京封面SHA-256均与上表及`dist/`正式原件完全一致；Gitee的SnowCraft1.0.3和旧封面也与既有正式资产哈希一致。

## 4. 真实应用内线上验证（Android，正式签名0.1.19 / code20、非debuggable）

- 从本地上一步已经正式覆盖升级到0.1.19的设备打开设置→检查更新，实际点击后弹窗显示`Version 0.1.19 is up to date.`；请求的是已上线的真实GitHub清单，不是测试夹具。
- 全新安装`dist/childhood-save-0.1.19.apk`，等待冷启动自动刷新在线目录：库内同时显示SnowCraft（`Snowball fight · 3v3 · Flash · 1999`）与北京浮生记（`小二黑进北京 · 40天 · PC · 2001`），两项均为`Not installed`并有`Download`按钮；出现PC平台筛选，说明根`catalog.json`的新条目已被实际启动器读取。
- 在该全新正式版内点击北京浮生记的`Download`：日志依次`ChildhoodInstall: game=beijing-fushengji phase=VERIFY`、`phase=INSTALL`；随后库中该卡片变为`Installed · Playable offline`并显示`Play`。证明线上下载地址、进度、大小／SHA校验与安装流程实测通过。
- 此前本地验收记录：[VERIFICATION-0.1.19-LOCAL.md](VERIFICATION-0.1.19-LOCAL.md)。其中正式签名0.1.18覆盖升级0.1.19后，已安装的北京1.0.0与离线可玩状态保留并可启动。
- 实拍／UI证据：`release-android-online-updatecheck.png`、`release-android-online-updatecheck.xml`、`release-android-fresh-online-library.png`、`release-android-online-download-state.png`、`release-android-upgraded-library.png`、`release-android-upgraded-mygames.png`（QA目录）。

## 5. 最终状态

GitHub仓库main、v0.1.19标签与Latest Release已上线；Gitee master、双清单与files已同步；本地`main`随本验收文档提交后继续推送，发布标签仍为`c505a1a`。0.1.19/1.0.0从本地待发布状态转为**正式发布**。未改SnowCraft数据包内容、未移动旧标签、未删除旧GitHub资产、未上传签名私钥或任何凭据。
