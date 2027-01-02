package com.childhoodsave.app

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.util.Log
import org.libsdl.app.SDLActivity
import kotlin.system.exitProcess

/**
 * Shared Android entry point for embedded SDL runtimes.
 *
 * The concrete Activities under this class exist only to give each native
 * runtime its own Android process. Their description (libraries, argument
 * template and required data) comes from [NativeRuntimeRegistry], so this base
 * contains no game-specific branches. The installed package's display
 * orientation is applied after SDL starts.
 */
abstract class NativeSdlActivity : SDLActivity() {
    private var runtimeLibraries: List<String> = emptyList()
    private var launchArguments: List<String> = emptyList()
    private var runtimeOrientation: Int = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    private var playtime: PlaytimeSession? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        val runtimeId = intent.getStringExtra(EXTRA_RUNTIME_ID)
        val gameId = intent.getStringExtra(EXTRA_GAME_ID)
        val arguments = intent.getStringArrayListExtra(EXTRA_ARGUMENTS)
        val spec = NativeRuntimeRegistry.find(runtimeId)
        val installer = GameInstaller(applicationContext)
        if (spec == null || gameId.isNullOrBlank() || arguments == null) {
            Log.e(TAG, "Missing native runtime launch extras")
            finish()
            return
        }
        val gameDir = installer.gameDir(gameId)
        val manifest = installer.manifest(gameId)
        if (manifest == null || manifest.optJSONObject("runtime")?.optString("id") != spec.id) {
            Log.e(TAG, "Installed package does not match runtime ${spec.id}")
            finish()
            return
        }
        try {
            spec.validate(gameDir)
        } catch (error: IllegalArgumentException) {
            Log.e(TAG, error.message ?: "Native runtime data is missing")
            finish()
            return
        }
        runtimeLibraries = spec.libraries
        launchArguments = arguments
        runtimeOrientation = nativeOrientationFor(
            manifest.optJSONObject("display")?.optString("orientation")
        )
        playtime = PlaytimeSession(gameId, applicationContext)
        super.onCreate(savedInstanceState)
    }

    override fun getLibraries(): Array<String> = runtimeLibraries.toTypedArray()

    override fun getArguments(): Array<String> = launchArguments.toTypedArray()

    override fun setOrientationBis(width: Int, height: Int, resizable: Boolean, hint: String?) {
        requestedOrientation = runtimeOrientation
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
        internal const val EXTRA_RUNTIME_ID = "runtimeId"
        internal const val EXTRA_GAME_ID = "gameId"
        internal const val EXTRA_ARGUMENTS = "runtimeArgs"
        private const val TAG = "NativeSdlActivity"
    }
}

/**
 * Native runtime orientation follows the installed package's display field.
 * `landscape` uses sensor landscape to preserve the existing Road Rash
 * behaviour; Web/Flash orientation is handled separately by GameActivity.
 */
internal fun nativeOrientationFor(orientation: String?): Int = when (orientation?.lowercase()) {
    "portrait" -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    "sensorportrait" -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
    "landscape", "sensorlandscape" -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    else -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
}
