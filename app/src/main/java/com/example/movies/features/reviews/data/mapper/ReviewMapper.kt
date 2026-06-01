package com.example.movies.features.reviews.data.mapper

import com.example.movies.core.data.remote.dto.ReviewDto
import com.example.movies.features.reviews.domain.model.Review

fun ReviewDto.toDomain(): Review = Review(
    id = id,
    author = author,
    content = content,
    createdAt = createdAt.orEmpty(),
    rating = authorDetails?.rating,
    avatarPath = authorDetails?.avatarPath
        ?.removePrefix("/")
        ?.let { if (it.startsWith("http")) null else it }
)
