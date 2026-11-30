package io.github.supermonster003.autojs6.plugin.r8compiler

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HostAppearanceCopyTest {
    private val appearance = ResolvedAppearance("zh-Hans", true, -8_531, -14_575_885, false)

    @Test
    fun aCompleteCopySurvivesTheRoundTrip() {
        listOf(true, false).forEach { dark ->
            listOf(true, false).forEach { followsSystem ->
                val stored = appearance.copy(night = dark, followsSystem = followsSystem)
                assertEquals(stored, HostAppearanceCopy.fromStored(HostAppearanceCopy.entries(stored)))
            }
        }
    }

    @Test
    fun aMissingPartIsNoCopy() {
        val entries = HostAppearanceCopy.entries(appearance)
        assertEquals(5, entries.size)
        entries.keys.forEach { key -> assertNull(key, HostAppearanceCopy.fromStored(entries - key)) }
        assertNull(HostAppearanceCopy.fromStored(emptyMap<String, Any>()))
    }

    @Test
    fun aPartOfAnotherTypeIsNoCopy() {
        val entries = HostAppearanceCopy.entries(appearance)
        entries.keys.forEach { key ->
            assertNull(key, HostAppearanceCopy.fromStored(entries + (key to setOf("other"))))
        }
        assertNull(HostAppearanceCopy.fromStored(entries + ("language" to "")))
    }
}
