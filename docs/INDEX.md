# 文档索引

更新：2026-12-18  
用途：让后续开发者/接手者尽快知道该读哪份文档、哪些文档还缺。

## 先读

| 文档 | 用途 | 状态 |
|---|---|---|
| [HANDOFF_DEEPSEEK.md](HANDOFF_DEEPSEEK.md) | 当前基线、验证、待办和发布交接 | **优先阅读** |
| [VERIFICATION-0.1.15.md](VERIFICATION-0.1.15.md) | 详情收藏心形改为与底栏同源矢量图标；完整等比封面 976×525（当前采用） | **最新验收记录 / 当前基线** |
| [VERIFICATION-0.1.17.md](VERIFICATION-0.1.17.md) | 封面顶部对齐 + 1.175× 轻缩放取景 | **已作废**（只作历史记录） |
| [VERIFICATION-0.1.16.md](VERIFICATION-0.1.16.md) | 封面 2.18:1 顶对齐裁切 | **已作废**（只作历史记录） |
| [VERIFICATION-0.1.14.md](VERIFICATION-0.1.14.md) | 真机反馈修复：封面比例、长按多选卸载、设置精简、关于去重、矢量返回按钮 | 上一轮验收 |
| [VERIFICATION-0.1.13.md](VERIFICATION-0.1.13.md) | 本地导入闭环、关于/隐私/GPL 页面、简介、字体自适应、动效与 26 项单测 | 历史验收 |
| [AUDIT-0.1.12.md](AUDIT-0.1.12.md) | 全量复审：逐页走查、已修/未修问题、设置文案原文、成熟度结论 | 最近一次全量审查 |
| [VERIFICATION-0.1.11.md](VERIFICATION-0.1.11.md) | 0.1.11 已实现 / 已实测 / 待实测、截图索引、签名验证 | 历史验收 |
| [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md) | 真实开发状态、已完成/未完成、阻塞点（下方旧盘点保留为历史） | **当前有效（顶部最新）** |
| [RELEASE.md](RELEASE.md) | 发布构建、签名、清单工具与 0.1.13 验证 | **当前有效** |
| [INSTALL.md](INSTALL.md) | APK 与 `.csgame` 的安装/导入说明 | 当前有效 |
| [CSGAME-v1.md](CSGAME-v1.md) | 数据包规范（含 intro/highlights）、Flash/Web 样板和验收清单 | **当前有效** |
| [ASSET_POLICY.md](ASSET_POLICY.md) | 原版素材/第三方/再分发边界 | **当前有效；公开前必须审计** |
| [HANDOFF_CODEX.md](HANDOFF_CODEX.md) | 旧交接、打包及代码线索 | 历史参考（E 盘路径与重制版信息以新交接为准） |

## 里程碑与游戏

| 文档 | 内容 | 状态 |
|---|---|---|
| [M1.md](M1.md) | 壳骨架、主题、包安装/卸载、详情 | 历史记录，功能已实现 |
| [M2.md](M2.md) | Ruffle Flash 运行时、SnowCraft 原版、Flash 存档 | 历史记录，已实现 |
| [M3.md](M3.md) | J2ME 可行性、三种集成路线与风险 | 基线通过；**未集成** |
| [SnowCraft.md](SnowCraft.md) | SnowCraft 原版 Flash 交付与验收 | 当前有效（模拟器） |
| [SnowCraftRemaster.md](SnowCraftRemaster.md) | SnowCraft 矢量重制记录 | **历史路线，已暂停**；旧结论不采信 |
| [screenshots/0.1.11](screenshots/0.1.11) | 0.1.11 验收截图 | 历史证据 |
| [screenshots/0.1.12](screenshots/0.1.12) | 0.1.12 全量复审截图 | 历史证据 |
| [screenshots/0.1.13](screenshots/0.1.13) | 0.1.13 关于/隐私/许可/导入/字体/动效证据 | 历史证据 |
| [screenshots/0.1.14](screenshots/0.1.14) | 0.1.14 封面/多选卸载/设置/返回按钮证据 | 历史证据 |
| [screenshots/0.1.15](screenshots/0.1.15) | 0.1.15 详情心形（未收藏/已收藏）截图 | 当前证据 |
| [screenshots/0.1.16](screenshots/0.1.16) | 0.1.16 详情封面裁切截图 | 已作废记录 |
| [screenshots/0.1.17](screenshots/0.1.17) | 0.1.17 详情封面轻缩放截图 | 已作废记录 |

## 仍缺的文档/事项

1. **CHANGELOG.md**：还没有统一变更日志；本轮记录在 [VERIFICATION-0.1.13.md](VERIFICATION-0.1.13.md)。
2. **真机验收记录**：只有模拟器结果；见 VERIFICATION-0.1.13.md 待实测表。
3. **公开仓库**：尚无 GitHub 仓库/凭据；LICENSE 已定为 GPL-3.0；`RELEASE.md` 有发布步骤。
4. **公开素材审计**：`docs/screenshots/` 历史图、`games-src/snowcraft-remaster/game/art-ref/` 的用户提供 SVG 需确认分发权。
5. **M4 / 北京浮生记**：尚未开始。
6. **J2ME**：只有外部基线，未集成；单 APK 方案未定。

## 构建/产物位置

- 源码：`D:\童年存档\childhood-save`（构建用 `S:\childhood-save` 映射）
- 最近测试 APK（当前采用）：`dist/childhood-save-0.1.15-test-debug.apk`（= `dist/childhood-save-launcher-preview-debug.apk`）
- 未签名 release：`dist/childhood-save-0.1.15-test-release-unsigned.apk`（检查用）
- 签名验证包（非发布附件）：`dist/childhood-save-0.1.15-test-release-signed.apk`
- 已作废的 0.1.16/0.1.17 六个 APK：`dist/void/`（只留历史，勿分发）
- 新版 SnowCraft 资料包：`D:\童年存档\local\snowcraft-1.0.1.csgame`（= `dist/snowcraft-1.0.1.csgame`，SWF 同原版）
- 原版 SnowCraft 包：`D:\童年存档\local\snowcraft.csgame`（本地，不入库）
- QA 备份：`D:\童年存档\qa-0.1.11\`…`qa-0.1.17\`（不入库；0.1.16/17 为作废记录）；发行密钥：`D:\童年存档\release-signing\`（不入库）

## 维护规则

- 新增功能/修复后，先更新本轮验证记录，再更新 `DEVELOPMENT_STATUS.md` 和 `HANDOFF_DEEPSEEK.md`。
- 旧交接中的 E 盘路径和重制版信息以 `HANDOFF_DEEPSEEK.md` 为准。
- 构建/签名/清单步骤以 `RELEASE.md` 为准。
