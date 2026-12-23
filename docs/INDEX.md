# 文档索引

最后更新：2026-12-23
当前正式版：**0.1.23 / versionCode 24**；同日追加正式数据包：纸牌1.0.0、蜘蛛纸牌1.0.0、扫雷1.0.1


本页负责说明“哪份文档现在有效、哪份只是历史证据”。如果旧文档中的状态与本页或下面的当前文档冲突，以当前文档为准。

## 开始工作先读

| 顺序 | 文档 | 用途 |
|---:|---|---|
| 1 | [WORKING_RULES.md](WORKING_RULES.md) | **强制规则**：方案确认、远端发布边界、批次与版本、全项目玩家可见文案、验证、凭据、文档纪律 |
| 2 | [PLAYER_FACING_COPY.md](PLAYER_FACING_COPY.md) | **全项目文案规范**：所有游戏与启动器只做客观原作署名与移植说明，授权／发布风险仅留内部文档 |
| 3 | [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md) | 当前基线、已完成、已知限制、下一步 |
| 4 | [HANDOFF_DEEPSEEK.md](HANDOFF_DEEPSEEK.md) | 代码地图、交接路径与本机信息 |
| 5 | [RELEASE.md](RELEASE.md) | 正式发布手册、检查清单、双平台步骤 |
| 6 | [RETROSPECTIVE-0.1.18.md](RETROSPECTIVE-0.1.18.md) | 0.1.15→0.1.18 开发过程、有效经验和教训 |

产品总览与本地构建入口在 [README.md](../README.md)。

## 产品与使用

