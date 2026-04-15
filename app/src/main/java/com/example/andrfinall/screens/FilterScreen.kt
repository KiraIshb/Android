package com.example.andrfinall.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.andrfinall.utils.FilterPreferences

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val prefs = remember { FilterPreferences(context) }

    var minRating by remember { mutableStateOf(prefs.minRating) }
    var ratingText by remember { mutableStateOf(if (minRating > 0) minRating.toString() else "") }

    var durationType by remember { mutableStateOf(prefs.durationType) }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Фильтры") }) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Рейтинг
                OutlinedTextField(
                    value = ratingText,
                    onValueChange = {
                        ratingText = it
                        minRating = it.toFloatOrNull()?.coerceIn(0f, 10f) ?: 0f
                    },
                    label = { Text("Мин. рейтинг (0-10)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    isError = ratingText.isNotBlank() && (ratingText.toFloatOrNull()?.let { it < 0 || it > 10 } ?: false)
                )

                Column {
                    Text("Длительность", style = MaterialTheme.typography.labelMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = durationType == "all",
                            onClick = { durationType = "all" },
                            label = { Text("Все") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = durationType == "short",
                            onClick = { durationType = "short" },
                            label = { Text("Короткие (< 90 мин)") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = durationType == "long",
                            onClick = { durationType = "long" },
                            label = { Text("Длинные (> 120 мин)") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        prefs.minRating = 0f
                        prefs.durationType = "all"
                        navController.navigateUp()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Сбросить")
                }

                Button(
                    onClick = {
                        prefs.minRating = minRating
                        prefs.durationType = durationType
                        navController.navigateUp()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Применить")
                }
            }
        }
    }
}