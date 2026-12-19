package com.childhoodsave.app

import java.io.File
import java.security.MessageDigest
import java.util.concurrent.CancellationException

internal class VerifiedDownload(val url: String, val bytes: Long, val sha256: String) {
    init {
        val address = java.net.URL(url)
        require(address.protocol == "https" && address.userInfo == null && address.host.isNotBlank())
        require(bytes in 1..PackageValidator.MAX_UNCOMPRESSED_BYTES)
        require(sha256.matches(Regex("[0-9a-fA-F]{64}")))
    }

    fun writeTo(
        target: File,
        progress: (Int) -> Unit,
        onVerifying: () -> Unit = {},
        isCancelled: () -> Boolean = { false }
    ) {
        val digest = MessageDigest.getInstance("SHA-256")
        var received = 0L
        var percent = -1
        OnlineCatalog.readHttps(url) { input ->
            target.outputStream().use { output ->
                val buffer = ByteArray(32 * 1024)
                while (true) {
                    if (isCancelled()) throw CancellationException("已取消下载")
                    val count = input.read(buffer)
                    if (count < 0) break
                    received += count
                    require(received <= bytes) { "下载大小与清单不一致" }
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
        require(received == bytes) { "下载不完整" }
        // 网络传输完成后先切换阶段，再做摘要比对；此时起不再允许取消。
        onVerifying()
        val hash = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
        require(hash.equals(sha256, ignoreCase = true)) { "下载文件 SHA-256 校验失败" }
    }
}
