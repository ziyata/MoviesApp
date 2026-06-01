package com.example.movies.features.detail.data.repository

import com.example.movies.core.data.remote.api.MdbApi
import com.example.movies.core.domain.Resource
import com.example.movies.core.util.Constants
import com.example.movies.core.util.toUserMessage
import com.example.movies.features.detail.data.mapper.toDomain
import com.example.movies.features.detail.domain.model.MovieDetail
import com.example.movies.features.detail.domain.repository.DetailRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class DetailRepositoryImpl @Inject constructor(
    private val api: MdbApi
) : DetailRepository {

    override fun getMovieDetail(movieId: Int): Flow<Resource<MovieDetail>> = flow {
        emit(Resource.Loading)
        try {
            val dto = api.getMovieDetail(movieId)
            emit(Resource.Success(dto.toDomain()))
        } catch (e: Exception) {
            emit(Resource.Error(e.toUserMessage(), e))
        }
    }

    override fun getTrailerKey(movieId: Int): Flow<Resource<String>> = flow {
        emit(Resource.Loading)
        try {
            val response = api.getMovieVideos(movieId)
            val trailer = response.results.firstOrNull { video ->
                video.site == Constants.YOUTUBE_SITE && video.type == Constants.TRAILER_TYPE && video.official
            } ?: response.results.firstOrNull { video ->
                video.site == Constants.YOUTUBE_SITE && video.type == Constants.TRAILER_TYPE
            }
            if (trailer != null) {
                emit(Resource.Success(trailer.key))
            } else {
                emit(Resource.Empty)
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.toUserMessage(), e))
        }
    }
}