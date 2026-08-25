package org.civicloop.app.ui.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AddLocationAlt
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.civicloop.app.ui.home.HomeNavigationTab
import org.civicloop.app.ui.theme.DividerLight
import org.civicloop.app.ui.theme.PrimaryGreen
import org.civicloop.app.ui.theme.SurfaceLight
import org.civicloop.app.ui.theme.TextSecondary

@Composable
fun CivicBottomNavigation(
    currentTab: HomeNavigationTab,
    onTabSelected: (HomeNavigationTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(SurfaceLight)
    ) {
        Column {
            Divider(color = DividerLight, thickness = 1.dp)

            NavigationBar(
                containerColor = SurfaceLight,
                contentColor = PrimaryGreen,
                tonalElevation = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .navigationBarsPadding()
            ) {
                // 1. Home
                NavigationBarItem(
                    selected = currentTab == HomeNavigationTab.Home,
                    onClick = { onTabSelected(HomeNavigationTab.Home) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == HomeNavigationTab.Home) Icons.Filled.Home else Icons.Outlined.Home,
                            contentDescription = "Home",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Home",
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == HomeNavigationTab.Home) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryGreen,
                        selectedTextColor = PrimaryGreen,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )

                // 2. Report
                NavigationBarItem(
                    selected = currentTab == HomeNavigationTab.Report,
                    onClick = { onTabSelected(HomeNavigationTab.Report) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == HomeNavigationTab.Report) Icons.Filled.AddLocationAlt else Icons.Outlined.AddLocationAlt,
                            contentDescription = "Report",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Report",
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == HomeNavigationTab.Report) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryGreen,
                        selectedTextColor = PrimaryGreen,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )

                // 3. Explore
                NavigationBarItem(
                    selected = currentTab == HomeNavigationTab.Explore,
                    onClick = { onTabSelected(HomeNavigationTab.Explore) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == HomeNavigationTab.Explore) Icons.Filled.Explore else Icons.Outlined.Explore,
                            contentDescription = "Explore",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Explore",
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == HomeNavigationTab.Explore) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryGreen,
                        selectedTextColor = PrimaryGreen,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )

                // 4. Activity
                NavigationBarItem(
                    selected = currentTab == HomeNavigationTab.Activity,
                    onClick = { onTabSelected(HomeNavigationTab.Activity) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == HomeNavigationTab.Activity) Icons.Filled.History else Icons.Outlined.History,
                            contentDescription = "Activity",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Activity",
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == HomeNavigationTab.Activity) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryGreen,
                        selectedTextColor = PrimaryGreen,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )

                // 5. Profile
                NavigationBarItem(
                    selected = currentTab == HomeNavigationTab.Profile,
                    onClick = { onTabSelected(HomeNavigationTab.Profile) },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == HomeNavigationTab.Profile) Icons.Filled.Person else Icons.Outlined.Person,
                            contentDescription = "Profile",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            text = "Profile",
                            fontSize = 11.sp,
                            fontWeight = if (currentTab == HomeNavigationTab.Profile) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryGreen,
                        selectedTextColor = PrimaryGreen,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = Color(0xFFE8F5E9)
                    )
                )
            }
        }
    }
}
