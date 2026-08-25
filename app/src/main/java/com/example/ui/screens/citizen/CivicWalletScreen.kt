package com.example.ui.screens.citizen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Redemption
import com.example.data.model.Reward

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CivicWalletScreen(
    viewModel: CitizenViewModel,
    onBack: () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val rewards by viewModel.rewards.collectAsState()
    val redemptions by viewModel.redemptions.collectAsState()
    val transactions by viewModel.transactions.collectAsState()

    var selectedTab by remember { mutableStateOf("REWARDS") }
    var rewardToRedeem by remember { mutableStateOf<Reward?>(null) }
    var activeVoucher by remember { mutableStateOf<Redemption?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val userCredits = currentUser?.credits ?: 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Civic Credits & Rewards", fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF1B4332))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFFF7FAF8))
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF7FAF8))
                .padding(paddingValues),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Balance Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF1B4332), Color(0xFF2D6A4F))
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            text = "AVAILABLE BALANCE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB7E4C7),
                                letterSpacing = 1.2.sp
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "$userCredits",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Civic Credits",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color(0xFFD8F3DC)
                                ),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        HorizontalDivider(color = Color(0x33FFFFFF))

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("1 Credit = ₹1.00 Eco Benefit", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFB7E4C7)))
                            Text("Auto-Verified on Municipal Chain", style = MaterialTheme.typography.bodySmall.copy(color = Color.White, fontWeight = FontWeight.SemiBold))
                        }
                    }
                }
            }

            // Tab Selector (Rewards Marketplace vs Activity Ledger)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("REWARDS" to "Rewards Marketplace", "HISTORY" to "Transaction Ledger").forEach { (key, label) ->
                        val isSelected = selectedTab == key
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { selectedTab = key },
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
                                modifier = Modifier.padding(vertical = 10.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Tab Content
            if (selectedTab == "REWARDS") {
                item {
                    Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)) {
                        Text(
                            text = "Redeemable Sustainability Rewards",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                        )
                    }
                }

                items(rewards) { reward ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 1.dp,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2ECE6))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = Color(0xFFE8F5E9),
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = reward.category.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF2D6A4F),
                                            fontSize = 10.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }

                                Surface(
                                    color = Color(0xFFFEF3C7),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "${reward.creditsCost} Credits",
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
                                text = reward.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = reward.description,
                                style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF52796F))
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = { rewardToRedeem = reward },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332)),
                                enabled = userCredits >= reward.creditsCost
                            ) {
                                Text(
                                    text = if (userCredits >= reward.creditsCost) "Redeem Now (${reward.creditsCost} pts)" else "Insufficient Credits",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                // Transactions History
                item {
                    Column(modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)) {
                        Text(
                            text = "Credit Activity Ledger",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                        )
                    }
                }

                items(transactions) { tx ->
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
                                    .background(if (tx.isPositive) Color(0xFFE8F5E9) else Color(0xFFFEE2E2)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (tx.isPositive) Icons.Default.Add else Icons.Default.Remove,
                                    contentDescription = null,
                                    tint = if (tx.isPositive) Color(0xFF2D6A4F) else Color(0xFFDC2626),
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tx.reason,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332))
                                )
                                Text(
                                    text = "Verified on municipal ledger",
                                    style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF52796F), fontSize = 10.sp)
                                )
                            }

                            Text(
                                text = "${if (tx.isPositive) "+" else "-"}${tx.amount} pts",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (tx.isPositive) Color(0xFF2D6A4F) else Color(0xFFDC2626)
                                )
                            )
                        }
                    }
                }
            }
        }

        // Redeem Confirmation Dialog
        if (rewardToRedeem != null) {
            val r = rewardToRedeem!!
            AlertDialog(
                onDismissRequest = { rewardToRedeem = null },
                title = { Text("Confirm Redemption", fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)) },
                text = {
                    Column {
                        Text("Redeem ${r.title} for ${r.creditsCost} Civic Credits?")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Partner: ${r.partner}", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF52796F)))
                        Text(r.terms, style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF6B7280)))
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.redeemReward(
                                rewardId = r.id,
                                onSuccess = { redemption ->
                                    rewardToRedeem = null
                                    activeVoucher = redemption
                                },
                                onError = { msg ->
                                    rewardToRedeem = null
                                    errorMessage = msg
                                }
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332))
                    ) {
                        Text("Confirm & Generate Voucher")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { rewardToRedeem = null }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Voucher QR Code Presentation Dialog
        if (activeVoucher != null) {
            val v = activeVoucher!!
            AlertDialog(
                onDismissRequest = { activeVoucher = null },
                icon = {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE8F5E9)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(imageVector = Icons.Default.QrCode2, contentDescription = null, tint = Color(0xFF2D6A4F), modifier = Modifier.size(36.dp))
                    }
                },
                title = {
                    Text(
                        text = "Voucher Ready to Scan",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B4332),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                },
                text = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = v.rewardTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF1B4332)),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Visual QR Matrix representation
                        Surface(
                            color = Color(0xFF1E2922),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.QrCodeScanner,
                                    contentDescription = null,
                                    tint = Color(0xFFD8F3DC),
                                    modifier = Modifier.size(96.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = v.redemptionCode,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        letterSpacing = 2.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Present this QR voucher at ${v.partner} to redeem your benefit.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF52796F)),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { activeVoucher = null },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B4332))
                    ) {
                        Text("Done")
                    }
                }
            )
        }
    }
}
