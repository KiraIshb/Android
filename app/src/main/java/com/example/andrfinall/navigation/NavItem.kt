package com.example.andrfinall.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    data object List : NavItem("list", "Список", Icons.Default.List)
    data object Profile : NavItem("profile", "Профиль", Icons.Default.Person)
    data object Filters : NavItem("filters", "Фильтры", Icons.Default.Settings)

    data object Favorites : NavItem("favorites", "Избранное", Icons.Default.Favorite)
}