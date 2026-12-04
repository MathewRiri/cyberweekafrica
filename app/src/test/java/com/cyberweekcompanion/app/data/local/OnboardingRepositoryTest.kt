package com.cyberweekcompanion.app.data.local

import com.cyberweekcompanion.app.data.model.shouldOfferProfileIntroduction
import com.cyberweekcompanion.app.data.model.shouldRequireInitialProfile
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingRepositoryTest {
    private class MemoryStore : OnboardingStateStore {
        var value: String? = null
        override fun read() = value
        override fun write(value: String) { this.value = value }
    }

    @Test fun freshInstallShowsOnboardingAndPersistsCompletion() {
        val store = MemoryStore()
        val repository = OnboardingRepository(store)
        repository.evaluateFirstStartup(firstInstallTime = 1_000, lastUpdateTime = 1_000)
        assertTrue(repository.state.value.shouldShowOnboarding)
        repository.completeOnboarding()
        val restored = OnboardingRepository(store)
        assertFalse(restored.state.value.shouldShowOnboarding)
        assertTrue(restored.state.value.shouldShowProfileIntroduction)
    }

    @Test fun skipAndReturningUpgradeDoNotForceOnboardingOrProfileSetup() {
        val freshStore = MemoryStore()
        val fresh = OnboardingRepository(freshStore)
        fresh.evaluateFirstStartup(10_000, 10_000)
        fresh.skipOnboarding()
        val skipped = OnboardingRepository(freshStore).state.value
        assertFalse(skipped.shouldShowOnboarding)
        assertFalse(skipped.shouldShowProfileIntroduction)
        assertFalse(skipped.shouldShowNotificationEducation)

        val upgrade = OnboardingRepository(MemoryStore())
        upgrade.evaluateFirstStartup(firstInstallTime = 10_000, lastUpdateTime = 900_000)
        assertFalse(upgrade.state.value.shouldShowOnboarding)
        assertFalse(upgrade.state.value.shouldShowProfileIntroduction)
    }

    @Test fun profileIntroductionAndPermissionEducationAreOptionalAndPersistedOnce() {
        val store = MemoryStore()
        val repository = OnboardingRepository(store)
        repository.evaluateFirstStartup(1, 1)
        repository.completeOnboarding()
        assertTrue(repository.state.value.shouldOfferProfileIntroduction(profileExists = false))
        assertFalse(repository.state.value.shouldOfferProfileIntroduction(profileExists = true))
        repository.skipProfileIntroduction()
        assertFalse(OnboardingRepository(store).state.value.shouldShowProfileIntroduction)
        assertTrue(OnboardingRepository(store).state.value.shouldShowNotificationEducation)
        repository.markNotificationEducationShown()
        assertFalse(OnboardingRepository(store).state.value.shouldShowNotificationEducation)
    }

    @Test fun replayShowsIntroductionAgainWithoutResettingOtherOnboardingChoices() {
        val store = MemoryStore()
        val repository = OnboardingRepository(store)
        repository.evaluateFirstStartup(1, 1)
        repository.completeOnboarding()
        repository.skipProfileIntroduction()
        repository.markNotificationEducationShown()
        repository.dismissFirstUseGuidance()
        repository.replayOnboarding()
        val restored = OnboardingRepository(store).state.value
        assertTrue(restored.shouldShowOnboarding)
        assertTrue(restored.profileIntroductionSkipped)
        assertTrue(restored.notificationEducationShown)
        assertTrue(restored.firstUseGuidanceDismissed)
    }

    @Test fun contextualGuidanceDismissalPersistsAcrossRepositoryRestart() {
        val store = MemoryStore()
        val repository = OnboardingRepository(store)
        repository.dismissGuidance("agenda")
        val restored = OnboardingRepository(store).state.value
        assertTrue("agenda" in restored.dismissedGuidance)
        assertFalse("networking" in restored.dismissedGuidance)
    }

    @Test fun firstInstallRequiresProfileEvenWhenWelcomeIsSkipped() {
        val repository = OnboardingRepository(MemoryStore())
        repository.evaluateFirstStartup(10_000, 10_000)
        assertTrue(repository.state.value.shouldRequireInitialProfile(profileExists = false))
        repository.skipOnboarding()
        assertTrue(repository.state.value.shouldRequireInitialProfile(profileExists = false))
        assertFalse(repository.state.value.shouldRequireInitialProfile(profileExists = true))
    }

    @Test fun existingInstallUpgradeDoesNotRequireProfileCreation() {
        val repository = OnboardingRepository(MemoryStore())
        repository.evaluateFirstStartup(firstInstallTime = 10_000, lastUpdateTime = 900_000)
        assertFalse(repository.state.value.shouldRequireInitialProfile(profileExists = false))
    }
}
