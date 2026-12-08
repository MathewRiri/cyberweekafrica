package com.cyberweekcompanion.app.data.model

fun formatAppVersion(versionName: String?): String =
    "V" + (versionName?.trim()?.removePrefix("V")?.takeIf(String::isNotBlank) ?: "Unavailable")
