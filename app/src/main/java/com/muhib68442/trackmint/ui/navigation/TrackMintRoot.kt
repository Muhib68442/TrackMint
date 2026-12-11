package com.muhib68442.trackmint.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.muhib68442.trackmint.ui.screens.AboutScreen
import com.muhib68442.trackmint.ui.screens.DashboardScreen
import com.muhib68442.trackmint.ui.screens.ImportExportScreen
import com.muhib68442.trackmint.ui.screens.RecordDetailScreen
import com.muhib68442.trackmint.ui.screens.RecordsScreen
import com.muhib68442.trackmint.ui.screens.SettingsScreen
import com.muhib68442.trackmint.ui.screens.StatisticsScreen

@Composable
fun TrackMintRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = TopLevelDestination.all.any { it.route == currentRoute }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (isTopLevel) {
                NavigationBar {
                    TopLevelDestination.all.forEach { destination ->
                        val selected = currentRoute == destination.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destination.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (selected) {
                                        destination.selectedIcon
                                    } else {
                                        destination.unselectedIcon
                                    },
                                    contentDescription = destination.label,
                                )
                            },
                            label = { Text(destination.label) },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Dashboard.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(TopLevelDestination.Dashboard.route) {
                DashboardScreen(
                    onRecordClick = { recordId ->
                        navController.navigate(Routes.recordDetail(recordId))
                    },
                )
            }
            composable(TopLevelDestination.Records.route) {
                RecordsScreen(
                    onRecordClick = { recordId ->
                        navController.navigate(Routes.recordDetail(recordId))
                    },
                )
            }
            composable(
                route = Routes.RECORD_DETAIL,
                arguments = listOf(navArgument("recordId") { type = NavType.LongType }),
            ) {
                RecordDetailScreen(
                    onBack = { navController.popBackStack() },
                )
            }
            composable(TopLevelDestination.Statistics.route) {
                StatisticsScreen()
            }
            composable(TopLevelDestination.Settings.route) {
                SettingsScreen(
                    onOpenImportExport = { navController.navigate(Routes.IMPORT_EXPORT) },
                    onOpenAbout = { navController.navigate(Routes.ABOUT) },
                )
            }
            composable(Routes.ABOUT) {
                AboutScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.IMPORT_EXPORT) {
                ImportExportScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
