package com.cyberweekcompanion.app.feature.navigation

enum class DrawerDestination {
    ACCOUNT, NOTIFICATIONS, SPEAKERS, PARTNERS, EXHIBITION, NETWORKING, VENUE_MAP, GALLERY, FAQ, APP_SETTINGS, ABOUT
}

data class DrawerMenuEntry(val section: String, val label: String, val destination: DrawerDestination)

fun drawerMenuEntries(): List<DrawerMenuEntry> = listOf(
    DrawerMenuEntry("ACCOUNT", "Account & Profile", DrawerDestination.ACCOUNT),
    DrawerMenuEntry("ACCOUNT", "Notifications", DrawerDestination.NOTIFICATIONS),
    DrawerMenuEntry("EXPLORE THE EVENT", "Speakers", DrawerDestination.SPEAKERS),
    DrawerMenuEntry("EXPLORE THE EVENT", "Partners & Sponsors", DrawerDestination.PARTNERS),
    DrawerMenuEntry("EXPLORE THE EVENT", "Exhibition Centre", DrawerDestination.EXHIBITION),
    DrawerMenuEntry("EXPLORE THE EVENT", "Networking Programme", DrawerDestination.NETWORKING),
    DrawerMenuEntry("EXPLORE THE EVENT", "KICC Amphitheatre map", DrawerDestination.VENUE_MAP),
    DrawerMenuEntry("EXPLORE THE EVENT", "Gallery", DrawerDestination.GALLERY),
    DrawerMenuEntry("APP", "FAQ & Event Information", DrawerDestination.FAQ),
    DrawerMenuEntry("APP", "App Settings", DrawerDestination.APP_SETTINGS),
    DrawerMenuEntry("APP", "About CyberWeek Africa", DrawerDestination.ABOUT)
)

fun notificationBadgeLabel(unreadCount: Int): String? = when {
    unreadCount <= 0 -> null
    unreadCount > 99 -> "99+"
    else -> unreadCount.toString()
}
