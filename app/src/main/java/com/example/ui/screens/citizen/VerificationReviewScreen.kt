package com.example.ui.screens.citizen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationReviewScreen(
    ticketId: String,
    viewModel: CitizenViewModel,
    onBack: () -> Unit,
    onConfirmed: () -> Unit
) {
    val tickets by viewModel.tickets.collectAsState()
    val ticket = tickets.firstOrNull { it.id == ticketId } ?: tickets.firstOrNull()

    var isConfirmed by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("CivicTrust Verification", fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1B4332))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF7FAF8))
            )
        }
    ) { paddingValues ->
        if (ticket == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Ticket not found.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF7FAF8))
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // CivicTrust Score Badge Header
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFE8F5E9),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8E6C9))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1B4332)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "94%",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = "CivicTrust Score: 94 / 100",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B4332)
                                )
                            )
                            Text(
                                text = "GPS Geotag, Timestamp & Visual Cleanliness Verified",
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF2D6A4F))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Side-by-Side Before vs After Photographic Evidence Card
                Text(
                    text = "Photographic Evidence Comparison",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)),
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Before Photo Box
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF374151)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = null, tint = Color(0xFFF87171), modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Waste Cluster", style = MaterialTheme.typography.labelSmall.copy(color = Color.White))
                            }

                            Surface(
                                color = Color(0xCC000000),
                                shape = RoundedCornerShape(topStart = 14.dp, bottomEnd = 8.dp),
                                modifier = Modifier.align(Alignment.TopStart)
                            ) {
                                Text(
                                    text = "BEFORE",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFFCA5A5), fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Citizen Captured", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp))
                    }

                    // After Photo Box
                    Column(modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF1E3A2F)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(imageVector = Icons.Default.CheckCircleOutline, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(36.dp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Clear Sidewalk", style = MaterialTheme.typography.labelSmall.copy(color = Color.White))
                            }

                            Surface(
                                color = Color(0xCC000000),
                                shape = RoundedCornerShape(topStart = 14.dp, bottomEnd = 8.dp),
                                modifier = Modifier.align(Alignment.TopStart)
                            ) {
                                Text(
                                    text = "AFTER",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF86EFAC), fontWeight = FontWeight.Bold),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Worker Evidence Sub.", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp))
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Verification Metrics Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Trust Algorithm Telemetry",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        listOf(
                            Triple("Worker Proximity to Geotag", "0.04 km (Within 50m tolerance)", "MATCH"),
                            Triple("Timestamp Interval", "Cleaned in 24 mins (Standard SLA)", "PASS"),
                            Triple("Visual Cleanliness AI Delta", "96.4% background match confirmed", "VERIFIED"),
                            Triple("Assigned Specialist", ticket.workerName ?: "Rajesh Kumar", "AUTHENTIC")
                        ).forEach { (metric, value, status) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(metric, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFF1B4332)))
                                    Text(value, style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp))
                                }

                                Surface(color = Color(0xFFE8F5E9), shape = RoundedCornerShape(6.dp)) {
                                    Text(
                                        text = status,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF2D6A4F), fontSize = 10.sp),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (isConfirmed || ticket.citizenConfirmed) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFE8F5E9),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFC8E6C9))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2D6A4F))
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Closed-Loop Verified! +30 Credits Claimed",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                                )
                                Text(
                                    text = "Thank you for keeping Metro City clean.",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF52796F))
                                )
                            }
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.confirmCleanup(ticket.id) {
                                isConfirmed = true
                                onConfirmed()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332))
                    ) {
                        Icon(imageVector = Icons.Default.Verified, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Confirm Cleanup & Claim +30 Credits",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                    }
                }
            }
        }
    }
}
