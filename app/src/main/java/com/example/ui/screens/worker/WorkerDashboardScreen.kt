package com.example.ui.screens.worker

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.Bitmap
import com.example.data.model.Ticket
import com.example.data.model.TicketStatus
import com.example.ui.components.map.SmartCityMapView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDashboardScreen(
    viewModel: WorkerViewModel
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val allTickets by viewModel.allTickets.collectAsState()
    val activeTicket by viewModel.activeWorkerTicket.collectAsState()
    val isSubmittingEvidence by viewModel.isSubmittingEvidence.collectAsState()

    var showEvidenceModal by remember { mutableStateOf(false) }
    var evidenceSuccess by remember { mutableStateOf(false) }
    var capturedImage by remember { mutableStateOf<Bitmap?>(null) }
    
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        capturedImage = bitmap
    }

    val completedCount = allTickets.count { it.status == TicketStatus.COMPLETED || it.status == TicketStatus.VERIFIED }

    Scaffold { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7FAF8))
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Worker Greeting & Ward Header
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Sanitation Fleet Specialist",
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF52796F))
                            )
                            Text(
                                text = currentUser?.name ?: "Rajesh Kumar",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B4332)
                                )
                            )
                        }

                        Surface(
                            color = Color(0xFFE8F5E9),
                            shape = RoundedCornerShape(20.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8E6C9))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF2D6A4F))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ON DUTY • WARD 04",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2D6A4F)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Real-Time Fleet Performance Metrics
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        Triple("Pickups Today", "$completedCount Done", Color(0xFF1B4332)),
                        Triple("Avg Response", "14 min", Color(0xFF2D6A4F)),
                        Triple("Quality Rating", "4.9 ★", Color(0xFFD97706))
                    ).forEach { (label, value, color) ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(label, style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = color))
                            }
                        }
                    }
                }
            }

            // Interactive Dispatch Map
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Text(
                        text = "Live Dispatch & Navigation Radar",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    SmartCityMapView(
                        tickets = allTickets,
                        activeTicket = activeTicket,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                    )
                }
            }

            // Active Task Card & Step Dispatch Action
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Text(
                        text = "Assigned Operational Dispatch",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    if (activeTicket != null) {
                        val ticket = activeTicket!!
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            shadowElevation = 2.dp,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = Color(ticket.category.ecoColorHex).copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = ticket.category.displayName,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color(ticket.category.ecoColorHex)
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Surface(
                                        color = Color(0xFFFEF3C7),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = ticket.status.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFB45309)
                                            ),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = "📍 ${ticket.address}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                                )
                                Text(
                                    text = "Reported by ${ticket.citizenName} • ${ticket.distanceKm} km away",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF52796F))
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                // Dispatch Action Buttons Based on Status
                                when (ticket.status) {
                                    TicketStatus.ASSIGNED -> {
                                        Button(
                                            onClick = { viewModel.updateProgress(ticket.id, TicketStatus.EN_ROUTE) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332))
                                        ) {
                                            Icon(imageVector = Icons.Default.DirectionsCar, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Accept & Start Driving (En Route)", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    TicketStatus.EN_ROUTE -> {
                                        Button(
                                            onClick = { viewModel.updateProgress(ticket.id, TicketStatus.ARRIVED) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A4F))
                                        ) {
                                            Icon(imageVector = Icons.Default.Place, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Mark Arrived at Waste Site", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    TicketStatus.ARRIVED -> {
                                        Button(
                                            onClick = { viewModel.updateProgress(ticket.id, TicketStatus.IN_PROGRESS) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332))
                                        ) {
                                            Icon(imageVector = Icons.Default.CleaningServices, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Begin Site Cleanup Operation", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    TicketStatus.IN_PROGRESS -> {
                                        Button(
                                            onClick = { showEvidenceModal = true },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A4F))
                                        ) {
                                            Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("Capture After Evidence & Submit", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    else -> {
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(8.dp),
                                            color = Color(0xFFE8F5E9)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2D6A4F))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Site Cleaned & Verified with 94% CivicTrust", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF1B4332), fontWeight = FontWeight.Bold))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Task History Section
            item {
                Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)) {
                    Text(
                        text = "Today's Task Log",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                    )
                }
            }

            items(allTickets) { ticket ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE8F5E9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (ticket.status == TicketStatus.VERIFIED || ticket.status == TicketStatus.COMPLETED) Icons.Default.Check else Icons.Default.HourglassTop,
                                contentDescription = null,
                                tint = Color(0xFF2D6A4F),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(ticket.address, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)))
                            Text("Ward 04 • ${ticket.category.displayName}", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F)))
                        }

                        Surface(
                            color = if (ticket.status == TicketStatus.VERIFIED) Color(0xFFE8F5E9) else Color(0xFFFEF3C7),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = ticket.status.label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (ticket.status == TicketStatus.VERIFIED) Color(0xFF2D6A4F) else Color(0xFFB45309),
                                    fontSize = 10.sp
                                ),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        // Photographic Evidence Capture Modal
        if (showEvidenceModal && activeTicket != null) {
            val t = activeTicket!!
            AlertDialog(
                onDismissRequest = { showEvidenceModal = false },
                icon = {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = Color(0xFF2D6A4F), modifier = Modifier.size(32.dp))
                    }
                },
                title = { Text("Submit Cleanup Evidence", fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)) },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Capture the post-cleanup photograph at ${t.address}.")
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1E3A2F))
                                .clickable {
                                    cameraLauncher.launch(null)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (capturedImage != null) {
                                Image(
                                    bitmap = capturedImage!!.asImageBitmap(),
                                    contentDescription = "Captured Evidence",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0x33000000))
                                )
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(36.dp))
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(imageVector = Icons.Default.CameraAlt, contentDescription = null, tint = Color(0xFF86EFAC), modifier = Modifier.size(36.dp))
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Tap to capture photo", style = MaterialTheme.typography.labelSmall.copy(color = Color.White))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("GPS & Timestamp will be cryptographically anchored for 94% CivicTrust validation.", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F)))
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.submitCleanupEvidence(t.id) {
                                showEvidenceModal = false
                                evidenceSuccess = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332)),
                        enabled = !isSubmittingEvidence
                    ) {
                        Text("Validate & Submit Evidence")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEvidenceModal = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
