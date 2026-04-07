package com.example.andrfinall.data.api

import com.google.gson.annotations.SerializedName

data class MoviesResponse(
    val docs: List<MovieDto>,
    val total: Int,
    val limit: Int,
    val page: Int,
    val pages: Int
)

data class MovieDto(
    val id: Int,
    val name: String?,
    val alternativeName: String?,
    val year: Int?,
    val description: String?,
    val shortDescription: String?,
    val rating: RatingDto?,
    val poster: PosterDto?,
    val genres: List<GenreDto>?,
    val countries: List<CountryDto>?,
    val persons: List<PersonDto>?,
    @SerializedName("movieLength") val duration: Int?
)

data class RatingDto(
    val kp: Double?,
    val imdb: Double?
)

data class PosterDto(
    val url: String?,
    val previewUrl: String?
)
data class GenreDto(
    val name: String
)

data class CountryDto(
    val name: String
)

data class PersonDto(
    val id: Int,
    val name: String?,
    val enName: String?,
    val profession: String?,
    val enProfession: String?
)