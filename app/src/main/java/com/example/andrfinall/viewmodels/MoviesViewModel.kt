package com.example.andrfinall.viewmodels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.andrfinall.data.repository.MovieRepository
import com.example.andrfinall.models.Movie
import kotlinx.coroutines.launch

sealed class MoviesUiState {
    object Loading : MoviesUiState()
    data class Success(val movies: List<Movie>) : MoviesUiState()
    data class Error(val message: String) : MoviesUiState()
}

class MoviesViewModel(
    private val repository: MovieRepository
) : ViewModel() {

    var uiState by mutableStateOf<MoviesUiState>(MoviesUiState.Loading)
        private set

    init {
        loadMovies()
    }

    fun loadMovies(year: Int? = 2023, minRating: Double? = 7.0) {
        viewModelScope.launch {
            uiState = MoviesUiState.Loading
            val result = repository.getMovies(year, minRating)
            uiState = result.fold(
                onSuccess = { MoviesUiState.Success(it) },
                onFailure = { MoviesUiState.Error(it.message ?: "Неизвестная ошибка") }
            )
        }
    }

    fun refresh() {
        loadMovies()
    }
}