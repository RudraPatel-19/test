package org.civicloop.app.ui.explore

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationSearching
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.civicloop.app.data.explore.ExploreCollectionPoint
import org.civicloop.app.data.explore.ExploreFilter
import org.civicloop.app.data.explore.ExploreMode
import org.civicloop.app.data.explore.ExploreWasteReport
import org.civicloop.app.ui.theme.BackgroundLight
import org.civicloop.app.ui.theme.PrimaryGreen
import org.civicloop.app.ui.theme.SecondaryGreen
import org.civicloop.app.ui.theme.SurfaceLight
import org.civicloop.app.ui.theme.TextPrimary
import org.civicloop.app.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreen(
    viewModel: ExploreViewModel,
    onNavigateToDetails: (String) -> Unit,
    onNavigateToReportDetails: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Location Permission launcher
    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
        viewModel.setLocationPermissionGranted(fineGranted || coarseGranted)
        if (fineGranted || coarseGranted) {
            viewModel.updateUserLocation(12.9750, 77.6050, 5f)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundLight),
        containerColor = BackgroundLight,
        topBar = {
            ExploreTopBar(
                searchQuery = state.searchQuery,
                onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
                onClearSearch = { viewModel.clearSearch() }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Offline / Cached Data Banner
            if (state.isOffline || state.errorMessage != null) {
                OfflineNoticeBanner(
                    lastUpdated = state.lastUpdated,
                    onRetry = { viewModel.refreshData() }
                )
            }

            // Location Permission Denial Notice Banner
            if (!state.hasLocationPermission) {
                LocationPermissionBanner(
                    onRequestPermission = {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                )
            }

            // Filter Chips Bar (Horizontally scrollable)
            ExploreFilterChipsRow(
                selectedFilter = state.selectedFilter,
                onFilterSelected = { viewModel.onFilterSelected(it) }
            )

            // Mode Toggle Switch & Results Header
            ExploreModeToggleHeader(
                mode = state.mode,
                totalResultsCount = state.totalResultsCount,
                collectionCount = state.displayedCollectionPoints.size,
                reportsCount = state.displayedReports.size,
                onModeChanged = { viewModel.setMode(it) }
            )

            // Content Area (Map or List)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
                when {
                    state.isLoading && state.allCollectionPoints.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = PrimaryGreen,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }

                    state.isEmptyState -> {
                        ExploreEmptyState(
                            isSearchActive = state.isSearchActive,
                            searchQuery = state.searchQuery,
                            onClearSearch = { viewModel.clearSearch() },
                            onResetFilter = { viewModel.onFilterSelected(ExploreFilter.All) }
                        )
                    }

                    state.mode == ExploreMode.Map -> {
                        ExploreMapView(
                            collectionPoints = state.displayedCollectionPoints,
                            reports = state.displayedReports,
                            selectedPoint = state.selectedCollectionPoint,
                            selectedReport = state.selectedReport,
                            userLocation = state.userLocation,
                            onSelectPoint = { viewModel.selectCollectionPoint(it) },
                            onSelectReport = { viewModel.selectReport(it) },
                            onCenterLocation = {
                                if (state.hasLocationPermission) {
                                    viewModel.updateUserLocation(12.9750, 77.6050, 5f)
                                } else {
                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            android.Manifest.permission.ACCESS_FINE_LOCATION,
                                            android.Manifest.permission.ACCESS_COARSE_LOCATION
                                        )
                                    )
                                }
                            },
                            onRefresh = { viewModel.refreshData() }
                        )

                        // Marker Details Bottom Card Sheet
                        if (state.selectedCollectionPoint != null) {
                            CollectionPointInspectionCard(
                                point = state.selectedCollectionPoint!!,
                                onDismiss = { viewModel.clearSelection() },
                                onViewDetails = { onNavigateToDetails(state.selectedCollectionPoint!!.id) },
                                onDirections = {
                                    val lat = state.selectedCollectionPoint!!.latitude
                                    val lng = state.selectedCollectionPoint!!.longitude
                                    val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(state.selectedCollectionPoint!!.name)})")
                                    val intent = Intent(Intent.ACTION_VIEW, uri)
                                    try {
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        // Ignore or fallback
                                    }
                                },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(16.dp)
                            )
                        } else if (state.selectedReport != null) {
                            ReportInspectionCard(
                                report = state.selectedReport!!,
                                onDismiss = { viewModel.clearSelection() },
                                onViewDetails = { onNavigateToReportDetails(state.selectedReport!!.id) },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(16.dp)
                            )
                        }
                    }

                    state.mode == ExploreMode.List -> {
                        ExploreListView(
                            collectionPoints = state.displayedCollectionPoints,
                            reports = state.displayedReports,
                            selectedFilter = state.selectedFilter,
                            onSelectPoint = { onNavigateToDetails(it.id) },
                            onSelectReport = { onNavigateToReportDetails(it.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExploreTopBar(
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    onClearSearch: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceLight)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Explore Infrastructure",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Discover collection points & clean city initiatives",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }

            IconButton(
                onClick = { /* Notification indicator */ },
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(BackgroundLight)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Notifications,
                    contentDescription = "Notifications",
                    tint = TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Search Input Field
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChanged,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            placeholder = {
                Text(
                    text = "Search collection points, materials, area...",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = onClearSearch) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Clear search",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = BackgroundLight,
                unfocusedContainerColor = BackgroundLight,
                focusedIndicatorColor = PrimaryGreen,
                unfocusedIndicatorColor = Color(0xFFDCE8DE)
            )
        )
    }
}

@Composable
fun ExploreFilterChipsRow(
    selectedFilter: ExploreFilter,
    onFilterSelected: (ExploreFilter) -> Unit
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceLight)
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ExploreFilter.values().forEach { filter ->
            val isSelected = selectedFilter == filter
            FilterChip(
                selected = isSelected,
                onClick = { onFilterSelected(filter) },
                label = {
                    Text(
                        text = filter.displayName,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                },
                shape = RoundedCornerShape(20.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = PrimaryGreen,
                    selectedLabelColor = Color.White,
                    containerColor = BackgroundLight,
                    labelColor = TextPrimary
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = if (isSelected) PrimaryGreen else Color(0xFFD9EADB)
                )
            )
        }
    }
}

