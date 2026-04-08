package com.example.andrfinall.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.andrfinall.models.Movie
import com.example.andrfinall.screens.components.MovieItem
import com.example.andrfinall.utils.FilterPreferences
import com.example.andrfinall.viewmodels.MoviesUiState
import com.example.andrfinall.viewmodels.MoviesViewModel
import com.example.andrfinall.viewmodels.MoviesViewModelFactory

@Composable
fun ListScreen(
    onMovieClick: (Movie) -> Unit,
    viewModel: MoviesViewModel = viewModel(
        factory = MoviesViewModelFactory()
    )
) {
    val context = LocalContext.current
    val prefs = remember { FilterPreferences(context) }
    val navController = androidx.navigation.compose.rememberNavController()

    val uiState = viewModel.uiState
    var filteredMovies by remember { mutableStateOf<List<Movie>>(emptyList()) }

    LaunchedEffect(uiState, prefs.minRating, prefs.durationType) {
        if (uiState is MoviesUiState.Success) {
            val allMovies = (uiState as MoviesUiState.Success).movies
            filteredMovies = allMovies.filter { movie ->
                val ratingOk = if (prefs.minRating > 0) movie.rating >= prefs.minRating else true
                val durationOk = when (prefs.durationType) {
                    "short" -> movie.duration in 1..90
                    "long" -> movie.duration > 120
                    else -> true
                }
                ratingOk && durationOk
            }
        } else {
            filteredMovies = emptyList()
        }
    }

    when (uiState) {
        is MoviesUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is MoviesUiState.Success -> {
            if (filteredMovies.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Нет фильмов по выбранным фильтрам")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(filteredMovies) { movie ->
                        MovieItem(
                            movie = movie,
                            onItemClick = onMovieClick
                        )
                    }
                }
            }
        }

        is MoviesUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.message,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}