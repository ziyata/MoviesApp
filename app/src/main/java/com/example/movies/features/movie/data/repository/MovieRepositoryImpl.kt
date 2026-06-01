package com.example.movies.features.movie.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.movies.core.data.remote.api.MdbApi
import com.example.movies.core.util.Constants
import com.example.movies.features.movie.domain.model.Movie
import com.example.movies.features.movie.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val api: MdbApi
) : MovieRepository {

    override fun discoverMovies(genreId: Int): Flow<PagingData<Movie>> =
        Pager(
            config = PagingConfig(
                pageSize = Constants.PAGE_SIZE,
                prefetchDistance = Constants.PREFETCH_DISTANCE,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { MoviePagingSource(api, genreId) }
        ).flow
}
