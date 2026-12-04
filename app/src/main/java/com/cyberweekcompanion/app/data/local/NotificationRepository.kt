package com.cyberweekcompanion.app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.cyberweekcompanion.app.data.model.LocalNotification
import com.cyberweekcompanion.app.data.model.NotificationSettings
import com.cyberweekcompanion.app.data.model.NotificationState
import com.cyberweekcompanion.app.data.model.markAllAsRead
import com.cyberweekcompanion.app.data.model.markAsRead
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface NotificationStateStore {
    fun read(): String?
    fun write(value: String)
}

class NotificationRepository(private val store: NotificationStateStore) {
    private val gson = Gson()
    private val mutableState = MutableStateFlow(load())
    val state: StateFlow<NotificationState> = mutableState.asStateFlow()

    @Synchronized fun updateSettings(transform: (NotificationSettings) -> NotificationSettings) {
        persist(mutableState.value.copy(settings = transform(mutableState.value.settings)))
    }

    @Synchronized fun addNotification(item: LocalNotification) {
        if (mutableState.value.items.any { it.id == item.id }) return
        persist(mutableState.value.copy(items = (listOf(item) + mutableState.value.items).take(100)))
    }

    @Synchronized fun markRead(id: String) {
        persist(mutableState.value.copy(items = mutableState.value.items.map { if (it.id == id) it.markAsRead() else it }))
    }

    @Synchronized fun markAllRead() {
        persist(mutableState.value.copy(items = mutableState.value.items.markAllAsRead()))
    }

    @Synchronized fun clearHistory() {
        persist(mutableState.value.copy(items = emptyList()))
    }

    private fun load(): NotificationState = runCatching {
        store.read()?.let { gson.fromJson(it, NotificationState::class.java) } ?: NotificationState()
    }.getOrNull() ?: NotificationState()

    private fun persist(state: NotificationState) {
        store.write(gson.toJson(state))
        mutableState.value = state
    }

    companion object {
        @Volatile private var appRepository: NotificationRepository? = null
        fun get(context: Context): NotificationRepository = appRepository ?: synchronized(this) {
            appRepository ?: NotificationRepository(SharedPreferencesNotificationStateStore(context)).also { appRepository = it }
        }
    }
}

class SharedPreferencesNotificationStateStore(context: Context) : NotificationStateStore {
    private val preferences: SharedPreferences = context.applicationContext.getSharedPreferences("local_notifications_v1", Context.MODE_PRIVATE)
    override fun read(): String? = preferences.getString("notification_state", null)
    override fun write(value: String) { preferences.edit().putString("notification_state", value).apply() }
}
