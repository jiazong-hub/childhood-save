package com.childhoodsave.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BaseCreditTest {
    @Test
    fun acceptsGithubOwnerRepoSlugAndBuildsFixedHttpsUrl() {
        assertTrue(BaseCredit.isValid("arkits/road-rash"))
        assertTrue(BaseCredit.isValid("SomeOrg/Project_Name.js"))
        assertEquals(
            "https://github.com/arkits/road-rash",
            BaseCredit.githubUrl("arkits/road-rash")
        )
    }

    @Test
    fun rejectsEmptyPartialOrUnsafeValues() {
        for (value in listOf(
            "", "road-rash", "https://github.com/arkits/road-rash",
            "arkits/road-rash/tree/main", "arkits/road-rash.git", "arkits/road rash",
            "-org/repo", "org/."
        )) {
            assertFalse("should reject: $value", BaseCredit.isValid(value))
            assertNull(BaseCredit.githubUrl(value))
        }
    }
}
