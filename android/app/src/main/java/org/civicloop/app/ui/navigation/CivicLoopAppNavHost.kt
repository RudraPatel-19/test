package org.civicloop.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import org.civicloop.app.ui.auth.AuthViewModel
import org.civicloop.app.ui.auth.CreateAccountScreen
import org.civicloop.app.ui.auth.ForgotPasswordScreen
import org.civicloop.app.ui.auth.SignInScreen
import org.civicloop.app.ui.classify.ClassifyWasteScreen
import org.civicloop.app.ui.classify.ClassifyWasteViewModel
import org.civicloop.app.ui.home.HomeNavigationTab
import org.civicloop.app.ui.home.HomeScreen
import org.civicloop.app.ui.home.HomeViewModel
import org.civicloop.app.ui.onboarding.OnboardingScreen
import org.civicloop.app.ui.splash.SplashScreen

sealed class AppDestination {
    object Splash : AppDestination()
    object Onboarding : AppDestination()
    object SignIn : AppDestination()
    object CreateAccount : AppDestination()
    object ForgotPassword : AppDestination()
    object Home : AppDestination()
    object ClassifyWaste : AppDestination()
}

@Composable
fun CivicLoopAppNavHost(
    authViewModel: AuthViewModel,
    homeViewModel: HomeViewModel? = null,
    classifyWasteViewModel: ClassifyWasteViewModel? = null,
    modifier: Modifier = Modifier
) {
    val session by authViewModel.session.collectAsState()
    val isOnboardingCompleted by authViewModel.isOnboardingCompleted.collectAsState()

    var currentDestination by remember { mutableStateOf<AppDestination>(AppDestination.Splash) }

    when (currentDestination) {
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
                    onSignOut = {
                        authViewModel.signOut()
                        currentDestination = AppDestination.SignIn
                    },
                    onNavigateToClassify = {
                        currentDestination = AppDestination.ClassifyWaste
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
                    onNavigateToExplore = { category ->
                        homeViewModel?.selectTab(HomeNavigationTab.Explore)
                        currentDestination = AppDestination.Home
                    }
                )
            }
        }
    }
}

