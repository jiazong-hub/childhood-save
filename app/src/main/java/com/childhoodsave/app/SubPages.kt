package com.childhoodsave.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView

/** 设置之外、仍在启动器内部展示的说明页面。 */
sealed class SubPage {
    abstract val routeKey: String

    object ABOUT : SubPage() { override val routeKey = "about" }
    object PRIVACY : SubPage() { override val routeKey = "privacy" }
    object LICENSE : SubPage() { override val routeKey = "license" }
    object HELP : SubPage() { override val routeKey = "help" }
    object GPL3 : SubPage() { override val routeKey = "gpl3" }
    object APACHE2 : SubPage() { override val routeKey = "apache2" }
    object RUFFLE_MIT : SubPage() { override val routeKey = "ruffle-mit" }
    object THIRD_PARTY : SubPage() { override val routeKey = "third-party" }

    /** Index of licence texts supplied by embedded native runtimes. */
    object RuntimeLicenses : SubPage() { override val routeKey = "runtime-licenses" }

    /** Full licence text for one embedded native runtime. */
    data class RuntimeLicense(val runtimeId: String) : SubPage() {
        override val routeKey: String get() = "$RUNTIME_LICENSE_PREFIX$runtimeId"
    }

    companion object {
        /** Restore current route keys and enum names saved by earlier launchers. */
        fun fromRouteKey(routeKey: String?): SubPage? = when (routeKey) {
            "about", "ABOUT" -> ABOUT
            "privacy", "PRIVACY" -> PRIVACY
            "license", "LICENSE" -> LICENSE
            "help", "HELP" -> HELP
            "gpl3", "GPL3" -> GPL3
            "apache2", "APACHE2" -> APACHE2
            "ruffle-mit", "RUFFLE_MIT" -> RUFFLE_MIT
            "third-party", "THIRD_PARTY" -> THIRD_PARTY
            "runtime-licenses" -> RuntimeLicenses
            "ROADRASH_RUNTIME_LICENSES" ->
                RuntimeLicense(GameRuntimes.NATIVE_ROADRASH_V1)
            "BOUNCE_RUNTIME_LICENSES" ->
                RuntimeLicense(GameRuntimes.NATIVE_BOUNCE_V1)
            else -> {
                if (routeKey != null && routeKey.startsWith(RUNTIME_LICENSE_PREFIX)) {
                    val runtimeId = routeKey.removePrefix(RUNTIME_LICENSE_PREFIX)
                    if (runtimeId.isNotBlank()) RuntimeLicense(runtimeId) else null
                } else {
                    null
                }
            }
        }
    }
}

private const val RUNTIME_LICENSE_PREFIX = "runtime-license:"

internal fun MainActivity.openSubPage(page: SubPage) {
    rememberTabScroll()
    val current = subPage
    if (current != null && current != page) subPageHistory.add(current)
    subPage = page
    renderSubPage(back = false)
}

internal fun MainActivity.goBackSubPage() {
    if (subPageHistory.isNotEmpty()) {
        subPage = subPageHistory.removeAt(subPageHistory.lastIndex)
        renderSubPage(back = true)
    } else {
        setTab(currentTab)
    }
}

private fun MainActivity.renderSubPage(back: Boolean) {
    val page = subPage ?: return
    val view = when (page) {
        SubPage.ABOUT -> aboutPageView()
        SubPage.PRIVACY -> privacyPageView()
        SubPage.LICENSE -> licensePageView()
        SubPage.HELP -> helpPageView()
        SubPage.GPL3 -> documentPageView("GNU GPL v3.0", "legal/GPL-3.0.txt")
        SubPage.APACHE2 -> documentPageView("Apache License 2.0", "legal/APACHE-2.0.txt")
        SubPage.RUFFLE_MIT -> documentPageView("Ruffle MIT License", "legal/RUFFLE-MIT.txt")
        SubPage.RuntimeLicenses -> runtimeLicensesPageView()
        is SubPage.RuntimeLicense -> runtimeLicensePageView(page.runtimeId)
        SubPage.THIRD_PARTY -> documentPageView(tr("第三方组件说明"), "legal/THIRD_PARTY.md")
    }
    content.removeAllViews()
    content.addView(view, FrameLayout.LayoutParams(MATCH, MATCH))
    view.animatePageIn(forward = !back)
}

private fun MainActivity.subPageScaffold(title: String, build: (LinearLayout) -> Unit): View {
    val (scroll, col) = page()
    val top = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    val back = backButton { goBackSubPage() }
    top.addView(back, LinearLayout.LayoutParams(dp(48f), dp(48f)).apply { rightMargin = dp(4f) })
    top.addView(tv(title, 22f, Palette.TEXT, true), LinearLayout.LayoutParams(0, WRAP, 1f))
    add(col, top, 0f, 14f)
    build(col)
    return scroll
}

