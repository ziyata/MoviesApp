package com.example.movies.features.detail.domain.repository

import com.example.movies.core.domain.Resource
import com.example.movies.features.detail.domain.model.MovieDetail
import kotlinx.coroutines.flow.Flow

interface DetailRepository {
    fun getMovieDetail(movieId: Int): Flow<Resource<MovieDetail>>
    fun getTrailerKey(movieId: Int): Flow<Resource<String>>
}