package org.civicloop.app.ui.activity

enum class ActivityFilter(val title: String) {
    ALL("All"),
    REPORTS("Reports"),
    CLASSIFICATIONS("Classifications"),
    COLLECTIONS("Collections")
}

enum class ActivityType {
    REPORT,
    CLASSIFICATION,
    COLLECTION,
    REWARD
}

data class ActivityUiItem(
    val id: String,
    val type: ActivityType,
    val title: String,
    val category: String,
    val description: String? = null,
    val timestamp: Long,
    val status: String,
    val syncStatus: String = "SYNCED", // SYNCED, PENDING, SYNCING, FAILED
    val pointsEarned: Int = 0,
    val imageUrl: String? = null,
    val address: String? = null,
    val targetId: String? = null
)

data class ActivityTimelineSection(
    val title: String, // "Today", "Yesterday", "This Week", "Earlier"
    val items: List<ActivityUiItem>
)

data class ActivitySummaryStats(
    val totalActivities: Int = 0,
    val totalPoints: Int = 0,
    val resolvedReports: Int = 0,
    val pendingSyncCount: Int = 0
)

data class ActivityUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val selectedFilter: ActivityFilter = ActivityFilter.ALL,
    val searchQuery: String = "",
    val activities: List<ActivityUiItem> = emptyList(),
    val filteredActivities: List<ActivityUiItem> = emptyList(),
    val groupedSections: List<ActivityTimelineSection> = emptyList(),
    val stats: ActivitySummaryStats = ActivitySummaryStats(),
    val counts: Map<ActivityFilter, Int> = mapOf(
        ActivityFilter.ALL to 0,
        ActivityFilter.REPORTS to 0,
        ActivityFilter.CLASSIFICATIONS to 0,
        ActivityFilter.COLLECTIONS to 0
    ),
    val errorMessage: String? = null,
    val isOffline: Boolean = false
)