private fun MainActivity.aboutPageView(): View = subPageScaffold(tr("关于")) { col ->
    val info = packageManager.getPackageInfo(packageName, 0)
    val version = info.versionName.orEmpty()
    val code = info.longVersionCode

    val logo = ImageView(this).apply {
        setImageResource(R.drawable.logo)
        scaleType = ImageView.ScaleType.FIT_CENTER
    }
    col.addView(
        logo,
        LinearLayout.LayoutParams(dp(92f), dp(92f)).apply { gravity = Gravity.CENTER_HORIZONTAL }
    )
    add(col, tv(tr("童年存档"), 28f, Palette.TEXT, true).apply { gravity = Gravity.CENTER }, 12f, 0f)
    add(
        col,
        tv("CHILDHOOD SAVE", 12f, Palette.TEXT2).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.16f
        },
        4f, 0f
    )
    add(col, tv(tr("童年已存档，快乐可继续。"), 13f, Palette.TEXT2).apply { gravity = Gravity.CENTER }, 10f, 0f)

    val pill = tv(trf("版本 {0} · build {1}", version, code), 12f, Palette.PRIMARY, true).apply {
        gravity = Gravity.CENTER
        background = rounded(Palette.CHIP, 20f)
        setPadding(dp(14f), dp(6f), dp(14f), dp(6f))
    }
    val pillRow = LinearLayout(this).apply { gravity = Gravity.CENTER_HORIZONTAL }
    pillRow.addView(pill)
    add(col, pillRow, 12f, 0f)

    val intentCard = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(18f), dp(18f), dp(18f), dp(18f))
        background = rounded(Palette.CARD, 18f)
    }
    intentCard.addView(tv(LegalContent.ABOUT_INTENT_TITLE, 23f, Palette.TEXT, true))
    intentCard.addView(
        tv(LegalContent.ABOUT_INTENT, 14f, Palette.TEXT2).apply {
            setPadding(0, dp(8f), 0, 0)
            setLineSpacing(0f, 1.45f)
        }
    )
    add(col, intentCard, 20f, 0f)

    val infoCard = aboutCard()
    addAboutRow(infoCard, tr("开发者"), LegalContent.DEVELOPER)
    addAboutDivider(infoCard)
    addAboutRow(infoCard, tr("联系邮箱"), LegalContent.CONTACT_EMAIL) { openEmail() }
    if (BuildConfig.SOURCE_URL.isNotBlank()) {
        addAboutDivider(infoCard)
        addAboutRow(infoCard, tr("源代码"), BuildConfig.SOURCE_URL) { openExternalUrl(BuildConfig.SOURCE_URL) }
    }
    add(col, infoCard, 16f, 0f)

    val legalCard = aboutCard()
    addAboutRow(legalCard, tr("隐私政策"), tr("查看")) { openSubPage(SubPage.PRIVACY) }
    addAboutDivider(legalCard)
    addAboutRow(legalCard, tr("版权与开源许可"), tr("查看")) { openSubPage(SubPage.LICENSE) }
    add(col, legalCard, 12f, 0f)

    add(
        col,
        tv(LegalContent.ABOUT_FOOTER, 11.5f, Palette.TEXT2).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            setLineSpacing(0f, 1.35f)
        },
        22f, 26f
    )
}

private fun MainActivity.aboutCard(): LinearLayout = LinearLayout(this).apply {
    orientation = LinearLayout.VERTICAL
    setPadding(dp(18f), dp(6f), dp(18f), dp(6f))
    background = rounded(Palette.CARD, 16f)
}

private fun MainActivity.addAboutDivider(card: LinearLayout) {
    card.addView(divider(), LinearLayout.LayoutParams(MATCH, dp(1f)))
}

private fun MainActivity.addAboutRow(
    card: LinearLayout,
    label: String,
    value: String,
    onClick: (() -> Unit)? = null
) {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(2f), dp(11f), dp(2f), dp(11f))
        minimumHeight = dp(56f)
        if (onClick != null) {
            background = rippleBackground(Color.TRANSPARENT, 12f, null, withAlpha(Palette.TEXT, 0x1F))
            isClickable = true
            setOnClickListener { onClick() }
        }
    }
    row.addView(tv(label, 12f, Palette.TEXT2))
    row.addView(
        tv(
            if (onClick != null) "$value  ›" else value,
            15f,
            if (onClick != null) Palette.PRIMARY else Palette.TEXT,
            onClick != null
        ).apply {
            setPadding(0, dp(3f), 0, 0)
            setLineSpacing(0f, 1.25f)
        }
    )
    card.addView(row, LinearLayout.LayoutParams(MATCH, WRAP))
}

