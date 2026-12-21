# 童年存档 0.1.22 双平台发布验收

验收日期：2026-12-21。发布提交 `f4465c24c5a0456bb7a9ebe7474936a9b88dfd19`，Tag `v0.1.22`（ annotated tag 对象 `9aa0c2d8001386bbe313d08bf6abfb83f1f7407b`，peel 到发布提交）。GitHub [`v0.1.22`](https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.22) 为 Latest、非草稿、非预发布；旧 `v0.1.21` 及更早 Release 保留。Gitee 镜像 `master` 为 `11f2c784cde34a0169862cc2f496e6df3e9df32e`。

## 1. 正式附件

| 附件 | 字节数 | SHA-256（本地与公开下载一致） |
|---|---:|---|
| childhood-save-0.1.22.apk | 8,877,240 | `46fc5c0cd0ea7098300e9489b70a6a4970f88a41fe506928ce88d5180e3a4596` |
| minesweeper-xp-1.0.0.csgame | 300,898 | `a0e696c13d4d10b031f0cf021b525ee48027e0d3cc5e5ab62dda9f76d9f2b92a` |
| minesweeper-xp-cover.png | 220,663 | `393bed098a4b5be9d3fb9b7207549cd820d7d5d6c6c600052069d240c6c3f4e4` |

GitHub Release API 的三个附件均为 `state=uploaded`，大小和 `digest` 与本地逐项相同；用已授权的 gh 从 Release 下载 APK 到独立目录后重新计算 SHA-256 与本地一致。GitHub Release 的匿名 curl 下载在该网络对 release-assets CDN 多次超时（直接传输只取得部分字节），因此不把它写成匿名整文件下载通过；GitHub Release API 摘要与 gh 下载相等，Gitee raw 的同一 APK / 数据包 / 封面匿名整文件下载均与本地哈希一致。GitHub raw 的 `launcher.json`/`catalog.json`/扫雷数据包/封面也匿名下载一致。

## 2. 清单与源码

- GitHub `main`：`f4465c24c5a0456bb7a9ebe7474936a9b88dfd19`；GitHub Tag对象 peel 到同一发布提交。只推了 `main` 与正式 Tag，没有测试分支或测试 Tag。
- GitHub raw `main/catalog.json`、`main/launcher.json` 匿名下载与本地逐字节一致，SHA-256 分别 `a082b70ca43f52ef9c43b6b0e2c94745b3be30f373b6fa07bb5b884e1dad8d5b`、`4bf5e2c143f8fd791b08d79045d27f370e76700a62c39e89a97e74f2c9f0fbf0`。
- Gitee `master` 推送成功；其根 `catalog.json`、`launcher.json` 与 GitHub/本地逐字节一致。
- 根 `launcher.json` 指向 `v0.1.22/childhood-save-0.1.22.apk`，大小哈希与附件一致。`catalog.json` 新增 `minesweeper-xp` 1.0.0/code10000，`download.minLauncherVersionCode=23`，下载和封面 URL 指向 `v0.1.22` 对应附件，Gitee 镜像名一致；旧 SnowCraft、北京浮生记、黄金矿工条目及其下载目标保持原样。
- `prepare-catalog.py` 生成扫雷条目，`prepare-mirror.py` 刷新9个 Gitee URL，`prepare-launcher.py --check` 通过（6条更新日志）；`prepare-release.py` 对签名 APK 的独立元数据输出与根 `launcher.json` 的版本、URL、bytes、sha256 一致。

## 3. 构建、测试与签名

- 干净执行 `clean :app:testDebugUnitTest :app:lintRelease :app:assembleDebug :app:assembleRelease`（0.1.22/code23，带齐全五项目录/更新/源码 URL，用发行密钥签名）：成功。
- JVM **70通过、0失败、0错误、0跳过**（新增 Web 生命周期、包校验、详情状态与封面比例测试后）；LintRelease **0 errors / 10项既有 warnings**。
- 扫雷：`node --test tests/minesweeper-xp/*.test.mjs` **20通过**；真实 Chromium 360×760 触摸套件 **75/75**；Android 14/Pixel_6真实 WebView 调试启动器 **75/75**，均0页面异常。覆盖扫雷规则、三档与自定义、真实胜利/失败、记录持久化、去留名、双指缩放平移、200ms即时标旗、菜单、帮助固定窗口/独立搜索、IME视口守恒、小棋盘菜单边界、宿主暂停钩子。真实Android系统软键盘输入另有专项通过；音频调用覆盖 tick/lose/win。
- APK 85条目；`aapt2` 确认 `com.childhoodsave.app`、versionCode23、versionName0.1.22，未标记 debuggable；`apksigner verify --verbose --print-certs` v2 通过，发行证书 SHA-256 `673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`。无 `.csgame`/`.swf` 或 `assets/catalog.json`，内嵌 `launcher-changelog.json` 含0.1.22条目。

## 4. 真机边界与组件验证

- 本轮启动器改动有JVM单测；Pixel_6 Android14模拟器实测覆盖：详情未安装条目显示 `Available version 1.0.1 / Download size 5.6 MB`（不再矛盾）；北京浮生记772×680窄封面容器按比例缩窄居中、图片完整填满、不再有卡片内部空边；SnowCraft宽幅封面仍占满内容宽；已安装扫雷显示 `Installed version 0.1.0-test.5 / Installed size347.6 KB`。规则、算法与验收详见 `qa-detail-ui/RESULT.md` 与 `docs/WORKING_RULES.md`。
- 开发期页面自动化75项在模拟器与桌面Chromium通过；这些是调试APK上对同一正式游戏源码的验证。实际用户真机进行了200ms触控取舍和Minesweeper验收；完整成品的自动化证据仍为模拟器，不写成所有实体机通过。音频仅证明真实WebView调用，无人工听感验收。

## 5. 正式签名APK安装与线上目录

- 在Pixel_6 Android14模拟器中 `adb uninstall com.childhoodsave.app` 后 `adb install dist/childhood-save-0.1.22.apk` 成功；`dumpsys package` 显示 versionCode23 / versionName0.1.22。启动显示游戏库。
- 发布推送后在正式签名APK点击 Refresh catalog，真实线上目录显示4款游戏，新增 `Minesweeper (Windows XP)`，摘要 `WinMine · Mine-count logic · PC · 2001`，状态 `Not installed`、按钮 `Download`。
- 在该正式APK中点击扫雷 Download，Gitee镜像附件下载校验并由安装器安装成功；界面转为 `Installed · Playable offline`、按钮 `Play`。点击 Play 成功进入正式版扫雷界面（截图 `qa-release/evidence-online-installed-play.png`）。这验证了公告的发布后新安装路径；本次没有宣称做过正式0.1.21→0.1.22覆盖升级，因模拟器原来装的是调试签名候选，正式包采用卸载后干净安装验证。
- 重定向验收的范围仅为公开目录/窗口与新安装路径。

## 6. 证据位置

- 本地归档与日志：`D:/童年存档/qa-release/`（release-build.log、ui-after-refresh.xml、ui-after-install.xml、evidence-online-installed-play.png、launcher-release-metadata.json、downloads/）。
- 开发验收：`qa-minesweeper-ui/evidence/desktop-results.json`、`android-results.json`、`android-ime-fixed-report.json`；`qa-detail-ui/`；`qa-web-pause/validation-run.json`。
- 发布归档包括 `dist/childhood-save-0.1.22.apk`、`dist/minesweeper-xp-1.0.0.csgame`、`dist/minesweeper-xp-cover.png`（忽略目录，不随 git 提交）。
