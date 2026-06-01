package com.example.movies.core.di

import com.example.movies.features.detail.data.repository.DetailRepositoryImpl
import com.example.movies.features.detail.domain.repository.DetailRepository
import com.example.movies.features.genre.data.repository.GenreRepositoryImpl
import com.example.movies.features.genre.domain.repository.GenreRepository
import com.example.movies.features.movie.data.repository.MovieRepositoryImpl
import com.example.movies.features.movie.domain.repository.MovieRepository
import com.example.movies.features.reviews.data.repository.ReviewRepositoryImpl
import com.example.movies.features.reviews.domain.repository.ReviewRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds @Singleton
    abstract fun bindGenreRepository(impl: GenreRepositoryImpl): GenreRepository

    @Binds @Singleton
    abstract fun bindMovieRepository(impl: MovieRepositoryImpl): MovieRepository

    @Binds @Singleton
    abstract fun bindDetailRepository(impl: DetailRepositoryImpl): DetailRepository

    @Binds @Singleton
    abstract fun bindReviewRepository(impl: ReviewRepositoryImpl): ReviewRepository
}
