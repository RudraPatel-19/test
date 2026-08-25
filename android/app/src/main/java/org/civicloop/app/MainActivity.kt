package org.civicloop.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import org.civicloop.app.ui.activity.ActivityViewModel
import org.civicloop.app.ui.auth.AuthViewModel
import org.civicloop.app.ui.classify.ClassifyWasteViewModel
import org.civicloop.app.ui.explore.ExploreViewModel
import org.civicloop.app.ui.home.HomeViewModel
import org.civicloop.app.ui.navigation.CivicLoopAppNavHost
import org.civicloop.app.ui.theme.BackgroundLight
import org.civicloop.app.ui.theme.CivicLoopTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val app = application as CivicLoopApplication

        val authViewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AuthViewModel(app.authRepository) as T
                }
            }
        )[AuthViewModel::class.java]

        val homeViewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return HomeViewModel(
                        sessionManager = app.sessionManager,
                        userDao = app.database.userDao(),
                        homeRepository = app.homeRepository
                    ) as T
                }
            }
        )[HomeViewModel::class.java]

        val classifyWasteViewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ClassifyWasteViewModel(app.wasteRepository) as T
                }
            }
        )[ClassifyWasteViewModel::class.java]

        val reportWasteViewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return org.civicloop.app.ui.report.ReportWasteViewModel(app.reportRepository) as T
                }
            }
        )[org.civicloop.app.ui.report.ReportWasteViewModel::class.java]

        val exploreViewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ExploreViewModel(app.exploreRepository) as T
                }
            }
        )[ExploreViewModel::class.java]

        val activityViewModel = ViewModelProvider(
            this,
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ActivityViewModel(
                        reportRepository = app.reportRepository,
                        wasteRepository = app.wasteRepository,
                        collectionRepository = app.collectionRepository,
                        activityDao = app.database.activityDao(),
                        sessionManager = app.sessionManager
                    ) as T
                }
            }
        )[ActivityViewModel::class.java]

        setContent {
            CivicLoopTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = BackgroundLight
                ) {
                    CivicLoopAppNavHost(
                        authViewModel = authViewModel,
                        homeViewModel = homeViewModel,
                        classifyWasteViewModel = classifyWasteViewModel,
                        reportWasteViewModel = reportWasteViewModel,
                        reportRepository = app.reportRepository,
                        exploreViewModel = exploreViewModel,
                        exploreRepository = app.exploreRepository,
                        collectionRepository = app.collectionRepository,
                        activityViewModel = activityViewModel
                    )
                }
            }
        }
    }
}

