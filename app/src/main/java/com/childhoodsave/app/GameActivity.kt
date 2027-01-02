package com.childhoodsave.app

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.Rect
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.webkit.JavaScriptReplyProxy
import androidx.webkit.WebViewAssetLoader
import androidx.webkit.WebMessageCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.childhoodsave.app.theme.ThemeManager
import org.json.JSONObject
import org.json.JSONTokener
import java.io.ByteArrayInputStream
import java.io.File
import java.io.IOException

private const val PLAYTIME_CHECKPOINT_MS = 30_000L

/**
 * 游戏宿主：
 * - web-js：直接加载数据包内的 HTML
 * - flash-ruffle：用 WebViewAssetLoader 提供 https 虚拟源，加载 Ruffle + SWF
 * 游戏画面不套用启动器主题，只有暂停菜单跟随主题。
 */
class GameActivity : Activity() {

    private lateinit var web: WebView
    private lateinit var saveDir: File
    private var isFlash = false
    private var gameUrl = ""
    private var paused = false
    private var foreground = false
    private var pauseGeneration = 0
    private var webLifecycle = false
    private var webLifecycleReady = false
    private var webHostExitRequested = false
    private var playtimeGameId: String? = null
    private var playtimeStore: PlaytimeStore? = null
    private var playtimePageReady = false
    private var playtimeSessionStartedAt = 0L
    private val playtimeHandler = Handler(Looper.getMainLooper())
    private val playtimeCheckpoint = object : Runnable {
        override fun run() {
            if (playtimeSessionStartedAt == 0L) return
            flushPlaytimeSession(resetTimer = true)
            playtimeHandler.postDelayed(this, PLAYTIME_CHECKPOINT_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LanguageManager.apply(this)
        ThemeManager.init(this)

        val gameId = intent.getStringExtra("gameId")
        if (gameId.isNullOrBlank()) {
            finish()
            return
        }
        playtimeGameId = gameId
        playtimeStore = PlaytimeStore(applicationContext)

        val installer = GameInstaller(this)
        val manifest = installer.manifest(gameId)
        val entry = installer.installedEntry(gameId) ?: "game/index.html"
        val gameDir = installer.gameDir(gameId)
        val entryFile = File(gameDir, entry)
        if (!entryFile.isFile) {
            finish()
            return
        }

        val runtime = manifest?.optJSONObject("runtime")?.optString("id") ?: "web-js"
        isFlash = runtime == "flash-ruffle"
        webLifecycle = runtime == "web-js" && supportsHostPause(manifest)
        saveDir = File(filesDir, "saves/$gameId").apply { mkdirs() }

        applyOrientation(manifest)
        configureWindow(isFlash)

        val hostInput = HostInputPolicy.parse(manifest)
        web = hostInput?.stagePointerClamp?.let { StageBoundedWebView(this, it) } ?: WebView(this)
        web.setFitsSystemWindows(false)
        with(web.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            allowFileAccessFromFileURLs = false
            allowUniversalAccessFromFileURLs = false
            blockNetworkLoads = true
            mediaPlaybackRequiresUserGesture = false
            cacheMode = WebSettings.LOAD_NO_CACHE
        }
        web.setBackgroundColor(if (isFlash) 0xFF000000.toInt() else Palette.BG)

        // Keep a stable Flash origin for legacy LocalConnection domain checks in Flash packages.
        val host = if (isFlash) "iconnicholson.com" else "$gameId.childhood.invalid"
        val loader = WebViewAssetLoader.Builder().setDomain(host)
        if (isFlash) {
            loader.addPathHandler("/ruffle/", AssetMimeHandler(this))
                .addPathHandler("/game/", GameFileHandler(gameDir))
                .addPathHandler("/saves/", SaveFileHandler(saveDir))
            val swfPath = "/game/" + entry.split('/').joinToString("/") { Uri.encode(it) }
            gameUrl = Uri.Builder().scheme("https").authority(host)
                .appendPath("ruffle").appendPath("host.html")
                .appendQueryParameter("swf", swfPath)
                .apply {
                    // The package owns the declarative layout/keys; the generic host validates and executes it.
                    val touchConfig = manifest?.optJSONObject("touch")?.toString()
                    if (!touchConfig.isNullOrBlank() && touchConfig.length <= 4096) {
                        appendQueryParameter("touchConfig", touchConfig)
                    }
                }.build().toString()
        } else {
            loader.addPathHandler("/", GameFileHandler(gameDir))
            val url = Uri.Builder().scheme("https").authority(host)
            entry.split('/').forEach { url.appendPath(it) }
            gameUrl = url.build().toString()
        }
        val assets = loader.build()
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                if (webLifecycle) webLifecycleReady = true
                playtimePageReady = true
                startPlaytimeSessionIfReady()
                if (isFlash || webLifecycle) updateGamePlayback()
            }

            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
                request.url.scheme != "https" || request.url.host != host

            override fun shouldInterceptRequest(
                view: WebView,
                request: WebResourceRequest
            ): WebResourceResponse {
                return assets.shouldInterceptRequest(request.url) ?: WebResourceResponse(
                    "text/plain", "UTF-8", 404, "Not Found", emptyMap(), ByteArrayInputStream(ByteArray(0))
                )
            }

            override fun onReceivedError(
                view: WebView,
                request: WebResourceRequest,
                error: android.webkit.WebResourceError
            ) {
                android.util.Log.e("GameHost", "load error ${request.url}: ${error.description}")
            }
        }
        if (runtime == GameRuntimes.WEB_JS) installWebHostActionBridge(host)
        web.loadUrl(gameUrl)

        val fillWindow = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        if (isFlash) {
            // Let Ruffle fit the original stage inside the visible part of the display.
            val stageContainer = FrameLayout(this)
            stageContainer.addView(web, fillWindow)
            stageContainer.setOnApplyWindowInsetsListener { view, insets ->
                val cutout = insets.displayCutout
                view.setPadding(
                    cutout?.safeInsetLeft ?: 0,
                    cutout?.safeInsetTop ?: 0,
                    cutout?.safeInsetRight ?: 0,
                    cutout?.safeInsetBottom ?: 0
                )
                insets
            }
            setContentView(stageContainer)
            stageContainer.requestApplyInsets()
        } else {
            setContentView(web, fillWindow)
        }
        hostInput?.rightEdgeGestureExclusion?.let { excludeRightEdgeFromBackGesture(it) }
    }

