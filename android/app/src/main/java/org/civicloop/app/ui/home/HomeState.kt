package org.civicloop.app.ui.home

import org.civicloop.app.data.local.CivicActivityEntity
import org.civicloop.app.data.local.CollectionPointEntity
import org.civicloop.app.data.repository.CivicImpactStats

data class HomeUiState(
    val isLoading: Boolean = true,
    val userId: String = "",
    val userName: String = "",
    val userInitials: String = "",
    val greeting: String = "Good morning",
    val stats: CivicImpactStats = CivicImpactStats(),
    val recentActivities: List<CivicActivityEntity> = emptyList(),
    val collectionPoints: List<CollectionPointEntity> = emptyList(),
    val unreadNotificationCount: Int = 0,
    val selectedTab: HomeNavigationTab = HomeNavigationTab.Home,
    val errorMessage: String? = null
)

enum class HomeNavigationTab {
    Home,
    Report,
    Explore,
    Activity,
    Profile
}
