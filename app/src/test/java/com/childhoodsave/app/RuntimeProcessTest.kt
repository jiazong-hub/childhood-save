package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

/** Guards the host boundary: native runtimes must not share the launcher's process. */
class RuntimeProcessTest {
    @Test
    fun roadRashRunsInItsOwnUnexportedProcess() {
        val roadRash = element(".RoadRashGameActivity", "activity")
        assertEquals(":runtime_roadrash", roadRash.androidAttribute("process"))
        assertEquals("false", roadRash.androidAttribute("exported"))
    }

    @Test
    fun bounceRunsInItsOwnUnexportedPortraitProcess() {
        val bounce = element(".BounceGameActivity", "activity")
        assertEquals(":runtime_bounce", bounce.androidAttribute("process"))
        assertEquals("false", bounce.androidAttribute("exported"))
        assertEquals("portrait", bounce.androidAttribute("screenOrientation"))
    }

    @Test
    fun launcherAndWebGamesStayInTheMainProcess() {
        assertNull(element(".MainActivity", "activity").androidAttribute("process"))
        assertNull(element(".GameActivity", "activity").androidAttribute("process"))
        assertEquals("true", element(".MainActivity", "activity").androidAttribute("exported"))
    }

    @Test
    fun playtimeProviderIsPrivateToTheApp() {
        val provider = element(".PlaytimeProvider", "provider")
        assertEquals("\${applicationId}.playtime", provider.androidAttribute("authorities"))
        assertEquals("false", provider.androidAttribute("exported"))
        assertNull(provider.androidAttribute("process"))
    }

    private fun element(name: String, tag: String): Element {
        val nodes = manifest().getElementsByTagName(tag)
        for (i in 0 until nodes.length) {
            val element = nodes.item(i) as Element
            if (element.androidAttribute("name") == name) return element
        }
        error("No <$tag> with name $name in AndroidManifest.xml")
    }

    private fun manifest(): Element {
        val file = locateFile("src/main/AndroidManifest.xml")
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        return factory.newDocumentBuilder().parse(file).documentElement
    }

    private fun Element.androidAttribute(name: String): String? =
        getAttributeNS(ANDROID_NS, name).ifBlank { null }

    private fun locateFile(relative: String): File {
        var dir = File(System.getProperty("user.dir")!!).absoluteFile
        while (true) {
            for (candidate in listOf(File(dir, relative), File(dir, "app/$relative"))) {
                if (candidate.isFile) return candidate
            }
            dir = dir.parentFile ?: error("cannot locate $relative")
        }
    }

    private companion object {
        const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
    }
}
