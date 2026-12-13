package com.muhib68442.trackmint.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SpaceDashboard
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SpaceDashboard
import androidx.compose.ui.graphics.vector.ImageVector

sealed class TopLevelDestination(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    data object Dashboard : TopLevelDestination(
        route = "dashboard",
        label = "Dashboard",
        selectedIcon = Icons.Filled.SpaceDashboard,
        unselectedIcon = Icons.Outlined.SpaceDashboard,
    )

    data object Records : TopLevelDestination(
        route = "records",
        label = "Records",
        selectedIcon = Icons.AutoMirrored.Filled.ReceiptLong,
        unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
    )

    data object Statistics : TopLevelDestination(
        route = "statistics",
        label = "Statistics",
        selectedIcon = Icons.Filled.Insights,
        unselectedIcon = Icons.Outlined.Insights,
    )

    data object Settings : TopLevelDestination(
        route = "settings",
        label = "Settings",
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
    )

    companion object {
        val all = listOf(Dashboard, Records, Statistics, Settings)
    }
}

object Routes {
    const val RECORD_DETAIL = "record/{recordId}"
    const val ABOUT = "about"
    const val IMPORT_EXPORT = "import-export"
    const val CATEGORIES = "categories"

    fun recordDetail(recordId: Long): String = "record/$recordId"
}
