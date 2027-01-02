package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Saved sub-page routes must survive both the sealed-page change and older enum names. */
class SubPageRouteTest {
    private val fixedPages = listOf(
        SubPage.ABOUT,
        SubPage.PRIVACY,
        SubPage.LICENSE,
        SubPage.HELP,
        SubPage.GPL3,
        SubPage.APACHE2,
        SubPage.RUFFLE_MIT,
        SubPage.THIRD_PARTY,
        SubPage.RuntimeLicenses,
    )

    @Test
    fun `current route keys round trip through saved state`() {
        for (page in fixedPages) {
            assertEquals(page, SubPage.fromRouteKey(page.routeKey))
        }
    }

    @Test
    fun `runtime licence routes preserve the runtime id`() {
        for (spec in NativeRuntimeRegistry.specs) {
            val page = SubPage.RuntimeLicense(spec.id)
            assertEquals("runtime-license:${spec.id}", page.routeKey)
            assertEquals(page, SubPage.fromRouteKey(page.routeKey))
        }
    }

    @Test
    fun `all generated page routes are unique`() {
        val pages = fixedPages + NativeRuntimeRegistry.specs.map { SubPage.RuntimeLicense(it.id) }
        assertEquals(
            "sub-page route keys must be unique",
            pages.size,
            pages.map { it.routeKey }.toSet().size
        )
    }

    @Test
    fun `enum names saved by earlier launchers restore the current pages`() {
        val legacyRoutes = mapOf(
            "ABOUT" to SubPage.ABOUT,
            "PRIVACY" to SubPage.PRIVACY,
            "LICENSE" to SubPage.LICENSE,
            "HELP" to SubPage.HELP,
            "GPL3" to SubPage.GPL3,
            "APACHE2" to SubPage.APACHE2,
            "RUFFLE_MIT" to SubPage.RUFFLE_MIT,
            "THIRD_PARTY" to SubPage.THIRD_PARTY,
            "ROADRASH_RUNTIME_LICENSES" to SubPage.RuntimeLicense(GameRuntimes.NATIVE_ROADRASH_V1),
            "BOUNCE_RUNTIME_LICENSES" to SubPage.RuntimeLicense(GameRuntimes.NATIVE_BOUNCE_V1),
        )
        for ((saved, expected) in legacyRoutes) {
            assertEquals("legacy route $saved", expected, SubPage.fromRouteKey(saved))
        }
    }

    @Test
    fun `missing or malformed routes are ignored`() {
        assertNull(SubPage.fromRouteKey(null))
        assertNull(SubPage.fromRouteKey(""))
        assertNull(SubPage.fromRouteKey("not-a-page"))
        assertNull(SubPage.fromRouteKey("runtime-license:"))
        assertNull(SubPage.fromRouteKey("runtime-license:   "))
    }

    @Test
    fun `unknown runtime ids remain parseable for the missing-licence fallback`() {
        val page = SubPage.fromRouteKey("runtime-license:future-runtime")
        assertEquals(SubPage.RuntimeLicense("future-runtime"), page)
    }
}
