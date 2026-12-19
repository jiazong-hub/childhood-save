package com.childhoodsave.app

/**
 * 启动器界面文案的唯一本地化入口。
 *
 * 代码中保留中文原文作为 key（便于对照），英文词典集中在 EnText.kt。
 * 模板用 {0}、{1} 占位，用 trf() 填充参数；不要在调用方散落语言分支。
 */
fun tr(zh: String): String =
    if (LanguageManager.current == AppLanguage.EN) EnText.map[zh] ?: zh else zh

fun trf(template: String, vararg args: Any?): String {
    val text = tr(template)
    if (args.isEmpty()) return text
    return Regex("\\{(\\d+)\\}").replace(text) { match ->
        val index = match.groupValues[1].toIntOrNull()
        if (index != null && index in args.indices) args[index]?.toString() ?: "" else match.value
    }
}
