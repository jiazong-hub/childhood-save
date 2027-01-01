package com.childhoodsave.app

import android.animation.ValueAnimator
import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import android.content.res.ColorStateList
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import android.os.Build
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.widget.CheckBox
import com.childhoodsave.app.theme.ThemeManager
import com.childhoodsave.app.theme.ThemePalette
import java.io.File
import java.util.concurrent.CancellationException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

// Top-level page headings: shared line-box heights for CJK and Latin fallback metrics.
private const val HEADER_TITLE_MIN_HEIGHT_SP = 43f
private const val HEADER_SUBTITLE_MIN_HEIGHT_SP = 23f

class MainActivity : Activity() {

    internal lateinit var content: FrameLayout
    private lateinit var navBar: LinearLayout
    private val navIconViews = ArrayList<ImageView>()
    private val navLabels = ArrayList<TextView>()
    private val navItemViews = ArrayList<LinearLayout>()
    private var navSettingsBadge: View? = null
    private val navOff = intArrayOf(
        R.drawable.ic_nav_library_filled,
        R.drawable.ic_nav_games,
        R.drawable.ic_nav_favorites,
        R.drawable.ic_nav_settings
    )
    private val navOn = intArrayOf(
        R.drawable.ic_nav_library_filled,
        R.drawable.ic_nav_games_filled,
        R.drawable.ic_nav_favorites_filled,
        R.drawable.ic_nav_settings_filled
    )

    internal var currentTab = 0
    internal var currentDetail: GameInfo? = null
    internal var subPage: SubPage? = null
    internal val subPageHistory = ArrayList<SubPage>()
    private var installing = false
    private var lastImportUri: Uri? = null
    private var preparingBackup = false
    private var pendingBackup: ByteArray? = null
    private var pendingUpdate: File? = null
    private var pendingBounceGameId: String? = null
    private val taskDialogs = LinkedHashSet<TaskProgressDialog>()
    private val tabScrollOffsets = IntArray(4)
    private var refreshingCatalog = false
    internal var libraryQuery = ""
    internal var libraryPlatform = ""
    internal var myGamesSelecting = false
    internal val myGamesSelected = LinkedHashSet<String>()
    internal var myGamesPlaytimeTotalView: TextView? = null
    internal var myGamesStorageValueView: TextView? = null
    internal val myGamesPlaytimeRowViews = HashMap<String, TextView>()
    internal var myGamesSelectionHeaderView: TextView? = null
    internal var myGamesSelectionBarCountView: TextView? = null
    internal var myGamesSelectAllView: CheckBox? = null
    internal val myGamesSelectionRows = HashMap<String, LinearLayout>()
    internal val myGamesSelectionChecks = HashMap<String, CheckBox>()
    internal var openInstalledSwipeRow: SwipeRevealRow? = null
    private var usingNavRail = false

    internal lateinit var catalog: List<GameInfo>
    internal lateinit var installer: GameInstaller
    internal lateinit var prefs: SharedPreferences
    internal lateinit var playtimeStore: PlaytimeStore


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        LanguageManager.apply(this)
        ThemeManager.init(this)
        // The launcher is portrait-only on phones. Games keep their own orientation
        // declarations in GameActivity. Tablet-size devices may use both orientations.
        requestedOrientation = if (launcherUsesRail(resources.configuration.smallestScreenWidthDp)) {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        installer = GameInstaller(this)
        catalog = Catalog.load(this, installer)
        refreshGameUpdateState()
        prefs = getSharedPreferences("childhood_save", MODE_PRIVATE)
        playtimeStore = PlaytimeStore(applicationContext)
        // Let the themed launcher background continue behind a landscape cut-out;
        // the root inset padding still keeps every control out of the unsafe area.
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        libraryQuery = savedInstanceState?.getString("libraryQuery").orEmpty()
        libraryPlatform = savedInstanceState?.getString("libraryPlatform").orEmpty()
        pendingUpdate = savedInstanceState?.getString("pendingUpdate")
            ?.takeIf { it.matches(Regex("launcher-[A-Za-z0-9_-]+[.]apk")) }
            ?.let { File(File(cacheDir, "launcher-updates"), it) }
            ?.takeIf { it.isFile }
        if (Build.VERSION.SDK_INT >= 30) window.setDecorFitsSystemWindows(false)
        buildRoot()
        applySystemBars()
        setTab(savedInstanceState?.getInt("tab") ?: 0)
        val savedDetail = savedInstanceState?.getString("detailId")
            ?.let { id -> catalog.firstOrNull { it.id == id } }
        if (savedDetail != null) showDetail(savedDetail)
        if (currentDetail == null) {
            val savedSub = savedInstanceState?.getString("subPage")
                ?.let { name -> SubPage.entries.firstOrNull { it.name == name } }
            if (savedSub != null) {
                savedInstanceState.getStringArrayList("subPageHistory").orEmpty()
                    .forEach { name -> SubPage.entries.firstOrNull { it.name == name }?.let(subPageHistory::add) }
                openSubPage(savedSub)
            }
        }
        if (!UpdateState.coldStartChecked) {
            // 每次进程冷启动只检查一次：失败不重试；只记录状态，不自动下载或安装。
            UpdateState.coldStartChecked = true
            if (UpdateClient.isConfigured) {
                UpdateClient.checkSilently(this) { release ->
                    if (release != null) {
                        UpdateState.launcherUpdate = release
                        onLauncherUpdateStateChanged()
                    }
                }
            }
            if (OnlineCatalog.configured) refreshCatalog(manual = false)
        }
    }

