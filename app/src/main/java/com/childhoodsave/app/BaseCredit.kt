package com.childhoodsave.app

/** Optional "base" credit is a GitHub owner/repo slug, never an arbitrary URL. */
internal object BaseCredit {
    private val repo = Regex("^[A-Za-z0-9][A-Za-z0-9-]{0,38}/[A-Za-z0-9._-]{1,100}$")

    fun isValid(value: String): Boolean =
        !value.lowercase().endsWith(".git") &&
            value.substringAfter('/', "").let { it != "." && it != ".." } &&
            repo.matches(value)

    fun githubUrl(value: String): String? =
        value.takeIf(::isValid)?.let { "https://github.com/$it" }
}
