package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.File
import javax.imageio.ImageIO

class ShareCardTest {
    @Test
    fun approvedSquareShareCardIsBundledAsRawPng() {
        val file = locateResource("share_qr_card.png")
        val bytes = file.readBytes()
        val image = ImageIO.read(ByteArrayInputStream(bytes))
        assertEquals(1080, image.width)
        assertEquals(1080, image.height)
        assertTrue(bytes.size < 200 * 1024)
    }

    private fun locateResource(name: String): File {
        var dir = File(System.getProperty("user.dir")!!).absoluteFile
        while (true) {
            for (candidate in listOf(
                File(dir, "src/main/res/raw/$name"),
                File(dir, "app/src/main/res/raw/$name")
            )) {
                if (candidate.isFile) return candidate
            }
            dir = dir.parentFile ?: error("cannot locate resource $name")
        }
    }
}
