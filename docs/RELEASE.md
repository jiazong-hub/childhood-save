# 正式发布手册

最后更新：2026-12-23
当前正式版本：**0.1.23 / versionCode 24**（2026-12-23发布）；同日追加正式数据包：纸牌1.0.0、蜘蛛纸牌1.0.0、扫雷1.0.1，在线目录六款。发布说明见 [RELEASE-NOTES-0.1.23.md](RELEASE-NOTES-0.1.23.md)，启动器验收见 [VERIFICATION-GITHUB-0.1.23.md](VERIFICATION-GITHUB-0.1.23.md)，追加数据包验收见 [VERIFICATION-GAMES-2026-12-23.md](VERIFICATION-GAMES-2026-12-23.md)。0.1.22、0.1.21、0.1.20、0.1.19及更早资料保留为发布档案。

本手册只在用户明确要求「推送/发布正式版本」后执行。修改文件、构建和本地测试可以按已确认方案进行，但**任何 GitHub / Gitee 远端写入都必须先有当次授权**。规则见 [WORKING_RULES.md](WORKING_RULES.md)。

## 1. 发布授权与版本规则

- 版本号由用户确认；不要自行把小改动称为新版本。开发期间的零散问题集中到同一批次。
- 同一批次的本地候选不发布到远端；不在 GitHub / Gitee 创建测试 Release。
- 正式版发布前确认：上次正式版仍保留；本次提交基线干净；用户已同意发布日期和版本号。
- 不擅自强制推送、改写已公开历史、删除旧 Release 或覆盖旧资产。确有需要时单独确认，并先做本地备份。
- 不在仓库、日志、截图中写出签名口令、Token。

## 2. 发布前检查

1. 批次范围已收口，用户已确认正式版本号（`versionName`）与 `versionCode`。
2. 代码与文档冻结；按 [WORKING_RULES.md](WORKING_RULES.md) 的更新日志规范，只挑主要改进记录中英文更新日志，通常每版1–3条，不写逐项小修和内部细节。涉及新游戏或玩家资料变更，必须完成 [NEW_GAME_CHECKLIST.md](NEW_GAME_CHECKLIST.md)：真实manifest和根在线目录的英文六类字段、逐条中英文更新日志、原版事实、限制与存档声明均齐全。
3. 更新 `app/src/main/assets/launcher-changelog.json` 的版本条；条目必须为新版在前、版本码与 `launcher.json` 一致。
4. 更新根 `launcher.json`：`versionCode`、`versionName`、`releaseUrl`、下载 URL（`vX.Y.Z/childhood-save-X.Y.Z.apk`）。大小与 SHA-256 在构建后回填。
5. 若本次资产挂在新 Release：根 `catalog.json` 中对应 `download.url` / `coverAsset.url` 改到新 Tag 的附件地址；`mirrors.gitee` 由 `tools/prepare-mirror.py` 保持文件名一致。
6. 写发布说明 `docs/RELEASE-NOTES-X.Y.Z.md`，含更新内容、附件、最终字节数与 SHA-256。
7. 同用户确认过的此轮改动只发布范围之内内容；不带入未确认改动。
8. 第三方账目核对：实际release运行时依赖／内嵌运行时版本与根`THIRD_PARTY.md`、APK内`assets/legal/THIRD_PARTY.md`、`LegalContent.kt`及许可原文一致；有新增或升级必须在本次同步，无变化也要记录核对结果。原版内容与第三方软件分开，详情原文、公告与仓库说明的状态一致且无陈旧候选描述。
9. 按[COMPONENT_BOUNDARIES.md](COMPONENT_BOUNDARIES.md)定最小发布单元：仅游戏内容／资料修正发新数据包并重生成在线目录，不升启动器；仅目录条目修正不改包；只有启动器通用代码、APK内资产、内置运行时或随包许可改变才发新APK。启动器不得重新内置具体游戏目录或专属说明。

## 3. 构建

环境：JDK 17+、Android SDK 36、Gradle wrapper。工作目录用 ASCII 的 `S:\childhood-save`（`subst` 映射见 README）。

