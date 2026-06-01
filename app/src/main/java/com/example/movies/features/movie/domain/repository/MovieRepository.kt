package com.example.movies.features.movie.domain.repository

import androidx.paging.PagingData
import com.example.movies.features.movie.domain.model.Movie
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    fun discoverMovies(genreId: Int): Flow<PagingData<Movie>>
}
