package com.cyberweekcompanion.app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.cyberweekcompanion.app.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface ThemePreferenceStore {
    fun read(): String?
    fun write(value: String)
}

class ThemePreferenceRepository(private val store: ThemePreferenceStore) {
    private val mutableMode = MutableStateFlow(load())
    val mode: StateFlow<ThemeMode> = mutableMode.asStateFlow()

    @Synchronized fun set(mode: ThemeMode) {
        store.write(mode.name)
        mutableMode.value = mode
    }

    private fun load() = store.read()?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM

    companion object {
        @Volatile private var appRepository: ThemePreferenceRepository? = null
        fun get(context: Context): ThemePreferenceRepository = appRepository ?: synchronized(this) {
            appRepository ?: ThemePreferenceRepository(SharedPreferencesThemePreferenceStore(context)).also { appRepository = it }
        }
    }
}

class SharedPreferencesThemePreferenceStore(context: Context) : ThemePreferenceStore {
    private val preferences: SharedPreferences = context.applicationContext.getSharedPreferences("account_preferences_v1", Context.MODE_PRIVATE)
    override fun read(): String? = preferences.getString("theme_mode", null)
    override fun write(value: String) { preferences.edit().putString("theme_mode", value).apply() }
}
