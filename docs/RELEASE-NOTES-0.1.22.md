# 童年存档 0.1.22

正式发布：2026-12-21。启动器与数据包分别版本化；本次包含启动器 `0.1.22 / versionCode 23` 与新游戏《扫雷》Windows XP版 `1.0.0 / versionCode 10000`。用户完成真机触控取舍并验收扫雷后授权发布；双平台发布后核对见 [VERIFICATION-GITHUB-0.1.22.md](VERIFICATION-GITHUB-0.1.22.md)。

## 启动器 0.1.22（versionCode 23）

- **通用 Web 游戏暂停／恢复**：数据包显式声明 `runtime.lifecycle: "host-pause-v1"` 并提供幂等 `window.__childhoodSetPaused(boolean)` 后，启动器在暂停遮罩、切后台、熄屏时通知页面停表停声，恢复时继续原进度。旧 Web 包与 Flash 走原行为，启动器不含任何游戏专属逻辑。
- **详情安装状态修正**：已安装显示实际已安装版本与占用；未安装但有在线包显示“可下载版本”与下载大小；只有既未安装又无下载来源才显示“未安装／安装状态”。修掉此前“未安装／已安装版本”的矛盾组合。
- **详情大封面按图片比例适配**：占满可用宽；高度超过280dp上限时按真实比例缩窄容器宽度并居中，不再固定容器宽度后在内部留白、裁切或拉伸。列表的小缩略图仍可居中裁切。
- **触摸与输入适配修订**：小棋盘下菜单栏、下拉菜单保持设备尺寸，不再遮满小屏；自定义雷区弹出软键盘时背景棋盘不再缩小，确认后才应用新尺寸；帮助目录窗口固定宽高，切换主题只滚动正文；“查找帮助主题”是独立的关键字搜索窗口，输入过滤后点选结果打开对应官方主题。上述启动器修复对所有游戏共用，规则已写入 `docs/WORKING_RULES.md` 与 `docs/NEW_GAME_CHECKLIST.md`。

## 扫雷 Windows XP版 1.0.0（versionCode 10000）

- Windows XP原版体验：使用锁定的英文5.1.2600.0原件美术与声音，菜单、对话框、提示及四篇帮助正文取微软官方简体中文MUI／CHM原文。
- 三档难度（初级9×9/10、中级16×16/40、高级30×16/99）、自定义雷区、999秒计时、首击落雷迁移、旗／可选问号、和弦、三档最快成绩与本地保存。
- 触屏经用户真机实测后固定：单指只操作棋盘，轻点翻开或和弦；按住约0.2秒立即标旗，再按住取消；两指只缩放平移；移出、第二指加入或系统取消不提交未确认动作。进行中的一局不保存，`hasSave:false`。
- 正式版本号 `1.0.0 / code10000`，目录要求 `minLauncherVersionCode:23`，因为暂停依赖新的 `host-pause-v1`。旧启动器不提供该契约。

## 发布清单

以下为本次正式发布的最终附件，本地归档在忽略目录 `dist/`，上传到 GitHub Release 并同步到 Gitee 镜像；它们不随公开源码仓库提交。

| 附件 | 本地路径 | 字节数 | SHA-256 |
|---|---|---:|---|
| childhood-save-0.1.22.apk | `dist/childhood-save-0.1.22.apk` | 8,877,240 | `46fc5c0cd0ea7098300e9489b70a6a4970f88a41fe506928ce88d5180e3a4596` |
| minesweeper-xp-1.0.0.csgame | `dist/minesweeper-xp-1.0.0.csgame` | 300,898 | `a0e696c13d4d10b031f0cf021b525ee48027e0d3cc5e5ab62dda9f76d9f2b92a` |
| minesweeper-xp-cover.png | `dist/minesweeper-xp-cover.png` | 220,663 | `393bed098a4b5be9d3fb9b7207549cd820d7d5d6c6c600052069d240c6c3f4e4` |

发布标签 `v0.1.22`。根 `launcher.json` 指向 `v0.1.22/childhood-save-0.1.22.apk`；`catalog.json` 新增 `minesweeper-xp` 条目，下载为 `v0.1.22/minesweeper-xp-1.0.0.csgame`、封面为 `v0.1.22/minesweeper-xp-cover.png`，下载要求启动器 code≥23。旧 SnowCraft、北京浮生记、黄金矿工数据包、原 Release 地址及旧正式版资产保持不动。Gitee 镜像同步本次清单与附件，并按“只留当前正式版核心文件”替换旧的0.1.21 APK。

扫雷封面是实际运行中的一局专家盘获胜后、未叠加标题或宣传文本的真实截图（翻开381个安全格、99面旗、23秒）。原版来源、规则、触控取舍、验证边界详见 [MINESWEEPER-XP.md](MINESWEEPER-XP.md)；通用暂停契约详见 [WEB-GAME-HOST-PAUSE.md](WEB-GAME-HOST-PAUSE.md)。

## 发布验证摘要

- 规则／持久化Node测试20项通过；桌面Chromium真实触摸75/75通过；Android 14模拟器真实WebView与调试启动器75/75通过、无页面异常。验证包括轻点、200ms即时标旗、移动取消、双指缩放平移、和弦、踩雷、真实点完所有安全格获胜、留名与跨刷新保存、成绩重置、菜单与自定义夹取、固定帮助窗口、独立关键字搜索、小棋盘菜单、IME视口守卫；另用真实系统软键盘输入验证背景不缩放。
- 调试APK上验证了暂停钩子冻结／恢复、重复调用幂等，以及设备返回键原生遮罩出现时页面`paused:true`；声音调用覆盖tick、lose、win，音频错误列表为空。
- 详情修复：未安装北京浮生记显示可下载版本1.0.1与下载大小5.6 MB，不再出现已安装版本标签；772×680窄封面按比例缩窄容器并居中无内部空边；SnowCraft宽封面仍正常满宽；已安装扫雷显示已安装版本与占用。状态与封面算法有7项新增JVM测试。
- `clean :app:testDebugUnitTest :app:lintRelease :app:assembleDebug :app:assembleRelease`通过；JVM **70项通过、0失败/错误/跳过**；LintRelease **0 errors / 10项既有warnings**。
- `aapt2`确认正式APK `com.childhoodsave.app`、`0.1.22 / code23`、非debuggable；`apksigner`确认APK Signature Scheme v2通过，发行证书SHA-256 `673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`；`tools/prepare-release.py`核对通过。
- 正式APK共85个条目，无`.csgame`/`.swf`、无内嵌`assets/catalog.json`，内嵌更新日志含0.1.22且与根`launcher.json`同步。`prepare-catalog.py`派生扫雷正式条目，`prepare-mirror.py`刷新9个Gitee镜像URL，`prepare-launcher.py --check`通过。

## 发布范围

本次发布启动器 `childhood-save-0.1.22.apk`、新游戏 `minesweeper-xp-1.0.0.csgame` 及目录封面 `minesweeper-xp-cover.png`，标签 `v0.1.22`；根`launcher.json`与`catalog.json`指向新标签资产。旧SnowCraft、北京浮生记、黄金矿工条目及已发布附件保持可用。GitHub与Gitee匿名下载、清单一致性、正式签名安装与线上目录结果记录在 [VERIFICATION-GITHUB-0.1.22.md](VERIFICATION-GITHUB-0.1.22.md)。

验证边界：实体手机上的完整扫雷由用户完成触控取舍与验收；开发中的自动化页面测试与详情截图运行于Android 14 Pixel_6模拟器。声音只验证了真实WebView的媒体调用，模拟器静音运行，未作人耳听感验收；不把这些边界写成全部真机通过。
