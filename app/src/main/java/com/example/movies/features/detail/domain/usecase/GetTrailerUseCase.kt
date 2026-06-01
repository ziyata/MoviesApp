package com.example.movies.features.detail.domain.usecase

import com.example.movies.core.domain.Resource
import com.example.movies.features.detail.domain.repository.DetailRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTrailerUseCase @Inject constructor(
    private val repository: DetailRepository
) {
    operator fun invoke(movieId: Int): Flow<Resource<String>> =
        repository.getTrailerKey(movieId)
}
