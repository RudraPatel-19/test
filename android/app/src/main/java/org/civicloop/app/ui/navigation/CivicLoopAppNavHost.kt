package org.civicloop.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import org.civicloop.app.data.collection.CollectionRepository
import org.civicloop.app.data.explore.ExploreRepository
import org.civicloop.app.data.report.ReportRepository
import org.civicloop.app.ui.activity.ActivityScreen
import org.civicloop.app.ui.activity.ActivityViewModel
import org.civicloop.app.ui.auth.AuthViewModel
import org.civicloop.app.ui.auth.CreateAccountScreen
import org.civicloop.app.ui.auth.ForgotPasswordScreen
import org.civicloop.app.ui.auth.SignInScreen
import org.civicloop.app.ui.classify.ClassifyWasteScreen
import org.civicloop.app.ui.classify.ClassifyWasteViewModel
import org.civicloop.app.ui.collection.request.RequestCollectionScreen
import org.civicloop.app.ui.collection.schedule.PickupScheduleScreen
import org.civicloop.app.ui.explore.ExploreScreen
import org.civicloop.app.ui.explore.ExploreViewModel
import org.civicloop.app.ui.explore.details.CollectionPointDetailsScreen
import org.civicloop.app.ui.home.HomeNavigationTab
import org.civicloop.app.ui.home.HomeScreen
import org.civicloop.app.ui.home.HomeViewModel
import org.civicloop.app.ui.onboarding.OnboardingScreen
import org.civicloop.app.ui.report.ReportWasteScreen
import org.civicloop.app.ui.report.ReportWasteViewModel
import org.civicloop.app.ui.report.confirmation.ReportConfirmationScreen
import org.civicloop.app.ui.report.confirmation.ReportConfirmationViewModel
import org.civicloop.app.ui.report.confirmation.ReportConfirmationViewModelFactory
import org.civicloop.app.ui.report.details.ReportDetailsScreen
import org.civicloop.app.ui.report.offline.OfflineReportsScreen
import org.civicloop.app.ui.splash.SplashScreen

sealed class AppDestination {
    object Splash : AppDestination()
    object Onboarding : AppDestination()
    object SignIn : AppDestination()
    object CreateAccount : AppDestination()
    object ForgotPassword : AppDestination()
    object Home : AppDestination()
    object Activity : AppDestination()
    object ClassifyWaste : AppDestination()
    object ReportWaste : AppDestination()
    data class ReportConfirmation(val reportId: String) : AppDestination()
    data class ReportDetails(val reportId: String) : AppDestination()
    object OfflineReports : AppDestination()
    object Explore : AppDestination()
    data class CollectionPointDetails(val collectionPointId: String) : AppDestination()
    data class RequestCollection(val collectionPointId: String) : AppDestination()
    data class PickupSchedule(val collectionRequestId: String? = null) : AppDestination()
}

