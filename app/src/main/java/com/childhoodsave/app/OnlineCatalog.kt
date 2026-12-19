package com.childhoodsave.app

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal object OnlineCatalog {
    private const val MAX_CATALOG_BYTES = 1024 * 1024
    private const val CACHE_NAME = "online-catalog.json"
    internal const val META_READ_TIMEOUT_MS = 8_000

    val configured: Boolean get() = DownloadSourceSettings.hasCatalog()

    private fun cache(context: Context) = AtomicFile(File(context.filesDir, CACHE_NAME))

    fun cached(
        context: Context,
        language: AppLanguage = LanguageManager.current
    ): List<GameInfo> = runCatching {
        Catalog.parse(
            cache(context).readFully().toString(Charsets.UTF_8),
            online = true,
            language = language
        )
    }.getOrDefault(emptyList())

    @Synchronized
    fun refresh(context: Context): Int {
        var lastError: Throwable? = null
        for ((_, address) in DownloadSourceSettings.catalogEndpoints(context)) {
            try {
                val bytes = readHttps(address, readTimeoutMs = META_READ_TIMEOUT_MS) { input ->
                    val output = java.io.ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        require(output.size() + count <= MAX_CATALOG_BYTES) { tr("目录文件过大") }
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
            } catch (error: Exception) {
                lastError = error
            }
        }
        throw lastError ?: IOException(tr("当前数据源不可用"))
    }

    fun <T> readHttps(
        address: String,
        connectTimeoutMs: Int = 4_000,
        readTimeoutMs: Int = 15_000,
        read: (InputStream) -> T
    ): T {
        var url = URL(address)
        repeat(6) {
            require(url.protocol == "https" && url.userInfo == null) { tr("下载源必须使用 HTTPS") }
            val connection = (url.openConnection() as HttpsURLConnection).apply {
                instanceFollowRedirects = false
                connectTimeout = connectTimeoutMs
                readTimeout = readTimeoutMs
            }
            try {
                when (val status = connection.responseCode) {
                    200 -> return connection.inputStream.use(read)
                    301, 302, 303, 307, 308 -> {
                        val location = connection.getHeaderField("Location")
                            ?: throw IOException(tr("下载地址重定向无效"))
                        url = URL(url, location)
                    }
                    else -> throw IOException(trf("服务器返回 HTTP {0}", status))
                }
            } finally {
                connection.disconnect()
            }
        }
        throw IOException(tr("下载地址重定向次数过多"))
    }
}
