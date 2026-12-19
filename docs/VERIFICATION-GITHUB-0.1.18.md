# 0.1.18 双平台正式发布验收

> **历史记录**：0.1.18 正式发布验收档案；后续若发布新版本，请以 INDEX.md 标明的当前状态为准。 当前规则与状态见 [INDEX.md](INDEX.md)。


日期：2026-12-19
发布状态：**GitHub `v0.1.18` 与 Gitee 镜像已上线**；GitHub `v0.1.15` Release 及其资产保留。

## 清理测试改动

- 清理前 GitHub `main` 为 `eea1c09`（0.1.18-test 测试提交）；本地用 `backup/pre-0.1.18-cleanup` 保留了一份备份引用，没有推送到远端。
- 仅对远端 `main` 做带旧值校验的强制推送，回到 0.1.15 最后正式状态 `985f600`（tag `v0.1.15` 仍指向 `d9e7544`）；随后在其上提交正式版 `d46ba0c`。
- 发布后 `git ls-remote origin refs/heads/* refs/tags/*` 只有：
  - `main` → `d46ba0c08f647b5fd044b606ca482a37a3410b0a`
  - `v0.1.15` → `d9e7544108014c082386e089ffc1969be6a2a2a3`
  - `v0.1.18` → `d46ba0c08f647b5fd044b606ca482a37a3410b0a`
- 清理前只有 0.1.15 一个 Release；没有测试版 Release 需要删除。清理后及发布后：
  - `v0.1.15` 的 5 个资产仍在且未改：`childhood-save-0.1.15.apk` 8,701,916 字节；`cover.png` 411,762；`snowcraft-1.0.1.csgame` 796,342；`snowcraft-1.0.2.csgame` 796,708；`snowcraft-1.0.3.csgame` 797,004。
  - 新增 `v0.1.18`，GitHub Releases API 的 `latest` 为 `v0.1.18`。

## GitHub v0.1.18

- Release：<https://github.com/jiazong-hub/childhood-save/releases/tag/v0.1.18>
- 标题：`童年存档 0.1.18`；tag 与 `main` 的发布提交：`d46ba0c`（父提交 `985f600`）。
- 实际附件（GitHub API `gh release view v0.1.18 --json assets`）：

| 附件 | 字节数 | GitHub 记录的校验值 |
|---|---:|---|
| childhood-save-0.1.18.apk | 8,867,984 | `sha256:96d9f3ebe3ec6d309bb741e52e7f6c0b7e5668813d394e544e1d754855984327` |
| cover.png | 411,762 | `sha256:a18391e130958adc0f2ca65ec2bec38af44ecd954fff0c01524f2977561b2917` |
| snowcraft-1.0.3.csgame | 797,004 | `sha256:8129b8d7201b4cd2a6322af7ff173d85210bc6ea7b9b4b7e7c42d5520423b9bb` |

- Release 正文与 `docs/RELEASE-NOTES-0.1.18.md` 同步，含最终 APK 的 SHA-256。

## 双平台清单与下载核对

匿名下载后与本地清单/正式产物逐字节比较：

| 文件 | GitHub raw | Gitee raw | 结果 |
|---|---|---|---|
| `catalog.json` | `a6fa536c7810c351b7d387a33afca7f954cfa0a54bbdc435e512455ae5e48c62` | 同左 | 字节一致 |
| `launcher.json` | `a499274c06e020b13785df46e12653b2299a070a91b433237909717d723793e5` | 同左 | 字节一致 |
| GitHub Release APK / Gitee `files/childhood-save-0.1.18.apk` | `96d9f3eb…984327` | `96d9f3eb…984327` | 均 8,867,984 字节，与本地正式包一致 |

- `launcher.json`：versionCode 19、versionName `0.1.18`；下载地址指向 `v0.1.18` 的 `childhood-save-0.1.18.apk`，`mirrors.gitee` 指向 Gitee `files/childhood-save-0.1.18.apk`；大小与 SHA-256 与正式 APK 一致。
- `catalog.json`：SnowCraft 1.0.3 与 `coverAsset` 的 GitHub URL 指向 `v0.1.18` 附件，Gitee 镜像路径同名。
- Gitee `files/snowcraft-1.0.3.csgame`、`files/cover.png` 的匿名下载哈希与本地一致；Gitee 的旧 `files/childhood-save-0.1.15.apk` 已移除（raw 返回 404）。Gitee 提交：`469830b`。

## 正式包验证

- 构建：`:app:testDebugUnitTest` **51 项通过、0 失败**；`:app:assembleDebug`、`:app:assembleRelease`、`:app:lintRelease` 通过，**lint 0 errors / 10 warnings**。
- `aapt2 dump badging`：`com.childhoodsave.app`，versionCode `19`，versionName `0.1.18`，非 debuggable。
- `apksigner verify --verbose --print-certs`：v2 通过；唯一签名证书 `673409a9935f9cd2e47944a42b5f1ea6d6c3c21ebfad9def14110af1467ed286`。
- APK 内嵌 `assets/launcher-changelog.json` 顶层为 `versionCode=19 / version=0.1.18`，不含 `0.1.18-test`；APK 内没有 `.csgame` / `.swf` 条目。
- 模拟器覆盖安装成功，`dumpsys package` 显示 versionName `0.1.18`、versionCode `19`。在已连网的官方包内触发「检查更新」，提示 `Version 0.1.18 is up to date.`（真实 GitHub 清单，非缓存夹具）。
- 正式包文件名：`dist/childhood-save-0.1.18.apk`。非发布用调试构建另存 `dist/childhood-save-0.1.18-debug.apk`，不随 GitHub/Gitee 分发。

## 备注

- 正式包在此前测试候选的基础上删除行尾空白后重新全量构建，因此初始候选的 SHA-256 与最终正式包不同；一切以本文件及 `RELEASE-NOTES-0.1.18.md` 中的最终值为准。
- 未改 0.1.15 的 Release 资产与 tag；未改签名密钥、未上传签名文件。
