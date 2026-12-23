package com.childhoodsave.app

import com.childhoodsave.app.theme.Themes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePaletteTest {
    private fun luminance(color: Int): Double {
        fun channel(value: Int): Double {
            val c = value / 255.0
            return if (c <= 0.04045) c / 12.92 else Math.pow((c + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel((color shr 16) and 255) +
            0.7152 * channel((color shr 8) and 255) +
            0.0722 * channel(color and 255)
    }

    private fun contrast(a: Int, b: Int): Double {
        val la = luminance(a)
        val lb = luminance(b)
        return (maxOf(la, lb) + 0.05) / (minOf(la, lb) + 0.05)
    }

    @Test
    fun allFiveThemesProvideReadableIconButtonColours() {
        assertEquals(listOf("warm", "sage", "blue", "mauve", "graphite"), Themes.ALL.map { it.id })
        for (theme in Themes.ALL) {
            assertNotEquals("danger must not reuse primary: ${theme.id}", theme.primary, theme.danger)
            assertTrue("primary icon contrast ${theme.id}: ${contrast(theme.primary, theme.onPrimary)}",
                contrast(theme.primary, theme.onPrimary) >= 4.5)
            assertTrue("download icon contrast ${theme.id}",
                contrast(theme.primary, theme.chip) >= 3.0)
            assertTrue("cancel icon contrast ${theme.id}",
                contrast(theme.textSecondary, theme.chip) >= 3.0)
            assertTrue("uninstall icon contrast ${theme.id}",
                contrast(theme.danger, theme.dangerContainer) >= 3.0)
        }
    }
}
