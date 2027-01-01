package com.childhoodsave.app

import android.content.Context
import android.content.Intent
import org.json.JSONObject
import java.io.File

/**
 * Extension point for native engines embedded in the launcher APK. Each native runtime
 * runs in its own process (for example `:runtime_roadrash`): SDL allows only one main
 * loop per process, and native static state or crashes must not reach the launcher or
 * another runtime. The main process owns UI, catalog, installs and the playtime store.
 * A future runtime adds:
 *   1. its native libraries under jniLibs/<abi> and an Activity declared with its own
 *      android:process, for example `:runtime_roadrash`,
 *   2. an implementation of [NativeRuntime],
 *   3. one entry in [NativeRuntimeRegistry.runtimes],
 *   4. its id in [GameRuntimes.native] and any entry-extension rule in PackageValidator,
 *   5. playtime reporting from its Activity to the main process through [PlaytimeIpc].
 * No main navigation or installer code needs engine-specific branches.
 */
internal interface NativeRuntime {
    val id: String
    fun start(context: Context, gameId: String, manifest: JSONObject)
}

internal object NativeRuntimeRegistry {
    private val runtimes: List<NativeRuntime> = listOf(RoadRashNativeRuntime, BounceNativeRuntime)

    fun find(runtimeId: String?): NativeRuntime? =
        runtimes.firstOrNull { it.id == runtimeId }
}

private object BounceNativeRuntime : NativeRuntime {
    override val id: String = GameRuntimes.NATIVE_BOUNCE_V1

    override fun start(context: Context, gameId: String, manifest: JSONObject) {
        val gameDir = GameInstaller(context).gameDir(gameId)
        val marker = File(gameDir, GameRuntimes.NATIVE_BOUNCE_ENTRY)
        require(marker.isFile) { "Bounce runtime marker is missing" }
        val jar = BounceJar.file(context, gameId)
        require(jar.isFile) { "Bounce.jar has not been imported" }
        BounceJar.validate(jar)
        val homeRoot = File(context.filesDir, "saves/$gameId").apply { mkdirs() }
        context.startActivity(
            Intent(context, BounceGameActivity::class.java)
                .putExtra(BounceGameActivity.EXTRA_GAME_ID, gameId)
                .putExtra(BounceGameActivity.EXTRA_HOME_ROOT, homeRoot.absolutePath)
                .putExtra(BounceGameActivity.EXTRA_JAR_PATH, jar.absolutePath)
        )
    }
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
