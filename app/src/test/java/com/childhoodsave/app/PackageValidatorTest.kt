package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

class PackageValidatorTest {

    private val manifest = """
        {
          "schemaVersion": 1,
          "gameId": "demo",
          "version": "1.0.0",
          "versionCode": 10000,
          "runtime": { "id": "web-js", "entry": "game/index.html" }
        }
    """.trimIndent()

    private fun pkg(vararg entries: Pair<String, ByteArray>): File {
        val file = File.createTempFile("pkg-", ".csgame")
        file.deleteOnExit()
        ZipOutputStream(file.outputStream()).use { zip ->
            for ((name, bytes) in entries) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(bytes)
                zip.closeEntry()
            }
        }
        return file
    }

    private fun validPackage(): File =
        pkg(
            "manifest.json" to manifest.toByteArray(),
            "game/index.html" to "<html></html>".toByteArray()
        )

    private fun validate(file: File, expected: String? = "demo"): PackageValidator.Validated =
        ZipFile(file).use { PackageValidator.validate(it, expected) }

    @Test
    fun `valid package is accepted`() {
        val v = validate(validPackage())
        assertEquals("demo", v.gameId)
        assertEquals("1.0.0", v.version)
        assertEquals("game/index.html", v.entry)
        assertEquals(1024L * 1024 * 1024, PackageValidator.MAX_UNCOMPRESSED_BYTES)
    }

    @Test
    fun `embedded native runtime accepts its data marker entry`() {
        val nativeManifest = """
            {
              "schemaVersion": 1,
              "gameId": "demo",
              "version": "1.0.0",
              "versionCode": 10000,
              "runtime": {
                "id": "native-roadrash-v1",
                "entry": "game/ROADRASH/ROADRASH.EXE"
              }
            }
        """.trimIndent()
        val file = pkg(
            "manifest.json" to nativeManifest.toByteArray(),
            "game/ROADRASH/ROADRASH.EXE" to byteArrayOf(1, 2, 3)
        )
        val v = validate(file)
        assertEquals("game/ROADRASH/ROADRASH.EXE", v.entry)

        val wrongEntry = nativeManifest.replace("ROADRASH.EXE", "ROADRASH.txt")
        val bad = pkg(
            "manifest.json" to wrongEntry.toByteArray(),
            "game/ROADRASH/ROADRASH.txt" to byteArrayOf(1)
        )
        assertThrows(IllegalArgumentException::class.java) { validate(bad) }

        val wrongPathManifest = nativeManifest.replace("game/ROADRASH/ROADRASH.EXE", "game/ROADRASH/RASH.EXE")
        val wrongPath = pkg(
            "manifest.json" to wrongPathManifest.toByteArray(),
            "game/ROADRASH/RASH.EXE" to byteArrayOf(1)
        )
        assertThrows(IllegalArgumentException::class.java) { validate(wrongPath) }
    }

    @Test
    fun `bounce runtime requires its unpacked data entry and accepts only that path`() {
        val bounceManifest = """
            {
              "schemaVersion": 1,
              "gameId": "bounce",
              "version": "1.0.0",
              "versionCode": 10000,
              "runtime": {
                "id": "native-bounce-v1",
                "entry": "game/data/levels/J2MElvl.001"
              }
            }
        """.trimIndent()
        val file = pkg(
            "manifest.json" to bounceManifest.toByteArray(),
            "game/data/levels/J2MElvl.001" to byteArrayOf(1, 2, 3)
        )
        val v = validate(file, "bounce")
        assertEquals("game/data/levels/J2MElvl.001", v.entry)

        val wrongEntry = bounceManifest.replace("J2MElvl.001", "Bounce.jar")
        val bad = pkg(
            "manifest.json" to wrongEntry.toByteArray(),
            "game/data/levels/Bounce.jar" to byteArrayOf(1)
        )
        assertThrows(IllegalArgumentException::class.java) { validate(bad, "bounce") }
    }

    @Test
    fun `native libraries are never accepted as package data`() {
        val file = pkg(
            "manifest.json" to manifest.toByteArray(),
            "game/index.html" to "<html></html>".toByteArray(),
            "game/libroadrash.so" to byteArrayOf(0x7f, 0x45, 0x4c, 0x46)
        )
        val error = assertThrows(IllegalArgumentException::class.java) { validate(file) }
        assertEquals(true, error.message!!.contains("libroadrash.so"))
    }

    @Test
    fun `unknown schema and runtime and invalid version are rejected`() {
        for (invalid in listOf(
            manifest.replace("\"schemaVersion\": 1", "\"schemaVersion\": 2"),
            manifest.replace("web-js", "unknown-runtime"),
            manifest.replace("10000", "-1")
        )) {
            val file = pkg("manifest.json" to invalid.toByteArray(), "game/index.html" to ByteArray(0))
            assertThrows(IllegalArgumentException::class.java) { validate(file) }
        }
    }

    @Test
    fun `known web host lifecycle is accepted and unknown or non web lifecycle is rejected`() {
        val declared = manifest.replace(
            "\"entry\": \"game/index.html\"",
            "\"entry\": \"game/index.html\", \"lifecycle\": \"host-pause-v1\""
        )
        val file = pkg(
            "manifest.json" to declared.toByteArray(),
            "game/index.html" to "<html></html>".toByteArray()
        )
        assertEquals("demo", validate(file).gameId)

        for (invalid in listOf(
            declared.replace("host-pause-v1", "host-pause-v2"),
            manifest.replace(
                "\"entry\": \"game/index.html\"",
                "\"entry\": \"game/index.html\", \"lifecycle\": 1"
            ),
            manifest.replace("web-js", "flash-ruffle")
                .replace("game/index.html", "game/movie.swf")
                .replace("\"entry\": \"game/movie.swf\"", "\"entry\": \"game/movie.swf\", \"lifecycle\": \"host-pause-v1\"")
        )) {
            val bad = pkg("manifest.json" to invalid.toByteArray(), "game/index.html" to ByteArray(0), "game/movie.swf" to ByteArray(0))
            assertThrows(IllegalArgumentException::class.java) { validate(bad) }
        }
    }

    @Test
    fun `path traversal is rejected`() {
        val f = pkg(
            "manifest.json" to manifest.toByteArray(),
            "game/index.html" to ByteArray(0),
            "../evil.txt" to ByteArray(0)
        )
        val e = assertThrows(IllegalArgumentException::class.java) { validate(f) }
        assertEquals(true, e.message!!.contains("非法相对路径"))
    }

    @Test
    fun `absolute path is rejected`() {
        val f = pkg(
            "manifest.json" to manifest.toByteArray(),
            "game/index.html" to ByteArray(0),
            "/etc/passwd" to ByteArray(0)
        )
        val e = assertThrows(IllegalArgumentException::class.java) { validate(f) }
        assertEquals(true, e.message!!.contains("非法绝对路径"))
    }

    @Test
    fun `backslash path is rejected`() {
        val f = pkg(
            "manifest.json" to manifest.toByteArray(),
            "game/index.html" to ByteArray(0),
            "game\\..\\evil.txt" to ByteArray(0)
        )
        assertThrows(IllegalArgumentException::class.java) { validate(f) }
    }

    @Test
    fun `missing manifest is rejected`() {
        val f = pkg("game/index.html" to ByteArray(0))
        assertThrows(IllegalArgumentException::class.java) { validate(f) }
    }

    @Test
    fun `invalid game id is rejected`() {
        val bad = manifest.replace("\"demo\"", "\"Bad_ID\"")
        val f = pkg(
            "manifest.json" to bad.toByteArray(),
            "game/index.html" to ByteArray(0)
        )
        assertThrows(IllegalArgumentException::class.java) { validate(f, null) }
    }

    @Test
    fun `missing entry file is rejected`() {
        val f = pkg("manifest.json" to manifest.toByteArray())
        val e = assertThrows(IllegalArgumentException::class.java) { validate(f) }
        assertEquals(true, e.message!!.contains("缺少入口文件"))
    }

    @Test
    fun `expected id mismatch is rejected`() {
        val f = validPackage()
        val e = assertThrows(IllegalArgumentException::class.java) { validate(f, "other") }
        assertEquals(true, e.message!!.contains("包 ID 与目录不一致"))
    }

    @Test
    fun `too many entries are rejected`() {
        val entries = ArrayList<Pair<String, ByteArray>>()
        entries.add("manifest.json" to manifest.toByteArray())
        entries.add("game/index.html" to ByteArray(0))
        for (i in 0 until PackageValidator.MAX_ENTRIES) {
            entries.add("asset/$i.txt" to ByteArray(0))
        }
        val f = pkg(*entries.toTypedArray())
        val e = assertThrows(IllegalArgumentException::class.java) { validate(f) }
        assertEquals(true, e.message!!.contains("条目过多"))
    }
}
