package com.example.movies.features.reviews.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.example.movies.core.data.remote.api.MdbApi
import com.example.movies.core.util.Constants
import com.example.movies.features.reviews.domain.model.Review
import com.example.movies.features.reviews.domain.repository.ReviewRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ReviewRepositoryImpl @Inject constructor(
    private val api: MdbApi
) : ReviewRepository {

    override fun getReviews(movieId: Int): Flow<PagingData<Review>> =
        Pager(
            config = PagingConfig(
                pageSize = Constants.PAGE_SIZE,
                prefetchDistance = Constants.PREFETCH_DISTANCE,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { ReviewPagingSource(api, movieId) }
        ).flow
}
