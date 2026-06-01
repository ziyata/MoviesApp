package com.example.movies.features.genre.domain.repository

import com.example.movies.core.domain.Resource
import com.example.movies.features.genre.domain.model.Genre
import kotlinx.coroutines.flow.Flow

interface GenreRepository {
    fun getGenres(forceRefresh: Boolean = false): Flow<Resource<List<Genre>>>
}
