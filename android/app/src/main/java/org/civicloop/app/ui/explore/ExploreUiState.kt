package org.civicloop.app.ui.explore

import org.civicloop.app.data.explore.ExploreCollectionPoint
import org.civicloop.app.data.explore.ExploreFilter
import org.civicloop.app.data.explore.ExploreMode
import org.civicloop.app.data.explore.ExploreWasteReport
import org.civicloop.app.data.explore.UserLocation

data class ExploreUiState(
    val mode: ExploreMode = ExploreMode.Map,
    val searchQuery: String = "",
    val selectedFilter: ExploreFilter = ExploreFilter.All,
    val allCollectionPoints: List<ExploreCollectionPoint> = emptyList(),
    val displayedCollectionPoints: List<ExploreCollectionPoint> = emptyList(),
    val allReports: List<ExploreWasteReport> = emptyList(),
    val displayedReports: List<ExploreWasteReport> = emptyList(),
    val userLocation: UserLocation? = null,
    val selectedCollectionPoint: ExploreCollectionPoint? = null,
    val selectedReport: ExploreWasteReport? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isOffline: Boolean = false,
    val lastUpdated: Long? = null,
    val hasLocationPermission: Boolean = false
) {
    val totalResultsCount: Int
        get() = when (selectedFilter) {
            ExploreFilter.WasteReports -> displayedReports.size
            ExploreFilter.CollectionPoints -> displayedCollectionPoints.size
            else -> displayedCollectionPoints.size + displayedReports.size
        }

    val isSearchActive: Boolean
        get() = searchQuery.trim().isNotEmpty()

    val isEmptyState: Boolean
        get() = !isLoading && totalResultsCount == 0
}
