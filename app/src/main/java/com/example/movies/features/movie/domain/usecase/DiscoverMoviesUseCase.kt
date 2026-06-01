package com.example.movies.features.movie.domain.usecase

import androidx.paging.PagingData
import com.example.movies.features.movie.domain.model.Movie
import com.example.movies.features.movie.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DiscoverMoviesUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    operator fun invoke(genreId: Int): Flow<PagingData<Movie>> =
        repository.discoverMovies(genreId)
}
