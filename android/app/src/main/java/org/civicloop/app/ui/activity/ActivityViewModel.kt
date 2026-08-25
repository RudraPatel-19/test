package org.civicloop.app.ui.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.civicloop.app.data.collection.CollectionRepository
import org.civicloop.app.data.collection.CollectionRequestItem
import org.civicloop.app.data.local.ActivityDao
import org.civicloop.app.data.local.CivicActivityEntity
import org.civicloop.app.data.local.SessionManager
import org.civicloop.app.data.report.LocalReportEntity
import org.civicloop.app.data.report.ReportRepository
import org.civicloop.app.data.waste.WasteRepository
import org.civicloop.app.data.waste.models.WasteClassification
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ActivityViewModel(
    private val reportRepository: ReportRepository,
    private val wasteRepository: WasteRepository,
    private val collectionRepository: CollectionRepository,
    private val activityDao: ActivityDao,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ActivityUiState())
    val uiState: StateFlow<ActivityUiState> = _uiState.asStateFlow()

    private var allAggregatedItems: List<ActivityUiItem> = emptyList()

    init {
        observeAllActivities()
        refresh()
    }

    private fun getCurrentUserId(): String {
        val session = sessionManager.session.value
        return if (session.userId.isNotBlank()) session.userId else "citizen_1"
    }

    private fun observeAllActivities() {
        val userId = getCurrentUserId()

        viewModelScope.launch {
            combine(
                reportRepository.getReportsForUser(userId),
                wasteRepository.observeAllClassifications(),
                collectionRepository.getUserCollectionRequests(userId),
                activityDao.getAllActivitiesForUser(userId)
            ) { reports, classifications, collections, genericActivities ->
                aggregateActivityItems(reports, classifications, collections, genericActivities)
            }.catch { e ->
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }.collect { items ->
                allAggregatedItems = items
                applyFilterAndSearch()
            }
        }
    }

    private fun aggregateActivityItems(
        reports: List<LocalReportEntity>,
        classifications: List<WasteClassification>,
        collections: List<CollectionRequestItem>,
        genericActivities: List<CivicActivityEntity>
    ): List<ActivityUiItem> {
        val aggregatedList = mutableListOf<ActivityUiItem>()
        val seenTargetIds = mutableSetOf<String>()

        // 1. Map Reports
        reports.forEach { report ->
            seenTargetIds.add(report.reportId)
            val isResolved = report.status.equals("RESOLVED", ignoreCase = true)
            aggregatedList.add(
                ActivityUiItem(
                    id = "rep_${report.reportId}",
                    type = ActivityType.REPORT,
                    title = "Reported ${report.category.replace('_', ' ').capitalizeWords()} Waste",
                    category = report.category,
                    description = report.description,
                    timestamp = report.createdAt,
                    status = report.status,
                    syncStatus = report.syncStatus,
                    pointsEarned = if (isResolved) 50 else 40,
                    imageUrl = report.imageUrl ?: report.imageUri,
                    address = report.address,
                    targetId = report.reportId
                )
            )
        }

        // 2. Map Classifications
        classifications.forEach { cls ->
            val clsId = cls.id ?: "cls_${cls.hashCode()}"
            seenTargetIds.add(clsId)
            val parsedTimestamp = parseDateToMillis(cls.createdAt)
            aggregatedList.add(
                ActivityUiItem(
                    id = "cls_$clsId",
                    type = ActivityType.CLASSIFICATION,
                    title = "Classified ${cls.item}",
                    category = cls.category,
                    description = cls.disposalInstruction,
                    timestamp = parsedTimestamp,
                    status = "COMPLETED",
                    syncStatus = "SYNCED",
                    pointsEarned = 10,
                    imageUrl = cls.imageUrl,
                    address = null,
                    targetId = cls.id
                )
            )
        }

        // 3. Map Collection Requests
        collections.forEach { req ->
            seenTargetIds.add(req.id)
            val parsedTimestamp = parseDateToMillis(req.createdAt)
            aggregatedList.add(
                ActivityUiItem(
                    id = "col_${req.id}",
                    type = ActivityType.COLLECTION,
                    title = "Doorstep Pickup for ${req.wasteCategoryName}",
                    category = req.wasteCategoryId,
                    description = "${req.quantity} ${req.unit} · ${req.preferredTimeSlotText}",
                    timestamp = parsedTimestamp,
                    status = req.status,
                    syncStatus = "SYNCED",
                    pointsEarned = 25,
                    imageUrl = null,
                    address = req.address,
                    targetId = req.id
                )
            )
        }

        // 4. Map any generic activities from ActivityDao that haven't been captured
        genericActivities.forEach { act ->
            if (act.type == "POINTS_EARNED" || act.type == "REWARD_CLAIMED") {
                aggregatedList.add(
                    ActivityUiItem(
                        id = "act_${act.id}",
                        type = ActivityType.REWARD,
                        title = act.title,
                        category = act.category,
                        description = "Civic Loop environmental contribution bonus",
                        timestamp = act.timestamp,
                        status = "COMPLETED",
                        syncStatus = "SYNCED",
                        pointsEarned = act.pointsEarned,
                        imageUrl = null,
                        address = null,
                        targetId = null
                    )
                )
            }
        }

        // Sort descending by timestamp
        return aggregatedList.sortedByDescending { it.timestamp }
    }

    private fun parseDateToMillis(dateStr: String?): Long {
        if (dateStr.isNullOrBlank()) return System.currentTimeMillis()
        return try {
            val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            isoFormat.parse(dateStr.substringBefore("."))?.time ?: System.currentTimeMillis()
        } catch (e: Exception) {
            try {
                val ymdFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                ymdFormat.parse(dateStr)?.time ?: System.currentTimeMillis()
            } catch (e2: Exception) {
                System.currentTimeMillis()
            }
        }
    }

    fun setFilter(filter: ActivityFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
        applyFilterAndSearch()
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        applyFilterAndSearch()
    }

    private fun applyFilterAndSearch() {
        val currentFilter = _uiState.value.selectedFilter
        val query = _uiState.value.searchQuery.trim().lowercase(Locale.getDefault())

        // Calculate counts
        val allCount = allAggregatedItems.size
        val reportsCount = allAggregatedItems.count { it.type == ActivityType.REPORT }
        val classificationsCount = allAggregatedItems.count { it.type == ActivityType.CLASSIFICATION }
        val collectionsCount = allAggregatedItems.count { it.type == ActivityType.COLLECTION }

        val countsMap = mapOf(
            ActivityFilter.ALL to allCount,
            ActivityFilter.REPORTS to reportsCount,
            ActivityFilter.CLASSIFICATIONS to classificationsCount,
            ActivityFilter.COLLECTIONS to collectionsCount
        )

        // Filter by tab
        val tabFiltered = when (currentFilter) {
            ActivityFilter.ALL -> allAggregatedItems
            ActivityFilter.REPORTS -> allAggregatedItems.filter { it.type == ActivityType.REPORT }
            ActivityFilter.CLASSIFICATIONS -> allAggregatedItems.filter { it.type == ActivityType.CLASSIFICATION }
            ActivityFilter.COLLECTIONS -> allAggregatedItems.filter { it.type == ActivityType.COLLECTION }
        }

        // Filter by search query
        val searchFiltered = if (query.isBlank()) {
            tabFiltered
        } else {
            tabFiltered.filter { item ->
                item.title.lowercase(Locale.getDefault()).contains(query) ||
                        item.category.lowercase(Locale.getDefault()).contains(query) ||
                        (item.description?.lowercase(Locale.getDefault())?.contains(query) == true) ||
                        (item.address?.lowercase(Locale.getDefault())?.contains(query) == true) ||
                        (item.targetId?.lowercase(Locale.getDefault())?.contains(query) == true) ||
                        item.status.lowercase(Locale.getDefault()).contains(query)
            }
        }

        // Calculate summary stats
        val totalPoints = allAggregatedItems.sumOf { it.pointsEarned }
        val resolvedCount = allAggregatedItems.count {
            it.status.equals("RESOLVED", ignoreCase = true) ||
                    it.status.equals("COLLECTED", ignoreCase = true) ||
                    it.status.equals("COMPLETED", ignoreCase = true)
        }
        val pendingSyncCount = allAggregatedItems.count {
            it.syncStatus.equals("PENDING", ignoreCase = true) ||
                    it.syncStatus.equals("SYNCING", ignoreCase = true)
        }

        val stats = ActivitySummaryStats(
            totalActivities = allCount,
            totalPoints = totalPoints,
            resolvedReports = resolvedCount,
            pendingSyncCount = pendingSyncCount
        )

        // Group into timeline sections
        val grouped = groupActivitiesByTimeline(searchFiltered)

        _uiState.update {
            it.copy(
                isLoading = false,
                isRefreshing = false,
                activities = allAggregatedItems,
                filteredActivities = searchFiltered,
                groupedSections = grouped,
                counts = countsMap,
                stats = stats,
                errorMessage = null
            )
        }
    }

    private fun groupActivitiesByTimeline(items: List<ActivityUiItem>): List<ActivityTimelineSection> {
        if (items.isEmpty()) return emptyList()

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val todayStart = calendar.timeInMillis

        val yesterdayStart = todayStart - (24 * 60 * 60 * 1000L)
        val weekStart = todayStart - (6 * 24 * 60 * 60 * 1000L)

        val todayItems = mutableListOf<ActivityUiItem>()
        val yesterdayItems = mutableListOf<ActivityUiItem>()
        val thisWeekItems = mutableListOf<ActivityUiItem>()
        val earlierItems = mutableListOf<ActivityUiItem>()

        items.forEach { item ->
            when {
                item.timestamp >= todayStart -> todayItems.add(item)
                item.timestamp >= yesterdayStart -> yesterdayItems.add(item)
                item.timestamp >= weekStart -> thisWeekItems.add(item)
                else -> earlierItems.add(item)
            }
        }

        val sections = mutableListOf<ActivityTimelineSection>()
        if (todayItems.isNotEmpty()) sections.add(ActivityTimelineSection("Today", todayItems))
        if (yesterdayItems.isNotEmpty()) sections.add(ActivityTimelineSection("Yesterday", yesterdayItems))
        if (thisWeekItems.isNotEmpty()) sections.add(ActivityTimelineSection("This Week", thisWeekItems))
        if (earlierItems.isNotEmpty()) sections.add(ActivityTimelineSection("Earlier", earlierItems))

        return sections
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            try {
                // Trigger background synchronization across services
                reportRepository.syncPendingReports()
                collectionRepository.getMyCollectionRequests()
                wasteRepository.getRecentClassifications()
            } catch (e: Exception) {
                // Offline or background network exception
                _uiState.update { it.copy(isOffline = true) }
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun syncPending() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            try {
                reportRepository.syncPendingReports()
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = "Could not sync offline reports right now.") }
            } finally {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    private fun String.capitalizeWords(): String =
        split(" ").joinToString(" ") { word ->
            word.lowercase().replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
}
