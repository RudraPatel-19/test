package org.civicloop.app.ui.explore.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.civicloop.app.data.explore.ExploreCollectionPoint
import org.civicloop.app.data.explore.ExploreRepository
import org.civicloop.app.data.explore.UserLocation
import org.civicloop.app.data.explore.calculateHaversineDistanceMeters
import org.civicloop.app.data.explore.formatGeoDistance

sealed interface CollectionPointDetailsUiState {
    data object Loading : CollectionPointDetailsUiState

    data class Success(
        val collectionPoint: ExploreCollectionPoint,
        val userLocation: UserLocation?,
        val distanceMeters: Double?,
        val formattedDistance: String,
        val isOfflineCached: Boolean,
        val lastUpdatedTimestamp: Long?
    ) : CollectionPointDetailsUiState

    data class Error(
        val message: String
    ) : CollectionPointDetailsUiState
}

class CollectionPointDetailsViewModel(
    private val collectionPointId: String,
    private val exploreRepository: ExploreRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CollectionPointDetailsUiState>(CollectionPointDetailsUiState.Loading)
    val uiState: StateFlow<CollectionPointDetailsUiState> = _uiState.asStateFlow()

    private var currentUserLocation: UserLocation? = null

    init {
        loadCollectionPoint()
    }

    fun loadCollectionPoint() {
        _uiState.value = CollectionPointDetailsUiState.Loading
        viewModelScope.launch {
            exploreRepository.getCollectionPointById(collectionPointId)
                .catch { e ->
                    _uiState.value = CollectionPointDetailsUiState.Error(
                        message = e.message ?: "Unable to load collection point details. Please check your connection and try again."
                    )
                }
                .collect { point ->
                    if (point == null) {
                        _uiState.value = CollectionPointDetailsUiState.Error(
                            message = "Collection point not found or unavailable."
                        )
                    } else {
                        val distanceMeters: Double? = currentUserLocation?.let { loc ->
                            calculateHaversineDistanceMeters(
                                loc.latitude,
                                loc.longitude,
                                point.latitude,
                                point.longitude
                            )
                        } ?: if (point.distanceMeters > 0) point.distanceMeters else null

                        val formattedDistance = if (distanceMeters != null) {
                            formatGeoDistance(distanceMeters)
                        } else {
                            point.formattedDistance
                        }

                        val lastUpdated = exploreRepository.getLastUpdatedTimestamp()

                        _uiState.update {
                            CollectionPointDetailsUiState.Success(
                                collectionPoint = point,
                                userLocation = currentUserLocation,
                                distanceMeters = distanceMeters,
                                formattedDistance = formattedDistance,
                                isOfflineCached = lastUpdated != null,
                                lastUpdatedTimestamp = lastUpdated
                            )
                        }
                    }
                }
        }
    }

    fun updateUserLocation(latitude: Double, longitude: Double) {
        currentUserLocation = UserLocation(latitude, longitude)
        val currentState = _uiState.value
        if (currentState is CollectionPointDetailsUiState.Success) {
            val point = currentState.collectionPoint
            val dist = calculateHaversineDistanceMeters(
                latitude,
                longitude,
                point.latitude,
                point.longitude
            )
            _uiState.value = currentState.copy(
                userLocation = currentUserLocation,
                distanceMeters = dist,
                formattedDistance = formatGeoDistance(dist)
            )
        }
    }

    fun refresh() {
        loadCollectionPoint()
    }
}

class CollectionPointDetailsViewModelFactory(
    private val collectionPointId: String,
    private val exploreRepository: ExploreRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CollectionPointDetailsViewModel::class.java)) {
            return CollectionPointDetailsViewModel(collectionPointId, exploreRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
