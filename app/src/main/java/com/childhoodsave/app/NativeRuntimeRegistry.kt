package com.childhoodsave.app

import android.content.Context
import android.content.Intent
import org.json.JSONObject
import java.io.File

/**
 * Extension point for native engines embedded in the launcher APK. A future runtime adds:
 *   1. its native libraries under jniLibs/<abi> and Activity below,
 *   2. an implementation of [NativeRuntime],
 *   3. one entry in [NativeRuntimeRegistry.runtimes],
 *   4. its id in [GameRuntimes.native] and any entry-extension rule in PackageValidator.
 * No main navigation or installer code needs engine-specific branches.
 */
internal interface NativeRuntime {
    val id: String
    fun start(context: Context, gameId: String, manifest: JSONObject)
}

internal object NativeRuntimeRegistry {
    private val runtimes: List<NativeRuntime> = listOf(RoadRashNativeRuntime)

    fun find(runtimeId: String?): NativeRuntime? =
        runtimes.firstOrNull { it.id == runtimeId }
}

private object RoadRashNativeRuntime : NativeRuntime {
    override val id: String = GameRuntimes.NATIVE_ROADRASH_V1

    override fun start(context: Context, gameId: String, manifest: JSONObject) {
        val installer = GameInstaller(context)
        val gameDir = installer.gameDir(gameId)
        val entryFile = File(gameDir, GameRuntimes.NATIVE_ROADRASH_ENTRY)
        val dataRoot = requireNotNull(entryFile.parentFile) { "Invalid Road Rash entry" }
        val uiArtRoot = File(gameDir, "game/road-rash-buttons")
        require(entryFile.isFile) { "Road Rash data is missing ROADRASH.EXE" }
        require(File(uiArtRoot, "esc/esc.png").isFile) { "Road Rash button art is missing" }
        val saveRoot = File(context.filesDir, "saves/$gameId").apply { mkdirs() }
        context.startActivity(
            Intent(context, RoadRashGameActivity::class.java)
                .putExtra(RoadRashGameActivity.EXTRA_GAME_ID, gameId)
                .putExtra(RoadRashGameActivity.EXTRA_ASSETS_ROOT, dataRoot.absolutePath)
                .putExtra(RoadRashGameActivity.EXTRA_UI_ART_ROOT, uiArtRoot.absolutePath)
                .putExtra(RoadRashGameActivity.EXTRA_PREF_ROOT, saveRoot.absolutePath)
        )
    }
}
