package com.example.movies.core.data.remote.api

import com.example.movies.core.data.remote.dto.GenreListResponseDto
import com.example.movies.core.data.remote.dto.MovieDetailDto
import com.example.movies.core.data.remote.dto.MoviePageResponseDto
import com.example.movies.core.data.remote.dto.ReviewPageResponseDto
import com.example.movies.core.data.remote.dto.VideoListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MdbApi {
    @GET("genre/movie/list")
    suspend fun getMovieGenres(): GenreListResponseDto

    @GET("discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int,
        @Query("sort_by") sortBy: String = "popularity.desc",
        @Query("include_adult") includeAdult: Boolean = false
    ): MoviePageResponseDto

    @GET("movie/{movie_id}")
    suspend fun getMovieDetail(
        @Path("movie_id") movieId: Int
    ): MovieDetailDto

    @GET("movie/{movie_id}/videos")
    suspend fun getMovieVideos(
        @Path("movie_id") movieId: Int
    ): VideoListResponseDto

    @GET("movie/{movie_id}/reviews")
    suspend fun getMovieReviews(
        @Path("movie_id") movieId: Int,
        @Query("page") page: Int
    ): ReviewPageResponseDto
}