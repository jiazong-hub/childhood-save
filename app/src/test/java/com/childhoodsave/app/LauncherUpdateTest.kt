package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LauncherUpdateTest {
    @Test
    fun parsesGitHubReleaseWithVerifiedDownload() {
        val release = UpdateClient.parse(manifest("https://github.com/example/launcher/releases/download/v1/test.apk"))
        assertEquals(2L, release.code)
        assertEquals(1000L, release.download?.bytes)
    }

    @Test
    fun rejectsUnrelatedRepositoriesAndInsecureLinks() {
        for (url in listOf(
            "https://github.com/other/launcher/releases/download/v1/test.apk",
            "http://github.com/example/launcher/releases/download/v1/test.apk",
            "https://github.com.example.net/example/launcher/releases/download/v1/test.apk"
        )) {
            assertThrows(IllegalArgumentException::class.java) {
                UpdateClient.parse(manifest(url))
            }
        }
    }

    private fun manifest(url: String) = """
        {"launcher":{
          "versionCode":2, "versionName":"1.0",
          "releaseUrl":"https://github.com/example/launcher/releases/tag/v1",
          "download":{"url":"$url","bytes":1000,"sha256":"${"0".repeat(64)}"}
        }}
    """.trimIndent()
}
