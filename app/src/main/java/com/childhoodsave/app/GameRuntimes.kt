package com.childhoodsave.app

/**
 * Stable runtime identifiers shared by package validation and the runtime registry.
 * Native runtime details (entry, required files, libraries and launch arguments)
 * live in [NativeRuntimeRegistry].
 */
object GameRuntimes {
    const val WEB_JS = "web-js"
    const val FLASH_RUFFLE = "flash-ruffle"
    const val NATIVE_ROADRASH_V1 = "native-roadrash-v1"
    const val NATIVE_BOUNCE_V1 = "native-bounce-v1"

    val native: Set<String> get() = NativeRuntimeRegistry.ids
    val supported: Set<String> get() = setOf(WEB_JS, FLASH_RUFFLE) + native
}
