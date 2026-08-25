package com.example.ui.screens.admin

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Ticket
import com.example.data.model.TicketStatus
import com.example.data.model.Reward
import com.example.ui.components.map.SmartCityMapView

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    viewModel: AdminViewModel
) {
    val kpiStats by viewModel.kpiStats.collectAsState()
    val allReports by viewModel.allReports.collectAsState()
    val allTickets by viewModel.allTickets.collectAsState()
    val allWorkers by viewModel.allWorkers.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val allRewards by viewModel.allRewards.collectAsState()

    var selectedTab by remember { mutableStateOf("OVERVIEW") }
    var ticketToReassign by remember { mutableStateOf<Ticket?>(null) }
    var selectedNewWorkerId by remember { mutableStateOf("") }
    var showAddRewardModal by remember { mutableStateOf(false) }
    var editingRewardId by remember { mutableStateOf<String?>(null) }

    var rewardTitle by remember { mutableStateOf("") }
    var rewardDesc by remember { mutableStateOf("") }
    var rewardCost by remember { mutableStateOf("350") }
    var rewardCategory by remember { mutableStateOf("Eco Goods") }

    Scaffold { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7FAF8))
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            // Header: Municipal Operations Command
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Municipal Command Center",
                                style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFF52796F))
                            )
                            Text(
                                text = currentUser?.name ?: "Commissioner Mehta",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1B4332)
                                )
                            )
                        }

                        Surface(
                            color = Color(0xFF1B4332),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "METRO CITY OS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD8F3DC),
                                    letterSpacing = 1.sp
                                ),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Real-Time City KPI Cards
            item {
                Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("City Cleanliness", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${kpiStats.cleanlinessScore}%", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color(0xFF2D6A4F)))
                                Text("Optimal SLA", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52B788), fontSize = 10.sp))
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Total Reports", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${kpiStats.totalReports}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)))
                                Text("100% GeoAnchored", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp))
                            }
                        }

                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Active Fleets", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp))
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${kpiStats.activeWorkersCount} On Duty", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFFD97706)))
                                Text("Wards 01-08", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp))
                            }
                        }
                    }
                }
            }

            // Tab Controls (Overview & Map, Ticket Dispatch, Fleet Management, City Analytics)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("OVERVIEW" to "Live Map", "DISPATCH" to "Tickets", "FLEET" to "Workers", "REWARDS" to "Rewards", "ANALYTICS" to "Analytics").forEach { (tabKey, label) ->
                        val isSelected = selectedTab == tabKey
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = tabKey },
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) Color(0xFF1B4332) else Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) Color(0xFF1B4332) else Color(0xFFD8E5DD))
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else Color(0xFF2D6A4F)
                                ),
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Tab Specific Views
            when (selectedTab) {
                "OVERVIEW" -> {
                    // Smart City Live Command Map
                    item {
                        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                            Text(
                                text = "City-Wide Real-Time GIS Fleet & Waste Grid",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            SmartCityMapView(
                                reports = allReports,
                                tickets = allTickets,
                                workers = allWorkers,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(260.dp)
                            )
                        }
                    }

                    item {
                        Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 6.dp)) {
                            Text(
                                text = "Active Municipal Tickets",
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
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ticket #${ticket.id} • ${ticket.ward}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                                    )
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

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(ticket.address, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)))
                                Text("Assigned: ${ticket.workerName ?: "Unassigned"} • ${ticket.category.displayName}", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF52796F)))
                            }
                        }
                    }
                }

                "DISPATCH" -> {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                            Text(
                                text = "Ticket Dispatch & Worker Reassignment Override",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                            )
                        }
                    }

                    items(allTickets) { ticket ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ticket #${ticket.id}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                                    )
                                    Text(
                                        text = ticket.status.label,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF2D6A4F))
                                    )
                                }

                                Text(ticket.address, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF52796F)))
                                Text("Current Worker: ${ticket.workerName ?: "Unassigned"}", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFF1B4332)))

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            ticketToReassign = ticket
                                            selectedNewWorkerId = allWorkers.first().id
                                        },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF1B4332))
                                    ) {
                                        Text("Reassign Fleet", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                    }

                                    Button(
                                        onClick = { viewModel.overrideTicketStatus(ticket.id, TicketStatus.VERIFIED) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A4F))
                                    ) {
                                        Text("Manual Verify", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold))
                                    }
                                }
                            }
                        }
                    }
                }

                "FLEET" -> {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                            Text(
                                text = "Sanitation Worker Fleet Status",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                            )
                        }
                    }

                    items(allWorkers) { worker ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF1B4332)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = worker.name.take(1),
                                        style = MaterialTheme.typography.titleMedium.copy(color = Color.White, fontWeight = FontWeight.Bold)
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(worker.name, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)))
                                    Text("${worker.ward} • ${worker.phone}", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF52796F)))
                                    Text("${worker.completedTasks} Tasks Completed • ${worker.avgResponseTimeMinutes}m Avg Response", style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF2D6A4F)))
                                }

                                Surface(
                                    color = if (worker.isAvailable) Color(0xFFE8F5E9) else Color(0xFFFEE2E2),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = if (worker.isAvailable) "AVAILABLE" else "BUSY",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (worker.isAvailable) Color(0xFF2D6A4F) else Color(0xFFDC2626),
                                            fontSize = 10.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                "REWARDS" -> {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Civic Rewards Catalog",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                                )
                                Button(
                                    onClick = {
                                        rewardTitle = ""
                                        rewardDesc = ""
                                        rewardCost = "100"
                                        rewardCategory = "Eco"
                                        showAddRewardModal = true 
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332)),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Add", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    items(allRewards) { reward ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = reward.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                                    )
                                    Text(
                                        text = "${reward.creditsCost} pts",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(reward.description, style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF52796F)))
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    TextButton(onClick = {
                                        editingRewardId = reward.id
                                        rewardTitle = reward.title
                                        rewardDesc = reward.description
                                        rewardCost = reward.creditsCost.toString()
                                        rewardCategory = reward.category
                                        showAddRewardModal = true
                                    }) {
                                        Text("Edit", color = Color(0xFF2D6A4F))
                                    }
                                    TextButton(onClick = { viewModel.deleteReward(reward.id) }) {
                                        Text("Delete", color = Color(0xFFDC2626))
                                    }
                                }
                            }
                        }
                    }
                }

                "ANALYTICS" -> {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                            Text(
                                text = "City Waste Analytics & Category Breakdown",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // Category Breakdown Cards
                            listOf(
                                Triple("Recyclable Materials", "42% of City Total", Color(0xFF1B4332)),
                                Triple("Organic / Garden Waste", "34% of City Total", Color(0xFF2D6A4F)),
                                Triple("Mixed Municipal Waste", "18% of City Total", Color(0xFF4B5563)),
                                Triple("Electronic & Hazardous", "6% of City Total", Color(0xFFD97706))
                            ).forEach { (cat, pct, color) ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color))
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(cat, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = Color(0xFF1B4332)))
                                        }
                                        Text(pct, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF52796F)))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            Text(
                                text = "Identified Recurring Waste Hotspots",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFEF2F2),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECACA))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text("🚨 Hotspot: Brigade Road Junction (Ward 04)", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFFDC2626)))
                                    Text("4 reports in 7 days. Autonomous recommendation: Deploy 2 additional 240L bins.", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF991B1B)))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Reassign Worker Dialog
        if (ticketToReassign != null) {
            val t = ticketToReassign!!
            AlertDialog(
                onDismissRequest = { ticketToReassign = null },
                title = { Text("Reassign Worker for Ticket #${t.id}", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Select sanitation specialist to dispatch to ${t.address}:")
                        Spacer(modifier = Modifier.height(10.dp))
                        allWorkers.forEach { worker ->
                            val isSelected = selectedNewWorkerId == worker.id
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable { selectedNewWorkerId = worker.id },
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) Color(0xFF1B4332) else Color(0xFFF1F6F3)
                            ) {
                                Text(
                                    text = "${worker.name} (${worker.ward})",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = if (isSelected) Color.White else Color(0xFF1B4332),
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.reassignWorker(t.id, selectedNewWorkerId)
                            ticketToReassign = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332))
                    ) {
                        Text("Confirm Reassignment")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { ticketToReassign = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
        // Add Reward Modal
        if (showAddRewardModal) {
            AlertDialog(
                onDismissRequest = { 
                    showAddRewardModal = false
                    editingRewardId = null
                },
                title = { Text(if (editingRewardId == null) "Add New Reward" else "Edit Reward", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        OutlinedTextField(
                            value = rewardTitle,
                            onValueChange = { rewardTitle = it },
                            label = { Text("Title") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = rewardDesc,
                            onValueChange = { rewardDesc = it },
                            label = { Text("Description") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = rewardCost,
                            onValueChange = { rewardCost = it },
                            label = { Text("Cost (Credits)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = rewardCategory,
                            onValueChange = { rewardCategory = it },
                            label = { Text("Category") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (editingRewardId != null) {
                                viewModel.updateReward(
                                    Reward(
                                        id = editingRewardId!!,
                                        title = rewardTitle,
                                        description = rewardDesc,
                                        partner = "CivicLoop Partner",
                                        creditsCost = rewardCost.toIntOrNull() ?: 100,
                                        category = rewardCategory
                                    )
                                )
                            } else {
                                viewModel.addReward(
                                    title = rewardTitle,
                                    description = rewardDesc,
                                    partner = "CivicLoop Partner",
                                    cost = rewardCost.toIntOrNull() ?: 100,
                                    category = rewardCategory
                                )
                            }
                            showAddRewardModal = false
                            editingRewardId = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332))
                    ) {
                        Text(if (editingRewardId == null) "Add" else "Save")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { 
                        showAddRewardModal = false
                        editingRewardId = null
                    }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
