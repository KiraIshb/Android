package com.example.andrfinall.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.material3.Badge
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.andrfinall.utils.FilterPreferences

@Composable
fun BottomNavBar(navController: NavController) {
    val context = LocalContext.current
    val prefs = remember { FilterPreferences(context) }

    // Переменные для отслеживания изменений
    var minRating by remember { mutableStateOf(prefs.minRating) }
    var durationType by remember { mutableStateOf(prefs.durationType) }

    // Обновляем значения при каждом переключении на список
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(currentRoute) {
        if (currentRoute == "list") {
            minRating = prefs.minRating
            durationType = prefs.durationType
        }
    }

    val hasActiveFilters = minRating > 0 || durationType != "all"

    val items = listOf(
        NavItem.Profile,
        NavItem.List,
        NavItem.Filters,
        NavItem.Favorites
    )

    BottomAppBar {
        items.forEach { item ->
            NavigationBarItem(
                icon = {
                    Box {
                        Icon(item.icon, contentDescription = item.title)
                        if (item == NavItem.List && hasActiveFilters) {
                            Badge(
                                modifier = Modifier.offset(x = 12.dp, y = (-6).dp)
                            ) {
                                Text("!")
                            }
                        }
                    }
                },
                label = { Text(item.title) },
                selected = currentRoute == item.route,
                onClick = {
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}