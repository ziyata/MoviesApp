package com.example.movies.core.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.movies.core.data.local.dao.GenreDao
import com.example.movies.core.data.local.entity.GenreEntity
import com.example.movies.core.util.Constants

@Database(
    entities = [GenreEntity::class],
    version = Constants.DATABASE_VERSION,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun genreDao(): GenreDao
}