package com.example.movies.features.genre.domain.usecase

import com.example.movies.core.domain.Resource
import com.example.movies.features.genre.domain.model.Genre
import com.example.movies.features.genre.domain.repository.GenreRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetGenresUseCase @Inject constructor(
    private val repository: GenreRepository
) {
    operator fun invoke(forceRefresh: Boolean = false): Flow<Resource<List<Genre>>> =
        repository.getGenres(forceRefresh)
}
