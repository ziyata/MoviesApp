package com.example.movies.features.genre.data.repository


import com.example.movies.core.data.local.dao.GenreDao
import com.example.movies.core.data.remote.api.MdbApi
import com.example.movies.core.domain.Resource
import com.example.movies.core.util.toUserMessage
import com.example.movies.features.genre.data.mapper.toDomain
import com.example.movies.features.genre.data.mapper.toEntity
import com.example.movies.features.genre.domain.model.Genre
import com.example.movies.features.genre.domain.repository.GenreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

private const val CACHE_TTL_MS = 6 * 60 * 60 * 1000L
class GenreRepositoryImpl @Inject constructor(
    private val api: MdbApi,
    private val dao: GenreDao
) : GenreRepository {

    override fun getGenres(forceRefresh: Boolean): Flow<Resource<List<Genre>>> = flow {
        emit(Resource.Loading)

        val cached = dao.getGenres()
        val lastCacheTime = dao.getLastCacheTime() ?: 0L
        val isCacheStale = System.currentTimeMillis() - lastCacheTime > CACHE_TTL_MS

        if (cached.isNotEmpty() && !forceRefresh && !isCacheStale) {
            val domains = cached.map { it.toDomain() }
            emit(Resource.Success(domains))
            return@flow
        }

        if (cached.isNotEmpty()) {
            emit(Resource.Success(cached.map { it.toDomain() }))
        }

        try {
            val response = api.getMovieGenres()
            val genres = response.genres
            if (genres.isEmpty()) {
                if (cached.isEmpty()) emit(Resource.Empty)
            } else {
                dao.clearGenres()
                dao.insertGenres(genres.map { it.toEntity() })
                emit(Resource.Success(genres.map { it.toDomain() }))
            }
        } catch (e: Exception) {
            if (cached.isEmpty()) {
                emit(Resource.Error(e.toUserMessage(), e))
            }
        }
    }
}