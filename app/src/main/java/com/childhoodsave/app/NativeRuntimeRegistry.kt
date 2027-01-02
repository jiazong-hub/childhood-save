package com.childhoodsave.app

import android.content.Context
import android.content.Intent
import java.io.File

/**
 * A path argument supplied to a native runtime.
 *
 * The launcher builds these from trusted runtime descriptions and the installed
 * game folder; the data package never chooses a class, library or command.
 */
internal sealed interface NativeArgumentValue {
    object SaveDir : NativeArgumentValue
    data class GameRelative(val path: String) : NativeArgumentValue
}

internal data class NativeArgument(val option: String, val value: NativeArgumentValue)

/** Licence metadata for the third-party notices shipped with one native runtime. */
internal data class NativeRuntimeLicense(
    val titleKey: String,
    val asset: String,
)

/**
 * Declarative description of one native runtime embedded in the launcher APK.
 *
 * Runtime-specific host knowledge lives here: stable runtime ID, entry marker,
 * required installed paths, argument template, native libraries, process entry
 * Activity and licence metadata. Gameplay, touch controls, haptics and saves
 * stay in the runtime or the data package.
 */
internal data class NativeRuntimeSpec(
    val id: String,
    val displayName: String,
    val activity: Class<out NativeSdlActivity>,
    val libraries: List<String>,
    val entry: String,
    val requiredFiles: List<String>,
    val requiredDirs: List<String>,
    val arguments: List<NativeArgument>,
    val license: NativeRuntimeLicense? = null,
) {
    fun acceptsEntry(candidate: String): Boolean = candidate == entry

    /** Check the installed layout that the runtime needs before launching. */
    fun validate(gameDir: File) {
        require(File(gameDir, entry).isFile) {
            "$displayName runtime data is missing $entry"
        }
        for (path in requiredFiles) {
            require(File(gameDir, path).isFile) {
                "$displayName runtime data is missing $path"
            }
        }
        for (path in requiredDirs) {
            require(File(gameDir, path).isDirectory) {
                "$displayName runtime data is missing directory $path"
            }
        }
    }

    /** Resolve the argument template for this instance of the game. */
    fun launchArguments(gameDir: File, saveDir: File): List<String> {
        val result = ArrayList<String>(arguments.size * 2)
        for (argument in arguments) {
            result += argument.option
            result += when (val value = argument.value) {
                NativeArgumentValue.SaveDir -> saveDir.absolutePath
                is NativeArgumentValue.GameRelative -> File(gameDir, value.path).absolutePath
            }
        }
        return result
    }
}

/**
 * Trusted registry of the native runtimes embedded in the launcher.
 *
 * Adding a native engine means adding its libraries, a thin process entry
 * Activity in the manifest, and one [NativeRuntimeSpec] here. Generic
 * validation, launch, lifecycle and playtime code reads this table and does
 * not add game-specific branches. Runtime IDs and entry paths are part of the
 * published package contract and must not be renamed by a refactor.
 */
internal object NativeRuntimeRegistry {
    val specs: List<NativeRuntimeSpec> = listOf(
        NativeRuntimeSpec(
            id = GameRuntimes.NATIVE_ROADRASH_V1,
            displayName = "Road Rash",
            activity = RoadRashGameActivity::class.java,
            libraries = listOf("SDL3", "roadrash"),
            entry = "game/ROADRASH/ROADRASH.EXE",
            requiredFiles = listOf("game/road-rash-buttons/esc/esc.png"),
            requiredDirs = listOf(
                "game/ROADRASH",
                "game/road-rash-buttons",
            ),
            arguments = listOf(
                NativeArgument("--assets", NativeArgumentValue.GameRelative("game/ROADRASH")),
                NativeArgument("--ui-art", NativeArgumentValue.GameRelative("game/road-rash-buttons")),
                NativeArgument("--pref-dir", NativeArgumentValue.SaveDir),
            ),
            license = NativeRuntimeLicense(
                titleKey = "Road Rash 运行时许可",
                asset = "legal/ROADRASH-RUNTIME-LICENSES.txt",
            ),
        ),
        NativeRuntimeSpec(
            id = GameRuntimes.NATIVE_BOUNCE_V1,
            displayName = "Bounce",
            activity = BounceGameActivity::class.java,
            libraries = listOf("SDL3", "bounce_android"),
            entry = "game/data/levels/J2MElvl.001",
            requiredFiles = emptyList(),
            requiredDirs = listOf("game/data"),
            arguments = listOf(
                NativeArgument("--home", NativeArgumentValue.SaveDir),
                NativeArgument("--data", NativeArgumentValue.GameRelative("game/data")),
            ),
            license = NativeRuntimeLicense(
                titleKey = "Bounce RE 许可",
                asset = "legal/BOUNCE-RUNTIME-LICENSES.txt",
            ),
        ),
    )

    val ids: Set<String> by lazy(LazyThreadSafetyMode.NONE) { specs.map { it.id }.toSet() }

    fun find(runtimeId: String?): NativeRuntimeSpec? =
        specs.firstOrNull { it.id == runtimeId }

    /** Validate the installed package and hand the runtime a generic arg list. */
    fun start(context: Context, spec: NativeRuntimeSpec, gameId: String) {
        val installer = GameInstaller(context)
        val gameDir = installer.gameDir(gameId)
        spec.validate(gameDir)
        val saveDir = File(context.filesDir, "saves/$gameId")
        require(saveDir.isDirectory || saveDir.mkdirs()) {
            "Can't create the game's save folder"
        }
        val arguments = ArrayList(spec.launchArguments(gameDir, saveDir))
        context.startActivity(
            Intent(context, spec.activity)
                .putExtra(NativeSdlActivity.EXTRA_RUNTIME_ID, spec.id)
                .putExtra(NativeSdlActivity.EXTRA_GAME_ID, gameId)
                .putStringArrayListExtra(NativeSdlActivity.EXTRA_ARGUMENTS, arguments)
        )
    }
}
