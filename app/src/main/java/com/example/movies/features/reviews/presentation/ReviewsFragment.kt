package com.example.movies.features.reviews.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.LoadState
import com.example.movies.core.util.gone
import com.example.movies.core.util.showSnackbar
import com.example.movies.core.util.visible
import com.example.movies.databinding.FragmentReviewsBinding
import com.example.movies.features.movie.presentation.MovieLoadStateAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ReviewsFragment : Fragment() {

    private var _binding: FragmentReviewsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ReviewsViewModel by viewModels()
    private lateinit var reviewAdapter: ReviewAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReviewsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeReviews()
        observeLoadState()
        observeUiState()
    }

    private fun setupRecyclerView() {
        reviewAdapter = ReviewAdapter()
        binding.rvReviews.adapter = reviewAdapter.withLoadStateFooter(
            footer = MovieLoadStateAdapter { reviewAdapter.retry() }
        )
    }

    private fun observeReviews() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.reviews.collectLatest { pagingData ->
                    reviewAdapter.submitData(pagingData)
                }
            }
        }
    }

    private fun observeLoadState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                reviewAdapter.loadStateFlow.collectLatest { loadState ->
                    viewModel.onLoadStateChanged(loadState, reviewAdapter.itemCount)

                    val appendError = loadState.append as? LoadState.Error
                    if (appendError != null) {
                        showSnackbar(
                            message = appendError.error.localizedMessage ?: "Failed to load more.",
                            actionText = "Retry"
                        ) { reviewAdapter.retry() }
                    }
                }
            }
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    when (state) {
                        is ReviewsUiState.Loading -> showLoading()
                        is ReviewsUiState.Success -> showSuccess()
                        is ReviewsUiState.Error   -> showError(state.message)
                        is ReviewsUiState.Empty   -> showEmpty()
                    }
                }
            }
        }
    }

    private fun showLoading() {
        binding.shimmerLayout.visible()
        binding.shimmerLayout.startShimmer()
        binding.rvReviews.gone()
        binding.layoutEmpty.root.gone()
        binding.layoutError.root.gone()
    }

    private fun showSuccess() {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.rvReviews.visible()
        binding.layoutEmpty.root.gone()
        binding.layoutError.root.gone()
    }

    private fun showError(message: String) {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.rvReviews.gone()
        binding.layoutEmpty.root.gone()
        binding.layoutError.root.visible()
        binding.layoutError.tvErrorMessage.text = message
        binding.layoutError.btnRetry.setOnClickListener { reviewAdapter.refresh() }
    }

    private fun showEmpty() {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.rvReviews.gone()
        binding.layoutError.root.gone()
        binding.layoutEmpty.root.visible()
    }

    override fun onDestroyView() {
        binding.rvReviews.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
