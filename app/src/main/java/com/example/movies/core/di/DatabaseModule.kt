package com.example.movies.core.di

import android.content.Context
import androidx.room.Room
import com.example.movies.core.data.local.AppDatabase
import com.example.movies.core.data.local.dao.GenreDao
import com.example.movies.core.util.Constants
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, Constants.DATABASE_NAME)
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideGenreDao(db: AppDatabase): GenreDao = db.genreDao()
}
