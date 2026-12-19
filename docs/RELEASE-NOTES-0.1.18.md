# 童年存档 0.1.18

正式发布（2026-12-19）：Android 启动器与 SnowCraft 1.0.3 数据包。启动器源码以 GPL-3.0 发布。

- GitHub 仓库：<https://github.com/jiazong-hub/childhood-save>
- GitHub Release：<https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.18>
- Gitee 国内镜像：<https://gitee.com/jiazong-hub/childhood-save-mirror>
- 源码许可：GNU GPL v3.0

## 启动器 0.1.18（versionCode 19）

- **我的游戏更紧凑**：使用帮助 / 本地导入改为「已安装游戏」标题右侧的两个 32dp 图标按钮，本地导入使用打开的文件夹图标；占用卡片首行显示已安装数量，移除底部状态行，并收紧标题上下的留白。保留 48dp 触控热区、读屏名称、水波纹，以及长按多选时隐藏图标的处理。
- **下载数据源**：设置 → 下载设置 → 数据源可选 自动（Gitee 优先）/ Gitee / GitHub。自动模式连接超时为 4 秒、元数据读取为 8 秒，失败时回退另一源；手动源失败时询问是否切换后重试。校验失败不会触发换源重试。
- **Gitee 镜像**：目录与启动器清单的下载项在 GitHub 地址外提供 `mirrors.gitee`，镜像仍校验大小与 SHA-256。
- **分享**：设置 → 应用信息 → 分享可发送含 GitHub / Gitee 两条链接的文字，或 1080×1080 双二维码图片；图片仅从应用缓存通过 FileProvider 分享，不申请存储权限。
- **中英双语与跟随系统**：设置 → 外观 → 语言可选 跟随系统 / 简体中文 / English；界面、对话框、错误、帮助及法律页随语言切换。目录与数据包支持可选的英文资料，缺项回退中文。
- **更新提醒与更新日志**：冷启动静默检查启动器及目录更新，发现新版只在设置行与底栏图标显示绿点，不自动下载；游戏详情有检查更新入口。启动器与数据包的更新日志可离线查看，有在线新版本时合并显示。
- **SnowCraft 操作修复（仅此游戏）**：关闭 Ruffle 长按菜单；右侧系统手势排除只对 SnowCraft 的 Flash 游戏生效。拖动红队角色时，把移动与松开位置限制在 592×320 舞台内（右侧留 12 舞台像素），并把系统取消触摸转为最后有效位置松开，避免拖出右边缘后下次点按瞬移。未修改 SWF 或玩法。
- **操作说明**：Flash 游戏的操作说明补充了拖动、暂停及右侧边缘手势提示。

以上版本包含此前 0.1.15 的全部功能；已有 0.1.15 正式版可直接覆盖安装，数据保留。

## SnowCraft 1.0.3 数据包（versionCode 10003）

- 详情简介与 3 条看点、英文资料、按版本展示的更新日志。
- 1.0.1–1.0.3 的 SWF 与原版一致，未改动玩法与内容。

## 附件校验

| 文件 | 字节数 | SHA-256 |
|---|---:|---|
| childhood-save-0.1.18.apk | 8,867,984 | `96d9f3ebe3ec6d309bb741e52e7f6c0b7e5668813d394e544e1d754855984327` |
| snowcraft-1.0.3.csgame | 797,004 | `8129b8d7201b4cd2a6322af7ff173d85210bc6ea7b9b4b7e7c42d5520423b9bb` |
| cover.png（在线目录封面） | 411,762 | `a18391e130958adc0f2ca65ec2bec38af44ecd954fff0c01524f2977561b2917` |

正式 APK 为 `com.childhoodsave.app`，versionName `0.1.18`，versionCode `19`，非 debuggable，APK Signature Scheme v2，签名证书 SHA-256 `673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`。

验证：51 项 JVM 单测通过，`:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过，lint 0 errors / 10 warnings。详细记录见 `docs/VERIFICATION-0.1.18-SOURCES.md`、`docs/VERIFICATION-0.1.18.md` 与 `docs/ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md`。

游戏内容版权归原作者所有；源码仓库与启动器 APK 不包含游戏数据包。
