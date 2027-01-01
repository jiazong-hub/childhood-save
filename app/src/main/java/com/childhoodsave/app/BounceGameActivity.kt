package com.childhoodsave.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import org.libsdl.app.SDLActivity
import java.io.File
import kotlin.system.exitProcess

/**
 * Embedded Bounce RE runtime. The library (`libbounce_android.so`) and SDL3 live in
 * the launcher APK; the player's own Bounce.jar stays in `files/saves/<gameId>/`.
 * Paths are passed as SDL arguments because SDL_getenv reads a snapshot that
 * Java-side setenv calls do not reliably reach.
 */
class BounceGameActivity : SDLActivity() {
    private var homeRoot = ""
    private var jarPath = ""
    private var playtime: PlaytimeSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val gameId = intent.getStringExtra(EXTRA_GAME_ID)
        val home = intent.getStringExtra(EXTRA_HOME_ROOT)
        val jar = intent.getStringExtra(EXTRA_JAR_PATH)
        val homeDir = home?.let(::File)
        val jarFile = jar?.let(::File)
        if (gameId.isNullOrBlank() || homeDir == null || jarFile == null ||
            !homeDir.isDirectory || !jarFile.isFile
        ) {
            Log.e(TAG, "Missing Bounce runtime paths")
            finish()
            return
        }
        if (runCatching { BounceJar.validate(jarFile) }.isFailure) {
            Log.e(TAG, "Invalid Bounce.jar")
            finish()
            return
        }
        homeRoot = homeDir.absolutePath
        jarPath = jarFile.absolutePath
        playtime = PlaytimeSession(gameId, applicationContext)
        super.onCreate(savedInstanceState)
    }

    override fun getLibraries(): Array<String> = arrayOf("SDL3", "bounce_android")

    override fun getArguments(): Array<String> = arrayOf(
        "--home", homeRoot,
        "--game", jarPath
    )

    override fun setOrientationBis(width: Int, height: Int, resizable: Boolean, hint: String?) {
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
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
            // runtime process after a normal finish so the next launch starts clean.
            exitProcess(0)
        }
    }

    companion object {
        const val EXTRA_GAME_ID = "gameId"
        const val EXTRA_HOME_ROOT = "bounce.homeRoot"
        const val EXTRA_JAR_PATH = "bounce.jarPath"
        private const val TAG = "BounceRuntime"
    }
}
