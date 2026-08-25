package com.example.ui.components.map

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.theme.*
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun SmartCityMapView(
    reports: List<Report> = emptyList(),
    tickets: List<Ticket> = emptyList(),
    workers: List<SanitationWorker> = emptyList(),
    activeTicket: Ticket? = null,
    modifier: Modifier = Modifier,
    showLayerFilters: Boolean = true,
    onReportSelected: ((Report) -> Unit)? = null,
    onTicketSelected: ((Ticket) -> Unit)? = null,
    onWorkerSelected: ((SanitationWorker) -> Unit)? = null
) {
    var selectedFilter by remember { mutableStateOf("ALL") }
    var selectedItemDescription by remember { mutableStateOf<String?>(null) }
    var selectedItemTitle by remember { mutableStateOf<String?>(null) }
    var selectedItemStatus by remember { mutableStateOf<String?>(null) }

    // Pulsing radar animation for worker position
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 12f,
        targetValue = 38f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseAlpha"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1E2922))
            .border(1.dp, Color(0xFF2D4A3E), RoundedCornerShape(16.dp))
    ) {
        val defaultLocation = LatLng(12.9716, 77.5946)
        val cameraPositionState = rememberCameraPositionState {
            position = CameraPosition.fromLatLngZoom(defaultLocation, 14f)
        }
        var mapProperties by remember { mutableStateOf(MapProperties(isMyLocationEnabled = false)) }
        var mapUiSettings by remember { mutableStateOf(MapUiSettings(zoomControlsEnabled = false, compassEnabled = true)) }

        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = mapProperties,
            uiSettings = mapUiSettings,
            onMapClick = {
                // Deselect when clicking on map
                selectedItemTitle = null
            }
        ) {
            // Render active ticket marker
            if (activeTicket != null) {
                val markerHue = when {
                    activeTicket.status == TicketStatus.COMPLETED || activeTicket.status == TicketStatus.VERIFIED -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_GREEN
                    activeTicket.priority == Priority.CRITICAL -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_RED
                    else -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_YELLOW
                }
                Marker(
                    state = MarkerState(position = LatLng(activeTicket.latitude, activeTicket.longitude)),
                    title = "Active: ${activeTicket.address}",
                    snippet = activeTicket.category.displayName,
                    icon = com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(markerHue),
                    onClick = {
                        selectedItemTitle = "Active Ticket #${activeTicket.id}"
                        selectedItemDescription = "${activeTicket.address} • ${activeTicket.category.displayName}"
                        selectedItemStatus = activeTicket.status.label
                        onTicketSelected?.invoke(activeTicket)
                        true
                    }
                )
            }

            // Render other tickets
            tickets.forEach { ticket ->
                if (activeTicket == null || ticket.id != activeTicket.id) {
                    val markerHue = when {
                        ticket.status == TicketStatus.COMPLETED || ticket.status == TicketStatus.VERIFIED -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_GREEN
                        ticket.priority == Priority.CRITICAL -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_RED
                        else -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_YELLOW
                    }
                    Marker(
                        state = MarkerState(position = LatLng(ticket.latitude, ticket.longitude)),
                        title = ticket.address,
                        snippet = ticket.status.label,
                        icon = com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(markerHue),
                        onClick = {
                            selectedItemTitle = "Ticket #${ticket.id}"
                            selectedItemDescription = "${ticket.address} • Assigned to ${ticket.workerName ?: "Team"}"
                            selectedItemStatus = ticket.status.label
                            onTicketSelected?.invoke(ticket)
                            true
                        }
                    )
                }
            }
            
            // Render basic reports if no tickets (for Citizen view)
            if (tickets.isEmpty() && reports.isNotEmpty()) {
                reports.forEach { report ->
                    val markerHue = when {
                        report.status == ReportStatus.RESOLVED || report.status == ReportStatus.CLEANED_PENDING_CONFIRMATION -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_GREEN
                        report.priority == Priority.CRITICAL -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_RED
                        else -> com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_YELLOW
                    }
                    Marker(
                        state = MarkerState(position = LatLng(report.latitude, report.longitude)),
                        title = "Reported: ${report.category.displayName}",
                        snippet = report.status.label,
                        icon = com.google.android.gms.maps.model.BitmapDescriptorFactory.defaultMarker(markerHue),
                        onClick = {
                            selectedItemTitle = "Report"
                            selectedItemDescription = "${report.address} • ${report.category.displayName}"
                            selectedItemStatus = report.status.label
                            onReportSelected?.invoke(report)
                            true
                        }
                    )
                }
            }
        }

        // Top Status Header / Ward Tag
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color(0xDD1B4332),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF40916C))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF52B788))
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "LIVE SMART CITY GRID • WARD 04",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD8F3DC),
                            letterSpacing = 1.sp
                        )
                    )
                }
            }

            Surface(
                color = Color(0xCC212529),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "GPS 12.97°N, 77.59°E",
                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFAAAAAA)),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Optional Layer Filter Bar
        if (showLayerFilters) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 50.dp, start = 12.dp)
            ) {
                listOf("ALL", "ACTIVE", "CLEANED", "HOTSPOTS").forEach { filter ->
                    val isSelected = selectedFilter == filter
                    Surface(
                        color = if (isSelected) Color(0xFF2D6A4F) else Color(0xAA1F2D26),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .clickable {
                                selectedFilter = filter
                                when (filter) {
                                    "HOTSPOTS" -> {
                                        selectedItemTitle = "Hotspot: Brigade Road Junction"
                                        selectedItemDescription = "Reported 4 times this month • High traffic zone"
                                        selectedItemStatus = "RECURRING HOTSPOT"
                                    }
                                    "CLEANED" -> {
                                        selectedItemTitle = "Ticket #ticket_01 - Cleaned"
                                        selectedItemDescription = "MG Road • Verified with 96% CivicTrust"
                                        selectedItemStatus = "VERIFIED"
                                    }
                                    else -> {
                                        selectedItemTitle = "Ticket #ticket_02 (In Progress)"
                                        selectedItemDescription = "Brigade Road Corner • Worker En Route (1.1km)"
                                        selectedItemStatus = "EN ROUTE"
                                    }
                                }
                            }
                    ) {
                        Text(
                            text = filter,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = if (isSelected) Color.White else Color(0xFFB7E4C7)
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Bottom Map Inspector Overlay Card
        if (selectedItemTitle != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(10.dp),
                color = Color(0xF015241C),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF2D6A4F))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFF52B788),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = selectedItemTitle ?: "",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = Color(0xFF2D6A4F),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = selectedItemStatus ?: "ACTIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 9.sp,
                                        color = Color(0xFFD8F3DC),
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = selectedItemDescription ?: "",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF95D5B2))
                        )
                    }
                    IconButton(onClick = { selectedItemTitle = null }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