```powershell
. 'D:\童年存档\.toolchain\env.ps1'
# 仅当 S: 尚未映射时：subst S: 'D:\童年存档'
Set-Location S:\childhood-save
. 'D:\童年存档\release-signing\load-release-env.ps1'

.\gradlew.bat clean :app:testDebugUnitTest :app:assembleDebug :app:assembleRelease :app:lintRelease `
  --offline `
  '-PchildhoodVersionCode=19' '-PchildhoodVersionName=0.1.18' `
  '-PchildhoodCatalogUrl=https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/catalog.json' `
  '-PchildhoodLauncherUpdateUrl=https://raw.githubusercontent.com/jiazong-hub/childhood-save/main/launcher.json' `
  '-PchildhoodGiteeCatalogUrl=https://gitee.com/jiazong-hub/childhood-save-mirror/raw/master/catalog.json' `
  '-PchildhoodGiteeLauncherUpdateUrl=https://gitee.com/jiazong-hub/childhood-save-mirror/raw/master/launcher.json' `
  '-PchildhoodSourceUrl=https://github.com/jiazong-hub/childhood-save'
```

说明：

- 不加载发行签名环境时，release 只产出未签名检查包，不能作为正式附件。
- **本地debug验收包也必须传入上面的目录／更新URL五项 `-P` 参数**（版本号也可带同一组）。漏传时 `BuildConfig` URL为空，`OnlineCatalog.configured=false`，首页会隐藏“刷新目录／检查更新”，网络目录也不可用；这是构建配置缺失，不是目录归属修复回归。验收首页时必须实际看到“刷新目录”。
- 签名环境文件在仓库外，仅本机存在；不要把内容写进仓库、日志或截图。
- 下面的版本号/地址是 0.1.18 基线的示例；下次发布按用户确认的版本和实际清单地址替换，不能机械照抄。
- 构建后把 `app/build/outputs/apk/release/app-release.apk` 复制为 `dist/childhood-save-X.Y.Z.apk` 作为正式原件；debug 包另放本地，不发布。

## 4. 核对产物

- 单元测试全部通过，列出实际数量。Lint 0 errors，并记录 warnings 数量。
- `aapt2 dump badging dist/childhood-save-X.Y.Z.apk`：包名 `com.childhoodsave.app`、versionCode、versionName 正确，且非 debuggable。
- `apksigner verify --verbose --print-certs dist/childhood-save-X.Y.Z.apk`：v2 通过，签名证书是已确认的发行证书 `673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`。
- 计算最终 APK 的字节数与 SHA-256；回填 `launcher.json` 的 `download.bytes` / `download.sha256`，以及 `docs/RELEASE-NOTES-X.Y.Z.md`。
- APK 不应内嵌 `.csgame`/`.swf`，也不应残留 `0.1.18-test` 之类旧候选标识。
- 检查清单文件：`python tools/prepare-mirror.py`；`python tools/prepare-launcher.py --check`。
- 在模拟器或真机安装正式包，至少核对版本号、检查更新能返回「最新」；已装旧正式版时验证可覆盖且数据保留。

## 5. 远端发布步骤（仅在授权后）

### GitHub

1. 确认当前分支、提交内容与要发布的最终源码一致；不要夹带测试提交或未确认改动。
2. 推送 `main`，并创建与发布提交一致的 Tag：

```powershell
git push origin main
git tag vX.Y.Z
git push origin refs/tags/vX.Y.Z
```

3. 创建 Release（标题、说明、资产名称必须与实际文件一致）：

```powershell
gh release create vX.Y.Z <apk> <snowcraft-package> <cover.png> `
  --repo jiazong-hub/childhood-save --verify-tag `
  --title '童年存档 X.Y.Z' --notes-file docs/RELEASE-NOTES-X.Y.Z.md --latest
```

4. 保留旧正式版 Tag/Release；不要改旧 Release 的原资产。若本次是多平台修订，先确认旧版本是否按用户要求保留。

### Gitee 镜像

Gitee 只有文件镜像，没有 Release 页面。镜像仓库：`https://gitee.com/jiazong-hub/childhood-save-mirror`（`master`）。

1. 更新镜像工作副本（本机 `D:\童年存档\gitee-mirror`）：
   - `catalog.json`、`launcher.json` 复制自仓库根，必须逐字节相同；
   - `files/` 放入本次 Release 的 APK、SnowCraft 当前数据包与 `cover.png`；
   - 按用户当次要求处理旧镜像文件（默认镜像只留当前正式版的核心文件，不自行删 GitHub 上的旧 Release）；
   - 更新 README 的当前版本、GitHub Release 链接。
2. 提交后用仓库外 Token 推送 `master`；凭据不得写进 remote URL 或日志。
3. 不向 Gitee 上传源码仓库、未公开素材、签名密钥或测试候选包。

### 发布顺序

先更新并推送源码、Tag 与 GitHub Release；确认 Release 资产就绪后，再推送 Gitee 清单与文件，使 `launcher.json` / `catalog.json` 中的 URL 全部可达。任何一步失败都先停下查因，不能把「文件已推送」当作「用户已可使用」。

