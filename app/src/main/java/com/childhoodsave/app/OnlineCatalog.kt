package com.childhoodsave.app

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.io.InputStream
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal object OnlineCatalog {
    private const val MAX_CATALOG_BYTES = 1024 * 1024
    private const val CACHE_NAME = "online-catalog.json"

    val configured: Boolean get() = BuildConfig.CATALOG_URL.isNotBlank()

    private fun cache(context: Context) = AtomicFile(File(context.filesDir, CACHE_NAME))

    fun cached(context: Context): List<GameInfo> = runCatching {
        Catalog.parse(cache(context).readFully().toString(Charsets.UTF_8), online = true)
    }.getOrDefault(emptyList())

    @Synchronized
    fun refresh(context: Context): Int {
        val bytes = readHttps(BuildConfig.CATALOG_URL) { input ->
            val output = java.io.ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                require(output.size() + count <= MAX_CATALOG_BYTES) { "目录文件过大" }
                output.write(buffer, 0, count)
            }
            output.toByteArray()
        }
        val games = Catalog.parse(bytes.toString(Charsets.UTF_8), online = true)
        val target = cache(context)
        val output = target.startWrite()
        try {
            output.write(bytes)
            target.finishWrite(output)
        } catch (error: Exception) {
            target.failWrite(output)
            throw error
        }
        return games.size
    }

    fun <T> readHttps(address: String, read: (InputStream) -> T): T {
        var url = URL(address)
        repeat(6) {
            require(url.protocol == "https" && url.userInfo == null) { "下载源必须使用 HTTPS" }
            val connection = (url.openConnection() as HttpsURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = 10_000
                readTimeout = 15_000
            }
            try {
                when (val status = connection.responseCode) {
                    200 -> return connection.inputStream.use(read)
                    301, 302, 303, 307, 308 -> {
                        val location = connection.getHeaderField("Location")
                            ?: error("下载地址重定向无效")
                        url = URL(url, location)
                    }
                    else -> error("服务器返回 HTTP $status")
                }
            } finally {
                connection.disconnect()
            }
        }
        error("下载地址重定向次数过多")
    }
}
