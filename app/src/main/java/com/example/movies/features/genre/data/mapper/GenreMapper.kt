package com.example.movies.features.genre.data.mapper

import com.example.movies.core.data.local.entity.GenreEntity
import com.example.movies.core.data.remote.dto.GenreDto
import com.example.movies.features.genre.domain.model.Genre
fun GenreDto.toEntity(): GenreEntity = GenreEntity(id = id, name = name)
fun GenreEntity.toDomain(): Genre = Genre(id = id, name = name)
fun GenreDto.toDomain(): Genre = Genre(id = id, name = name)
