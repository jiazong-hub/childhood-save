package com.childhoodsave.app

import android.content.Context

enum class AppLanguage { ZH, EN }

/**
 * 启动器语言：跟随系统 / 简体中文 / English。
 *
 * 不修改系统或 Android 资源配置，作为进程级状态被 MainActivity / GameActivity 在 onCreate 开头刷新，
 * 数据包与目录的本地化也读取同一份状态，保证“数据包语言只跟随启动器”。
 */
object LanguageManager {
    const val SYSTEM = "system"
    const val CHINESE = "zh"
    const val ENGLISH = "en"

    private const val PREFS = "childhood_save"
    private const val KEY = "language"

    @Volatile
    var current: AppLanguage = AppLanguage.ZH
        internal set

    fun selected(context: Context): String {
        val value = prefs(context).getString(KEY, SYSTEM)
        return when (value) {
            CHINESE, ENGLISH -> value
            else -> SYSTEM
        }
    }

    /** Activity onCreate 开头调用，按本机选择/系统语言刷新当前语言。 */
    fun apply(context: Context) {
        current = resolve(context)
    }

    fun setSelected(context: Context, selection: String) {
        prefs(context).edit().putString(KEY, selection).apply()
        current = resolve(context)
    }

    private fun resolve(context: Context): AppLanguage =
        resolveLanguage(selected(context), context.resources.configuration.locales[0].language)

    internal fun resolveLanguage(selection: String, systemLanguage: String): AppLanguage = when (selection) {
        CHINESE -> AppLanguage.ZH
        ENGLISH -> AppLanguage.EN
        else -> if (systemLanguage.startsWith("zh")) AppLanguage.ZH else AppLanguage.EN
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
