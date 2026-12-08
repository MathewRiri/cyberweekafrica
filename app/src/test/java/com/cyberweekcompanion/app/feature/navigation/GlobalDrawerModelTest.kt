package com.cyberweekcompanion.app.feature.navigation

import com.cyberweekcompanion.app.ui.navigation.AppDestination
import com.cyberweekcompanion.app.ui.navigation.bottomNavigationDestinations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlobalDrawerModelTest {
    @Test fun menuIncludesSecondaryFeaturesWithoutDuplicatingBottomDestinations() {
        val entries = drawerMenuEntries()
        assertEquals(11, entries.size)
        assertEquals(entries.size, entries.map { it.destination }.distinct().size)
        assertEquals(listOf("ACCOUNT", "ACCOUNT", "EXPLORE THE EVENT", "EXPLORE THE EVENT", "EXPLORE THE EVENT", "EXPLORE THE EVENT", "EXPLORE THE EVENT", "EXPLORE THE EVENT", "APP", "APP", "APP"), entries.map { it.section })
        assertTrue(entries.none { it.label in bottomNavigationDestinations.map(AppDestination::label) })
        assertEquals("Gallery", entries.single { it.destination == DrawerDestination.GALLERY }.label)
        assertEquals("KICC Amphitheatre map", entries.single { it.destination == DrawerDestination.VENUE_MAP }.label)
        assertTrue(entries.none { it.label == "Chat Room" || it.label == "Chat" })
        assertEquals("FAQ & Event Information", entries.single { it.destination == DrawerDestination.FAQ }.label)
    }

    @Test fun notificationBadgeIsLiveCountFriendlyAndHiddenAtZero() {
        assertNull(notificationBadgeLabel(0))
        assertNull(notificationBadgeLabel(-1))
        assertEquals("3", notificationBadgeLabel(3))
        assertEquals("99", notificationBadgeLabel(99))
        assertEquals("99+", notificationBadgeLabel(100))
        assertFalse(notificationBadgeLabel(0) != null)
    }
}