## 6. 发布后验收

- GitHub Releases 列表：新正式版为 Latest，旧正式版及资产仍在。
- `git ls-remote origin refs/heads/* refs/tags/*`：没有多余测试分支或 Tag。
- 两平台 `catalog.json`、`launcher.json` 匿名下载并比对哈希，逐字节一致。
- 匿名下载 GitHub Release APK 与 Gitee raw APK，与本地正式原件 SHA-256、字节数一致。
- 核对 `launcher.json` 中 `versionCode`、`versionName`、`bytes`、`sha256`、`releaseUrl` 与真实附件一致。
- 在真机/模拟器用真实线上清单触发「检查更新」：应当为最新版；如果这次用于验证自更新，等下一次版本时再对照实际下载与安装。
- 把结果写入 `docs/VERIFICATION-GITHUB-X.Y.Z.md`；记录命令、哈希、失败项与未验证边界。
- 文档与索引同步：`DEVELOPMENT_STATUS.md`、`README.md`、`INDEX.md` 不保留过期「候选/未发布」宣称。

## 7. 异常与回滚

- 只把已授权范围内的改动推出去；发现版本、哈希、签名或清单不一致，立即停手并报告，不靠覆盖旧 Release 隐藏问题。
- 已发布版本有严重问题：先给用户说明影响与回滚/修复方案，得到确认再操作。不要自动删除 Release 或强制改历史。
- 用户若要清理测试提交或恢复旧基线，先备份本地引用，核清要保留的 Tag/Release 与要删除的提交，再按当次明确授权执行。
- 不擅自升级版本号替代修复；不把测试候选写成正式附件。

## 8. 发布档案

- 当前 0.1.23：[RELEASE-NOTES-0.1.23.md](RELEASE-NOTES-0.1.23.md)、[VERIFICATION-GITHUB-0.1.23.md](VERIFICATION-GITHUB-0.1.23.md)、[VERIFICATION-GAMES-2026-12-23.md](VERIFICATION-GAMES-2026-12-23.md)；上一正式0.1.22：[RELEASE-NOTES-0.1.22.md](RELEASE-NOTES-0.1.22.md)、[VERIFICATION-GITHUB-0.1.22.md](VERIFICATION-GITHUB-0.1.22.md)；更早0.1.21：[RELEASE-NOTES-0.1.21.md](RELEASE-NOTES-0.1.21.md)、[VERIFICATION-GITHUB-0.1.21.md](VERIFICATION-GITHUB-0.1.21.md)；0.1.20：[RELEASE-NOTES-0.1.20.md](RELEASE-NOTES-0.1.20.md)、[VERIFICATION-GITHUB-0.1.20.md](VERIFICATION-GITHUB-0.1.20.md)
- 旧版档案：[RELEASE-NOTES-0.1.15.md](RELEASE-NOTES-0.1.15.md)、[VERIFICATION-GITHUB-0.1.15.md](VERIFICATION-GITHUB-0.1.15.md)
- 第一轮完整过程与教训：[RELEASE-through-0.1.18.md](archive/RELEASE-through-0.1.18.md)（归档）；开发复盘见 [RETROSPECTIVE-0.1.18.md](RETROSPECTIVE-0.1.18.md)

## 发布清单（打印/复制用）

```text
[ ] 用户已明确授权本次正式发布，版本号/versionCode 已确认
[ ] 本批次范围收口，未夹带未确认改动
[ ] 已按组件边界选择最小发布单元；数据修正没有连带升启动器或写启动器日志
[ ] 版本名、更新日志、launcher/catalog URL 已更新
[ ] 新增游戏门禁：真实manifest／根在线目录的中英文六类资料与更新日志齐全，真实英文页已验收；启动器仍无具体游戏资料
[ ] 第三方软件清单、版本、许可与本次实际分发一致；原版内容与内部风险记录已更新
[ ] clean + tests + debug + signed release + lint 全部通过
[ ] aapt2 版本正确且非 debuggable；apksigner v2 证书正确
[ ] APK bytes/SHA-256 已回填清单与发布说明
[ ] 清单一致性：prepare-mirror、prepare-launcher --check 通过
[ ] 真实安装验证通过（版本号、更新检查）
[ ] GitHub main/tag/Release 已发布并核对资产
[ ] Gitee 镜像清单与文件已推送并核对逐字节一致
[ ] GitHub Release / Gitee raw 匿名下载哈希一致
[ ] 文档状态更新；旧正式版按确认保留
```
