package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class BounceJarTest {
    @Test
    fun `the two verified Bounce packagings are the only accepted sizes`() {
        assertEquals(listOf(56_375L, 57_704L), BounceJar.variants.map { it.bytes })
        assertTrue(BounceJar.variants.all { it.sha256.matches(Regex("[0-9a-f]{64}")) })
    }

    @Test
    fun `a file with an unsupported size is rejected before hashing`() {
        val file = File.createTempFile("bounce-", ".jar").apply {
            writeBytes(ByteArray(10))
            deleteOnExit()
        }
        val error = assertThrows(IllegalArgumentException::class.java) { BounceJar.validate(file) }
        assertTrue(error.message!!.contains("56,375"))
        assertTrue(error.message!!.contains("57,704"))
    }

    @Test
    fun `a supported size with the wrong SHA-256 is still rejected`() {
        val file = File.createTempFile("bounce-", ".jar").apply {
            writeBytes(ByteArray(57_704))
            deleteOnExit()
        }
        val error = assertThrows(IllegalArgumentException::class.java) { BounceJar.validate(file) }
        assertTrue(error.message!!.contains("SHA-256"))
    }

    @Test
    fun `a missing jar is reported cleanly`() {
        val file = File(System.getProperty("java.io.tmpdir"), "bounce-missing-${System.nanoTime()}.jar")
        val error = assertThrows(IllegalArgumentException::class.java) { BounceJar.validate(file) }
        assertTrue(error.message!!.contains("Bounce.jar"))
    }
}
