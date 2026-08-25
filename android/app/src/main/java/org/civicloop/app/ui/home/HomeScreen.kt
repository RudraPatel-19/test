package org.civicloop.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.civicloop.app.ui.home.components.ActivityPlaceholderScreen
import org.civicloop.app.ui.home.components.CivicBottomNavigation
import org.civicloop.app.ui.home.components.ClassifyWastePlaceholderScreen
import org.civicloop.app.ui.home.components.CollectionPointPreview
import org.civicloop.app.ui.home.components.CollectionRequestPlaceholderScreen
import org.civicloop.app.ui.home.components.ExplorePlaceholderScreen
import org.civicloop.app.ui.home.components.HomeHeader
import org.civicloop.app.ui.home.components.ImpactCard
import org.civicloop.app.ui.home.components.ProfilePlaceholderScreen
import org.civicloop.app.ui.home.components.QuickActionsSection
import org.civicloop.app.ui.home.components.RecentActivitySection
import org.civicloop.app.ui.home.components.ReportPlaceholderScreen
import org.civicloop.app.ui.theme.BackgroundLight
import org.civicloop.app.ui.theme.PrimaryGreen
import org.civicloop.app.ui.theme.TextPrimary
import org.civicloop.app.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSignOut: () -> Unit,
    onNavigateToClassify: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    when (state.selectedTab) {
        HomeNavigationTab.Report -> {
            ReportPlaceholderScreen(
                onBack = { viewModel.selectTab(HomeNavigationTab.Home) }
            )
        }

        HomeNavigationTab.Explore -> {
            ExplorePlaceholderScreen(
                onBack = { viewModel.selectTab(HomeNavigationTab.Home) }
            )
        }

        HomeNavigationTab.Activity -> {
            ActivityPlaceholderScreen(
                onBack = { viewModel.selectTab(HomeNavigationTab.Home) }
            )
        }

        HomeNavigationTab.Profile -> {
            ProfilePlaceholderScreen(
                userName = state.userName,
                userInitials = state.userInitials,
                onSignOut = { viewModel.signOut(onSignOut) },
                onBack = { viewModel.selectTab(HomeNavigationTab.Home) }
            )
        }

        HomeNavigationTab.Home -> {
            Scaffold(
                modifier = modifier
                    .fillMaxSize()
                    .background(BackgroundLight),
                bottomBar = {
                    CivicBottomNavigation(
                        currentTab = state.selectedTab,
                        onTabSelected = { tab -> viewModel.selectTab(tab) }
                    )
                },
                containerColor = BackgroundLight
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    when {
                        // Loading State
                        state.isLoading -> {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = PrimaryGreen,
                                        modifier = Modifier.size(36.dp),
                                        strokeWidth = 3.dp
                                    )
                                    Text(
                                        text = "Loading dashboard...",
                                        fontSize = 13.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        // Error State
                        state.errorMessage != null -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        text = state.errorMessage ?: "We couldn't load your activity.",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Button(
                                        onClick = { viewModel.loadHomeData() },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.size(8.dp))
                                        Text("Try Again", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Dashboard Content
                        else -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding(),
                                verticalArrangement = Arrangement.spacedBy(20.dp)
                            ) {
                                // 1. Header with greeting and profile initials
                                item {
                                    HomeHeader(
                                        userName = state.userName,
                                        userInitials = state.userInitials,
                                        greeting = state.greeting,
                                        unreadNotificationCount = state.unreadNotificationCount,
                                        onProfileClick = { viewModel.selectTab(HomeNavigationTab.Profile) },
                                        onNotificationClick = { /* Opens notifications in future phase */ }
                                    )
                                }

                                // 2. Civic Impact Card
                                item {
                                    ImpactCard(stats = state.stats)
                                }

                                // 3. Quick Actions
                                item {
                                    QuickActionsSection(
                                        onClassifyWaste = onNavigateToClassify,
                                        onReportWaste = { viewModel.selectTab(HomeNavigationTab.Report) },
                                        onRequestCollection = { viewModel.selectTab(HomeNavigationTab.Report) }
                                    )
                                }

                                // 4. Nearby Collection Points Preview
                                item {
                                    CollectionPointPreview(
                                        collectionPoints = state.collectionPoints,
                                        onViewMapClick = { viewModel.selectTab(HomeNavigationTab.Explore) }
                                    )
                                }

                                // 5. Recent Activity Section
                                item {
                                    RecentActivitySection(
                                        activities = state.recentActivities,
                                        onViewAllClick = { viewModel.selectTab(HomeNavigationTab.Activity) }
                                    )
                                }

                                // Bottom spacer for comfortable scroll padding
                                item {
                                    Spacer(modifier = Modifier.height(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
