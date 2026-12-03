package com.example.ela.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.ui.graphics.vector.ImageVector

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector,
    val route: String
)

val bottomNavItems = listOf(
    BottomNavItem(
        label = "Início",
        icon = Icons.Outlined.Home,
        selectedIcon = Icons.Filled.Home,
        route = Screen.Home.route
    ),

    BottomNavItem(
        label = "Cuidados",
        icon = Icons.Outlined.FavoriteBorder,
        selectedIcon = Icons.Filled.Favorite,
        route = Screen.Care.route
    ),

    BottomNavItem(
        label = "Ciclo",
        icon = Icons.Outlined.CalendarMonth,
        selectedIcon = Icons.Filled.CalendarMonth,
        route = Screen.Cycle.route
    ),

    BottomNavItem(
        label = "Lembretes",
        icon = Icons.Outlined.Notifications,
        selectedIcon = Icons.Filled.Notifications,
        route = Screen.Reminder.route
    ),

    BottomNavItem(
        label = "Perfil",
        icon = Icons.Outlined.Person,
        selectedIcon = Icons.Filled.Person,
        route = Screen.Profile.route
    )
)