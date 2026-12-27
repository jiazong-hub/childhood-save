package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DownloadSourceTest {
    @Test
    fun automaticPreferenceTriesGiteeBeforeGithub() {
        assertEquals(
            listOf(DownloadSource.GITEE, DownloadSource.GITHUB),
            DownloadSource.AUTO.orderedChoices()
        )
    }

    @Test
    fun manualPreferenceDoesNotFallBackToAnotherSource() {
        assertEquals(listOf(DownloadSource.GITEE), DownloadSource.GITEE.orderedChoices())
        assertEquals(listOf(DownloadSource.GITHUB), DownloadSource.GITHUB.orderedChoices())
    }

    @Test
    fun alternateConnectsOnlyTheTwoManualSources() {
        assertEquals(DownloadSource.GITHUB, DownloadSourceSettings.alternate(DownloadSource.GITEE))
        assertEquals(DownloadSource.GITEE, DownloadSourceSettings.alternate(DownloadSource.GITHUB))
        assertNull(DownloadSourceSettings.alternate(DownloadSource.AUTO))
        assertNull(DownloadSource.fromKey("unknown"))
    }

    @Test
    fun autoUsesOnlySourcesThatExistForThisGame() {
        assertEquals(
            listOf(DownloadSource.GITEE, DownloadSource.GITHUB),
            planDownloadSources(
                DownloadSource.AUTO,
                setOf(DownloadSource.GITEE, DownloadSource.GITHUB)
            ).attempts
        )
        assertEquals(
            listOf(DownloadSource.GITHUB),
            planDownloadSources(DownloadSource.AUTO, setOf(DownloadSource.GITHUB)).attempts
        )
        assertNull(planDownloadSources(DownloadSource.AUTO, setOf(DownloadSource.GITHUB)).switchTo)
    }

    @Test
    fun manualGiteeOffersGithubWhenTheGameHasNoGiteeMirror() {
        val plan = planDownloadSources(DownloadSource.GITEE, setOf(DownloadSource.GITHUB))
        assertTrue(plan.attempts.isEmpty())
        assertEquals(DownloadSource.GITHUB, plan.switchTo)
    }

    @Test
    fun manualGithubOnGithubOnlyGameStartsWithoutAskingToSwitch() {
        val plan = planDownloadSources(DownloadSource.GITHUB, setOf(DownloadSource.GITHUB))
        assertEquals(listOf(DownloadSource.GITHUB), plan.attempts)
        assertNull(plan.switchTo)
    }

    @Test
    fun failedSourceOnlyOffersAnAlternateThatActuallyExists() {
        assertEquals(
            DownloadSource.GITHUB,
            alternativeDownloadSource(
                DownloadSource.GITEE,
                setOf(DownloadSource.GITEE, DownloadSource.GITHUB)
            )
        )
        assertNull(alternativeDownloadSource(DownloadSource.GITHUB, setOf(DownloadSource.GITHUB)))
        assertNull(alternativeDownloadSource(DownloadSource.GITEE, setOf(DownloadSource.GITEE)))
        assertNull(alternativeDownloadSource(DownloadSource.AUTO, setOf(DownloadSource.GITHUB)))
    }

    @Test
    fun verifiedDownloadReportsOnlyTheAddressesItContains() {
        val hash = "a".repeat(64)
        val githubOnly = VerifiedDownload(
            "https://github.com/example/game/releases/download/v1/game.csgame", 100, hash
        )
        assertEquals(setOf(DownloadSource.GITHUB), githubOnly.availableSources())
        assertNull(githubOnly.sourceUrl(DownloadSource.GITEE))

        val mirrored = VerifiedDownload(
            "https://github.com/example/game/releases/download/v1/game.csgame", 100, hash,
            mapOf("gitee" to "https://gitee.com/example/mirror/raw/master/files/game.csgame")
        )
        assertEquals(
            setOf(DownloadSource.GITEE, DownloadSource.GITHUB),
            mirrored.availableSources()
        )
    }
}