| 文档 | 内容 | 状态 |
|---|---|---|
| [README.md](../README.md) | 当前版本、功能、构建、目录结构、文档导航 | **当前** |
| [INSTALL.md](INSTALL.md) | 启动器 APK 与 `.csgame` 的安装/升级说明 | 当前 |
| [CSGAME-v1.md](CSGAME-v1.md) | `.csgame` 数据包规范 | 当前技术规范 |
| [NEW_GAME_CHECKLIST.md](NEW_GAME_CHECKLIST.md) | 新增游戏强制门禁：原版资料、完整双语、第三方账目、目录同步、真实成品验证与交付清单 | **当前强制规则** |
| [COMPONENT_BOUNDARIES.md](COMPONENT_BOUNDARIES.md) | 启动器、在线目录、数据包唯一职责、最小发布单元、离线空态、许可与兼容验证 | **0.1.20 起当前架构规则** |
| [RUNTIME-STRATEGY.md](RUNTIME-STRATEGY.md) | 环境依赖策略：内置 / 随游戏数据包 / 独立环境包 | 已确认方向（尚未实施） |
| [BEIJING-FUSHENGJI-PORT.md](BEIJING-FUSHENGJI-PORT.md) | 北京浮生记：`web-js`竖屏移植、布局与资料馆、素材与验证 | 正式发布；当前数据1.0.1（资料修订） |
| [GOLD-MINER.md](GOLD-MINER.md) | 黄金矿工经典Flash版：原件锁定、无虚拟按键的触摸桥、声明式区域/场景判定、真实浏览器与Android模拟器验证 | **正式发布**；1.0.0/code10000，需启动器0.1.21/code22 |
| [WEB-GAME-HOST-PAUSE.md](WEB-GAME-HOST-PAUSE.md) | 通用 Web 游戏宿主暂停／恢复契约：`runtime.lifecycle`、页面钩子、真实 Android 验证与发布门槛 | **已随0.1.22 / code23正式发布** |
| [MINESWEEPER-XP.md](MINESWEEPER-XP.md) | Windows XP 扫雷：原件与官方中文、规则、触控、声音、成绩、真实截图封面、小棋盘与IME适配、固定帮助窗口与独立搜索、两端验收 | **已发布1.0.1 / code10001，需启动器code23及以上**；1.0.1仅更新简介/看点 |
| [RELEASE-NOTES-0.1.23.md](RELEASE-NOTES-0.1.23.md) | 启动器0.1.23与同日追加的纸牌1.0.0、蜘蛛纸牌1.0.0、扫雷1.0.1正式说明、附件与哈希 | **当前正式发布说明** |
| [VERIFICATION-GITHUB-0.1.23.md](VERIFICATION-GITHUB-0.1.23.md) | 0.1.23启动器正式构建、签名、测试及双平台发布验收 | 当前启动器发布验收（历史快照） |
| [VERIFICATION-GAMES-2026-12-23.md](VERIFICATION-GAMES-2026-12-23.md) | 同日追加纸牌1.0.0、蜘蛛纸牌1.0.0、扫雷1.0.1及目录更新的双平台验收 | **当前数据包发布验收** |
| [RELEASE-NOTES-0.1.22.md](RELEASE-NOTES-0.1.22.md) | 启动器0.1.22、扫雷1.0.0正式更新说明、附件与哈希 | 历史正式发布说明 |
| [VERIFICATION-GITHUB-0.1.22.md](VERIFICATION-GITHUB-0.1.22.md) | 0.1.22正式构建、签名、测试及双平台发布验收 | 历史正式发布验收 |
| [RELEASE-NOTES-0.1.21.md](RELEASE-NOTES-0.1.21.md) | 启动器0.1.21、黄金矿工1.0.0的正式说明、职责边界、附件哈希与验证摘要 | 历史正式发布说明 |
| [VERIFICATION-GITHUB-0.1.21.md](VERIFICATION-GITHUB-0.1.21.md) | 0.1.21双平台清单一致、匿名下载哈希、覆盖升级、真实触屏与线上更新验收 | 历史正式发布验收 |
| [RELEASE-NOTES-0.1.20.md](RELEASE-NOTES-0.1.20.md) | 启动器0.1.20、北京1.0.1、SnowCraft1.0.4的正式说明、职责调整与附件哈希 | 历史正式发布说明 |
| [VERIFICATION-GITHUB-0.1.20.md](VERIFICATION-GITHUB-0.1.20.md) | 0.1.20双平台发布、真实双语、空目录首启、缓存刷新与下载验收 | 历史正式发布验收 |
| [RELEASE-NOTES-0.1.19.md](RELEASE-NOTES-0.1.19.md) | 启动器0.1.19与北京浮生记1.0.0发布说明 | 历史发布档案 |
| [VERIFICATION-GITHUB-0.1.19.md](VERIFICATION-GITHUB-0.1.19.md) | 0.1.19双平台发布验收 | 历史发布档案 |
| [ASSET_POLICY.md](ASSET_POLICY.md) | 素材、版权与公开范围 | 当前规则 |
| [THIRD_PARTY.md](../THIRD_PARTY.md) | Ruffle 与其它第三方组件 | 当前 |
| [LICENSE](../LICENSE) | GNU GPL v3.0 | 当前 |

## 旧发布档案

| 文档 | 内容 | 状态 |
|---|---|---|
| [RELEASE-NOTES-0.1.18.md](RELEASE-NOTES-0.1.18.md) | 正式变更、附件、最终 SHA-256 | 历史发布说明 |
| [VERIFICATION-GITHUB-0.1.18.md](VERIFICATION-GITHUB-0.1.18.md) | GitHub/Gitee 上线、匿名下载、签名与哈希验收 | 历史发布验收 |
| [VERIFICATION-0.1.18-SOURCES.md](VERIFICATION-0.1.18-SOURCES.md) | 发布前验证：双数据源/回退、分享、SnowCraft、我的游戏 UI | 归档证据（当时为候选） |
| [VERIFICATION-0.1.18.md](VERIFICATION-0.1.18.md) | 发布前验证：更新提醒、双语、更新日志、手势尝试 | 归档证据（部分内容已被后续修复覆盖） |
| [ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md](ANALYSIS-0.1.18-SNOWCRAFT-DRAG.md) | SnowCraft 拖动修复的复现、根因与输入层边界 | 归档证据（仅 SnowCraft） |

## 历史档案

以下均**不代表当前状态**，仅用于追溯。