private fun MainActivity.privacyPageView(): View = subPageScaffold(tr("隐私政策")) { col ->
    add(
        col,
        tv(
            trf("生效日期：{0} · 版本 {1}", LegalContent.EFFECTIVE_DATE, LegalContent.PRIVACY_VERSION),
            12f,
            Palette.TEXT2
        ),
        0f, 4f
    )
    add(
        col,
        tv(LegalContent.PRIVACY_INTRO, 14f, Palette.TEXT).apply { setLineSpacing(0f, 1.45f) },
        10f, 2f
    )
    addInfoSections(col, LegalContent.PRIVACY_SECTIONS)
}

private fun MainActivity.licensePageView(): View = subPageScaffold(tr("版权与开源许可")) { col ->
    add(
        col,
        tv(tr("GNU General Public License v3.0 · Copyright © 2026 童年的你"), 12f, Palette.TEXT2),
        0f, 4f
    )
    addInfoSections(col, LegalContent.COPYRIGHT_SECTIONS)
    add(col, tv(tr("许可证与第三方文本"), 17f, Palette.TEXT, true), 22f, 4f)
    add(
        col,
        actionButton(tr("GNU GPL v3.0 许可证全文"), filled = false) { openSubPage(SubPage.GPL3) },
        8f, 0f
    )
    add(
        col,
        actionButton(tr("Apache License 2.0 全文"), filled = false) { openSubPage(SubPage.APACHE2) },
        8f, 0f
    )
    add(
        col,
        actionButton(tr("Ruffle MIT License 全文"), filled = false) { openSubPage(SubPage.RUFFLE_MIT) },
        8f, 0f
    )
    add(
        col,
        actionButton(tr("内嵌原生运行时许可"), filled = false) {
            openSubPage(SubPage.RuntimeLicenses)
        },
        8f, 0f
    )
    add(
        col,
        actionButton(tr("第三方组件说明"), filled = false) { openSubPage(SubPage.THIRD_PARTY) },
        8f, 22f
    )
}

private fun MainActivity.helpPageView(): View = subPageScaffold(tr("导入与离线游玩")) { col ->
    addInfoSections(col, LegalContent.HELP_SECTIONS)
}

private fun MainActivity.runtimeLicensesPageView(): View =
    subPageScaffold(tr("内嵌原生运行时许可")) { col ->
        NativeRuntimeRegistry.specs.forEach { spec ->
            val license = spec.license ?: return@forEach
            add(
                col,
                actionButton(tr(license.titleKey), filled = false) {
                    openSubPage(SubPage.RuntimeLicense(spec.id))
                },
                8f, 0f
            )
        }
    }

private fun MainActivity.runtimeLicensePageView(runtimeId: String): View {
    val license = NativeRuntimeRegistry.find(runtimeId)?.license
        ?: return subPageScaffold(tr("内嵌原生运行时许可")) { col ->
            add(col, tv(tr("未找到该运行时的许可信息。"), 14f, Palette.TEXT2), 4f, 16f)
        }
    return documentPageView(tr(license.titleKey), license.asset)
}

private fun MainActivity.documentPageView(title: String, asset: String): View =
    subPageScaffold(title) { col ->
        val text = runCatching {
            assets.open(asset).bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrElse { trf("无法加载文本。\n{0}", friendlyErrorMessage(it)) }
        add(
            col,
            tv(text, 12f, Palette.TEXT2).apply {
                setLineSpacing(0f, 1.3f)
                setTextIsSelectable(true)
            },
            4f, 24f
        )
    }

private fun MainActivity.addInfoSections(col: LinearLayout, sections: List<InfoSection>) {
    for (section in sections) {
        add(col, tv(section.heading, 16f, Palette.TEXT, true), 18f, 0f)
        add(
            col,
            tv(section.body, 14f, Palette.TEXT2).apply {
                setLineSpacing(0f, 1.45f)
                setTextIsSelectable(true)
            },
            6f, 0f
        )
    }
}

private fun MainActivity.openEmail() {
    try {
        startActivity(
            Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${LegalContent.CONTACT_EMAIL}"))
        )
    } catch (_: ActivityNotFoundException) {
        showThemedDialog(tr("联系开发者"), trf("请发送邮件至 {0}", LegalContent.CONTACT_EMAIL))
    } catch (_: SecurityException) {
        showThemedDialog(tr("联系开发者"), trf("请发送邮件至 {0}", LegalContent.CONTACT_EMAIL))
    }
}

internal fun MainActivity.openExternalUrl(url: String) {
    try {
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: ActivityNotFoundException) {
        showThemedDialog(tr("无法打开链接"), url)
    }
}
