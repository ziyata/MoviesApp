package com.example.movies.features.movie.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.movies.features.movie.domain.model.Movie
import com.example.movies.features.movie.domain.usecase.DiscoverMoviesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

sealed class MovieListUiState {
    data object Loading : MovieListUiState()
    data object Success : MovieListUiState()
    data class Error(val message: String) : MovieListUiState()
    data object Empty : MovieListUiState()
}

@HiltViewModel
class MovieListViewModel @Inject constructor(
    private val discoverMoviesUseCase: DiscoverMoviesUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val genreId: Int = checkNotNull(savedStateHandle["genreId"])

    val movies: Flow<PagingData<Movie>> = discoverMoviesUseCase(genreId)
        .cachedIn(viewModelScope)

    private val _uiState = MutableStateFlow<MovieListUiState>(MovieListUiState.Loading)
    val uiState: StateFlow<MovieListUiState> = _uiState.asStateFlow()

    fun onLoadStateChanged(loadState: CombinedLoadStates, itemCount: Int) {
        _uiState.value = when {
            loadState.refresh is LoadState.Loading -> MovieListUiState.Loading
            loadState.refresh is LoadState.Error -> {
                val error = loadState.refresh as LoadState.Error
                MovieListUiState.Error(
                    error.error.message ?: "An unexpected error occurred."
                )
            }
            loadState.refresh is LoadState.NotLoading && itemCount == 0 ->
                MovieListUiState.Empty
            else -> MovieListUiState.Success
        }
    }
}
