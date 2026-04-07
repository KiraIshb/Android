package com.example.andrfinall.navigation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.andrfinall.models.Movie
import com.example.andrfinall.screens.HomeScreen
import com.example.andrfinall.screens.ListScreen
import com.example.andrfinall.screens.MovieDetailsScreen
import com.example.andrfinall.screens.FilterScreen
import com.example.andrfinall.screens.FavoritesScreen
import com.example.andrfinall.viewmodels.MoviesViewModel
import com.example.andrfinall.viewmodels.MoviesViewModelFactory
import kotlinx.serialization.json.Json
import java.net.URLDecoder
import java.net.URLEncoder
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.andrfinall.utils.FilterPreferences


@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val moviesViewModel: MoviesViewModel = viewModel(factory = MoviesViewModelFactory())

    NavHost(
        navController = navController,
        startDestination = NavItem.List.route,
        modifier = modifier
    ) {
        composable(NavItem.List.route) {
            HomeScreen()
        }

        composable(NavItem.List.route) {
            val context = LocalContext.current
            val prefs = remember { FilterPreferences(context) }
            // Ключ заставляет пересоздавать экран при изменении фильтров
            key(prefs.minRating, prefs.durationType) {
                ListScreen(
                    onMovieClick = { movie ->
                        navController.navigate("details/${movie.id}")
                    }
                )
            }
        }

        composable("details/{movieJson}") { backStackEntry ->
            val encodedMovie = backStackEntry.arguments?.getString("movieJson") ?: ""
            val movieJson = URLDecoder.decode(encodedMovie, "UTF-8")
            val movie = Json.decodeFromString(Movie.serializer(), movieJson)
            MovieDetailsScreen(
                movie = movie,
                navController = navController
            )
        }

        composable(NavItem.Filters.route) {
            FilterScreen(navController = navController)
        }

        composable(NavItem.Favorites.route) {
            FavoritesScreen()
        }
    }
}