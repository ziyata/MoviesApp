package com.example.movies.features.movie.data.mapper

import com.example.movies.core.data.remote.dto.MovieDto
import com.example.movies.features.movie.domain.model.Movie

fun MovieDto.toDomain(): Movie = Movie(
    id = id,
    title = title,
    overview = overview.orEmpty(),
    posterPath = posterPath,
    backdropPath = backdropPath,
    releaseDate = releaseDate.orEmpty(),
    voteAverage = voteAverage,
    voteCount = voteCount,
    genreIds = genreIds.orEmpty()
)