| 文档/目录 | 内容 |
|---|---|
| [archive/README.md](archive/README.md) | 归档说明；0.1.18 发布前替换掉的长文档入口 |
| [archive/DEVELOPMENT_STATUS-through-0.1.18.md](archive/DEVELOPMENT_STATUS-through-0.1.18.md) | 0.1.11–0.1.18 测试阶段混合盘点快照 |
| [archive/HANDOFF_DEEPSEEK-through-0.1.18.md](archive/HANDOFF_DEEPSEEK-through-0.1.18.md) | 发布前逐日交接 |
| [archive/RELEASE-through-0.1.18.md](archive/RELEASE-through-0.1.18.md) | 旧发布记录与历史实验步骤 |
| [archive/INSTALL-through-0.1.18.md](archive/INSTALL-through-0.1.18.md) | 0.1.0 调试包时期安装说明 |
| [RELEASE-NOTES-0.1.15.md](RELEASE-NOTES-0.1.15.md) | 0.1.15 发布说明（旧正式版） |
| [VERIFICATION-GITHUB-0.1.15.md](VERIFICATION-GITHUB-0.1.15.md) | 0.1.15 发布验收 |
| [VERIFICATION-0.1.15.md](VERIFICATION-0.1.15.md) | 0.1.15 测试与验收记录 |
| [VERIFICATION-0.1.14.md](VERIFICATION-0.1.14.md)、[VERIFICATION-0.1.13.md](VERIFICATION-0.1.13.md)、[VERIFICATION-0.1.11.md](VERIFICATION-0.1.11.md) | 更早测试记录 |
| [VERIFICATION-0.1.16.md](VERIFICATION-0.1.16.md)、[VERIFICATION-0.1.17.md](VERIFICATION-0.1.17.md) | 已作废的封面实验，只作历史 |
| [AUDIT-0.1.12.md](AUDIT-0.1.12.md) | 全量复审记录 |
| [HANDOFF_CODEX.md](HANDOFF_CODEX.md) | 旧交接与旧打包线索（旧盘符路径不再有效） |
| [SnowCraft.md](SnowCraft.md) | SnowCraft 初版交付记录 |
| [SnowCraftRemaster.md](SnowCraftRemaster.md) | 已暂停的矢量重制路线记录 |
| [M1.md](M1.md)、[M2.md](M2.md)、[M3.md](M3.md) | 早期里程碑记录；M3/J2ME 未集成 |

本地证据目录（不随公开仓库提交）：`docs/screenshots/`、`build/qa/`、`dist/`。

## 当前仍缺的文档/事项

- 没有单独的 `CHANGELOG.md`：用户可见日志由 `app/src/main/assets/launcher-changelog.json`（内嵌快照）与 `launcher.json`（线上）维护，版本时刻写入 `RELEASE-NOTES-X.Y.Z.md`。
- 没有推送 `.github/workflows`，无远端 CI。
- TalkBack 实播、真机手势 `CANCEL` 路径和第三方应用实际接收分享仍未验证；详见 [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md)。
- 0.1.23（2026-12-23）启动器已双平台发布；同日追加纸牌1.0.0、蜘蛛纸牌1.0.0、扫雷1.0.1并更新在线目录至六款。启动器验收见 [VERIFICATION-GITHUB-0.1.23.md](VERIFICATION-GITHUB-0.1.23.md)，数据包验收见 [VERIFICATION-GAMES-2026-12-23.md](VERIFICATION-GAMES-2026-12-23.md)。下一步已确认方向是把打雪仗专用兼容处理迁回其数据包，拟于0.1.24实施；本次数据包更新未改启动器。

## 文档维护规则

1. 当前规则改动先更新 [WORKING_RULES.md](WORKING_RULES.md)；当前状态更新 [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md)。
2. 每次推送（启动器、数据包或纯文档）后都同步受影响的 [README.md](../README.md)、本索引、[DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md)、[HANDOFF_DEEPSEEK.md](HANDOFF_DEEPSEEK.md)、对应游戏/契约与发布验收文档；发布说明、正式版本关系和旧哈希不得与真实状态矛盾。不因为单个小改反复升版本号。
3. 历史验证与实际结果不改写；如后来被取代，在原文顶部加“历史记录”说明并保留原始内容。
4. 新文档先写清状态（当前规范 / 当前发布档案 / 历史证据）再放进本索引。
5. 同一事实以这里指定的单一出处为准，别处使用链接而不复制会过期的数字。
