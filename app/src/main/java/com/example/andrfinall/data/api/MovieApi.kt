package com.example.andrfinall.data.api

import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface MovieApi {
    @GET("v1.5/movie")
    suspend fun getMovies(
        @Header("X-API-KEY") apiKey: String,
        @Query("limit") limit: Int = 150,
        @Query("year") year: Int? = null,
        @Query("rating.imdb") imdbRating: String? = null,
        @Query("selectFields") selectFields: List<String> = listOf(
            "id", "name", "alternativeName", "year", "description",
            "shortDescription", "rating", "poster", "genres",
            "countries", "persons", "movieLength"
        )
    ): MoviesResponse
}