    /**
     * Generic host-input capability enabled only when the current data package declares
     * hostInput.rightEdgeGestureExclusion. On API 29+ it reserves the manifest-defined width
     * of the right edge from the system back gesture; the left edge remains untouched.
     * No game id or game-specific width lives in the launcher.
     */
    private fun excludeRightEdgeFromBackGesture(policy: RightEdgeGestureExclusion) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        if (Build.VERSION.SDK_INT < policy.minApi) return
        val root = window.decorView
        val maxEdge = (policy.widthDp * resources.displayMetrics.density).toInt()
        val update = View.OnLayoutChangeListener { view, _, _, _, _, _, _, _, _ ->
            val width = view.width
            val height = view.height
            if (width > 0 && height > 0) {
                val edge = minOf(maxEdge, width)
                val rect = Rect(width - edge, 0, width, height)
                view.systemGestureExclusionRects = listOf(rect)
                android.util.Log.i("GameHost", "right-edge gesture exclusion ${rect.toShortString()}")
            }
        }
        root.addOnLayoutChangeListener(update)
        root.post {
            if (root.width > 0 && root.height > 0) {
                val edge = minOf(maxEdge, root.width)
                val rect = Rect(root.width - edge, 0, root.width, root.height)
                root.systemGestureExclusionRects = listOf(rect)
                android.util.Log.i("GameHost", "right-edge gesture exclusion ${rect.toShortString()}")
            }
        }
    }

    private fun applyOrientation(manifest: JSONObject?) {
        requestedOrientation = when (manifest?.optJSONObject("display")?.optString("orientation")) {
            "landscape" -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            "portrait" -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    /**
     * Optional web-js capability: expose one origin-bound message object so a
     * game's own Quit action can ask the host to end this session. Devices whose
     * WebView lacks WebMessageListener do not get the object and keep old behavior.
     */
    private fun installWebHostActionBridge(host: String) {
        if (!WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
            android.util.Log.i("GameHost", "web host action bridge unavailable")
            return
        }
        WebViewCompat.addWebMessageListener(
            web,
            WebHostActions.JS_OBJECT_NAME,
            setOf("https://$host"),
            object : WebViewCompat.WebMessageListener {
                override fun onPostMessage(
                    view: WebView,
                    message: WebMessageCompat,
                    sourceOrigin: Uri,
                    isMainFrame: Boolean,
                    replyProxy: JavaScriptReplyProxy
                ) {
                    if (webHostExitRequested) return
                    val data = if (message.type == WebMessageCompat.TYPE_STRING) message.data else null
                    if (!WebHostActions.isExitRequest(data, isMainFrame, sourceOrigin.toString(), host)) return
                    webHostExitRequested = true
                    android.util.Log.i("GameHost", "web host exit requested")
                    finish()
                }
            }
        )
    }

    private fun configureWindow(flash: Boolean) {
        goFullscreen()
        if (android.os.Build.VERSION.SDK_INT >= 28) {
            val attrs = window.attributes
            attrs.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            window.attributes = attrs
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS)
        // Web and Flash games run in this shared host window. Keep the display awake
        // while it is visible; the window flag needs no permission and is ignored
        // automatically once the game goes to the background or finishes.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val background = if (flash) 0xFF000000.toInt() else Palette.BG
        window.setBackgroundDrawable(ColorDrawable(background))
        window.decorView.setBackgroundColor(background)
        window.statusBarColor = background
        window.navigationBarColor = background
    }

    override fun onPause() {
        super.onPause()
        endPlaytimeSession()
        foreground = false
        if (!::web.isInitialized) return
        updateGamePlayback()
        if (!isFinishing) persistStorage()
        web.onPause()
    }

    override fun onResume() {
        super.onResume()
        foreground = true
        goFullscreen()
        if (::web.isInitialized && !paused) web.onResume()
        updateGamePlayback()
        startPlaytimeSessionIfReady()
    }

    override fun onDestroy() {
        endPlaytimeSession()
        if (::web.isInitialized) {
            web.stopLoading()
            (web.parent as? ViewGroup)?.removeView(web)
            web.destroy()
        }
        super.onDestroy()
    }

    private fun startPlaytimeSessionIfReady() {
        if (!foreground || !playtimePageReady || playtimeSessionStartedAt != 0L) return
        if (playtimeStore == null || playtimeGameId.isNullOrBlank()) return
        playtimeSessionStartedAt = SystemClock.elapsedRealtime()
        playtimeHandler.removeCallbacks(playtimeCheckpoint)
        playtimeHandler.postDelayed(playtimeCheckpoint, PLAYTIME_CHECKPOINT_MS)
    }

    /** Flush the current foreground session; resetTimer=true keeps it running for the next checkpoint. */
    private fun flushPlaytimeSession(resetTimer: Boolean) {
        val started = playtimeSessionStartedAt
        if (started == 0L) return
        val now = SystemClock.elapsedRealtime()
        val elapsed = (now - started).coerceAtLeast(0L)
        if (elapsed > 0L) {
            playtimeStore?.add(playtimeGameId.orEmpty(), elapsed)
        }
        playtimeSessionStartedAt = if (resetTimer) now else 0L
    }

    private fun endPlaytimeSession() {
        playtimeHandler.removeCallbacks(playtimeCheckpoint)
        flushPlaytimeSession(resetTimer = false)
    }

    /**
     * Flash 保持既有调用方式；声明 host-pause-v1 的 web-js 包使用同一函数名，
     * 但返回 true 确认已应用。未声明的普通 Web 包不调用新契约。
     */
    private fun updateGamePlayback() {
        if (!::web.isInitialized || isDestroyed) return
        val suspend = isGameSuspended(foreground, paused, isFinishing || isDestroyed)
        if (isFlash) {
            web.evaluateJavascript("window.__childhoodSetPaused && window.__childhoodSetPaused($suspend)", null)
            return
        }
        // 页面脚本尚未加载完成时由 onPageFinished 按当时的实际状态补同步，不能把“未就绪”误报为拒绝。
        if (!webLifecycle || !webLifecycleReady) return
        web.evaluateJavascript(webHostPauseScript(suspend)) { rawValue ->
            if (isDestroyed || webHostPauseAccepted(rawValue)) return@evaluateJavascript
            android.util.Log.w(
                "GameHost",
                "web host lifecycle was not acknowledged: ${webHostPauseResult(rawValue) ?: "invalid"} (suspend=$suspend)"
            )
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (paused) {
            super.onBackPressed()
            return
        }
        showPauseMenu()
    }

    private fun showPauseMenu() {
        pauseGame()
        showThemedDialog(
            title = tr("游戏已暂停"),
            message = tr("启动器暂停菜单"),
            // 横竖屏统一为「继续游戏 → 重新开始 → 退出游戏」的竖排按钮，
            // 主按钮在最上方并突出显示；两者都居中并限制最大宽度为 360dp。
            compact = true,
            positive = tr("继续游戏"),
            negative = tr("退出游戏"),
            neutral = tr("重新开始"),
            onPositive = {
                paused = false
                pauseGeneration++
                web.onResume()
                updateGamePlayback()
            },
            onNegative = {
                paused = false
                pauseGeneration++
                persistStorage { finish() }
            },
            onNeutral = {
                paused = false
                pauseGeneration++
                web.onResume()
                webLifecycleReady = false
                web.loadUrl(gameUrl)
            },
            onDismiss = {
                if (paused) {
                    paused = false
                    pauseGeneration++
                    web.onResume()
                    updateGamePlayback()
                }
            }
        )
    }

    /** 先导出 localStorage 存档，再暂停 WebView，避免存档写入和 onPause 竞争。 */
    private fun pauseGame() {
        paused = true
        val generation = ++pauseGeneration
        updateGamePlayback()
        persistStorage {
            if (paused && generation == pauseGeneration) web.onPause()
        }
    }

    /** 把 Ruffle 的 localStorage（SharedObject）写到 saves/<gameId>/storage.json。 */
    private fun persistStorage(after: (() -> Unit)? = null) {
        if (!::web.isInitialized || !isFlash) {
            after?.invoke()
            return
        }
        web.evaluateJavascript(
            "(function(){try{return window.__childhoodSave?window.__childhoodSave():null}catch(e){return null}})()"
        ) { value ->
            val raw = runCatching {
                if (value.isNullOrBlank() || value == "null") null
                else JSONTokener(value).nextValue() as? String
            }.getOrNull()
            if (!raw.isNullOrBlank()) {
                runCatching { SaveBackup.writeAtomically(File(saveDir, "storage.json"), raw) }
            }
            after?.invoke()
        }
    }

    private fun goFullscreen() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
    }
}

/** 读取 assets/ruffle 下的文件，显式给出 wasm/js 的 MIME。 */
private class AssetMimeHandler(private val context: Context) : WebViewAssetLoader.PathHandler {
    override fun handle(path: String): WebResourceResponse? {
        val name = path.trimStart('/')
        return try {
            WebResourceResponse(mimeOf(name), null, context.assets.open("ruffle/$name"))
        } catch (e: IOException) {
            null
        }
    }
}

/** 只允许读取当前游戏目录内的文件，拒绝路径穿越。 */
private class GameFileHandler(private val root: File) : WebViewAssetLoader.PathHandler {
    override fun handle(path: String): WebResourceResponse? {
        val file = File(root, path.trimStart('/'))
        val rootPath = root.canonicalPath + File.separator
        if (!file.canonicalPath.startsWith(rootPath) || !file.isFile) return null
        return WebResourceResponse(mimeOf(file.name), null, file.inputStream())
    }
}

/** 只暴露 storage.json；没有存档时返回空对象，避免首启 404。 */
private class SaveFileHandler(private val dir: File) : WebViewAssetLoader.PathHandler {
    override fun handle(path: String): WebResourceResponse? {
        if (path.trimStart('/') != "storage.json") return null
        val file = File(dir, "storage.json")
        val bytes = if (file.isFile) file.readBytes() else "{}".toByteArray()
        return WebResourceResponse("application/json", "UTF-8", ByteArrayInputStream(bytes))
    }
}

private fun mimeOf(name: String): String = when (name.substringAfterLast('.', "").lowercase()) {
    "html" -> "text/html"
    "js" -> "text/javascript"
    "wasm" -> "application/wasm"
    "swf" -> "application/x-shockwave-flash"
    "css" -> "text/css"
    "json" -> "application/json"
    "png" -> "image/png"
    "webp" -> "image/webp"
    "woff" -> "font/woff"
    "woff2" -> "font/woff2"
    "ttf" -> "font/ttf"
    "jpg", "jpeg" -> "image/jpeg"
    "gif" -> "image/gif"
    "svg" -> "image/svg+xml"
    "mp3" -> "audio/mpeg"
    "wav" -> "audio/wav"
    "ogg" -> "audio/ogg"
    else -> "application/octet-stream"
}
