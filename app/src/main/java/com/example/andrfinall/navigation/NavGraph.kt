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
import com.example.andrfinall.screens.NotificationsScreen
import com.example.andrfinall.viewmodels.MoviesViewModel
import com.example.andrfinall.viewmodels.MoviesViewModelFactory
import kotlinx.serialization.json.Json
import java.net.URLDecoder
import java.net.URLEncoder

@Composable
fun NavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val moviesViewModel: MoviesViewModel = viewModel(factory = MoviesViewModelFactory())

    NavHost(
        navController = navController,
        startDestination = NavItem.Home.route,
        modifier = modifier
    ) {
        composable(NavItem.Home.route) {
            HomeScreen()
        }

        composable(NavItem.List.route) {
            ListScreen(
                onMovieClick = { movie ->
                    // Сериализуем фильм в JSON и кодируем для URL
                    val movieJson = Json.encodeToString(Movie.serializer(), movie)
                    val encodedMovie = URLEncoder.encode(movieJson, "UTF-8")
                    navController.navigate("details/$encodedMovie")
                }
            )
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

        composable(NavItem.Notifications.route) {
            NotificationsScreen()
        }
    }
}