    override fun onResume() {
        super.onResume()
        if (currentTab == 1 && currentDetail == null && subPage == null) {
            refreshMyGamesPlaytimeViews()
        }
    }

    override fun onDestroy() {
        taskDialogs.toList().forEach { it.dismiss() }
        taskDialogs.clear()
        super.onDestroy()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("tab", currentTab)
        outState.putString("detailId", currentDetail?.id)
        outState.putString("subPage", subPage?.name)
        outState.putStringArrayList("subPageHistory", ArrayList(subPageHistory.map { it.name }))
        outState.putString("libraryQuery", libraryQuery)
        outState.putString("libraryPlatform", libraryPlatform)
        outState.putString("pendingUpdate", pendingUpdate?.name)
    }

    private fun applySystemBars() {
        window.statusBarColor = Palette.BG
        window.navigationBarColor = Palette.BG
        if (Build.VERSION.SDK_INT >= 30) {
            val lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            window.insetsController?.setSystemBarsAppearance(
                if (ThemeManager.current.isLight) lightBars else 0, lightBars
            )
        } else {
            val lightBars = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            val flags = window.decorView.systemUiVisibility
            window.decorView.systemUiVisibility =
                if (ThemeManager.current.isLight) flags or lightBars else flags and lightBars.inv()
        }
    }

    // ---------------- 骨架 ----------------

    private fun buildRoot() {
        usingNavRail = launcherUsesRail(resources.configuration.smallestScreenWidthDp)
        val root = LinearLayout(this).apply {
            orientation = if (usingNavRail) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            setBackgroundColor(Palette.BG)
        }
        content = SwipeTabHost(this).apply {
            canSwipe = { currentDetail == null && subPage == null && !myGamesSelecting }
            onSwipe = { direction -> onTopLevelSwipe(direction) }
            onEdge = { direction -> bounceTopLevelSwipe(direction) }
        }
        val divider = View(this).apply { setBackgroundColor(Palette.DIVIDER) }
        if (usingNavRail) {
            root.addView(divider, LinearLayout.LayoutParams(dp(1f), MATCH))
            root.addView(content, LinearLayout.LayoutParams(0, MATCH, 1f))
        } else {
            root.addView(content, LinearLayout.LayoutParams(MATCH, 0, 1f))
            root.addView(divider, LinearLayout.LayoutParams(MATCH, dp(1f)))
        }

        navBar = LinearLayout(this).apply {
            orientation = if (usingNavRail) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            setBackgroundColor(Palette.BG)
            if (usingNavRail) {
                setPadding(dp(6f), dp(18f), dp(6f), dp(18f))
            } else {
                setPadding(0, dp(6f), 0, dp(10f))
            }
        }
        if (usingNavRail) {
            // Inset the rail first so its rounded/ripple backgrounds stay inside the content area.
            val rail = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                addView(navBar, LinearLayout.LayoutParams(MATCH, WRAP))
            }
            // Rail must precede the divider/content; insert at the start of the horizontal root.
            root.addView(rail, 0, LinearLayout.LayoutParams(dp(LAUNCHER_RAIL_WIDTH_DP.toFloat()), MATCH))
        } else {
            root.addView(navBar, LinearLayout.LayoutParams(MATCH, WRAP))
        }

        addNavItem(0, tr("游戏库"))
        addNavItem(1, tr("我的游戏"))
        addNavItem(2, tr("收藏"))
        addNavItem(3, tr("设置"))
        updateNavSettingsBadge()

