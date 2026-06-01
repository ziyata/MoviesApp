package com.example.movies.features.reviews.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.CombinedLoadStates
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.example.movies.features.reviews.domain.model.Review
import com.example.movies.features.reviews.domain.usecase.GetReviewsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

sealed class ReviewsUiState {
    data object Loading : ReviewsUiState()
    data object Success : ReviewsUiState()
    data class Error(val message: String) : ReviewsUiState()
    data object Empty : ReviewsUiState()
}

@HiltViewModel
class ReviewsViewModel @Inject constructor(
    private val getReviewsUseCase: GetReviewsUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val movieId: Int = checkNotNull(savedStateHandle["movieId"])

    val reviews: Flow<PagingData<Review>> = getReviewsUseCase(movieId)
        .cachedIn(viewModelScope)

    private val _uiState = MutableStateFlow<ReviewsUiState>(ReviewsUiState.Loading)
    val uiState: StateFlow<ReviewsUiState> = _uiState.asStateFlow()

    fun onLoadStateChanged(loadState: CombinedLoadStates, itemCount: Int) {
        _uiState.value = when {
            loadState.refresh is LoadState.Loading -> ReviewsUiState.Loading
            loadState.refresh is LoadState.Error -> {
                val error = loadState.refresh as LoadState.Error
                ReviewsUiState.Error(error.error.message ?: "Failed to load reviews.")
            }
            loadState.refresh is LoadState.NotLoading && itemCount == 0 ->
                ReviewsUiState.Empty
            else -> ReviewsUiState.Success
        }
    }
}
