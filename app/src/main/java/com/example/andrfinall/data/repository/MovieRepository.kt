package com.example.andrfinall.data.repository

import com.example.andrfinall.data.api.MovieApi
import com.example.andrfinall.data.api.MovieDto
import com.example.andrfinall.models.Movie
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import retrofit2.HttpException

class MovieRepository(
    private val api: MovieApi,
    private val apiKey: String
) {

    suspend fun getMovies(year: Int? = null, minRating: Double? = null): Result<List<Movie>> {
        return withContext(Dispatchers.IO) {
            try {
                val ratingQuery = minRating?.let { "$it-10" }
                val response = api.getMovies(
                    apiKey = apiKey,
                    year = year,
                    imdbRating = ratingQuery
                )

                val movies = response.docs.mapNotNull { it.toMovie() }
                Result.success(movies)
            } catch (e: Exception) {
                Result.failure(Exception("Ошибка: ${e.message}"))
            }
        }
    }

    private fun MovieDto.toMovie(): Movie? {
        val title = name ?: alternativeName ?: return null

        val movieDescription = when {
            !description.isNullOrBlank() -> description
            !shortDescription.isNullOrBlank() -> shortDescription
            else -> return null
        }

        val posterUrl = poster?.url ?: poster?.previewUrl
        if (posterUrl.isNullOrBlank()) {
            return null
        }

        val durationMinutes = duration ?: 0
        if (durationMinutes <= 0) {
            return null
        }

        return Movie(
            id = id,
            title = title,
            genres = genres?.map { it.name } ?: emptyList(),
            description = movieDescription,
            year = year ?: 0,
            countries = countries?.map { it.name } ?: emptyList(),
            actors = persons?.filter { it.enProfession == "actor" }
                ?.mapNotNull { it.name } ?: emptyList(),
            director = persons?.find { it.enProfession == "director" }?.name ?: "Не указан",
            duration = durationMinutes,
            rating = rating?.imdb ?: rating?.kp ?: 0.0,
            posterUrl = posterUrl
        )
    }
}