        if (Build.VERSION.SDK_INT >= 30) {
            root.setOnApplyWindowInsetsListener { view, insets ->
                val safe = insets.getInsets(WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout())
                val keyboard = insets.getInsets(WindowInsets.Type.ime())
                // Tablets keep four contiguous items at the top. A left cutout only needs
                // a horizontal offset when its rectangle actually intersects that stack.
                val railClear = usingNavRail && !leftCutoutIntersectsTopRail(insets, safe.top)
                view.setPadding(if (railClear) 0 else safe.left, safe.top, safe.right, maxOf(safe.bottom, keyboard.bottom))
                navBar.visibility = if (insets.isVisible(WindowInsets.Type.ime())) View.GONE else View.VISIBLE
                insets
            }
        }
        setContentView(root)
        root.requestApplyInsets()
    }

    /**
     * True only for a real tablet-size left cutout that overlaps the top four items.
     * Typical tablets have no side cutout, and most hole punches sit far below this stack.
     */
    private fun leftCutoutIntersectsTopRail(insets: WindowInsets, safeTopPx: Int): Boolean {
        val cutout = insets.displayCutout ?: return false
        if (cutout.safeInsetLeft <= 0) return false
        val rects = cutout.boundingRects
        if (rects.isEmpty()) return true // Old/unknown geometry: retain conservative avoidance.
        val railStart = safeTopPx + dp(18f)
        val railEnd = railStart + dp(4 * (64f + 4f) - 4f)
        return rects.any { it.right > 0 && it.bottom > railStart && it.top < railEnd }
    }

    private fun addNavItem(index: Int, label: String) {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            isClickable = true
            minimumHeight = dp(48f)
            val highlight = android.util.TypedValue()
            theme.resolveAttribute(android.R.attr.selectableItemBackground, highlight, true)
            setBackgroundResource(highlight.resourceId)
            setOnClickListener {
                if (index != currentTab || currentDetail != null || subPage != null) setTab(index)
            }
        }
        val icon = ImageView(this).apply {
            setImageResource(navOff[index])
            scaleType = ImageView.ScaleType.FIT_CENTER
            imageTintList = ColorStateList.valueOf(
                if (index == 0) Palette.NAV_IDLE else Palette.TEXT2
            )
            contentDescription = label
        }
        val largeFont = resources.configuration.fontScale >= 1.5f
        val text = tv(label, 11f, Palette.TEXT2).apply { gravity = Gravity.CENTER }
        if (largeFont) {
            // 英文标签在 2x 字体下比中文长；限定为一列并自动缩到能放进四等分底栏的宽度。
            text.maxLines = 1
            text.setAutoSizeTextTypeUniformWithConfiguration(
                8, 11, 1, android.util.TypedValue.COMPLEX_UNIT_SP
            )
        }
        if (index == 3) {
            val iconBox = FrameLayout(this)
            iconBox.addView(icon, FrameLayout.LayoutParams(dp(24f), dp(24f)))
            val dot = View(this).apply {
                background = rounded(Palette.SUCCESS, 4f)
                visibility = View.GONE
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
            iconBox.addView(
                dot,
                FrameLayout.LayoutParams(dp(8f), dp(8f), Gravity.TOP or Gravity.END)
            )
            navSettingsBadge = dot
            col.addView(iconBox, LinearLayout.LayoutParams(dp(24f), dp(24f)))
        } else {
            col.addView(icon, LinearLayout.LayoutParams(dp(24f), dp(24f)))
        }
        col.addView(
            text,
            LinearLayout.LayoutParams(if (largeFont) MATCH else WRAP, WRAP).apply { topMargin = dp(3f) }
        )
        col.contentDescription = label
        icon.contentDescription = null
        if (usingNavRail) {
            col.minimumHeight = dp(64f)
            navBar.addView(col, LinearLayout.LayoutParams(MATCH, WRAP).apply { bottomMargin = dp(4f) })
        } else {
            navBar.addView(col, LinearLayout.LayoutParams(0, WRAP, 1f))
        }
        navIconViews.add(icon)
        navLabels.add(text)
        navItemViews.add(col)
    }

    internal fun updateNavSettingsBadge() {
        val hasUpdate = UpdateState.launcherUpdate != null
        navSettingsBadge?.visibility = if (hasUpdate) View.VISIBLE else View.GONE
        navItemViews.getOrNull(3)?.contentDescription =
            if (hasUpdate) tr("设置，有可用更新") else tr("设置")
    }

    /** 启动器更新状态变化（冷启动静默检查或手动检查）后刷新提醒。 */
    internal fun onLauncherUpdateStateChanged() {
        updateNavSettingsBadge()
        if (currentTab == 3 && subPage == null && currentDetail == null) setTab(3)
    }

    /** 数据源设置由提示框切换后，让仍然打开的设置页立即显示新选项。 */
    internal fun onDownloadSourceChanged() {
        if (currentTab == 3 && subPage == null && currentDetail == null) setTab(3)
    }

    private fun findScrollView(view: View?): ScrollView? {
        if (view is ScrollView) return view
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                findScrollView(view.getChildAt(i))?.let { return it }
            }
        }
        return null
    }

    internal fun rememberTabScroll() {
        if (currentDetail == null && subPage == null) {
            findScrollView(content.getChildAt(0))?.let {
                tabScrollOffsets[currentTab] = it.scrollY
            }
        }
    }

    private fun onTopLevelSwipe(direction: Int) {
        if (currentDetail != null || subPage != null || myGamesSelecting) return
        // An open reveal row consumes the first horizontal gesture so a second action
        // can never delete/navigate by accident. Swipe again to change tabs.
        openInstalledSwipeRow?.let { it.close(); openInstalledSwipeRow = null; return }
        val target = currentTab + direction
        if (target !in 0..3) { bounceTopLevelSwipe(direction); return }
        setTab(target, direction)
    }

    private fun bounceTopLevelSwipe(direction: Int) {
        if (!motionEnabled()) return
        val view = content.getChildAt(0) ?: return
        view.animate().cancel()
        view.animate().translationX(-direction * 10f * resources.displayMetrics.density)
            .setDuration(90).setInterpolator(android.view.animation.PathInterpolator(0.2f, 0f, 0f, 1f))
            .withEndAction {
                view.animate().translationX(0f).setDuration(140)
                    .setInterpolator(android.view.animation.PathInterpolator(0.2f, 0f, 0f, 1f)).start()
            }.start()
    }

    internal fun setTab(index: Int, slideDirection: Int = 0) {
        rememberTabScroll()
        openInstalledSwipeRow?.close(false)
        openInstalledSwipeRow = null
        if (index != 1) {
            myGamesSelecting = false
            myGamesSelected.clear()
        }
        val changingTab = index != currentTab || currentDetail != null || subPage != null
        val animationDirection = when {
            slideDirection != 0 -> slideDirection
            index > currentTab -> 1
            index < currentTab -> -1
            else -> 0
        }
        currentTab = index
        currentDetail = null
        subPage = null
        subPageHistory.clear()
        for (i in navIconViews.indices) {
            val selected = i == index
            // 游戏库：选中/未选中都用同一套实心三条，只改颜色深浅（同粗细）
            navIconViews[i].setImageResource(
                if (i == 0) navOn[0] else if (selected) navOn[i] else navOff[i]
            )
            val tint = when {
                i == 0 -> if (selected) Palette.PRIMARY else Palette.NAV_IDLE
                selected -> Palette.PRIMARY
                else -> Palette.TEXT2
            }
            navIconViews[i].imageTintList = ColorStateList.valueOf(tint)
            navLabels[i].setTextColor(if (selected) Palette.PRIMARY else Palette.TEXT2)
            navItemViews[i].isSelected = selected
        }
        val view = when (index) {
            0 -> libraryView()
            1 -> myGamesView()
            2 -> favoritesView()
            else -> settingsView()
        }
        content.getChildAt(0)?.animate()?.cancel()
        content.removeAllViews()
        content.addView(view, FrameLayout.LayoutParams(MATCH, MATCH))
        view.post { findScrollView(view)?.scrollTo(0, tabScrollOffsets[index]) }
        if (changingTab) {
            view.animateTabIn(animationDirection)
            if (motionEnabled()) {
                val icon = navIconViews[index]
                icon.scaleX = 0.88f
                icon.scaleY = 0.88f
                icon.animate().scaleX(1f).scaleY(1f).setDuration(220).start()
            }
        }
    }

    internal fun page(): Pair<ScrollView, LinearLayout> {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(Palette.BG)
        }
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val side = launcherPageSidePaddingDp(windowWidthDp(), usingNavRail)
            setPadding(dp(side), dp(18f), dp(side), dp(28f))
        }
        scroll.addView(col, FrameLayout.LayoutParams(MATCH, WRAP))
        return scroll to col
    }

    /** Actual window width, including area behind a side cut-out (config/screen metrics exclude it). */
    private fun windowWidthDp(): Int {
        val widthPx = if (Build.VERSION.SDK_INT >= 30) {
            windowManager.currentWindowMetrics.bounds.width()
        } else {
            resources.displayMetrics.widthPixels
        }
        return (widthPx / resources.displayMetrics.density).toInt()
    }

    internal fun pageSidePaddingDp(): Float =
        launcherPageSidePaddingDp(windowWidthDp(), usingNavRail)

    internal fun add(col: LinearLayout, v: View, top: Float = 0f, bottom: Float = 0f) {
        val lp = LinearLayout.LayoutParams(MATCH, WRAP)
        lp.topMargin = dp(top)
        lp.bottomMargin = dp(bottom)
        col.addView(v, lp)
    }

    internal fun addDivider(col: LinearLayout) {
        col.addView(divider(), LinearLayout.LayoutParams(MATCH, dp(1f)))
    }

    internal fun addHeader(col: LinearLayout, title: String, subtitle: String) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val texts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val titleView = tv(title, 30f, Palette.TEXT, true).apply {
            setMinHeight(android.util.TypedValue.applyDimension(
                android.util.TypedValue.COMPLEX_UNIT_SP, HEADER_TITLE_MIN_HEIGHT_SP, resources.displayMetrics
            ).toInt())
        }
        val subtitleView = tv(subtitle, 13f, Palette.TEXT2).apply {
            setPadding(0, dp(4f), 0, 0)
            setMinHeight(android.util.TypedValue.applyDimension(
                android.util.TypedValue.COMPLEX_UNIT_SP, HEADER_SUBTITLE_MIN_HEIGHT_SP, resources.displayMetrics
            ).toInt())
        }
        texts.addView(titleView)
        texts.addView(subtitleView)
        row.addView(texts, LinearLayout.LayoutParams(0, WRAP, 1f))
        val logo = ImageView(this).apply {
            setImageResource(R.drawable.logo)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }
        row.addView(logo, LinearLayout.LayoutParams(dp(52f), dp(52f)))
        add(col, row, 0f, 18f)
    }

    // ---------------- 安装 / 启动 / 卸载 ----------------

    internal fun install(game: GameInfo) {
        val download = game.download
        if (download == null) {
            pickFile()
            return
        }
        if (installing) return toast(tr("已有游戏正在安装"))
        // Before showing progress: a manual source without a mirror must ask first.
        if (handleGameSourcePreflight(download.file) { install(game) }) return
        installing = true
        val cancelled = AtomicBoolean(false)
        val phase = AtomicReference(InstallPhase.DOWNLOAD)
        val progress: TaskProgressDialog? = showTaskProgress(
            title = trf("下载 {0}", game.title),
            message = tr("正在连接下载源…"),
            indeterminate = true,
            cancelLabel = tr("取消"),
            onCancel = { cancelled.set(true) }
        )
        Thread {
            val result = runCatching {
                installer.installDownload(
                    game = game,
                    progress = { value ->
                        runOnUiThread {
                            if (!isDestroyed && phase.get() == InstallPhase.DOWNLOAD) {
                                progress?.update(trf("正在下载 {0}%", value), value)
                            }
                        }
                    },
                    onPhase = { next ->
                        val previous = phase.getAndSet(next)
                        if (previous != next) {
                            android.util.Log.i("ChildhoodInstall", "game=${game.id} phase=$next")
                        }
                        if (next != InstallPhase.DOWNLOAD && previous != next) runOnUiThread {
                            if (!isDestroyed) {
                                // 进入校验/安装后不可取消，避免切换目录中途留下半成品。
                                progress?.disableCancel()
                                progress?.update(
                                    if (next == InstallPhase.VERIFY) tr("正在校验安装包…") else tr("正在安装…"),
                                    null,
                                    announce = true
                                )
                            }
                        }
                    },
                    isCancelled = { cancelled.get() }
                )
            }
            runOnUiThread {
                installing = false
                if (progress != null) closeTaskProgress(progress)
                if (isFinishing || isDestroyed) return@runOnUiThread
                result.onSuccess {
                    catalog = Catalog.load(this, installer)
                    refreshGameUpdateState()
                    toast(trf("已安装 {0} {1}", game.title, it.version))
                    val installedGame = catalog.firstOrNull { it.id == game.id }
                    if (currentDetail?.id == game.id && installedGame != null) showDetail(installedGame)
                    else setTab(currentTab)
                    // 数据包安装/更新成功后，再静默刷新一次目录，确认线上版本与更新状态。
                    if (OnlineCatalog.configured) refreshCatalog(manual = false, rebuildUiOnSuccess = false)
                }.onFailure { error ->
                    if (error is CancellationException) {
                        toast(
                            if (installer.isInstalled(game.id)) tr("已取消下载，已安装版本保持不变")
                            else tr("已取消下载")
                        )
                    } else if (phase.get() == InstallPhase.DOWNLOAD &&
                        handleGameDownloadFailure(error, download.file) { install(game) }
                    ) {
                        // 提示框会切换数据源并重试同一安装任务。
                    } else {
                        val kept = if (installer.isInstalled(game.id)) {
                            tr("\n已安装的版本会保留，可以继续游玩。")
                        } else ""
                        val title = when {
                            phase.get() == InstallPhase.DOWNLOAD -> tr("下载失败")
                            installer.isInstalled(game.id) -> tr("更新失败")
                            else -> tr("安装失败")
                        }
                        showThemedDialog(
                            title,
                            friendlyErrorMessage(error) + kept,
                            positive = tr("重试"),
                            negative = tr("取消"),
                            onPositive = { install(game) }
                        )
                    }
                }
            }
        }.start()
    }

    /** 本地导入：读取进度可取消；校验/安装阶段不可取消；失败可重试同一个 URI。 */
    internal fun importLocal(uri: Uri) {
        if (installing) return toast(tr("已有游戏正在安装，请稍候"))
        installing = true
        lastImportUri = uri
        val cancelled = AtomicBoolean(false)
        val phase = AtomicReference(InstallPhase.READ)
        val progress = showTaskProgress(
            title = tr("导入数据包"),
            message = tr("正在读取所选文件…"),
            indeterminate = true,
            cancelLabel = tr("取消"),
            onCancel = { cancelled.set(true) }
        )
        Thread {
            val result = runCatching {
                installer.installFromUri(
                    uri = uri,
                    onProgress = { copied, total ->
                        runOnUiThread {
                            if (!isDestroyed && phase.get() == InstallPhase.READ) {
                                if (total > 0) {
                                    val percent = ((copied * 100) / total).toInt().coerceIn(0, 100)
                                    progress.update(trf("正在读取所选文件… {0}%", percent), percent)
                                } else {
                                    progress.update(trf("正在读取所选文件… {0}", formatSize(copied)), null)
                                }
                            }
                        }
                    },
                    onPhase = { next ->
                        val previous = phase.getAndSet(next)
                        if (previous != next) {
                            android.util.Log.i("ChildhoodImport", "phase=$next")
                        }
                        if ((next == InstallPhase.VERIFY || next == InstallPhase.INSTALL) &&
                            previous != next
                        ) {
                            runOnUiThread {
                                if (!isDestroyed) {
                                    // 进入校验/安装后不可取消，避免切换游戏目录中途留下半成品。
                                    progress.disableCancel()
                                    progress.update(
                                        if (next == InstallPhase.VERIFY) tr("正在校验安装包…") else tr("正在安装…"),
                                        null,
                                        announce = true
                                    )
                                }
                            }
                        }
                    },
                    isCancelled = { cancelled.get() }
                )
            }
            runOnUiThread {
                installing = false
                closeTaskProgress(progress)
                if (isFinishing || isDestroyed) return@runOnUiThread
                result.onSuccess {
                    lastImportUri = null
                    catalog = Catalog.load(this, installer)
                    refreshGameUpdateState()
                    toast(
                        if (it.reinstalled) trf("已重新导入 {0} {1}", it.gameId, it.version)
                        else trf("已导入 {0} {1}", it.gameId, it.version)
                    )
                    setTab(1)
                    if (OnlineCatalog.configured) refreshCatalog(manual = false, rebuildUiOnSuccess = false)
                }.onFailure { error ->
                    if (error is CancellationException) {
                        toast(tr("已取消导入，现有游戏未受影响"))
                    } else {
                        val kept = if (installer.installedIds().isNotEmpty()) {
                            tr("\n已安装的游戏不会受影响。")
                        } else ""
                        showThemedDialog(
                            tr("导入失败"),
                            friendlyErrorMessage(error) + kept,
                            positive = tr("重试"),
                            negative = tr("取消"),
                            onPositive = {
                                val retryUri = lastImportUri
                                if (retryUri != null) importLocal(retryUri) else pickFile()
                            }
                        )
                    }
                }
            }
        }.start()
    }

    internal fun showTaskProgress(
        title: String,
        message: String,
        indeterminate: Boolean = false,
        cancelLabel: String? = null,
        onCancel: (() -> Unit)? = null
    ): TaskProgressDialog {
        val dialog = TaskProgressDialog(this, title, message, indeterminate, cancelLabel, onCancel)
        taskDialogs.add(dialog)
        dialog.show()
        return dialog
    }

    internal fun closeTaskProgress(dialog: TaskProgressDialog) {
        taskDialogs.remove(dialog)
        dialog.dismiss()
    }

    internal fun prepareInstall(apk: File) {
        if (packageManager.canRequestPackageInstalls()) {
            UpdateClient.openInstaller(this, apk)
            return
        }
        showThemedDialog(
            tr("允许安装更新"),
            tr("Android 需要授权童年存档发起安装。返回后由系统确认安装。"),
            positive = tr("前往系统设置"), negative = tr("取消"),
            onNegative = { apk.delete() },
            onPositive = {
                pendingUpdate = apk
                try {
                    startActivityForResult(
                        Intent(android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            Uri.parse("package:$packageName")),
                        REQ_UPDATE_PERMISSION
                    )
                } catch (_: android.content.ActivityNotFoundException) {
                    pendingUpdate = null
                    apk.delete()
                    showThemedDialog(tr("缺少安装权限入口"), tr("请从 GitHub 发布页获取 APK。"))
                }
            }
        )
    }

    /** 冷启动/刷新目录后，对比已安装版本与在线目录中的下载版本，维护「可用更新」提示状态。 */
    internal fun refreshGameUpdateState() {
        val online = OnlineCatalog.cached(applicationContext).associateBy { it.id }
        val available = LinkedHashMap<String, GameInfo>()
        for (id in installer.installedIds()) {
            val installed = catalog.firstOrNull { it.id == id } ?: continue
            val listing = online[id] ?: continue
            val download = listing.download ?: continue
            if (download.versionCode > installed.versionCode) available[id] = listing
        }
        UpdateState.gameUpdates.clear()
        UpdateState.gameUpdates.putAll(available)
    }

    /** 用户主动在详情页点「检查更新」：刷新目录并给出明确结果，不自动下载安装。 */
    internal fun checkGameUpdate(id: String) {
        if (!OnlineCatalog.configured) {
            toast(tr("未配置在线目录，无法检查数据包更新"))
            return
        }
        if (refreshingCatalog) {
            toast(tr("正在刷新游戏目录"))
            return
        }
        refreshingCatalog = true
        val progress = showTaskProgress(
            title = tr("检查数据包更新"),
            message = tr("正在连接目录源…"),
            indeterminate = true
        )
        Thread {
            val result = runCatching { OnlineCatalog.refresh(applicationContext) }
            runOnUiThread {
                refreshingCatalog = false
                closeTaskProgress(progress)
                if (isFinishing || isDestroyed) return@runOnUiThread
                result.onSuccess { count ->
                    prefs.edit().putLong("catalogRefreshedAt", System.currentTimeMillis()).apply()
                    catalog = Catalog.load(this, installer)
                    refreshGameUpdateState()
                    val updated = catalog.firstOrNull { it.id == id }
                    if (updated == null) {
                        toast(tr("目录已刷新，但未找到该游戏"))
                        return@onSuccess
                    }
                    if (currentDetail?.id == id) showDetail(updated)
                    val newer = UpdateState.gameUpdates[id]
                    when {
                        newer != null -> showThemedDialog(
                            title = tr("发现新版本"),
                            message = trf("当前版本 {0}，可更新至 {1}。", updated.version, newer.version),
                            positive = tr("更新游戏"),
                            negative = tr("以后再说"),
                            onPositive = { install(updated) }
                        )
                        updated.download == null -> showThemedDialog(
                            title = tr("检查更新"),
                            message = trf(
                                "此数据包没有在线更新来源。\n当前版本 {0} 可继续离线使用。",
                                updated.version
                            )
                        )
                        else -> showThemedDialog(
                            title = tr("检查更新"),
                            message = trf("当前版本 {0} 已是最新版本。", updated.version)
                        )
                    }
                }.onFailure { error ->
                    if (!showSourceSwitchPrompt(error) { checkGameUpdate(id) }) {
                        showThemedDialog(
                            tr("检查失败"),
                            friendlyErrorMessage(error),
                            positive = tr("重试"),
                            negative = tr("取消"),
                            onPositive = { checkGameUpdate(id) }
                        )
                    }
                }
            }
        }.start()
    }

    internal fun refreshCatalog(manual: Boolean = true, rebuildUiOnSuccess: Boolean = true) {
        if (refreshingCatalog) {
            if (manual) toast(tr("正在刷新游戏目录"))
            return
        }
        refreshingCatalog = true
        val progress = if (manual) showTaskProgress(
            title = tr("刷新游戏目录"),
            message = tr("正在连接目录源…"),
            indeterminate = true
        ) else null
        Thread {
            val result = runCatching { OnlineCatalog.refresh(applicationContext) }
            runOnUiThread {
                refreshingCatalog = false
                if (progress != null) closeTaskProgress(progress)
                if (isFinishing || isDestroyed) return@runOnUiThread
                result.onSuccess { count ->
                    prefs.edit().putLong("catalogRefreshedAt", System.currentTimeMillis()).apply()
                    catalog = Catalog.load(this, installer)
                    refreshGameUpdateState()
                    if (rebuildUiOnSuccess) {
                        val detail = currentDetail
                        if (detail != null) {
                            val updated = catalog.firstOrNull { it.id == detail.id }
                            if (updated != null) showDetail(updated)
                        } else if (manual || (currentTab == 0 && currentFocus !is android.widget.EditText)) {
                            setTab(currentTab)
                        }
                    }
                    if (manual) toast(trf("目录已刷新，共 {0} 款在线条目", count))
                }.onFailure { error ->
                    if (manual) {
                        if (showSourceSwitchPrompt(error) { refreshCatalog() }) return@onFailure
                        showThemedDialog(
                            tr("刷新失败"),
                            trf("继续使用现有目录。\n{0}", friendlyErrorMessage(error)),
                            positive = tr("重试"),
                            negative = tr("取消"),
                            onPositive = { refreshCatalog() }
                        )
                    }
                }
            }
        }.start()
    }

    internal fun pickFile() {
        if (installing) return toast(tr("已有游戏正在安装，请稍候"))
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        startActivityForResult(intent, REQ_PICK)
    }

    internal fun pickSaveBackup(export: Boolean) {
        if (!export) {
            openSaveBackupPicker(export = false)
            return
        }
        if (preparingBackup) return
        preparingBackup = true
        Thread {
            val result = runCatching { SaveBackup(File(filesDir, "saves")).export() }
            runOnUiThread {
                preparingBackup = false
                if (isFinishing || isDestroyed) return@runOnUiThread
                result.onSuccess {
                    pendingBackup = it
                    openSaveBackupPicker(export = true)
                }.onFailure {
                    showThemedDialog(tr("无法备份存档"), friendlyErrorMessage(it))
                }
            }
        }.start()
    }

    private fun openSaveBackupPicker(export: Boolean) {
        val intent = Intent(if (export) Intent.ACTION_CREATE_DOCUMENT else Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = if (export) "application/json" else "*/*"
            if (export) putExtra(Intent.EXTRA_TITLE, "childhood-save-backup.json")
        }
        startActivityForResult(intent, if (export) REQ_BACKUP_EXPORT else REQ_BACKUP_IMPORT)
    }

    private fun handleSaveBackup(uri: Uri, export: Boolean) {
        val backup = SaveBackup(File(filesDir, "saves"))
        val prepared = if (export) pendingBackup else null
        if (export) pendingBackup = null
        Thread {
            val result = runCatching {
                if (export) {
                    val bytes = prepared ?: backup.export()
                    val stream = contentResolver.openOutputStream(uri, "wt") ?: error(tr("无法写入所选位置"))
                    stream.use { it.write(bytes) }
                    emptyMap()
                } else {
                    val stream = contentResolver.openInputStream(uri) ?: error(tr("无法读取备份文件"))
                    stream.use { SaveBackup.parse(it) }
                }
            }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                result.onSuccess { games ->
                    if (export) toast(tr("Flash 存档已备份"))
                    else showThemedDialog(
                        tr("恢复 Flash 存档"),
                        trf("备份包含 {0} 款游戏的存档。继续会替换这些游戏的本地存档。", games.size),
                        positive = tr("恢复"),
                        negative = tr("取消"),
                        onPositive = {
                            Thread {
                                val restored = backup.restore(games)
                                runOnUiThread {
                                    if (!isFinishing && !isDestroyed) {
                                        val details = if (restored.failed.isEmpty()) ""
                                            else trf("\n恢复失败的游戏：{0}", restored.failed.joinToString())
                                        showThemedDialog(
                                            tr("恢复结果"),
                                            trf("已恢复 {0} 款游戏的存档。{1}", restored.restored, details)
                                        )
                                    }
                                }
                            }.start()
                        }
                    )
                }.onFailure {
                    showThemedDialog(tr("存档操作失败"), friendlyErrorMessage(it))
                }
            }
        }.start()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_BOUNCE_JAR) {
            val gameId = pendingBounceGameId
            pendingBounceGameId = null
            if (resultCode == RESULT_OK && gameId != null) {
                data?.data?.let { importBounceJar(gameId, it) }
            }
            return
        }
        if (requestCode == REQ_UPDATE_PERMISSION) {
            val apk = pendingUpdate
            pendingUpdate = null
            if (apk == null || !apk.isFile) {
                toast(tr("更新文件已失效，请重新检查更新"))
                return
            }
            if (packageManager.canRequestPackageInstalls()) UpdateClient.openInstaller(this, apk)
            else {
                apk.delete()
                toast(tr("系统未授权安装"))
            }
            return
        }
        if (resultCode != RESULT_OK) {
            if (requestCode == REQ_BACKUP_EXPORT) pendingBackup = null
            return
        }
        if (requestCode == REQ_BACKUP_EXPORT || requestCode == REQ_BACKUP_IMPORT) {
            val uri = data?.data ?: return
            handleSaveBackup(uri, export = requestCode == REQ_BACKUP_EXPORT)
            return
        }
        if (requestCode == REQ_PICK) {
            val uri: Uri = data?.data ?: return
            importLocal(uri)
        }
    }

    internal fun launchGame(id: String) {
        val manifest = GameInstaller(this).manifest(id)
        val runtimeId = manifest?.optJSONObject("runtime")?.optString("id") ?: GameRuntimes.WEB_JS
        val native = NativeRuntimeRegistry.find(runtimeId)
        if (native != null && manifest != null) {
            if (runtimeId == GameRuntimes.NATIVE_BOUNCE_V1 && !BounceJar.isReady(this, id)) {
                requestBounceJar(id)
                return
            }
            try {
                native.start(this, id, manifest)
            } catch (error: Exception) {
                toast(friendlyErrorMessage(error))
            }
        } else {
            startActivity(Intent(this, GameActivity::class.java).putExtra("gameId", id))
        }
    }

    /** First play of Bounce: pick the player's own JAR, verify it and start the game. */
    private fun requestBounceJar(id: String) {
        pendingBounceGameId = id
        toast(tr("请选择自己的 Bounce.jar（Nokia 128×128，Bounce 1.9）"))
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
        }
        try {
            startActivityForResult(intent, REQ_BOUNCE_JAR)
        } catch (error: Exception) {
            pendingBounceGameId = null
            toast(friendlyErrorMessage(error))
        }
    }

    private fun importBounceJar(gameId: String, uri: Uri) {
        Thread {
            val result = runCatching { BounceJar.importFromUri(this, gameId, uri) }
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                result.onSuccess {
                    toast(tr("Bounce.jar 已导入"))
                    launchGame(gameId)
                }.onFailure { error ->
                    showThemedDialog(tr("无法导入 Bounce.jar"), friendlyErrorMessage(error))
                }
            }
        }.start()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (subPage != null) {
            goBackSubPage()
            return
        }
        if (currentDetail != null) {
            setTab(currentTab)
            return
        }
        if (myGamesSelecting) {
            exitMyGamesSelection()
            return
        }
        super.onBackPressed()
    }

    internal fun confirmUninstall(game: GameInfo) {
        showThemedDialog(
            title = trf("卸载 {0}", game.title),
            message = tr("将删除游戏包，默认保留存档与收藏。"),
            positive = tr("卸载"),
            negative = tr("取消"),
            onPositive = {
                installer.uninstall(game.id)
                catalog = Catalog.load(this, installer)
                refreshGameUpdateState()
                toast(tr("已卸载"))
                setTab(currentTab)
            }
        )
    }

    // ---------------- 收藏 / 工具 ----------------

    internal fun favoriteIds(): Set<String> = prefs.getStringSet("favorites", emptySet()) ?: emptySet()

    internal fun isFavorite(id: String): Boolean = id in favoriteIds()

    internal fun toggleFavorite(id: String) {
        val s = favoriteIds().toMutableSet()
        if (!s.add(id)) s.remove(id)
        prefs.edit().putStringSet("favorites", s).apply()
    }

    internal fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()

    companion object {
        private const val REQ_PICK = 1001
        private const val REQ_BACKUP_EXPORT = 1002
        private const val REQ_BACKUP_IMPORT = 1003
        private const val REQ_UPDATE_PERMISSION = 1004
        private const val REQ_BOUNCE_JAR = 1005
    }
}
