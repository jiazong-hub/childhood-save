# 开发状态

最后更新：2026-12-19
当前正式版本：**0.1.18 / versionCode 19**

本页是当前状态的单一入口。规则见 [WORKING_RULES.md](WORKING_RULES.md)，发布步骤见 [RELEASE.md](RELEASE.md)，历史阶段记录不再放在本页。

## 当前基线

| 项目 | 状态 |
|---|---|
| 正式版本 | `0.1.18`，versionCode 19，2026-12-19 发布 |
| 正式 APK | `dist/childhood-save-0.1.18.apk`，8,867,984 字节 |
| SHA-256 | `96d9f3ebe3ec6d309bb741e52e7f6c0b7e5668813d394e544e1d754855984327` |
| 签名 | 发行证书，v2；证书指纹 `673409a9…ed286` |
| 发布位置 | GitHub Release `v0.1.18`（Latest）；Gitee 镜像 `master` 同步 |
| 历史版本 | GitHub Release `v0.1.15` 及 5 个原资产保留；Gitee 已只保留 0.1.18 文件 |
| 自动化检查 | 51 项 JVM 单测通过；debug/release 构建通过；lint 0 errors / 10 warnings |
| 发布验收 | 签名/哈希、两平台清单逐字节一致、匿名下载 APK 哈希一致、安装后真实检查更新提示当前为最新 |

正式附件：`childhood-save-0.1.18.apk`、`snowcraft-1.0.3.csgame`、`cover.png`。完整说明与附件校验见 [RELEASE-NOTES-0.1.18.md](RELEASE-NOTES-0.1.18.md)；发布过程见 [VERIFICATION-GITHUB-0.1.18.md](VERIFICATION-GITHUB-0.1.18.md)。

## 已完成并验证

- **基础**：Android 启动器、四页导航、5 套主题、搜索/筛选、收藏、详情、返回与暂停菜单。
- **游戏管理**：`.csgame` v1 导入、校验、staging 解压、原子安装、重装/降级保护、卸载保留存档；在线目录、封面、下载与更新。
- **Flash**：Ruffle 本地 HTTPS 宿主、原版 SWF 等比完整舞台、Flash 存档；SnowCraft 1.0.3 数据包可经 GitHub/Gitee 下载或本地导入。
- **SnowCraft 专项修复**：红队拖出舞台的 MOVE/UP 夹回舞台、CANCEL 转最后有效位置 UP；Ruffle 长按菜单关闭；右侧系统手势排除只对 SnowCraft 生效，并有门控单测。
- **数据源与镜像**：自动（Gitee 优先）/ Gitee / GitHub；连接/读取超时；自动回退与手动切换重试；清单 `mirrors.gitee`；大小与 SHA-256 校验不因换源而跳过。
- **双语**：跟随系统 / 简体中文 / English；界面、对话框、错误、帮助、隐私/许可页、目录与数据包可选英文资料。
- **更新与日志**：检查更新提醒、冷启动静默检查、绿点提示、内置更新日志、数据包更新日志，以及 Flash 操作说明中的手势提示。
- **分享**：双链接文字、1080×1080 双二维码图片；FileProvider 缓存分享，不新增存储权限。
- **我的游戏**：帮助/导入为 32dp 图标（48dp 热区）；卡片首行显示已安装数量并删除旧底部状态行；标题上下留白收紧；大字体与多选状态已验证。

## 已知限制与未验证项

- SnowCraft `ACTION_CANCEL → UP` 的真机手势导航路径尚未直接复验；adb 注入输入不会触发系统返回手势。MOVE/UP 坐标夹取、松手抛出和下次点击不瞬移已在模拟器验证。
- 模拟器已验证系统分享选择器能收到 Intent 并预览图片；未实际发送到某个第三方应用。
- 自动回退通过防火墙拦截 Gitee 验证；手动源失败通过断网验证。未穷举所有部分连接失败/下载错误分支。
- TalkBack 实播未做；读屏名称、状态和 48dp 触控语义已用 UI 层级核对。
- UI 自动化/CI 工作流未运行；本地 `.github/workflows` 未推送，远端无 CI 结果。
- Gitee 是文件与清单镜像，没有单独的 Release 页面。
- 真实应用内「下载新版并覆盖升级」需要下一次正式版本发布后实测；0.1.18 已实测真实 GitHub 清单下提示当前为最新。
- `0.1.16-test`、`0.1.17-test` 的封面实验已作废，仅保留在历史档案。

## 已确认但尚未实施的架构方向

后续游戏增多后，环境依赖不要求全部打进启动器：小而常用的环境可以内置（当前 SnowCraft 的 Flash/Ruffle 继续内置），体积较大或需要独立更新的环境可按情况放进游戏数据包或作为单独环境包按需下载。详见 [RUNTIME-STRATEGY.md](RUNTIME-STRATEGY.md)。这是后续方向，当前版本不拆分 Ruffle、不新增环境下载框架；具体实施前另行确认方案。

## 下一步

当前没有待用户确认的新开发任务或阻塞项。后续收到问题或需求时：

1. 先按 [WORKING_RULES.md](WORKING_RULES.md) 给出方案，等待确认；
2. 小问题集中为一个批次，不在每次小改后升版本或推送；
3. 批次完成并得到正式发布授权后，按 [RELEASE.md](RELEASE.md) 执行；
4. 历史验证不再回写为当前状态，只保留为带版本和日期的档案。

工程交接与代码地图见 [HANDOFF_DEEPSEEK.md](HANDOFF_DEEPSEEK.md)。
