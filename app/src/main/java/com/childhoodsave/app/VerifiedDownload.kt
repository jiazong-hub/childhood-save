package com.childhoodsave.app

import java.io.File
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.CancellationException

internal class VerifiedDownload(
    val url: String,
    val bytes: Long,
    val sha256: String,
    mirrors: Map<String, String> = emptyMap()
) {
    private val addresses: Map<DownloadSource, String> = buildMap {
        put(DownloadSource.GITHUB, url)
        mirrors["gitee"]?.let { put(DownloadSource.GITEE, it) }
    }

    init {
        for (value in addresses.values) {
            val address = java.net.URL(value)
            require(address.protocol == "https" && address.userInfo == null && address.host.isNotBlank())
        }
        require(bytes in 1..PackageValidator.MAX_UNCOMPRESSED_BYTES)
        require(sha256.matches(Regex("[0-9a-fA-F]{64}")))
    }

    fun sourceUrl(source: DownloadSource): String? = addresses[source]

    /** Sources that actually have an address for this specific asset. */
    fun availableSources(): Set<DownloadSource> = addresses.keys.toSet()

    fun writeTo(
        target: File,
        progress: (Int) -> Unit,
        onVerifying: () -> Unit = {},
        isCancelled: () -> Boolean = { false },
        order: List<DownloadSource> = listOf(DownloadSource.GITHUB)
    ) {
        val candidates = order.distinct().mapNotNull { addresses[it] }
        if (candidates.isEmpty()) {
            val missing = order.firstOrNull() ?: DownloadSource.GITHUB
            throw IllegalStateException(trf("此下载项没有 {0} 源地址，请刷新目录或切换数据源", missing.label()))
        }
        var lastError: IOException? = null
        for (address in candidates) {
            try {
                writeFrom(address, target, progress, onVerifying, isCancelled)
                return
            } catch (error: IOException) {
                lastError = error
                target.delete()
            }
        }
        throw lastError ?: IOException(tr("下载失败，请稍后重试"))
    }

    private fun writeFrom(
        address: String,
        target: File,
        progress: (Int) -> Unit,
        onVerifying: () -> Unit,
        isCancelled: () -> Boolean
    ) {
        val digest = MessageDigest.getInstance("SHA-256")
        var received = 0L
        var percent = -1
        OnlineCatalog.readHttps(address) { input ->
            target.outputStream().use { output ->
                val buffer = ByteArray(32 * 1024)
                while (true) {
                    if (isCancelled()) throw CancellationException(tr("已取消下载"))
                    val count = input.read(buffer)
                    if (count < 0) break
                    received += count
                    require(received <= bytes) { tr("下载大小与清单不一致") }
                    output.write(buffer, 0, count)
                    digest.update(buffer, 0, count)
                    val next = (received * 100 / bytes).toInt()
                    if (next != percent) {
                        percent = next
                        progress(percent)
                    }
                }
            }
        }
        if (received != bytes) throw IOException(tr("下载不完整"))
        // 网络传输完成后先切换阶段，再做摘要比对；此时起不再允许取消。
        onVerifying()
        val hash = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
        require(hash.equals(sha256, ignoreCase = true)) { tr("下载文件 SHA-256 校验失败") }
    }
}
