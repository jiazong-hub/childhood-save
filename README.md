# 童年存档 · Childhood Save

Android 经典游戏收藏馆与启动器。启动器不预装游戏：游戏以独立 `.csgame` 数据包安装、启动、更新与卸载，安装后离线运行；Flash 游戏由内置 Ruffle 运行时执行，Road Rash 与 Bounce 由启动器内嵌的原生运行时执行。

## 下载

- GitHub Releases：<https://github.com/jiazong-hub/childhood-save/releases>
- Gitee 国内镜像：<https://gitee.com/jiazong-hub/childhood-save-mirror>
- 最新启动器更新清单：[launcher.json](launcher.json)
- 当前游戏目录：[catalog.json](catalog.json)

## 源码与构建

本仓库包含 Android 启动器源码、数据包校验/安装/下载逻辑、通用运行时、测试和发布检查工具。要求 JDK 17+、Android SDK 36 和仓库自带 Gradle wrapper；非ASCII工作路径下用ASCII盘符映射构建。发行签名环境变量与私钥只在本机提供，不进入仓库。

启动器构建必须通过 `-P` 提供版本与目录/更新/源码URL；`packageDebug/packageRelease`前的门禁会拒绝缺少配置的构建。签名release产物可用 `python tools/release-preflight.py` 离线核对APK、数据包、目录和哈希；发布后加 `--online` 做匿名下载验证（需要`ANDROID_HOME`及SDK工具）。

## Web 游戏退出桥（可选）

使用 `web-js` 运行时的游戏可以在自己的退出确认和保存流程完成后，请求启动器结束当前游戏并返回：

```js
if (window.__childhoodHost) {
  window.__childhoodHost.postMessage(JSON.stringify({
    protocol: "host-actions-v1",
    action: "exit-to-launcher"
  }));
}
```

`window.__childhoodHost` 只在启动器支持且当前 WebView 支持 `WebMessageListener` 时存在，游戏必须先探测再调用；不存在时保持原行为。宿主只接受当前游戏虚拟源的主文档请求，其他来源、子框架、未知协议或未知动作都会被忽略。系统返回键打开的启动器暂停菜单不受影响。

该接口从启动器 `0.1.26`（versionCode `27`）开始提供；依赖它的数据包应相应提高目录条目的 `minLauncherVersionCode`。

## Web / Flash 游戏屏幕常亮

`web-js` 与 `flash-ruffle` 游戏在窗口可见期间保持屏幕常亮，不需要数据包配置；退出游戏或切到后台后，系统恢复正常休眠。该能力由游戏宿主的窗口标志实现，不新增权限。

## 许可

- 应用源代码与界面：GNU GPL v3.0，见 [LICENSE](LICENSE)。
- 第三方组件与许可：[THIRD_PARTY.md](THIRD_PARTY.md)及APK内置许可原文。
- 游戏 `.csgame` 数据包是独立发布物，可能包含原版游戏素材；其权利与原版署名随各自数据包/发布说明，不因启动器源码许可而改变。
