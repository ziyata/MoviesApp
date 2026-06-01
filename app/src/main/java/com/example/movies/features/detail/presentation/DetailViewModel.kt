package com.example.movies.features.detail.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movies.core.domain.Resource
import com.example.movies.features.detail.domain.model.MovieDetail
import com.example.movies.features.detail.domain.usecase.GetMovieDetailUseCase
import com.example.movies.features.detail.domain.usecase.GetTrailerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DetailUiState {
    data object Loading : DetailUiState()
    data class Success(val detail: MovieDetail) : DetailUiState()
    data class Error(val message: String) : DetailUiState()
}

sealed class TrailerUiState {
    data object Idle : TrailerUiState()
    data object Loading : TrailerUiState()
    data class Success(val youtubeKey: String) : TrailerUiState()
    data class Error(val message: String) : TrailerUiState()
    data object NotAvailable : TrailerUiState()
}

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val getMovieDetailUseCase: GetMovieDetailUseCase,
    private val getTrailerUseCase: GetTrailerUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val movieId: Int = checkNotNull(savedStateHandle["movieId"])

    private val _detailState = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val detailState: StateFlow<DetailUiState> = _detailState.asStateFlow()

    private val _trailerState = MutableStateFlow<TrailerUiState>(TrailerUiState.Idle)
    val trailerState: StateFlow<TrailerUiState> = _trailerState.asStateFlow()
    var lastTrailerKey: String? = null
        private set

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            getMovieDetailUseCase(movieId).collect { resource ->
                _detailState.value = when (resource) {
                    is Resource.Loading -> DetailUiState.Loading
                    is Resource.Success -> DetailUiState.Success(resource.data)
                    is Resource.Error -> DetailUiState.Error(resource.message)
                    is Resource.Empty -> DetailUiState.Error("No details found.")
                }
            }
        }
    }

    fun loadTrailer() {
        viewModelScope.launch {
            getTrailerUseCase(movieId).collect { resource ->
                _trailerState.value = when (resource) {
                    is Resource.Loading -> TrailerUiState.Loading
                    is Resource.Success -> {
                        lastTrailerKey = resource.data
                        TrailerUiState.Success(resource.data)
                    }

                    is Resource.Error -> TrailerUiState.Error(resource.message)
                    is Resource.Empty -> TrailerUiState.NotAvailable
                }
            }
        }
    }
}
