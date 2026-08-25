package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.Role
import com.example.ui.screens.admin.AdminDashboardScreen
import com.example.ui.screens.admin.AdminViewModel
import com.example.ui.screens.auth.AuthViewModel
import com.example.ui.screens.auth.LoginScreen
import com.example.ui.screens.citizen.*
import com.example.ui.screens.worker.WorkerDashboardScreen
import com.example.ui.screens.worker.WorkerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CivicLoopApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val citizenViewModel: CitizenViewModel = hiltViewModel()
    val workerViewModel: WorkerViewModel = hiltViewModel()
    val adminViewModel: AdminViewModel = hiltViewModel()

    val currentUser by authViewModel.currentUser.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val isAuthScreen = currentRoute == "login" || currentRoute == null

    Scaffold(
        topBar = {
            if (!isAuthScreen && currentUser != null) {
                Surface(
                    color = Color(0xFF1B4332),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF2D6A4F)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Recycling,
                                    contentDescription = null,
                                    tint = Color(0xFFD8F3DC),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "CivicLoop",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }

                        // Floating Demo Role Switcher Pill
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0x33FFFFFF))
                                .padding(2.dp),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            listOf(
                                Triple(Role.CITIZEN, "Citizen", "citizen_dashboard"),
                                Triple(Role.WORKER, "Worker", "worker_dashboard"),
                                Triple(Role.ADMIN, "Admin", "admin_dashboard")
                            ).forEach { (role, label, targetRoute) ->
                                val isCurrentRole = currentUser?.role == role
                                Surface(
                                    modifier = Modifier.clickable {
                                        authViewModel.switchRole(role)
                                        navController.navigate(targetRoute) {
                                            popUpTo("citizen_dashboard") { inclusive = false }
                                        }
                                    },
                                    color = if (isCurrentRole) Color(0xFF52B788) else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCurrentRole) Color(0xFF1B4332) else Color(0xFFD8F3DC),
                                            fontSize = 11.sp
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = {
                                authViewModel.logout()
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Logout",
                                tint = Color(0xFFD8F3DC),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("login") {
                LoginScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = { role ->
                        val target = when (role) {
                            Role.CITIZEN -> "citizen_dashboard"
                            Role.WORKER -> "worker_dashboard"
                            Role.ADMIN -> "admin_dashboard"
                        }
                        navController.navigate(target) {
                            popUpTo("login") { inclusive = true }
                        }
                    }
                )
            }

            composable("citizen_dashboard") {
                CitizenDashboardScreen(
                    viewModel = citizenViewModel,
                    onNavigateToReport = { navController.navigate("report_waste") },
                    onNavigateToMyReports = { navController.navigate("my_reports") },
                    onNavigateToWallet = { navController.navigate("civic_wallet") },
                    onNavigateToLeaderboard = { navController.navigate("leaderboard") },
                    onNavigateToLiveTracking = { ticketId -> navController.navigate("live_tracking/$ticketId") },
                    onNavigateToVerificationReview = { ticketId -> navController.navigate("verification_review/$ticketId") }
                )
            }

            composable("report_waste") {
                ReportWasteScreen(
                    viewModel = citizenViewModel,
                    onBack = { navController.popBackStack() },
                    onReportSubmitted = { ticketId ->
                        navController.navigate("live_tracking/$ticketId") {
                            popUpTo("citizen_dashboard") { inclusive = false }
                        }
                    }
                )
            }

            composable("my_reports") {
                MyReportsScreen(
                    viewModel = citizenViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateToLiveTracking = { ticketId -> navController.navigate("live_tracking/$ticketId") },
                    onNavigateToVerificationReview = { ticketId -> navController.navigate("verification_review/$ticketId") }
                )
            }

            composable(
                route = "live_tracking/{ticketId}",
                arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
            ) { backStackEntry ->
                val ticketId = backStackEntry.arguments?.getString("ticketId") ?: ""
                LiveTrackingScreen(
                    ticketId = ticketId,
                    viewModel = citizenViewModel,
                    onBack = { navController.popBackStack() },
                    onNavigateToVerification = { tid -> navController.navigate("verification_review/$tid") }
                )
            }

            composable(
                route = "verification_review/{ticketId}",
                arguments = listOf(navArgument("ticketId") { type = NavType.StringType })
            ) { backStackEntry ->
                val ticketId = backStackEntry.arguments?.getString("ticketId") ?: ""
                VerificationReviewScreen(
                    ticketId = ticketId,
                    viewModel = citizenViewModel,
                    onBack = { navController.popBackStack() },
                    onConfirmed = {
                        navController.navigate("citizen_dashboard") {
                            popUpTo("citizen_dashboard") { inclusive = true }
                        }
                    }
                )
            }

            composable("civic_wallet") {
                CivicWalletScreen(
                    viewModel = citizenViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable("leaderboard") {
                LeaderboardScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable("worker_dashboard") {
                WorkerDashboardScreen(
                    viewModel = workerViewModel
                )
            }

            composable("admin_dashboard") {
                AdminDashboardScreen(
                    viewModel = adminViewModel
                )
            }
        }
    }
}
