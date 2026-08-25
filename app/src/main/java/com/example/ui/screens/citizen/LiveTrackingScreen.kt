package com.example.ui.screens.citizen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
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
import com.example.data.model.Ticket
import com.example.data.model.TicketStatus
import com.example.ui.components.map.SmartCityMapView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveTrackingScreen(
    ticketId: String,
    viewModel: CitizenViewModel,
    onBack: () -> Unit,
    onNavigateToVerification: (String) -> Unit
) {
    val tickets by viewModel.tickets.collectAsState()
    val reports by viewModel.reports.collectAsState()
    val workers by viewModel.currentUser.collectAsState()

    val currentTicket = tickets.firstOrNull { it.id == ticketId } ?: tickets.firstOrNull()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Live Closed-Loop Tracking", fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1B4332))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF7FAF8))
            )
        }
    ) { paddingValues ->
        if (currentTicket == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No active ticket tracking available.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF7FAF8))
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Interactive Smart City Live Map
                SmartCityMapView(
                    tickets = listOf(currentTicket),
                    activeTicket = currentTicket,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Assigned Worker Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1B4332)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = (currentTicket.workerName ?: "W").take(1),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = currentTicket.workerName ?: "Rajesh Kumar",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1B4332)
                                        )
                                    )
                                    Text(
                                        text = "Sanitation Fleet Specialist • Ward 04",
                                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF52796F))
                                    )
                                }
                            }

                            Surface(color = Color(0xFFFEF3C7), shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(imageVector = Icons.Default.Star, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("4.9", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFB45309)))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        HorizontalDivider(color = Color(0xFFF1F6F3))

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("ESTIMATED ARRIVAL", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp))
                                Text("4 - 8 Minutes", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)))
                            }
                            Column {
                                Text("DISTANCE", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp))
                                Text("${currentTicket.distanceKm} km away", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)))
                            }
                            Column {
                                Text("DISPATCH STATUS", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp))
                                Text(currentTicket.status.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF2D6A4F)))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Milestone Progress Steps
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Closed-Loop Dispatch Milestones",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        listOf(
                            Triple("1. AI Geotagged Report Verified", "Waste classified as ${currentTicket.category.displayName}", true),
                            Triple("2. Smart Worker Dispatched", "Rajesh Kumar assigned via shortest route", currentTicket.status.stepIndex >= 1),
                            Triple("3. Worker En Route to Site", "Live GPS telemetry active", currentTicket.status.stepIndex >= 2),
                            Triple("4. Site Cleaned & Evidence Submitted", "CivicTrust photographic comparison ready", currentTicket.status.stepIndex >= 5),
                            Triple("5. Citizen Confirmation & Credits", "+30 bonus credits distributed", currentTicket.status.stepIndex >= 6)
                        ).forEach { (step, detail, isComplete) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(if (isComplete) Color(0xFF2D6A4F) else Color(0xFFE2ECE6)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isComplete) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                                    }
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (isComplete) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isComplete) Color(0xFF1B4332) else Color(0xFF9CA3AF)
                                        )
                                    )
                                    Text(
                                        text = detail,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.sp,
                                            color = if (isComplete) Color(0xFF52796F) else Color(0xFF9CA3AF)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                if (currentTicket.status == TicketStatus.COMPLETED) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onNavigateToVerification(currentTicket.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A4F))
                    ) {
                        Icon(imageVector = Icons.Default.Verified, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Review Verification & Claim +30 Credits", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
