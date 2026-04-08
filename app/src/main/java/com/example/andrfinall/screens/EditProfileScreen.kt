package com.example.andrfinall.screens

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel
) {
    val context = LocalContext.current
    val profile by viewModel.profile.collectAsState()

    // Используем LaunchedEffect чтобы обновлять поля при изменении profile
    var fullName by remember { mutableStateOf(profile.fullName) }
    var jobTitle by remember { mutableStateOf(profile.jobTitle) }
    var resumeUrl by remember { mutableStateOf(profile.resumeUrl) }
    var photoUri by remember { mutableStateOf(profile.photoUri) }

    // Обновляем поля когда profile меняется (например, после сохранения)
    LaunchedEffect(profile) {
        fullName = profile.fullName
        jobTitle = profile.jobTitle
        resumeUrl = profile.resumeUrl
        photoUri = profile.photoUri
    }

    val imagePicker = rememberImagePicker { croppedUri ->
        photoUri = croppedUri.toString()
    }

    val permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
        arrayOf(android.Manifest.permission.READ_MEDIA_IMAGES, android.Manifest.permission.CAMERA)
    } else {
        arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE, android.Manifest.permission.CAMERA)
    }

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
                            // Сохраняем только изменённые поля, остальные оставляем как были
                            viewModel.updateProfile(
                                Profile(
                                    fullName = if (fullName.isNotBlank()) fullName else profile.fullName,
                                    jobTitle = if (jobTitle.isNotBlank()) jobTitle else profile.jobTitle,
                                    resumeUrl = if (resumeUrl.isNotBlank()) resumeUrl else profile.resumeUrl,
                                    photoUri = photoUri ?: profile.photoUri
                                )
                            )
                            navController.navigateUp()
                        }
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
        }
    }
}