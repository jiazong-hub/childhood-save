package com.childhoodsave.app

import android.content.Context
import android.net.Uri
import java.io.File
import java.security.MessageDigest

/**
 * The player's own Bounce.jar. Bounce RE ships without the original game's art,
 * levels, sounds or text, so the launcher asks for the JAR on first play and
 * copies it into the game's save folder. The same two exact packagings that
 * Bounce RE accepts are recognised here by byte count and SHA-256; the native
 * runtime verifies the file again when it prepares the data.
 */
internal object BounceJar {
    data class Variant(val bytes: Long, val sha256: String)

    val variants: List<Variant> = listOf(
        Variant(56_375, "3fad7bc2b82e7ddeaffbbb205a239897b1380829abc557c7ae6909a0245179c6"),
        Variant(57_704, "a5173e70bcfbe93ccf403b2f02c792ec846bd4ffcbf7e417f99d4ab3ca4fa743")
    )

    /** Where the imported JAR lives. The folder is under `saves/`, so uninstalling the
     *  runtime shell keeps the player-supplied file, just like other saves. */
    fun file(context: Context, gameId: String): File =
        File(File(context.filesDir, "saves/$gameId"), "Bounce.jar")

    fun isReady(context: Context, gameId: String): Boolean = runCatching {
        validate(file(context, gameId))
    }.isSuccess

    /** Returns the SHA-256 of an accepted packaging, or throws with a readable message. */
    fun validate(file: File): String {
        require(file.isFile) { tr("还没有导入 Bounce.jar") }
        val size = file.length()
        val variant = variants.firstOrNull { it.bytes == size }
            ?: throw IllegalArgumentException(
                tr("需要 Nokia 128×128、Bounce 1.9 的 Bounce.jar（56,375 或 57,704 字节）")
            )
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        val hash = digest.digest().joinToString("") { "%02x".format(it) }
        require(hash == variant.sha256) { tr("这个 Bounce.jar 的 SHA-256 与受支持的版本不一致") }
        return hash
    }

    /** Copies a JAR picked in the system document picker into game storage. */
    fun importFromUri(context: Context, gameId: String, uri: Uri): String {
        val destination = file(context, gameId)
        val folder = destination.parentFile ?: error(tr("无法保存 Bounce.jar"))
        folder.mkdirs()
        val temporary = File(folder, "Bounce.jar.importing")
        temporary.delete()
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IllegalStateException(tr("无法读取所选文件"))
            input.use { source ->
                temporary.outputStream().use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var total = 0L
                    val limit = variants.maxOf { it.bytes }
                    while (true) {
                        val count = source.read(buffer)
                        if (count < 0) break
                        total += count
                        require(total <= limit) {
                            tr("需要 Nokia 128×128、Bounce 1.9 的 Bounce.jar（56,375 或 57,704 字节）")
                        }
                        output.write(buffer, 0, count)
                    }
                    require(total > 0) { tr("所选文件为空") }
                }
            }
            val hash = validate(temporary)
            if (destination.exists()) destination.delete()
            require(temporary.renameTo(destination)) { tr("无法保存 Bounce.jar") }
            return hash
        } finally {
            temporary.delete()
        }
    }
}
