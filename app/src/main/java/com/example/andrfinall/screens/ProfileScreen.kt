package com.example.andrfinall.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.andrfinall.data.datastore.Profile
import com.example.andrfinall.utils.rememberImagePicker
import com.example.andrfinall.viewmodels.ProfileViewModel
import com.example.andrfinall.utils.AlarmScheduler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel
) {
    val context = LocalContext.current
    val profile by viewModel.profile.collectAsState()

    LaunchedEffect(profile) {
        val alarmScheduler = AlarmScheduler(context)

        // Проверяем разрешение на точные будильники
        val alarmManager = context.getSystemService(android.app.AlarmManager::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
            if (!alarmManager.canScheduleExactAlarms()) {
                // Отправляем пользователя в настройки
                val intent = android.content.Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                intent.data = android.net.Uri.parse("package:${context.packageName}")
                context.startActivity(intent)
                return@LaunchedEffect
            }
        }

        if (profile.favoriteTime.isNotBlank()) {
            alarmScheduler.scheduleAlarm(profile.fullName, profile.favoriteTime)
        } else {
            alarmScheduler.cancelAlarm()
        }
    }

    val imagePicker = rememberImagePicker { uri ->
        // Сохраняем URI фото
        viewModel.updateProfile(
            profile.copy(photoUri = uri.toString())
        )
    }

    // Разрешения для Android 13+
    val permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        arrayOf(android.Manifest.permission.READ_MEDIA_IMAGES, android.Manifest.permission.CAMERA)
    } else {
        arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE, android.Manifest.permission.CAMERA)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Профиль") },
                actions = {
                    IconButton(onClick = { navController.navigate("edit_profile") }) {
                        Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Surface(
                modifier = Modifier.size(100.dp),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                if (profile.photoUri != null) {
                    AsyncImage(
                        model = Uri.parse(profile.photoUri),
                        contentDescription = "Аватар",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Нет фото", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // ФИО
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("ФИО", style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = profile.fullName.ifEmpty { "Не указано" },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Должность
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Должность", style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = profile.jobTitle.ifEmpty { "Не указано" },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // Резюме
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val url = profile.resumeUrl
                        if (url.isNotBlank()) {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        }
                    },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Резюме", style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = profile.resumeUrl.ifEmpty { "Не указано" },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (profile.resumeUrl.isNotBlank()) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        }
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text("Время любимой пары", style = MaterialTheme.typography.labelMedium)
                    Text(
                        text = profile.favoriteTime.ifEmpty { "Не указано" },
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}