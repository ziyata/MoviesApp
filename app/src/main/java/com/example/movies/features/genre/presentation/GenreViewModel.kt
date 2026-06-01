package com.example.movies.features.genre.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movies.core.domain.Resource
import com.example.movies.features.genre.domain.usecase.GetGenresUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GenreViewModel @Inject constructor(
    private val getGenresUseCase: GetGenresUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<GenreUiState>(GenreUiState.Loading)
    val uiState: StateFlow<GenreUiState> = _uiState.asStateFlow()

    init {
        loadGenres()
    }

    fun loadGenres(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            getGenresUseCase(forceRefresh).collect { resource ->
                _uiState.value = when (resource) {
                    is Resource.Loading -> GenreUiState.Loading
                    is Resource.Success -> GenreUiState.Success(resource.data)
                    is Resource.Error   -> GenreUiState.Error(resource.message)
                    is Resource.Empty   -> GenreUiState.Empty
                }
            }
        }
    }

    fun refresh() = loadGenres(forceRefresh = true)
}
