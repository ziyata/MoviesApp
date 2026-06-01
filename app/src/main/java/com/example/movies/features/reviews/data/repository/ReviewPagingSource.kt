package com.example.movies.features.reviews.data.repository

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.movies.core.data.remote.api.MdbApi
import com.example.movies.features.reviews.data.mapper.toDomain
import com.example.movies.features.reviews.domain.model.Review
import retrofit2.HttpException
import java.io.IOException

private const val STARTING_PAGE = 1

class ReviewPagingSource(
    private val api: MdbApi,
    private val movieId: Int
) : PagingSource<Int, Review>() {

    override fun getRefreshKey(state: PagingState<Int, Review>): Int? {
        return state.anchorPosition?.let { anchor ->
            state.closestPageToPosition(anchor)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchor)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Review> {
        val page = params.key ?: STARTING_PAGE
        return try {
            val response = api.getMovieReviews(movieId = movieId, page = page)
            val reviews = response.results.map { it.toDomain() }
            LoadResult.Page(
                data = reviews,
                prevKey = if (page == STARTING_PAGE) null else page - 1,
                nextKey = if (page >= response.totalPages) null else page + 1
            )
        } catch (e: IOException) {
            LoadResult.Error(e)
        } catch (e: HttpException) {
            LoadResult.Error(e)
        }
    }
}
