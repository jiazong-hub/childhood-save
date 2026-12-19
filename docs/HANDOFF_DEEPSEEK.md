# 开发交接

最后更新：2026-12-19
当前正式版：**0.1.18 / versionCode 19**

这是一份面向后续接手者的简洁入口。旧的逐日交接和测试过程已归档到 [archive/HANDOFF_DEEPSEEK-through-0.1.18.md](archive/HANDOFF_DEEPSEEK-through-0.1.18.md)。

## 开始前先读

1. [WORKING_RULES.md](WORKING_RULES.md) — 强制规则，优先级最高。
2. [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md) — 当前基线、已验证范围、已知限制。
3. [RELEASE.md](RELEASE.md) — 正式发布步骤与确认清单。
4. [RETROSPECTIVE-0.1.18.md](RETROSPECTIVE-0.1.18.md) — 本轮开发复盘与已定的教训。

**默认只做本地工作。没有用户明确要求，不推送 GitHub/Gitee，不建 Tag/Release，不上传清单或文件。需要改东西前先给方案并等待确认。**

## 基线与产物

- 仓库：`D:\童年存档\childhood-save`；构建路径：`S:\childhood-save`（AGP 不接受中文路径，环境加载与映射见 [README](../README.md)）。
- 正式 APK：`dist/childhood-save-0.1.18.apk`，8,867,984 字节，SHA-256 `96d9f3ebe3ec6d309bb741e52e7f6c0b7e5668813d394e544e1d754855984327`。
- 正式提交：`d46ba0c`；发布验证记录提交：`237d170`；GitHub Tag/Release：`v0.1.18`；旧 `v0.1.15` Tag/Release 与资产保留。
- Gitee 镜像：`https://gitee.com/jiazong-hub/childhood-save-mirror`，`master` 提交 `469830b`；只有 README、两份清单、`files/` 三个文件。
- 本地非发布构建：`dist/childhood-save-0.1.18-debug.apk`；其它历史测试包留在 `dist/` 或 `dist/void/`，**不得分发**。
- 发行密钥/口令：`D:\童年存档\release-signing\`；Gitee Token：`D:\童年存档\.toolchain\gitee-token.txt`。两者只在仓库外，禁止打印或入库。

## 代码地图

| 范围 | 位置 / 入口 |
|---|---|
| 应用入口、页面切换、公共 `add`/`addHeader` | `app/src/main/java/com/childhoodsave/app/MainActivity.kt` |
| 我的游戏（含标题图标与存储卡） | `MyGamesScreen.kt`、`titleIconButton`；两个矢量：`res/drawable/ic_help_outline.xml`、`ic_folder_open_line.xml` |
| 游戏库 / 收藏 / 详情 / 设置 / 子页面 | `LibraryScreen.kt`、`FavoritesScreen.kt`、`DetailScreen.kt`、`SettingsScreen.kt`、`SubPages.kt` |
| 公共 UI、配色、圆角/水波纹、按压反馈 | `Ui.kt`、`Motion.kt`、`theme/` |
| .csgame 导入、安装、卸载、存档 | `GameInstaller.kt`、`PackageValidator.kt`、`SaveBackup.kt` |
| 目录、更新检查与更新状态 | `Catalog.kt`、`OnlineCatalog.kt`、`UpdateClient.kt`、`UpdateState.kt`、`VerifiedDownload.kt` |
| 数据源选择、手动切换与回退 | `DownloadSource.kt`、`SourceSwitchDialog.kt`、`VerifiedDownload.kt` |
| 中英双语与错误文案 | `LanguageManager.kt`、`EnText.kt`、`UiText.kt`、`res/values*/strings.xml` |
| 启动器/数据包更新日志 | `Changelog.kt`、`assets/launcher-changelog.json`、根 `launcher.json`、`tools/prepare-launcher.py` |
| 分享文字/二维码/FileProvider | `ShareCenter.kt`、`res/raw/share_qr_card.png`、`res/xml/update_paths.xml` |
| 游戏宿主 | `GameActivity.kt`、`assets/ruffle/host.html` |
| **SnowCraft 专属门控与输入修复** | `GameInputPolicy.kt`（只有 SnowCraft 创建 `SnowCraftWebView`）、`SnowCraftInput.kt`（舞台内夹取 / CANCEL→UP）；其它游戏用普通 WebView |
| 清单与镜像生成 | `tools/prepare-launcher.py`、`prepare-mirror.py`、`prepare-catalog.py`、`prepare-release.py` |
| 发布元数据 | 根 `catalog.json`、`launcher.json`；内置 `app/src/main/assets/launcher-changelog.json` |
| 当前规则与验收证据 | `WORKING_RULES.md`、`DEVELOPMENT_STATUS.md`、`VERIFICATION-GITHUB-0.1.18.md`、`RELEASE-NOTES-0.1.18.md` |

SnowCraft 的触摸/手势/输入类改动保持严格 `gameId == "snowcraft"` 门控，并同时补 `GameInputPolicyTest` 或相应边界单测；不要推广到所有 Flash 游戏。

## 日常流程

1. 收到需求 → 只读调研 → 写方案（目标、范围、不做、验证、风险）→ 等待确认。
2. 得到确认 → 本地修改 → 跑相关测试/构建/lint/模拟器验收 → 本地提交（如需要）。
3. 批次未结束不推送；不因为每个小修就升版本。多个小问题等用户一起定下一正式版。
4. 用户明确要求正式发布后，按 [RELEASE.md](RELEASE.md) 更新版本、构建、Release、Gitee 镜像和最终核对。
5. 遇到需要扩大范围、改版本或触碰远端时先停下确认。

## 验证与构建入口

```powershell
. 'D:\童年存档\.toolchain\env.ps1'
subst
# 仅当 S: 未映射时：subst S: 'D:\童年存档'
Set-Location S:\childhood-save
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintRelease `
  '-PchildhoodVersionCode=19' '-PchildhoodVersionName=0.1.18' --offline
```

正式签名构建先加载仓库外 `D:\童年存档\release-signing\load-release-env.ps1`；完整 flags、版本要求与发布校验只在 [RELEASE.md](RELEASE.md) 维护，不在此重复一份。

## 交接时仍应知道

- 0.1.18 是当前唯一 Latest；`v0.1.15` 旧 Release 是兼容保留，不是当前版本。
- 0.1.18-test 的测试提交已从公开 `main` 清除；本地有备份分支 `backup/pre-0.1.18-cleanup`，不要推送。
- 当前无待确认的新开发任务；已知限制见 [DEVELOPMENT_STATUS.md](DEVELOPMENT_STATUS.md)。
- 做文档修改时，先看 [INDEX.md](INDEX.md) 的状态列；`docs/archive/`、`VERIFICATION-*`、`ANALYSIS-*`、`AUDIT-*`、`M*.md` 多数是历史证据，不代表当前状态。
