package com.cyberweekcompanion.app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.cyberweekcompanion.app.data.model.OnboardingState
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface OnboardingStateStore {
    fun read(): String?
    fun write(value: String)
}

class OnboardingRepository(private val store: OnboardingStateStore) {
    private val gson = Gson()
    private val mutableState = MutableStateFlow(load())
    val state: StateFlow<OnboardingState> = mutableState.asStateFlow()

    @Synchronized fun evaluateFirstStartup(firstInstallTime: Long, lastUpdateTime: Long) {
        if (mutableState.value.startupEvaluated) return
        val isExistingInstallUpgrade = lastUpdateTime - firstInstallTime > INSTALL_UPDATE_GRACE_MILLIS
        update {
            it.copy(
                startupEvaluated = true,
                onboardingCompleted = isExistingInstallUpgrade,
                onboardingSkipped = isExistingInstallUpgrade,
                profileIntroductionSkipped = isExistingInstallUpgrade,
                initialProfileRequired = !isExistingInstallUpgrade
            )
        }
    }

    @Synchronized fun completeOnboarding() = update { it.copy(onboardingCompleted = true, onboardingSkipped = false) }
    @Synchronized fun skipOnboarding() = update {
        it.copy(onboardingCompleted = false, onboardingSkipped = true, profileIntroductionSkipped = true)
    }
    @Synchronized fun completeProfileIntroduction() = update { it.copy(profileIntroductionCompleted = true, profileIntroductionSkipped = false) }
    @Synchronized fun skipProfileIntroduction() = update { it.copy(profileIntroductionSkipped = true) }
    @Synchronized fun markNotificationEducationShown() = update { it.copy(notificationEducationShown = true) }
    @Synchronized fun dismissFirstUseGuidance() = update { it.copy(firstUseGuidanceDismissed = true) }
    @Synchronized fun dismissGuidance(feature: String) = update { it.copy(dismissedGuidance = it.dismissedGuidance + feature) }

    @Synchronized fun replayOnboarding() = update {
        it.copy(onboardingCompleted = false, onboardingSkipped = false)
    }

    private fun update(transform: (OnboardingState) -> OnboardingState) {
        val next = transform(mutableState.value)
        store.write(gson.toJson(next))
        mutableState.value = next
    }

    private fun load(): OnboardingState = runCatching {
        store.read()?.let { gson.fromJson(it, OnboardingState::class.java) } ?: OnboardingState()
    }.getOrNull() ?: OnboardingState()

    companion object {
        private const val INSTALL_UPDATE_GRACE_MILLIS = 60_000L
        @Volatile private var appRepository: OnboardingRepository? = null
        fun get(context: Context): OnboardingRepository = appRepository ?: synchronized(this) {
            appRepository ?: OnboardingRepository(SharedPreferencesOnboardingStateStore(context)).also { appRepository = it }
        }
    }
}

class SharedPreferencesOnboardingStateStore(context: Context) : OnboardingStateStore {
    private val preferences: SharedPreferences = context.applicationContext.getSharedPreferences("onboarding_state_v1", Context.MODE_PRIVATE)
    override fun read(): String? = preferences.getString("state", null)
    override fun write(value: String) { preferences.edit().putString("state", value).apply() }
}