@Composable
fun ExploreModeToggleHeader(
    mode: ExploreMode,
    totalResultsCount: Int,
    collectionCount: Int,
    reportsCount: Int,
    onModeChanged: (ExploreMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Count details
        Text(
            text = "$collectionCount Collection Points • $reportsCount Reports",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextSecondary
        )

        // Map | List Segmented Toggle
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE2EFE5))
                .padding(2.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            val isMap = mode == ExploreMode.Map
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isMap) PrimaryGreen else Color.Transparent)
                    .clickable { onModeChanged(ExploreMode.Map) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Map,
                        contentDescription = "Map View",
                        tint = if (isMap) Color.White else TextPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Map",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isMap) Color.White else TextPrimary
                    )
                }
            }

            val isList = mode == ExploreMode.List
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isList) PrimaryGreen else Color.Transparent)
                    .clickable { onModeChanged(ExploreMode.List) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.List,
                        contentDescription = "List View",
                        tint = if (isList) Color.White else TextPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "List",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isList) Color.White else TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
fun ExploreMapView(
    collectionPoints: List<ExploreCollectionPoint>,
    reports: List<ExploreWasteReport>,
    selectedPoint: ExploreCollectionPoint?,
    selectedReport: ExploreWasteReport?,
    userLocation: org.civicloop.app.data.explore.UserLocation?,
    onSelectPoint: (ExploreCollectionPoint) -> Unit,
    onSelectReport: (ExploreWasteReport) -> Unit,
    onCenterLocation: () -> Unit,
    onRefresh: () -> Unit
) {
    // Coordinate bounding box for Ward 04 Indiranagar / MG Road
    val centerLat = 12.973
    val centerLng = 77.605
    val latSpan = 0.045
    val lngSpan = 0.065

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF14241B))
    ) {
        // Stylized vector map canvas with grid, arterial roads, and ward boundaries
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Grid lines
            val gridStep = 40.dp.toPx()
            var x = 0f
            while (x < w) {
                drawLine(
                    color = Color(0x1852B788),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1f
                )
                x += gridStep
            }
            var y = 0f
            while (y < h) {
                drawLine(
                    color = Color(0x1852B788),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
                y += gridStep
            }

            // Arterial road paths
            drawLine(
                color = Color(0x3552B788),
                start = Offset(0f, h * 0.45f),
                end = Offset(w, h * 0.52f),
                strokeWidth = 4f
            )
            drawLine(
                color = Color(0x3052B788),
                start = Offset(w * 0.48f, 0f),
                end = Offset(w * 0.52f, h),
                strokeWidth = 4f
            )
            drawLine(
                color = Color(0x2552B788),
                start = Offset(w * 0.15f, 0f),
                end = Offset(w * 0.85f, h),
                strokeWidth = 3f
            )
            drawLine(
                color = Color(0x2052B788),
                start = Offset(0f, h * 0.78f),
                end = Offset(w, h * 0.75f),
                strokeWidth = 2.5f
            )

            // Ward Boundary area
            drawCircle(
                color = Color(0x122D6A4F),
                radius = minOf(w, h) * 0.42f,
                center = Offset(w * 0.5f, h * 0.5f)
            )
            drawCircle(
                color = Color(0x3052B788),
                radius = minOf(w, h) * 0.42f,
                center = Offset(w * 0.5f, h * 0.5f),
                style = Stroke(width = 1.5f)
            )

            // User Location pulsing beacon
            val userX = w * 0.5f
            val userY = h * 0.5f
            drawCircle(
                color = Color(0x3322C55E),
                radius = 24.dp.toPx(),
                center = Offset(userX, userY)
            )
            drawCircle(
                color = Color(0xFF22C55E),
                radius = 7.dp.toPx(),
                center = Offset(userX, userY)
            )
            drawCircle(
                color = Color.White,
                radius = 3.dp.toPx(),
                center = Offset(userX, userY)
            )
        }

        // Overlay Interactive Collection Point Markers
        collectionPoints.forEachIndexed { index, point ->
            val normX = ((point.longitude - (centerLng - lngSpan / 2)) / lngSpan).toFloat().coerceIn(0.12f, 0.88f)
            val normY = (((centerLat + latSpan / 2) - point.latitude) / latSpan).toFloat().coerceIn(0.12f, 0.82f)
            val isSelected = selectedPoint?.id == point.id

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = (normX * 300).dp,
                        top = (normY * 400).dp
                    )
            ) {
                CollectionPointMarker(
                    point = point,
                    isSelected = isSelected,
                    onClick = { onSelectPoint(point) }
                )
            }
        }

        // Overlay Interactive Waste Report Markers
        reports.forEachIndexed { index, rep ->
            val normX = ((rep.longitude - (centerLng - lngSpan / 2)) / lngSpan).toFloat().coerceIn(0.15f, 0.85f)
            val normY = (((centerLat + latSpan / 2) - rep.latitude) / latSpan).toFloat().coerceIn(0.15f, 0.80f)
            val isSelected = selectedReport?.id == rep.id

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = (normX * 320).dp,
                        top = (normY * 420).dp
                    )
            ) {
                WasteReportMarker(
                    report = rep,
                    isSelected = isSelected,
                    onClick = { onSelectReport(rep) }
                )
            }
        }

        // Top-left Live GPS indicator
        Surface(
            modifier = Modifier
                .padding(top = 12.dp, start = 12.dp)
                .align(Alignment.TopStart),
            shape = RoundedCornerShape(20.dp),
            color = Color(0xCC1B4332),
            border = BorderStroke(1.dp, Color(0x6652B788))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF4ADE80))
                )
                Text(
                    text = "Live Ward 04 Grid",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD8F3DC)
                )
            }
        }

        // Floating Action Buttons (My Location & Refresh)
        Column(
            modifier = Modifier
                .padding(end = 16.dp, bottom = if (selectedPoint != null || selectedReport != null) 240.dp else 24.dp)
                .align(Alignment.BottomEnd),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            IconButton(
                onClick = onRefresh,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xE61B4332))
                    .border(BorderStroke(1.dp, Color(0x6652B788)), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "Refresh map data",
                    tint = Color(0xFFD8F3DC),
                    modifier = Modifier.size(22.dp)
                )
            }

            IconButton(
                onClick = onCenterLocation,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(PrimaryGreen)
            ) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = "Center on current location",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
