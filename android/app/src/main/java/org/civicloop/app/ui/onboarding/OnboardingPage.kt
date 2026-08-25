package org.civicloop.app.ui.onboarding

data class OnboardingPage(
    val title: String,
    val subtitle: String? = null,
    val description: String,
    val illustrationType: IllustrationType
)

enum class IllustrationType {
    WELCOME_CITY,
    REPORT_AND_TRACK,
    COMMUNITY_IMPACT
}

val onboardingPages = listOf(
    OnboardingPage(
        title = "Welcome to CivicLoop",
        subtitle = "Cleaner cities. Smarter communities.",
        description = "CivicLoop connects citizens and communities to make waste reporting, collection, and recycling simpler.",
        illustrationType = IllustrationType.WELCOME_CITY
    ),
    OnboardingPage(
        title = "Report. Track. Resolve.",
        subtitle = null,
        description = "Report garbage and illegal dumping, share the location, and stay updated as your report moves toward resolution.",
        illustrationType = IllustrationType.REPORT_AND_TRACK
    ),
    OnboardingPage(
        title = "Track Your Impact",
        subtitle = null,
        description = "Earn Green Points, build better recycling habits, and see how your actions help create cleaner communities.",
        illustrationType = IllustrationType.COMMUNITY_IMPACT
    )
)
