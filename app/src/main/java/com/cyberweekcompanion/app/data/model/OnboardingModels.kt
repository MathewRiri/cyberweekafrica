package com.cyberweekcompanion.app.data.model

data class OnboardingState(
    val startupEvaluated: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val onboardingSkipped: Boolean = false,
    val profileIntroductionCompleted: Boolean = false,
    val profileIntroductionSkipped: Boolean = false,
    val notificationEducationShown: Boolean = false,
    val firstUseGuidanceDismissed: Boolean = false
) {
    val shouldShowOnboarding: Boolean get() = startupEvaluated && !onboardingCompleted && !onboardingSkipped
    val shouldShowProfileIntroduction: Boolean get() = onboardingCompleted && !onboardingSkipped &&
        !profileIntroductionCompleted && !profileIntroductionSkipped
    val shouldShowNotificationEducation: Boolean get() = onboardingCompleted && !onboardingSkipped && !notificationEducationShown
}

fun OnboardingState.shouldOfferProfileIntroduction(profileExists: Boolean): Boolean =
    shouldShowProfileIntroduction && !profileExists