fun CollectionPointMarker(
    point: ExploreCollectionPoint,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (isSelected) 36.dp else 28.dp)
                .clip(CircleShape)
                .background(if (isSelected) Color(0xFF22C55E) else PrimaryGreen)
                .border(
                    BorderStroke(2.dp, Color.White),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = point.name,
                tint = Color.White,
                modifier = Modifier.size(if (isSelected) 22.dp else 16.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (isSelected) Color(0xFF14532D) else Color(0xDD0F2E1E),
            border = BorderStroke(1.dp, if (isSelected) Color(0xFF4ADE80) else Color(0x4452B788)),
            modifier = Modifier.padding(top = 2.dp)
        ) {
            Text(
                text = point.name.take(16),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun WasteReportMarker(
    report: ExploreWasteReport,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(if (isSelected) 34.dp else 26.dp)
                .clip(CircleShape)
                .background(Color(0xFFE11D48))
                .border(
                    BorderStroke(2.dp, Color.White),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Warning,
                contentDescription = "Waste report",
                tint = Color.White,
                modifier = Modifier.size(if (isSelected) 20.dp else 14.dp)
            )
        }

        Surface(
            shape = RoundedCornerShape(6.dp),
            color = Color(0xDD4C0519),
            border = BorderStroke(1.dp, Color(0x88FB7185)),
            modifier = Modifier.padding(top = 2.dp)
        ) {
            Text(
                text = report.category.take(12),
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFFE4E6),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
fun CollectionPointInspectionCard(
    point: ExploreCollectionPoint,
    onDismiss: () -> Unit,
    onViewDetails: () -> Unit,
    onDirections: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(1.dp, Color(0xFFD0E2D4))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Title + Close Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = point.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = point.address,
                        fontSize = 12.sp,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Dismiss inspection",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Meta badges (Distance, Open/Closed, Hours)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Distance badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFFE8F5E9)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${point.formattedDistance} away",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )
                    }
                }

                // Open / Closed badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (point.isOpen) Color(0xFFEAF5EE) else Color(0xFFFEE2E2)
                ) {
                    Text(
                        text = if (point.isOpen) "Open Now" else "Closed",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (point.isOpen) PrimaryGreen else Color(0xFFDC2626),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                // Operating Hours
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = point.operatingHours,
                        fontSize = 11.sp,
                        color = TextSecondary
                    )
                }
            }

            // Accepted Waste Categories
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                point.acceptedWaste.take(4).forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = BackgroundLight,
                        border = BorderStroke(1.dp, Color(0xFFDCE8DE))
                    ) {
                        Text(
                            text = tag,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Action Buttons (View Details + Directions)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDirections,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, PrimaryGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Directions,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Directions", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onViewDetails,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text(text = "View Details", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Outlined.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ReportInspectionCard(
    report: ExploreWasteReport,
    onDismiss: () -> Unit,
    onViewDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        border = BorderStroke(1.dp, Color(0xFFF0D0D8))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Waste Report: ${report.category}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBE123C)
                    )
                    Text(
                        text = report.address,
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Dismiss",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = report.description,
                fontSize = 13.sp,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${report.formattedDistance} away • ${report.reportedTime}",
                    fontSize = 11.sp,
                    color = TextSecondary
                )

                Button(
                    onClick = onViewDetails,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFBE123C)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(text = "View Report", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ExploreListView(
    collectionPoints: List<ExploreCollectionPoint>,
    reports: List<ExploreWasteReport>,
    selectedFilter: ExploreFilter,
    onSelectPoint: (ExploreCollectionPoint) -> Unit,
    onSelectReport: (ExploreWasteReport) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (selectedFilter != ExploreFilter.WasteReports && collectionPoints.isNotEmpty()) {
            item {
                Text(
                    text = "Collection Points",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                )
            }

            items(collectionPoints, key = { "cp_${it.id}" }) { point ->
                CollectionPointListCard(
                    point = point,
                    onClick = { onSelectPoint(point) }
                )
            }
        }

        if (selectedFilter != ExploreFilter.CollectionPoints && reports.isNotEmpty()) {
            item {
                Text(
                    text = "Community Waste Reports",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 12.dp, bottom = 2.dp)
                )
            }

            items(reports, key = { "rep_${it.id}" }) { report ->
                ReportListCard(
                    report = report,
                    onClick = { onSelectReport(report) }
                )
            }
        }
    }
}

