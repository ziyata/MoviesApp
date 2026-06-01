package com.example.movies.features.reviews.domain.repository

import androidx.paging.PagingData
import com.example.movies.features.reviews.domain.model.Review
import kotlinx.coroutines.flow.Flow

interface ReviewRepository {
    fun getReviews(movieId: Int): Flow<PagingData<Review>>
}
