package com.example.andrfinall.screens

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import java.util.regex.Pattern
import com.example.andrfinall.utils.AlarmScheduler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel
) {
    val context = LocalContext.current
    val profile by viewModel.profile.collectAsState()

    var fullName by remember { mutableStateOf(profile.fullName) }
    var jobTitle by remember { mutableStateOf(profile.jobTitle) }
    var resumeUrl by remember { mutableStateOf(profile.resumeUrl) }
    var photoUri by remember { mutableStateOf(profile.photoUri) }
    var favoriteTime by remember { mutableStateOf(profile.favoriteTime) }

    // Валидация времени
    val timePattern = Pattern.compile("^([01]?[0-9]|2[0-3]):[0-5][0-9]$")
    var timeError by remember { mutableStateOf<String?>(null) }

    // Проверяем валидность при изменении
    LaunchedEffect(favoriteTime) {
        timeError = when {
            favoriteTime.isBlank() -> null  // пустое поле допустимо
            !timePattern.matcher(favoriteTime).matches() -> "Неверный формат. Используйте HH:mm"
            else -> null
        }
    }

    // Обновляем поля при изменении profile
    LaunchedEffect(profile) {
        fullName = profile.fullName
        jobTitle = profile.jobTitle
        resumeUrl = profile.resumeUrl
        photoUri = profile.photoUri
        favoriteTime = profile.favoriteTime
    }

    val imagePicker = rememberImagePicker { croppedUri ->
        photoUri = croppedUri.toString()
    }

    val permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        arrayOf(android.Manifest.permission.READ_MEDIA_IMAGES, android.Manifest.permission.CAMERA)
    } else {
        arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE, android.Manifest.permission.CAMERA)
    }

    // TimePicker диалог
    val showTimePicker = remember { mutableStateOf(false) }
    val timePickerDialog = if (showTimePicker.value) {
        android.app.TimePickerDialog(
            context,
            { _, hour, minute ->
                favoriteTime = String.format("%02d:%02d", hour, minute)
                showTimePicker.value = false
            },
            12, 0, true
        )
    } else null

    // Показываем диалог
    timePickerDialog?.show()

    val isSaveEnabled = favoriteTime.isBlank() || timeError == null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Редактирование профиля") },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            if (isSaveEnabled) {
                                val alarmScheduler = AlarmScheduler(context)
                                val newProfile = Profile(
                                    fullName = if (fullName.isNotBlank()) fullName else profile.fullName,
                                    jobTitle = if (jobTitle.isNotBlank()) jobTitle else profile.jobTitle,
                                    resumeUrl = if (resumeUrl.isNotBlank()) resumeUrl else profile.resumeUrl,
                                    photoUri = photoUri ?: profile.photoUri,
                                    favoriteTime = favoriteTime
                                )
                                viewModel.updateProfile(newProfile)

                                // Обновляем будильник
                                if (favoriteTime.isNotBlank()) {
                                    alarmScheduler.scheduleAlarm(fullName.ifBlank { profile.fullName }, favoriteTime)
                                } else {
                                    alarmScheduler.cancelAlarm()
                                }

                                navController.navigateUp()
                            }
                        },
                        enabled = isSaveEnabled
                    ) {
                        Text("Сохранить")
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
            // Аватар
            Surface(
                modifier = Modifier
                    .size(120.dp)
                    .clickable {
                        imagePicker.requestPermissions(permissions)
                        android.app.AlertDialog.Builder(context)
                            .setTitle("Выберите фото")
                            .setItems(arrayOf("Галерея", "Камера")) { _, which ->
                                when (which) {
                                    0 -> imagePicker.pickFromGallery()
                                    1 -> imagePicker.pickFromCamera()
                                }
                            }
                            .show()
                    },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                if (photoUri != null) {
                    AsyncImage(
                        model = Uri.parse(photoUri),
                        contentDescription = "Аватар",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Добавить фото", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("ФИО") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(profile.fullName.ifEmpty { "Введите ФИО" }) }
            )

            OutlinedTextField(
                value = jobTitle,
                onValueChange = { jobTitle = it },
                label = { Text("Должность") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(profile.jobTitle.ifEmpty { "Введите должность" }) }
            )

            OutlinedTextField(
                value = resumeUrl,
                onValueChange = { resumeUrl = it },
                label = { Text("Ссылка на резюме") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(profile.resumeUrl.ifEmpty { "Введите ссылку" }) }
            )

            // Поле для времени с иконкой часов
            OutlinedTextField(
                value = favoriteTime,
                onValueChange = { favoriteTime = it },
                label = { Text("Время любимой пары (HH:mm)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("например: 14:30") },
                isError = timeError != null && favoriteTime.isNotBlank(),
                supportingText = {
                    if (timeError != null && favoriteTime.isNotBlank()) {
                        Text(timeError!!, color = MaterialTheme.colorScheme.error)
                    }
                },
                trailingIcon = {
                    IconButton(onClick = { showTimePicker.value = true }) {
                        Icon(Icons.Default.AccessTime, contentDescription = "Выбрать время")
                    }
                }
            )
        }
    }
}