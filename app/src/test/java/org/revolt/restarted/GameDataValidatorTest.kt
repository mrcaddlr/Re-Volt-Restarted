package org.revolt.restarted

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameDataValidatorTest {
    @Test
    fun completeRootHasNoMissingDirectories() {
        val missing = GameDataValidator.missingRequiredDirectories(
            listOf("cars", "levels", "gfx", "sfx", "profiles")
        )
        assertTrue(missing.isEmpty())
    }

    @Test
    fun directoryNamesAreCaseInsensitive() {
        val missing = GameDataValidator.missingRequiredDirectories(
            listOf("CARS", "Levels", "GFX", "SFX")
        )
        assertTrue(missing.isEmpty())
    }

    @Test
    fun reportsEveryMissingRequiredDirectoryInStableOrder() {
        val missing = GameDataValidator.missingRequiredDirectories(listOf("cars", "profiles"))
        assertEquals(listOf("levels", "gfx", "sfx"), missing)
    }

    @Test
    fun ignoresWhitespaceAroundDirectoryNames() {
        val missing = GameDataValidator.missingRequiredDirectories(
            listOf(" cars ", " levels ", " gfx ", " sfx ")
        )
        assertTrue(missing.isEmpty())
    }

    @Test
    fun acceptsOnlyRvglAtInternalStorageRoot() {
        assertTrue(GameDataValidator.isInternalRvglDocumentId("primary:RVGL"))
        assertTrue(GameDataValidator.isInternalRvglDocumentId("primary:rvgl"))
        assertFalse(GameDataValidator.isInternalRvglDocumentId("primary:Games/RVGL"))
        assertFalse(GameDataValidator.isInternalRvglDocumentId("primary:"))
        assertFalse(GameDataValidator.isInternalRvglDocumentId("1234-5678:RVGL"))
        assertFalse(GameDataValidator.isInternalRvglDocumentId(null))
    }
}
