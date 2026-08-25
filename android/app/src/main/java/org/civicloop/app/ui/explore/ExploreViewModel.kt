package org.civicloop.app.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.civicloop.app.data.explore.ExploreCollectionPoint
import org.civicloop.app.data.explore.ExploreFilter
import org.civicloop.app.data.explore.ExploreMode
import org.civicloop.app.data.explore.ExploreRepository
import org.civicloop.app.data.explore.ExploreWasteReport
import org.civicloop.app.data.explore.UserLocation
import org.civicloop.app.data.explore.calculateHaversineDistanceMeters
import org.civicloop.app.data.explore.formatGeoDistance

class ExploreViewModel(
    private val exploreRepository: ExploreRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState(isLoading = true))
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        observeDataStreams()
        refreshData()
    }

    private fun observeDataStreams() {
        exploreRepository.getCollectionPointsStream()
            .onEach { points ->
                _uiState.update { current ->
                    val recalculated = recalculateDistancesForPoints(points, current.userLocation)
                    val filtered = applyFilterAndSearch(
                        points = recalculated,
                        reports = current.allReports,
                        filter = current.selectedFilter,
                        query = current.searchQuery
                    )
                    current.copy(
                        allCollectionPoints = recalculated,
                        displayedCollectionPoints = filtered.first,
                        isLoading = false,
                        lastUpdated = exploreRepository.getLastUpdatedTimestamp() ?: current.lastUpdated
                    )
                }
            }
            .catch { error ->
                _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
            }
            .launchIn(viewModelScope)

        exploreRepository.getNearbyReportsStream()
            .onEach { reports ->
                _uiState.update { current ->
                    val recalculated = recalculateDistancesForReports(reports, current.userLocation)
                    val filtered = applyFilterAndSearch(
                        points = current.allCollectionPoints,
                        reports = recalculated,
                        filter = current.selectedFilter,
                        query = current.searchQuery
                    )
                    current.copy(
                        allReports = recalculated,
                        displayedReports = filtered.second
                    )
                }
            }
            .catch { error ->
                _uiState.update { it.copy(errorMessage = error.message) }
            }
            .launchIn(viewModelScope)
    }

    fun refreshData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val userLoc = _uiState.value.userLocation
            val result = exploreRepository.refreshNearbyLocations(
                userLat = userLoc?.latitude,
                userLng = userLoc?.longitude
            )
            result.onSuccess {
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        isOffline = false,
                        lastUpdated = exploreRepository.getLastUpdatedTimestamp() ?: System.currentTimeMillis()
                    )
                }
            }.onFailure { err ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        isOffline = true,
                        errorMessage = "Unable to refresh nearby locations. Showing cached data."
                    )
                }
            }
        }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _uiState.update { it.copy(searchQuery = newQuery) }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350L) // 350ms debounce
            applyCurrentFilters()
        }
    }

    fun clearSearch() {
        _uiState.update { it.copy(searchQuery = "") }
        applyCurrentFilters()
    }

    fun onFilterSelected(filter: ExploreFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
        applyCurrentFilters()
    }

    fun setMode(mode: ExploreMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun selectCollectionPoint(point: ExploreCollectionPoint?) {
        _uiState.update {
            it.copy(
                selectedCollectionPoint = point,
                selectedReport = null
            )
        }
    }

    fun selectReport(report: ExploreWasteReport?) {
        _uiState.update {
            it.copy(
                selectedReport = report,
                selectedCollectionPoint = null
            )
        }
    }

    fun clearSelection() {
        _uiState.update {
            it.copy(
                selectedCollectionPoint = null,
                selectedReport = null
            )
        }
    }

    fun updateUserLocation(lat: Double, lng: Double, accuracy: Float = 5f) {
        val newLoc = UserLocation(latitude = lat, longitude = lng, accuracyMeters = accuracy)
        _uiState.update { current ->
            val updatedPoints = recalculateDistancesForPoints(current.allCollectionPoints, newLoc)
            val updatedReports = recalculateDistancesForReports(current.allReports, newLoc)
            val filtered = applyFilterAndSearch(
                points = updatedPoints,
                reports = updatedReports,
                filter = current.selectedFilter,
                query = current.searchQuery
            )
            current.copy(
                userLocation = newLoc,
                hasLocationPermission = true,
                allCollectionPoints = updatedPoints,
                displayedCollectionPoints = filtered.first,
                allReports = updatedReports,
                displayedReports = filtered.second
            )
        }
    }

    fun setLocationPermissionGranted(granted: Boolean) {
        _uiState.update { it.copy(hasLocationPermission = granted) }
        if (granted && _uiState.value.userLocation == null) {
            // Default center coordinate until active GPS fix arrives
            updateUserLocation(12.9750, 77.6050, 10f)
        }
    }

    private fun applyCurrentFilters() {
        val current = _uiState.value
        val (filteredPoints, filteredReports) = applyFilterAndSearch(
            points = current.allCollectionPoints,
            reports = current.allReports,
            filter = current.selectedFilter,
            query = current.searchQuery
        )
        _uiState.update {
            it.copy(
                displayedCollectionPoints = filteredPoints,
                displayedReports = filteredReports
            )
        }
    }

    private fun applyFilterAndSearch(
        points: List<ExploreCollectionPoint>,
        reports: List<ExploreWasteReport>,
        filter: ExploreFilter,
        query: String
    ): Pair<List<ExploreCollectionPoint>, List<ExploreWasteReport>> {
        val cleanQuery = query.trim().lowercase()

        // 1. Filter Collection Points
        val matchingPoints = points.filter { point ->
            val matchesSearch = cleanQuery.isEmpty() ||
                    point.name.lowercase().contains(cleanQuery) ||
                    point.address.lowercase().contains(cleanQuery) ||
                    point.type.lowercase().contains(cleanQuery) ||
                    point.ward.lowercase().contains(cleanQuery) ||
                    point.acceptedWaste.any { it.lowercase().contains(cleanQuery) }

            val matchesFilter = when (filter) {
                ExploreFilter.All -> true
                ExploreFilter.CollectionPoints -> true
                ExploreFilter.WasteReports -> false
                ExploreFilter.Plastic -> point.acceptedWaste.any { it.contains("Plastic", ignoreCase = true) }
                ExploreFilter.Paper -> point.acceptedWaste.any { it.contains("Paper", ignoreCase = true) }
                ExploreFilter.Glass -> point.acceptedWaste.any { it.contains("Glass", ignoreCase = true) }
                ExploreFilter.Metal -> point.acceptedWaste.any { it.contains("Metal", ignoreCase = true) }
                ExploreFilter.EWaste -> point.acceptedWaste.any { it.contains("E-Waste", ignoreCase = true) || point.type.contains("E-Waste", ignoreCase = true) }
                ExploreFilter.Organic -> point.acceptedWaste.any { it.contains("Organic", ignoreCase = true) || point.type.contains("Organic", ignoreCase = true) || point.type.contains("Compost", ignoreCase = true) }
                ExploreFilter.Hazardous -> point.acceptedWaste.any { it.contains("Hazardous", ignoreCase = true) }
            }

            matchesSearch && matchesFilter
        }.sortedBy { it.distanceMeters }

        // 2. Filter Waste Reports
        val matchingReports = reports.filter { report ->
            val matchesSearch = cleanQuery.isEmpty() ||
                    report.category.lowercase().contains(cleanQuery) ||
                    report.description.lowercase().contains(cleanQuery) ||
                    report.address.lowercase().contains(cleanQuery) ||
                    report.ward.lowercase().contains(cleanQuery)

            val matchesFilter = when (filter) {
                ExploreFilter.All -> true
                ExploreFilter.CollectionPoints -> false
                ExploreFilter.WasteReports -> true
                ExploreFilter.Plastic -> report.category.contains("Recyclable", ignoreCase = true) || report.category.contains("Plastic", ignoreCase = true)
                ExploreFilter.Paper -> report.category.contains("Paper", ignoreCase = true) || report.category.contains("Recyclable", ignoreCase = true)
                ExploreFilter.Glass -> report.category.contains("Glass", ignoreCase = true) || report.category.contains("Recyclable", ignoreCase = true)
                ExploreFilter.Metal -> report.category.contains("Metal", ignoreCase = true) || report.category.contains("Recyclable", ignoreCase = true)
                ExploreFilter.EWaste -> report.category.contains("E-Waste", ignoreCase = true)
                ExploreFilter.Organic -> report.category.contains("Organic", ignoreCase = true)
                ExploreFilter.Hazardous -> report.category.contains("Hazardous", ignoreCase = true)
            }

            matchesSearch && matchesFilter
        }.sortedBy { it.distanceMeters }

        return Pair(matchingPoints, matchingReports)
    }

    private fun recalculateDistancesForPoints(
        points: List<ExploreCollectionPoint>,
        userLoc: UserLocation?
    ): List<ExploreCollectionPoint> {
        val lat = userLoc?.latitude ?: 12.9750
        val lng = userLoc?.longitude ?: 77.6050
        return points.map { pt ->
            val dist = calculateHaversineDistanceMeters(lat, lng, pt.latitude, pt.longitude)
            pt.copy(
                distanceMeters = dist,
                formattedDistance = formatGeoDistance(dist)
            )
        }
    }

    private fun recalculateDistancesForReports(
        reports: List<ExploreWasteReport>,
        userLoc: UserLocation?
    ): List<ExploreWasteReport> {
        val lat = userLoc?.latitude ?: 12.9750
        val lng = userLoc?.longitude ?: 77.6050
        return reports.map { rep ->
            val dist = calculateHaversineDistanceMeters(lat, lng, rep.latitude, rep.longitude)
            rep.copy(
                distanceMeters = dist,
                formattedDistance = formatGeoDistance(dist)
            )
        }
    }
}
