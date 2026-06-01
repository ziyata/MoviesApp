package com.example.movies.features.reviews.domain.usecase

import androidx.paging.PagingData
import com.example.movies.features.reviews.domain.model.Review
import com.example.movies.features.reviews.domain.repository.ReviewRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetReviewsUseCase @Inject constructor(
    private val repository: ReviewRepository
) {
    operator fun invoke(movieId: Int): Flow<PagingData<Review>> =
        repository.getReviews(movieId)
}
