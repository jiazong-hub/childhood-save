package com.childhoodsave.app

/**
 * Runtime identifiers shared by package validation and the native launcher registry.
 * Adding a native engine means adding its compiled module to the launcher, adding an
 * Activity/registry entry, adding its runtime id here, and declaring the data marker
 * entry that its validator accepts.
 */
object GameRuntimes {
    const val WEB_JS = "web-js"
    const val FLASH_RUFFLE = "flash-ruffle"
    const val NATIVE_ROADRASH_V1 = "native-roadrash-v1"
    const val NATIVE_ROADRASH_ENTRY = "game/ROADRASH/ROADRASH.EXE"
    const val NATIVE_BOUNCE_V1 = "native-bounce-v1"
    const val NATIVE_BOUNCE_DATA_DIR = "game/data"
    const val NATIVE_BOUNCE_ENTRY = "game/data/levels/J2MElvl.001"

    val native: Set<String> = setOf(NATIVE_ROADRASH_V1, NATIVE_BOUNCE_V1)
    val supported: Set<String> = setOf(WEB_JS, FLASH_RUFFLE) + native
}