@Composable
fun CollectionPointListCard(
    point: ExploreCollectionPoint,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        border = BorderStroke(1.dp, Color(0xFFD9EADB)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = point.name,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (point.isOpen) Color(0xFFE8F5E9) else Color(0xFFFEE2E2)
                    ) {
                        Text(
                            text = if (point.isOpen) "Open" else "Closed",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (point.isOpen) PrimaryGreen else Color(0xFFDC2626),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Text(
                    text = "${point.formattedDistance} away • ${point.address}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    point.acceptedWaste.take(3).forEach { tag ->
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = BackgroundLight
                        ) {
                            Text(
                                text = tag,
                                fontSize = 10.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Icon(
                imageVector = Icons.Outlined.ArrowForward,
                contentDescription = "View",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun ReportListCard(
    report: ExploreWasteReport,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceLight),
        border = BorderStroke(1.dp, Color(0xFFF5D5DC)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = report.category,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFBE123C)
                    )
                    Text(
                        text = "• ${report.ward}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                }

                Text(
                    text = report.description,
                    fontSize = 12.sp,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${report.formattedDistance} away • ${report.reportedTime}",
                    fontSize = 11.sp,
                    color = TextSecondary
                )
            }

            Icon(
                imageVector = Icons.Outlined.ArrowForward,
                contentDescription = "View",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun OfflineNoticeBanner(
    lastUpdated: Long?,
    onRetry: () -> Unit
) {
    val formattedTime = if (lastUpdated != null) {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(lastUpdated))
    } else {
        "recently"
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, Color(0xFFFDE68A))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = Color(0xFFB45309),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Showing cached locations (Updated $formattedTime)",
                    fontSize = 11.sp,
                    color = Color(0xFF92400E)
                )
            }

            Text(
                text = "Retry",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB45309),
                modifier = Modifier
                    .clickable { onRetry() }
                    .padding(4.dp)
            )
        }
    }
}

