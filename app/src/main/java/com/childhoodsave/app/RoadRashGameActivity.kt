package com.childhoodsave.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import org.libsdl.app.SDLActivity
import java.io.File
import kotlin.system.exitProcess

/**
 * Embedded Road Rash native runtime. The library and the three .so dependencies live in
 * the launcher APK; only game data and button art come from the installed .csgame.
 * Paths are passed as native arguments because SDL's SDL_getenv() reads a snapshot that
 * Java-side setenv calls do not reliably reach.
 */
class RoadRashGameActivity : SDLActivity() {
    private var assetsRoot = ""
    private var uiArtRoot = ""
    private var prefRoot = ""
    private var playtime: PlaytimeSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val gameId = intent.getStringExtra(EXTRA_GAME_ID)
        val assets = intent.getStringExtra(EXTRA_ASSETS_ROOT)
        val uiArt = intent.getStringExtra(EXTRA_UI_ART_ROOT)
        val pref = intent.getStringExtra(EXTRA_PREF_ROOT)
        val assetsDir = assets?.let(::File)
        val uiArtDir = uiArt?.let(::File)
        val prefDir = pref?.let(::File)
        if (gameId.isNullOrBlank() || assetsDir == null || uiArtDir == null || prefDir == null ||
            !File(assetsDir, "ROADRASH.EXE").isFile || !File(uiArtDir, "esc/esc.png").isFile
        ) {
            Log.e(TAG, "Missing Road Rash runtime paths")
            finish()
            return
        }
        assetsRoot = assetsDir.absolutePath
        uiArtRoot = uiArtDir.absolutePath
        prefRoot = prefDir.absolutePath
        playtime = PlaytimeSession(gameId, applicationContext)
        super.onCreate(savedInstanceState)
    }

    override fun getLibraries(): Array<String> = arrayOf("SDL3", "roadrash")

    override fun getArguments(): Array<String> = arrayOf(
        "--assets", assetsRoot,
        "--ui-art", uiArtRoot,
        "--pref-dir", prefRoot
    )

    override fun setOrientationBis(width: Int, height: Int, resizable: Boolean, hint: String?) {
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }

    override fun onResume() {
        super.onResume()
        playtime?.start()
    }

    override fun onPause() {
        super.onPause()
        playtime?.stop()
    }

    override fun onDestroy() {
        playtime?.stop()
        super.onDestroy()
        if (isFinishing && !isChangingConfigurations) {
            // SDLActivity supports one main loop per process. Retire this isolated
            // runtime process after a normal finish so the next launch starts clean;
            // the launcher's MainActivity lives in the main process and is unaffected.
            exitProcess(0)
        }
    }

    companion object {
        const val EXTRA_GAME_ID = "gameId"
        const val EXTRA_ASSETS_ROOT = "roadrash.assetsRoot"
        const val EXTRA_UI_ART_ROOT = "roadrash.uiArtRoot"
        const val EXTRA_PREF_ROOT = "roadrash.prefRoot"
        private const val TAG = "RoadRashRuntime"
    }
}
