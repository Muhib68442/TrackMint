package com.muhib68442.trackmint.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.muhib68442.trackmint.core.sound.rememberClickSound
import com.muhib68442.trackmint.ui.screens.AboutScreen
import com.muhib68442.trackmint.ui.screens.CategoriesScreen
import com.muhib68442.trackmint.ui.screens.DashboardScreen
import com.muhib68442.trackmint.ui.screens.ImportExportScreen
import com.muhib68442.trackmint.ui.screens.RecordDetailScreen
import com.muhib68442.trackmint.ui.screens.RecordsScreen
import com.muhib68442.trackmint.ui.screens.SettingsScreen
import com.muhib68442.trackmint.ui.screens.StatisticsScreen
import com.muhib68442.trackmint.ui.undo.UndoViewModel

@Composable
fun TrackMintRoot(
    startNewRecord: Boolean = false,
    onNewRecordHandled: () -> Unit = {},
    undoViewModel: UndoViewModel = hiltViewModel(),
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = TopLevelDestination.all.any { it.route == currentRoute }
    val snackbarHostState = remember { SnackbarHostState() }
    val pendingUndo by undoViewModel.pending.collectAsStateWithLifecycle()

    LaunchedEffect(pendingUndo) {
        val item = pendingUndo ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = item.label,
            actionLabel = "Undo",
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed) {
            if (!undoViewModel.undo()) {
                snackbarHostState.showSnackbar("Could not undo")
            }
        } else {
            undoViewModel.clear()
        }
    }

    LaunchedEffect(startNewRecord) {
        if (startNewRecord) {
            navController.navigate(TopLevelDestination.Records.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val navigateToTopLevel: (TopLevelDestination) -> Unit = { destination ->
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (isTopLevel) {
                FloatingNavBar(
                    currentRoute = currentRoute,
                    onNavigate = navigateToTopLevel,
                )
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TopLevelDestination.Dashboard.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            enterTransition = {
                fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 0.98f)
            },
            exitTransition = {
                fadeOut(tween(160)) + scaleOut(tween(160), targetScale = 1.02f)
            },
            popEnterTransition = {
                fadeIn(tween(220)) + scaleIn(tween(220), initialScale = 1.02f)
            },
            popExitTransition = {
                fadeOut(tween(160)) + scaleOut(tween(160), targetScale = 0.98f)
            },
        ) {
            composable(TopLevelDestination.Dashboard.route) {
                DashboardScreen(
                    onRecordClick = { recordId ->
                        navController.navigate(Routes.recordDetail(recordId))
                    },
                    onOpenRecords = { navigateToTopLevel(TopLevelDestination.Records) },
                    onOpenStatistics = { navigateToTopLevel(TopLevelDestination.Statistics) },
                    onOpenSettings = { navigateToTopLevel(TopLevelDestination.Settings) },
                )
            }
            composable(TopLevelDestination.Records.route) {
                RecordsScreen(
                    onRecordClick = { recordId ->
                        navController.navigate(Routes.recordDetail(recordId))
                    },
                    startNewRecord = startNewRecord,
                    onNewRecordHandled = onNewRecordHandled,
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
                    onOpenCategories = { navController.navigate(Routes.CATEGORIES) },
                    onOpenImportExport = { navController.navigate(Routes.IMPORT_EXPORT) },
                    onOpenAbout = { navController.navigate(Routes.ABOUT) },
                )
            }
            composable(Routes.CATEGORIES) {
                CategoriesScreen(onBack = { navController.popBackStack() })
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

/** Floating, rounded bottom bar with pill-shaped selected destinations. */
@Composable
private fun FloatingNavBar(
    currentRoute: String?,
    onNavigate: (TopLevelDestination) -> Unit,
) {
    val clickSound = rememberClickSound()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TopLevelDestination.all.forEach { destination ->
                    val selected = currentRoute == destination.route
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (!selected) {
                                    clickSound()
                                    onNavigate(destination)
                                }
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        Color.Transparent
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (selected) {
                                    destination.selectedIcon
                                } else {
                                    destination.unselectedIcon
                                },
                                contentDescription = destination.label,
                                tint = if (selected) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(21.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
