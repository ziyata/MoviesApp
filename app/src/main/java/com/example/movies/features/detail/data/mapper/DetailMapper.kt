package com.example.movies.features.detail.data.mapper

import com.example.movies.core.data.remote.dto.MovieDetailDto
import com.example.movies.features.detail.domain.model.MovieDetail


fun MovieDetailDto.toDomain(): MovieDetail = MovieDetail(
    id = id,
    title = title,
    tagline = tagline.orEmpty(),
    overview = overview.orEmpty(),
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate.orEmpty(),
    voteAverage = voteAverage,
    voteCount = voteCount,
    runtime = runtime ?: 0,
    status = status.orEmpty(),
    genres = genres?.map { it.name } ?: emptyList(),
    languages = spokenLanguages?.mapNotNull { it.englishName } ?: emptyList()
)
