package com.childhoodsave.app

import android.content.Context
import android.net.Uri
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.concurrent.CancellationException
import java.util.zip.CRC32
import java.util.zip.CheckedInputStream
import java.util.zip.ZipFile

data class InstallResult(val gameId: String, val version: String, val reinstalled: Boolean)

/** 安装阶段。READ / DOWNLOAD 是文件读取阶段，可取消；进入校验/安装后必须完成或回滚。 */
enum class InstallPhase { READ, DOWNLOAD, VERIFY, INSTALL }

/**
 * 数据包安装器（M1）：
 * - 只接受 ZIP 容器（.csgame），不执行包内任何代码
 * - 校验路径穿越、重复条目、解压体积
 * - 解压到 staging 后整体 rename，失败不污染已安装版本
 * - 卸载默认保留 saves/<gameId>
 */
class GameInstaller(private val ctx: Context) {

    private val gamesDir = File(ctx.filesDir, "games")
    private val stagingDir = File(ctx.filesDir, "staging")
    private val savesDir = File(ctx.filesDir, "saves")
    private val backupsDir = File(ctx.filesDir, "game-backups")

    private companion object {
        val installLock = Any()
    }

    init {
        synchronized(installLock) {
            backupsDir.listFiles()?.forEach { backup ->
                val target = File(gamesDir, backup.name)
                if (target.isDirectory) backup.deleteRecursively()
                else backup.renameTo(target)
            }
        }
    }

    fun isInstalled(id: String): Boolean = File(gamesDir, id).isDirectory

    fun installedIds(): Set<String> =
        gamesDir.listFiles()?.filter { it.isDirectory }?.map { it.name }?.toSet() ?: emptySet()

    fun installedVersion(id: String): String? = manifest(id)?.optString("version")

    fun installedEntry(id: String): String? =
        manifest(id)?.optJSONObject("runtime")?.optString("entry")

    fun gameDir(id: String): File = File(gamesDir, id)

    fun installBuiltin(game: GameInfo): InstallResult {
        stagingDir.mkdirs()
        return ctx.assets.open("${game.id}.csgame").use { installStream(it, game.id) }
    }

