package com.example.movies.features.detail.domain.usecase

import com.example.movies.core.domain.Resource
import com.example.movies.features.detail.domain.repository.DetailRepository
import com.example.movies.features.detail.domain.model.MovieDetail
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMovieDetailUseCase @Inject constructor(
    private val repository: DetailRepository
) {
    operator fun invoke(movieId: Int): Flow<Resource<MovieDetail>> =
        repository.getMovieDetail(movieId)
}
