package com.childhoodsave.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors
import kotlin.math.roundToInt

internal data class CoverDisplaySize(val width: Int, val height: Int)

/**
 * Size of the large detail-page cover, whose rounded container must itself have
 * the cover's real aspect ratio. Use the full available width while it fits
 * under [maxHeight]; when the art is taller it is the *width* that shrinks (and
 * the view is centred by the caller), never a fixed-width letterboxed image.
 *
 * Small list covers intentionally keep CENTER_CROP thumbnails; this rule is for
 * the large, fully shown cover on the detail page.
 */
internal fun detailCoverDisplaySize(
    availableWidth: Int,
    imageWidth: Int,
    imageHeight: Int,
    maxHeight: Int
): CoverDisplaySize {
    if (availableWidth <= 0 || imageWidth <= 0 || imageHeight <= 0 || maxHeight <= 0) {
        return CoverDisplaySize(0, 0)
    }
    val naturalHeight = availableWidth.toDouble() * imageHeight / imageWidth
    if (naturalHeight <= maxHeight) {
        return CoverDisplaySize(availableWidth, naturalHeight.roundToInt().coerceAtLeast(1))
    }
    val width = (maxHeight.toDouble() * imageWidth / imageHeight)
        .roundToInt()
        .coerceIn(1, availableWidth)
    return CoverDisplaySize(width, maxHeight)
}

internal object GameCovers {
    private const val MAX_CACHE_BYTES = 24L * 1024 * 1024
    // 保留接近原始分辨率的封面，详情页需要比列表缩略图大得多。
    // 旧阈值768会让772×680的截图被inSampleSize=2直接降到386×340，再放大就发糊。
    internal const val MAX_DECODED_SIDE = 1600
    private val worker = Executors.newSingleThreadExecutor()
    private val retryAfter = mutableMapOf<String, Long>()

    private fun directory(context: Context) = File(context.cacheDir, "game-covers")

    fun load(context: Context, local: File?, remote: VerifiedDownload?, show: (Bitmap) -> Unit) {
        val application = context.applicationContext
        worker.execute {
            val image = decode(local) ?: remote?.let { fromCatalog(application, it) }
            if (image != null) show(image)
        }
    }

    fun clearCache(context: Context, complete: (Int, Int) -> Unit) {
        val application = context.applicationContext
        worker.execute {
            val entries = directory(application).listFiles().orEmpty().filter {
                it.isFile && (it.extension == "img" || it.extension == "tmp")
            }
            val cleared = entries.count { it.delete() }
            retryAfter.clear()
            complete(cleared, entries.size - cleared)
        }
    }

    private fun fromCatalog(context: Context, remote: VerifiedDownload): Bitmap? {
        val dir = directory(context)
        val key = remote.sha256.lowercase(Locale.ROOT)
        val target = File(dir, "$key.img")
        decode(target)?.let {
            target.setLastModified(System.currentTimeMillis())
            return it
        }
        val now = android.os.SystemClock.elapsedRealtime()
        retryAfter.values.removeAll { it <= now }
        if (retryAfter.containsKey(key)) return null
        dir.mkdirs()
        val downloaded = runCatching {
            val temp = File.createTempFile("cover-", ".tmp", dir)
            try {
                val available = remote.availableSources()
                val order = planDownloadSources(DownloadSourceSettings.selected(context), available)
                    .attempts
                    .ifEmpty { DownloadSource.AUTO.orderedChoices().filter { it in available } }
                // Covers are cosmetic: a manual source without this asset may use GitHub silently.
                remote.writeTo(temp, progress = {}, order = order)
                val image = decode(temp) ?: error(tr("封面图片无效"))
                if (temp.renameTo(target)) trim(dir, target)
                image
            } finally {
                temp.delete()
            }
        }.getOrNull()
        if (downloaded == null) retryAfter[key] = now + 60_000
        return downloaded
    }

    private fun trim(dir: File, newest: File) {
        val files = dir.listFiles().orEmpty().filter { it.extension == "img" }.sortedBy { it.lastModified() }
        var bytes = files.sumOf { it.length() }
        for (file in files) {
            if (bytes <= MAX_CACHE_BYTES) break
            val length = file.length()
            if (file != newest && file.delete()) bytes -= length
        }
    }

    /** BitmapFactory 的 inSampleSize 按2倍递减；单独成函数便于验证阈值边界。 */
    internal fun sampleSizeFor(side: Int): Int {
        var sample = 1
        while (side / sample > MAX_DECODED_SIDE) sample *= 2
        return sample
    }

    private fun decode(file: File?): Bitmap? {
        if (file?.isFile != true) return null
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, options)
        val side = maxOf(options.outWidth, options.outHeight)
        if (options.outWidth <= 0 || options.outHeight <= 0 || side > 8192) return null
        options.inJustDecodeBounds = false
        options.inSampleSize = sampleSizeFor(side)
        return BitmapFactory.decodeFile(file.absolutePath, options)
    }
}
