package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
}
