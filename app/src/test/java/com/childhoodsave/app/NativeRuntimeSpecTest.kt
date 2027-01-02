package com.childhoodsave.app

import android.content.pm.ActivityInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** Contract tests for the trusted table that describes embedded native runtimes. */
class NativeRuntimeSpecTest {
    private fun spec(id: String): NativeRuntimeSpec =
        NativeRuntimeRegistry.find(id) ?: error("missing native runtime $id")

    private fun tempDir(): File = Files.createTempDirectory("native-runtime-spec").toFile()

    private fun touch(root: File, relative: String) {
        val file = File(root, relative)
        file.parentFile?.mkdirs()
        file.writeBytes(byteArrayOf(1))
    }

    @Test
    fun `native runtime ids remain stable and have distinct process entrypoints`() {
        val specs = NativeRuntimeRegistry.specs
        assertEquals("native runtime IDs must be unique", specs.size, specs.map { it.id }.toSet().size)
        assertTrue(
            NativeRuntimeRegistry.ids.containsAll(
                setOf("native-roadrash-v1", "native-bounce-v1")
            )
        )
        assertTrue(GameRuntimes.supported.containsAll(
            setOf("web-js", "flash-ruffle", "native-roadrash-v1", "native-bounce-v1")
        ))
        assertEquals("each native runtime keeps its own Activity entry",
            specs.size, specs.map { it.activity }.toSet().size)
    }

    @Test
    fun `published native entry paths and launch contracts are preserved`() {
        val roadRash = spec("native-roadrash-v1")
        val bounce = spec("native-bounce-v1")
        assertEquals("game/ROADRASH/ROADRASH.EXE", roadRash.entry)
        assertEquals("game/data/levels/J2MElvl.001", bounce.entry)
        assertTrue(roadRash.acceptsEntry("game/ROADRASH/ROADRASH.EXE"))
        assertTrue(bounce.acceptsEntry("game/data/levels/J2MElvl.001"))
        assertFalse(roadRash.acceptsEntry("game/ROADRASH/RASH.EXE"))
        assertFalse(bounce.acceptsEntry("game/data/levels/Bounce.jar"))

        val gameDir = tempDir()
        val saveDir = tempDir()
        assertEquals(
            listOf(
                "--home", saveDir.absolutePath,
                "--data", File(gameDir, "game/data").absolutePath,
            ),
            bounce.launchArguments(gameDir, saveDir),
        )
        assertEquals(
            listOf(
                "--assets", File(gameDir, "game/ROADRASH").absolutePath,
                "--ui-art", File(gameDir, "game/road-rash-buttons").absolutePath,
                "--pref-dir", saveDir.absolutePath,
            ),
            roadRash.launchArguments(gameDir, saveDir),
        )
    }

    @Test
    fun `installed layouts required by the published packages still validate`() {
        val bounce = spec("native-bounce-v1")
        val bounceRoot = tempDir()
        touch(bounceRoot, "game/data/levels/J2MElvl.001")
        bounce.validate(bounceRoot)
        assertThrows(IllegalArgumentException::class.java) {
            bounce.validate(tempDir())
        }

        val roadRash = spec("native-roadrash-v1")
        val roadRoot = tempDir()
        touch(roadRoot, "game/ROADRASH/ROADRASH.EXE")
        touch(roadRoot, "game/road-rash-buttons/esc/esc.png")
        roadRash.validate(roadRoot)

        val withoutArt = tempDir()
        touch(withoutArt, "game/ROADRASH/ROADRASH.EXE")
        assertThrows(IllegalArgumentException::class.java) {
            roadRash.validate(withoutArt)
        }
    }

    @Test
    fun `native orientation preserves the existing runtime behavior`() {
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            nativeOrientationFor("portrait"),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
            nativeOrientationFor("landscape"),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE,
            nativeOrientationFor("sensorLandscape"),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
            nativeOrientationFor("any"),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
            nativeOrientationFor(null),
        )
    }
}
