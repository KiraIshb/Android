package com.example.andrfinall.screens
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.andrfinall.models.Movie
import com.example.andrfinall.screens.components.MovieItem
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
    val uiState = viewModel.uiState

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
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(uiState.movies) { movie ->
                    MovieItem(
                        movie = movie,
                        onItemClick = onMovieClick
                    )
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