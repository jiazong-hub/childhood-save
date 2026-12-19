package com.childhoodsave.app

import android.util.AtomicFile
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream

internal class SaveBackup(private val savesDir: File) {
    fun export(): ByteArray {
        val games = JSONObject()
        var remainingBytes = MAX_BYTES
        for (dir in savesDir.listFiles().orEmpty().sortedBy { it.name }) {
            if (!gameId.matches(dir.name) || !dir.isDirectory) continue
            val path = File(dir, "storage.json")
            if (!path.isFile) continue
            require(path.length() <= remainingBytes) { tr("存档备份过大") }
            remainingBytes -= path.length().toInt()
            val values = AtomicFile(path).openRead().use { JSONObject(readLimited(it)) }
            if (values.length() > 0) games.put(dir.name, values)
        }
        require(games.length() > 0) { tr("没有可备份的 Flash 存档") }
        return JSONObject().put("schema", 1).put("games", games)
            .toString().toByteArray(Charsets.UTF_8).also {
                require(it.size <= MAX_BYTES) { tr("存档备份过大") }
            }
    }

    fun restore(games: Map<String, String>): RestoreResult {
        val failed = ArrayList<String>()
        var restored = 0
        for ((id, payload) in games) {
            try {
                writeAtomically(File(savesDir, "$id/storage.json"), payload)
                restored++
            } catch (_: java.io.IOException) {
                failed.add(id)
            }
        }
        return RestoreResult(restored, failed)
    }

    data class RestoreResult(val restored: Int, val failed: List<String>)

    companion object {
        private const val MAX_BYTES = 16 * 1024 * 1024
        private val gameId = Regex("[a-z0-9][a-z0-9-]{1,63}")

        fun parse(input: InputStream): Map<String, String> {
            val root = JSONObject(readLimited(input))
            require(root.opt("schema") == 1) { tr("不支持的存档备份格式") }
            val games = root.getJSONObject("games")
            require(games.length() in 1..5000) { tr("备份内的存档数量无效") }
            return games.keys().asSequence().associateWith { id ->
                require(gameId.matches(id)) { tr("备份中的游戏 ID 无效") }
                val data = games.getJSONObject(id)
                require(data.length() > 0 && data.keys().asSequence().all { data.get(it) is String }) {
                    tr("备份中包含无效的 Flash 存档")
                }
                data.toString()
            }
        }

        fun writeAtomically(path: File, payload: String) {
            val file = AtomicFile(path)
            val output = file.startWrite()
            try {
                output.write(payload.toByteArray(Charsets.UTF_8))
                file.finishWrite(output)
            } catch (error: java.io.IOException) {
                file.failWrite(output)
                throw error
            }
        }

        private fun readLimited(input: InputStream): String {
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                require(output.size() + count <= MAX_BYTES) { tr("存档备份过大") }
                output.write(buffer, 0, count)
            }
            return output.toString(Charsets.UTF_8.name())
        }
    }
}
