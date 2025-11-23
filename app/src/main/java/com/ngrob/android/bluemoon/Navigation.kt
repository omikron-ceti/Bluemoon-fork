package com.ngrob.android.bluemoon

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    @StringRes val resourceId: Int,
    val icon: ImageVector,

) {
    object Dashboard : BottomNavItem("dashboard", R.string.overview, Icons.Outlined.Home)
    object Calendar : BottomNavItem("calendar", R.string.calendar, Icons.Outlined.DateRange)
    object Statistics : BottomNavItem("statistics", R.string.statistics, Icons.Outlined.Analytics)
    object Settings : BottomNavItem("settings", R.string.settings, Icons.Outlined.Settings)
}

sealed class Route(
    val route: String
) {
    object AddSymptom : Route(route = "add_symptom")
    object EditPeriod : Route(route = "edit_period")
}