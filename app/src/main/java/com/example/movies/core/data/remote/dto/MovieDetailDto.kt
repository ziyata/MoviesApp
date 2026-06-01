package com.example.movies.core.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MovieDetailDto(
    @Json(name = "id") val id: Int,
    @Json(name = "title") val title: String,
    @Json(name = "tagline") val tagline: String?,
    @Json(name = "overview") val overview: String?,
    @Json(name = "poster_path") val posterPath: String?,
    @Json(name = "backdrop_path") val backdropPath: String?,
    @Json(name = "release_date") val releaseDate: String?,
    @Json(name = "vote_average") val voteAverage: Double,
    @Json(name = "vote_count") val voteCount: Int,
    @Json(name = "runtime") val runtime: Int?,
    @Json(name = "status") val status: String?,
    @Json(name = "genres") val genres: List<GenreDto>?,
    @Json(name = "spoken_languages") val spokenLanguages: List<SpokenLanguageDto>?,
    @Json(name = "production_companies") val productionCompanies: List<ProductionCompanyDto>?
)

@JsonClass(generateAdapter = true)
data class SpokenLanguageDto(
    @Json(name = "english_name") val englishName: String?,
    @Json(name = "name") val name: String?
)

@JsonClass(generateAdapter = true)
data class ProductionCompanyDto(
    @Json(name = "id") val id: Int,
    @Json(name = "name") val name: String?,
    @Json(name = "logo_path") val logoPath: String?
)
