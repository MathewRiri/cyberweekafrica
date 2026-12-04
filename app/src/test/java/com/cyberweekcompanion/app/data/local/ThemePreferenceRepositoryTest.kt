package com.cyberweekcompanion.app.data.local

import com.cyberweekcompanion.app.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemePreferenceRepositoryTest {
    private class MemoryStore : ThemePreferenceStore {
        var stored: String? = null
        override fun read() = stored
        override fun write(value: String) { stored = value }
    }

    @Test fun themeSelectionPersistsAcrossRepositoryReloads() {
        val store = MemoryStore()
        val first = ThemePreferenceRepository(store)
        assertEquals(ThemeMode.SYSTEM, first.mode.value)
        first.set(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, ThemePreferenceRepository(store).mode.value)
        first.set(ThemeMode.LIGHT)
        assertEquals(ThemeMode.LIGHT, ThemePreferenceRepository(store).mode.value)
    }

    @Test fun invalidStoredThemeFallsBackToSystem() {
        val store = MemoryStore().apply { stored = "AUTO_BRIGHT" }
        assertEquals(ThemeMode.SYSTEM, ThemePreferenceRepository(store).mode.value)
    }
}