    /**
     * 从系统文件选择器的 URI 导入。读取阶段有进度、可取消，并限制包体积；
     * 读取完成后进入 VERIFY / INSTALL，语义与在线下载一致。
     */
    fun installFromUri(
        uri: Uri,
        onProgress: (copied: Long, total: Long) -> Unit = { _, _ -> },
        onPhase: (InstallPhase) -> Unit = {},
        isCancelled: () -> Boolean = { false }
    ): InstallResult {
        stagingDir.mkdirs()
        onPhase(InstallPhase.READ)
        val total = runCatching {
            ctx.contentResolver.openAssetFileDescriptor(uri, "r")?.use { descriptor ->
                descriptor.length.takeIf { it >= 0 } ?: -1L
            } ?: -1L
        }.getOrDefault(-1L)
        val input = ctx.contentResolver.openInputStream(uri)
            ?: throw IllegalStateException(tr("无法读取所选文件"))
        val tmp = File.createTempFile("import-", ".csgame", stagingDir)
        try {
            var copied = 0L
            var reported = 0L
            input.use { source ->
                tmp.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        if (isCancelled()) throw CancellationException(tr("已取消导入"))
                        val count = source.read(buffer)
                        if (count < 0) break
                        copied += count
                        require(copied <= PackageValidator.MAX_UNCOMPRESSED_BYTES) {
                            tr("数据包过大（上限 512 MB）")
                        }
                        output.write(buffer, 0, count)
                        if (copied - reported >= 128 * 1024 || (total > 0 && copied == total)) {
                            reported = copied
                            onProgress(copied, total)
                        }
                    }
                }
            }
            require(copied > 0) { tr("所选文件为空") }
            onProgress(copied, total)
            return synchronized(installLock) { installZip(tmp, null, null, onPhase) }
        } finally {
            tmp.delete()
        }
    }

    fun installDownload(
        game: GameInfo,
        progress: (Int) -> Unit,
        onPhase: (InstallPhase) -> Unit = {},
        isCancelled: () -> Boolean = { false }
    ): InstallResult {
        val download = requireNotNull(game.download)
        val launcherVersion = ctx.packageManager.getPackageInfo(ctx.packageName, 0).longVersionCode
        require(launcherVersion >= download.minLauncherVersionCode) { tr("请先更新启动器") }
        stagingDir.mkdirs()
        val tmp = File.createTempFile("download-", ".csgame", stagingDir)
        try {
            onPhase(InstallPhase.DOWNLOAD)
            download.file.writeTo(
                target = tmp,
                progress = progress,
                onVerifying = { onPhase(InstallPhase.VERIFY) },
                isCancelled = isCancelled,
                order = DownloadSourceSettings.order(ctx)
            )
            return synchronized(installLock) {
                installZip(tmp, game.id, download.versionCode, onPhase)
            }
        } finally {
            tmp.delete()
        }
    }

    private fun installStream(input: InputStream, expectedId: String?): InstallResult {
        val tmp = File.createTempFile("import-", ".csgame", stagingDir)
        try {
            tmp.outputStream().use { input.copyTo(it) }
            return synchronized(installLock) { installZip(tmp, expectedId) }
        } finally {
            tmp.delete()
        }
    }

    private fun installZip(
        zipFile: File,
        expectedId: String?,
        expectedVersion: Int? = null,
        onPhase: (InstallPhase) -> Unit = {}
    ): InstallResult {
        onPhase(InstallPhase.VERIFY)
        ZipFile(zipFile).use { zip ->
            val validated = PackageValidator.validate(zip, expectedId).also {
                require(expectedVersion == null || it.versionCode == expectedVersion) { tr("包版本与目录不一致") }
            }
            val id = validated.gameId
            val version = validated.version
            val entries = zip.entries().toList()
            val installedCode = manifest(id)?.optInt("versionCode", 0)
            require(installedCode == null || validated.versionCode >= installedCode) {
                tr("当前已安装较新的版本，不能覆盖降级")
            }
            onPhase(InstallPhase.INSTALL)

            val extractDir = File(stagingDir, "extract-$id")
            extractDir.deleteRecursively()
            extractDir.mkdirs()
            val rootPath = extractDir.canonicalPath + File.separator
            var written = 0L

            try {
                for (e in entries) {
                    val out = File(extractDir, e.name)
                    require(out.canonicalPath.startsWith(rootPath)) { trf("非法解压路径: {0}", e.name) }
                    if (e.isDirectory) {
                        out.mkdirs()
                    } else {
                        out.parentFile?.mkdirs()
                        CheckedInputStream(zip.getInputStream(e), CRC32()).use { i ->
                            val count = out.outputStream().use { o ->
                                copyLimited(i, o, PackageValidator.MAX_UNCOMPRESSED_BYTES - written)
                            }
                            require(count == e.size && i.checksum.value == e.crc) { trf("数据损坏: {0}", e.name) }
                            written += count
                        }
                    }
                    require(written <= PackageValidator.MAX_UNCOMPRESSED_BYTES) { tr("解压体积超过限制") }
                }

                val target = File(gamesDir, id)
                gamesDir.mkdirs()
                backupsDir.mkdirs()
                val backup = File(backupsDir, id)
                require(!backup.exists()) { tr("先前安装备份未能恢复，请重启启动器后重试") }
                if (target.exists()) {
                    require(target.renameTo(backup)) { tr("安装失败：无法备份现有版本") }
                }
                if (!extractDir.renameTo(target)) {
                    if (backup.exists()) backup.renameTo(target)
                    throw IllegalStateException(tr("安装失败：无法切换到游戏目录"))
                }
                backup.deleteRecursively()
                File(savesDir, id).mkdirs()
                return InstallResult(id, version, validated.versionCode == installedCode)
            } finally {
                extractDir.deleteRecursively()
            }
        }
    }

    private fun copyLimited(input: InputStream, out: OutputStream, limit: Long): Long {
        val buf = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val n = input.read(buf)
            if (n < 0) break
            total += n
            require(total <= limit) { tr("解压体积超过限制") }
            out.write(buf, 0, n)
        }
        return total
    }

    fun uninstall(id: String) {
        synchronized(installLock) {
            File(backupsDir, id).deleteRecursively()
            File(gamesDir, id).deleteRecursively()
        }
        // 默认保留 saves/<id>
    }

    fun manifest(id: String): JSONObject? {
        val f = File(File(gamesDir, id), "manifest.json")
        if (!f.isFile) return null
        return runCatching { JSONObject(f.readText()) }.getOrNull()
    }

    fun totalInstalledBytes(): Long {
        if (!gamesDir.isDirectory) return 0L
        return gamesDir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
    }
}