@Composable
fun CivicLoopAppNavHost(
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel? = null,
    classifyWasteViewModel: ClassifyWasteViewModel? = null,
    reportWasteViewModel: ReportWasteViewModel? = null,
    reportRepository: ReportRepository? = null,
    exploreViewModel: ExploreViewModel? = null,
    exploreRepository: ExploreRepository? = null,
    collectionRepository: CollectionRepository? = null,
    activityViewModel: ActivityViewModel? = null,
    modifier: Modifier = Modifier
) {
    val session by authViewModel.session.collectAsState()
    val isOnboardingCompleted by authViewModel.isOnboardingCompleted.collectAsState()

    var currentDestination by remember { mutableStateOf<AppDestination>(AppDestination.Splash) }

    when (val dest = currentDestination) {
        AppDestination.Splash -> {
            SplashScreen(
                onSplashFinished = {
                    currentDestination = when {
                        session.isLoggedIn -> AppDestination.Home
                        !isOnboardingCompleted -> AppDestination.Onboarding
                        else -> AppDestination.SignIn
                    }
                }
            )
        }

        AppDestination.Onboarding -> {
            OnboardingScreen(
                onFinishOnboarding = {
                    authViewModel.completeOnboarding()
                    currentDestination = AppDestination.SignIn
                }
            )
        }

        AppDestination.SignIn -> {
            SignInScreen(
                viewModel = authViewModel,
                onNavigateToCreateAccount = {
                    currentDestination = AppDestination.CreateAccount
                },
                onNavigateToForgotPassword = {
                    currentDestination = AppDestination.ForgotPassword
                },
                onSignInSuccess = {
                    homeViewModel?.loadHomeData()
                    currentDestination = AppDestination.Home
                }
            )
        }

        AppDestination.CreateAccount -> {
            CreateAccountScreen(
                viewModel = authViewModel,
                onNavigateBack = {
                    currentDestination = AppDestination.SignIn
                },
                onAccountCreated = {
                    homeViewModel?.loadHomeData()
                    currentDestination = AppDestination.Home
                }
            )
        }

        AppDestination.ForgotPassword -> {
            ForgotPasswordScreen(
                viewModel = authViewModel,
                onNavigateBack = {
                    currentDestination = AppDestination.SignIn
                },
                onResetSuccess = {
                    currentDestination = AppDestination.SignIn
                }
            )
        }

        AppDestination.Home -> {
            if (homeViewModel != null) {
                HomeScreen(
                    viewModel = homeViewModel,
                    exploreViewModel = exploreViewModel,
                    activityViewModel = activityViewModel,
                    onSignOut = {
                        authViewModel.signOut()
                        currentDestination = AppDestination.SignIn
                    },
                    onNavigateToClassify = {
                        currentDestination = AppDestination.ClassifyWaste
                    },
                    onNavigateToReportWaste = {
                        currentDestination = AppDestination.ReportWaste
                    },
                    onNavigateToActivity = {
                        homeViewModel.selectTab(HomeNavigationTab.Activity)
                    },
                    onNavigateToPickupSchedule = { reqId ->
                        currentDestination = AppDestination.PickupSchedule(reqId)
                    },
                    onNavigateToCollectionPointDetails = { id ->
                        currentDestination = AppDestination.CollectionPointDetails(id)
                    },
                    onNavigateToReportDetails = { id ->
                        currentDestination = AppDestination.ReportDetails(id)
                    }
                )
            }
        }

        AppDestination.Activity -> {
            if (activityViewModel != null) {
                ActivityScreen(
                    viewModel = activityViewModel,
                    onNavigateBack = {
                        currentDestination = AppDestination.Home
                    },
                    onNavigateToReportDetails = { id ->
                        currentDestination = AppDestination.ReportDetails(id)
                    },
                    onNavigateToPickupSchedule = { id ->
                        currentDestination = AppDestination.PickupSchedule(id)
                    },
                    onNavigateToClassify = {
                        currentDestination = AppDestination.ClassifyWaste
                    },
                    onNavigateToReportWaste = {
                        currentDestination = AppDestination.ReportWaste
                    },
                    onNavigateToRequestCollection = {
                        currentDestination = AppDestination.Explore
                    }
                )
            }
        }

        AppDestination.Explore -> {
            if (exploreViewModel != null) {
                ExploreScreen(
                    viewModel = exploreViewModel,
                    onNavigateToDetails = { id ->
                        currentDestination = AppDestination.CollectionPointDetails(id)
                    },
                    onNavigateToReportDetails = { id ->
                        currentDestination = AppDestination.ReportDetails(id)
                    }
                )
            }
        }

        is AppDestination.CollectionPointDetails -> {
            if (exploreRepository != null) {
                CollectionPointDetailsScreen(
                    collectionPointId = dest.collectionPointId,
                    exploreRepository = exploreRepository,
                    onNavigateBack = {
                        currentDestination = AppDestination.Home
                    },
                    onRequestCollection = { pointId ->
                        currentDestination = AppDestination.RequestCollection(pointId)
                    }
                )
            }
        }

        is AppDestination.RequestCollection -> {
            if (collectionRepository != null) {
                RequestCollectionScreen(
                    collectionPointId = dest.collectionPointId,
                    collectionRepository = collectionRepository,
                    onNavigateBack = {
                        currentDestination = AppDestination.CollectionPointDetails(dest.collectionPointId)
                    },
                    onRequestSubmitted = { requestId ->
                        currentDestination = AppDestination.PickupSchedule(requestId)
                    }
                )
            }
        }

        is AppDestination.PickupSchedule -> {
            if (collectionRepository != null) {
                PickupScheduleScreen(
                    requestId = dest.collectionRequestId,
                    collectionRepository = collectionRepository,
                    onNavigateHome = {
                        currentDestination = AppDestination.Home
                    },
                    onNavigateToActivity = {
                        homeViewModel?.selectTab(HomeNavigationTab.Activity)
                        currentDestination = AppDestination.Home
                    },
                    onNavigateToRequestCollection = {
                        homeViewModel?.selectTab(HomeNavigationTab.Explore)
                        currentDestination = AppDestination.Home
                    }
                )
            }
        }

        AppDestination.ClassifyWaste -> {
            if (classifyWasteViewModel != null) {
                ClassifyWasteScreen(
                    viewModel = classifyWasteViewModel,
                    onNavigateBack = {
                        currentDestination = AppDestination.Home
                    },
                    onNavigateToExplore = { _ ->
                        homeViewModel?.selectTab(HomeNavigationTab.Explore)
                        currentDestination = AppDestination.Home
                    }
                )
            }
        }

        AppDestination.ReportWaste -> {
            if (reportWasteViewModel != null) {
                ReportWasteScreen(
                    viewModel = reportWasteViewModel,
                    onNavigateBack = {
                        currentDestination = AppDestination.Home
                    },
                    onReportSubmitted = { reportId, _ ->
                        currentDestination = AppDestination.ReportConfirmation(reportId)
                    },
                    onNavigateToOfflineQueue = {
                        currentDestination = AppDestination.OfflineReports
                    }
                )
            }
        }

        is AppDestination.ReportConfirmation -> {
            if (reportRepository != null) {
                val confirmationViewModel: ReportConfirmationViewModel = viewModel(
                    key = "confirmation_${dest.reportId}",
                    factory = ReportConfirmationViewModelFactory(dest.reportId, reportRepository)
                )

                ReportConfirmationScreen(
                    viewModel = confirmationViewModel,
                    onViewReport = { id ->
                        currentDestination = AppDestination.ReportDetails(id)
                    },
                    onViewOfflineReports = {
                        currentDestination = AppDestination.OfflineReports
                    },
                    onBackToHome = {
                        currentDestination = AppDestination.Home
                    }
                )
            }
        }

        is AppDestination.ReportDetails -> {
            if (reportRepository != null) {
                ReportDetailsScreen(
                    reportId = dest.reportId,
                    reportRepository = reportRepository,
                    onNavigateBack = {
                        currentDestination = AppDestination.Home
                    },
                    onNavigateHome = {
                        currentDestination = AppDestination.Home
                    }
                )
            }
        }

        AppDestination.OfflineReports -> {
            if (reportRepository != null) {
                OfflineReportsScreen(
                    reportRepository = reportRepository,
                    onNavigateBack = {
                        currentDestination = AppDestination.Home
                    },
                    onNavigateToDetails = { id ->
                        currentDestination = AppDestination.ReportDetails(id)
                    }
                )
            }
        }
    }
}