@Composable
fun LocationPermissionBanner(
    onRequestPermission: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFEFF6FF),
        border = BorderStroke(1.dp, Color(0xFFBFDBFE))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationSearching,
                    contentDescription = null,
                    tint = Color(0xFF1D4ED8),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Enable location to calculate live distance",
                    fontSize = 11.sp,
                    color = Color(0xFF1E40AF)
                )
            }

            Button(
                onClick = onRequestPermission,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(text = "Enable", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ExploreEmptyState(
    isSearchActive: Boolean,
    searchQuery: String,
    onClearSearch: () -> Unit,
    onResetFilter: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(Color(0xFFEAF5EE)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.LocationOn,
                contentDescription = null,
                tint = PrimaryGreen,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isSearchActive) "No results found for \"$searchQuery\"" else "No collection points nearby",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isSearchActive) "Try searching for a different waste type or location." else "Try adjusting your filters or expanding search radius.",
            fontSize = 13.sp,
            color = TextSecondary,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isSearchActive) {
            Button(
                onClick = onClearSearch,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text(text = "Clear Search", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            OutlinedButton(
                onClick = onResetFilter,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, PrimaryGreen),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryGreen)
            ) {
                Text(text = "Reset Filters", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun Modifier.border(border: BorderStroke, shape: androidx.compose.ui.graphics.Shape): Modifier {
    return androidx.compose.foundation.border(border, shape)
}
