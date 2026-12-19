# SnowCraft · 交付记录

> **历史记录**：SnowCraft 初版数据包交付记录。 当前规则与状态见 [INDEX.md](INDEX.md)。


日期：2026-12-12
状态：**v1.0 可交付（模拟器验收通过）**
运行时：`flash-ruffle`（Ruffle `0.9.0-nightly.2026.12.12`，canvas 渲染器）

## 1. 数据包

- 文件：`snowcraft.csgame`（本地生成，约 0.8 MB，不进入仓库）
- 原版 SWF：441,752 字节，CWS v8，舞台 592×320
- 启动方式：SAF 本地导入 → 自动出现在游戏库
- manifest 关键字段：

```json
{
  "gameId": "snowcraft",
  "title": { "zh-CN": "SnowCraft", "en": "SnowCraft" },
  "subtitle": "打雪仗 · 3v3",
  "platform": "Flash",
  "year": 1999,
  "author": "Nicholson NY",
  "controls": "按住红队角色可拖动并蓄力，松手投掷雪球；击倒本关所有绿队角色即可过关。",
  "hasSave": false,
  "cover": "cover.png",
  "runtime": { "id": "flash-ruffle", "entry": "game/movie.swf" },
  "display": { "orientation": "landscape", "aspectRatio": "1.85:1" }
}
```

封面来自本地游戏画面裁切，只在本地数据包内使用。

### 2026-12-13 移动端复测

- Pixel 6 / Android 14 模拟器以 20:9、16:9 和 4:3 验证原版舞台等比留边。
- Flash 宿主将开孔安全区留给系统，Ruffle 在剩余区域内等比显示。16:9 双侧开孔模拟复测中，左右各预留 67 个物理像素，完整舞台可见。
- 合成的单指触摸验证了红队按住蓄力、拖动和松手投掷。单独发送触摸取消时，原版蓄力条可能残留，后续触摸可能仍拖动原角色。模拟补发松手会影响角色位置或触发投掷，未采用。
- `:app:testDebugUnitTest :app:assembleDebug` 通过，9 项单测通过。手指触控体验和真实机型的开孔仍需真机复测。

## 2. 验收

| 编号 | 项目 | 结果 | 证据 |
|---|---|---|---|
| SC-01 | 本地导入 / 游戏库显示 | 通过 | `33-snowcraft-library.png` |
| SC-02 | 详情页封面、年份、作者、操作、存档说明 | 通过 | `27-snowcraft-detail.png` |
| SC-03 | 离线启动（飞行模式） | 通过 | `32-snowcraft-offline.png` |
| SC-04 | 完整对局到结算 | 通过 | `30-snowcraft-playthrough.png`：全部红队击倒 → Happy Holidays |
| SC-05 | 触屏拖拽/投掷，无键盘 | 通过 | 直接触摸拖拽，红队每人 2 点生命 |
| SC-06 | 暂停 / 继续 / 重新开始 / 退出 | 通过 | `28-snowcraft-pause-v2.png`、`29-snowcraft-restart.png` |
| SC-07 | 切后台后恢复 | 通过 | `34-snowcraft-resume-home.png`，进度保留 |
| SC-08 | 音频 | 音频图活动 | `dumpsys audio` 有本应用 WebView 的 AAudio `state:started`（模拟器无听感） |
| SC-09 | 性能 | 17ms / 17ms / 17ms | 50/90/99 分位帧耗时，约 58fps；模拟器 x86 |
| SC-10 | 卸载 / 重装 | 通过 | 重新导入后正常；本游戏无存档 |

## 3. 已知限制

1. 只在 Pixel_6 / Android 14 模拟器验收，未上真机；真机音频、触控延迟仍需确认。
2. 592×320 横屏在 20:9 手机上左右有黑边；这是保持比例、不裁不拉伸的结果，属预期。
3. 原版没有存档，退出即结束本局；详情页已明确提示。
4. 游戏内 “PLAY AGAIN” 按钮存在；启动器的“重新开始”已验证，游戏内按钮未单独自动化回归。
5. 结算页 `SCORE: 0` 为原版显示，未做额外解释。

## 4. 可复用的“游戏模板”

这次新增的壳能力，后续所有游戏都可直接用：

- 数据包 manifest：`subtitle`、`platform`、`year`、`author`、`controls`、`hasSave`、`cover`
- 游戏库/详情页：封面、作者、操作说明、存档说明、版本日志
- 暂停菜单：继续 / 重新开始 / 退出
- 验收表：安装、离线、完整对局、触控、暂停/重开、恢复、音频、性能、卸载重装

打包命令：

```powershell
python tools/pack-flash.py `
  --swf "E:\童年存档\local\snowcraft.swf" `
  --id snowcraft --title SnowCraft --subtitle "打雪仗 · 3v3" `
  --platform Flash --year 1999 --author "Nicholson NY" `
  --controls "按住红队角色可拖动并蓄力，松手投掷雪球；击倒本关所有绿队角色即可过关。" `
  --cover "E:\童年存档\local\snowcraft-cover.png" `
  --description "Nicholson NY 1998/1999 年的经典雪球对战：3v3，拖拽蓄力、松手投掷。" `
  --orientation landscape --aspect "1.85:1" `
  --out "E:\童年存档\local\snowcraft.csgame"
```

## 5. 结论

SnowCraft 已经达到“可交付的原版运行”标准：能装、能离线玩、能打完、能重开、能暂停、能恢复；画面比例和原版一致，输入是直接触屏。

下一阶段如果走矢量重制，这份记录就是“原味基准”：重制版必须逐项对照这张表，不能只换皮。
