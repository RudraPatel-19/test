package org.civicloop.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.civicloop.app.data.local.SessionManager
import org.civicloop.app.data.local.UserDao
import org.civicloop.app.data.repository.HomeRepository
import java.util.Calendar

class HomeViewModel(
    private val sessionManager: SessionManager,
    private val userDao: UserDao,
    private val homeRepository: HomeRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadHomeData()
    }

    fun loadHomeData() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                // Ensure initial seed data exists for collection points
                homeRepository.seedInitialDataIfEmpty()

                // Observe local authenticated session
                sessionManager.userSession.collectLatest { session ->
                    if (session.isLoggedIn && !session.userId.isNullOrEmpty()) {
                        val userId = session.userId
                        val user = userDao.findById(userId)
                        val displayName = user?.name ?: session.userName ?: "Citizen"
                        val initials = computeInitials(displayName)
                        val greeting = computeGreeting()

                        _uiState.update {
                            it.copy(
                                userId = userId,
                                userName = displayName,
                                userInitials = initials,
                                greeting = greeting,
                                isLoading = false,
                                errorMessage = null
                            )
                        }

                        // Collect user impact stats reactively from Room Flow
                        launch {
                            homeRepository.getUserStats(userId)
                                .catch { e ->
                                    _uiState.update { it.copy(errorMessage = "We couldn't load your activity.") }
                                }
                                .collect { stats ->
                                    _uiState.update { it.copy(stats = stats) }
                                }
                        }

                        // Collect recent activities reactively from Room Flow
                        launch {
                            homeRepository.getRecentActivities(userId, limit = 4)
                                .catch { e ->
                                    // Log or handle safely
                                }
                                .collect { activities ->
                                    _uiState.update { it.copy(recentActivities = activities) }
                                }
                        }

                        // Collect nearby collection points from Room Flow
                        launch {
                            homeRepository.getNearbyCollectionPoints(limit = 3)
                                .catch { /* ignore */ }
                                .collect { points ->
                                    _uiState.update { it.copy(collectionPoints = points) }
                                }
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                userName = "Citizen",
                                userInitials = "C",
                                greeting = computeGreeting()
                            )
                        }
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "We couldn't load your activity."
                    )
                }
            }
        }
    }

    fun selectTab(tab: HomeNavigationTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun signOut(onComplete: () -> Unit) {
        viewModelScope.launch {
            sessionManager.clearSession()
            onComplete()
        }
    }

    private fun computeInitials(name: String): String {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return "C"
        val parts = trimmed.split("\\s+".toRegex()).filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first().uppercaseChar()}${parts[1].first().uppercaseChar()}"
            parts.isNotEmpty() && parts[0].length >= 2 -> parts[0].substring(0, 2).uppercase()
            parts.isNotEmpty() -> parts[0].first().uppercaseChar().toString()
            else -> "C"
        }
    }

    private fun computeGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }
}
