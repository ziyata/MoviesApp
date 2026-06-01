package com.example.movies.features.genre.presentation

import com.example.movies.features.genre.domain.model.Genre


sealed class GenreUiState {
    data object Loading : GenreUiState()
    data class Success(val genres: List<Genre>) : GenreUiState()
    data class Error(val message: String) : GenreUiState()
    data object Empty : GenreUiState()
}
