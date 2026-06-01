package com.example.movies.features.movie.presentation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.paging.LoadState
import com.example.movies.core.util.gone
import com.example.movies.core.util.showSnackbar
import com.example.movies.core.util.visible
import com.example.movies.databinding.FragmentMovieListBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MovieListFragment : Fragment() {

    private var _binding: FragmentMovieListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: MovieListViewModel by viewModels()
    private val args: MovieListFragmentArgs by navArgs()
    private lateinit var movieAdapter: MovieAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMovieListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSwipeRefresh()
        observeMovies()
        observeLoadState()
        observeUiState()
    }

    private fun setupRecyclerView() {
        movieAdapter = MovieAdapter { movie ->
            val action = MovieListFragmentDirections
                .actionMovieListFragmentToDetailFragment(movie.id, movie.title)
            findNavController().navigate(action)
        }
        binding.rvMovies.adapter = movieAdapter.withLoadStateFooter(
            footer = MovieLoadStateAdapter { movieAdapter.retry() }
        )
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener { movieAdapter.refresh() }
    }

    private fun observeMovies() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.movies.collectLatest { pagingData ->
                    movieAdapter.submitData(pagingData)
                }
            }
        }
    }

    private fun observeLoadState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                movieAdapter.loadStateFlow.collectLatest { loadState ->
                    binding.swipeRefresh.isRefreshing =
                        loadState.mediator?.refresh is LoadState.Loading

                    viewModel.onLoadStateChanged(loadState, movieAdapter.itemCount)

                    val appendError = loadState.append as? LoadState.Error
                    if (appendError != null) {
                        showSnackbar(
                            message = appendError.error.localizedMessage
                                ?: "Failed to load more movies.",
                            actionText = "Retry"
                        ) { movieAdapter.retry() }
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
                        is MovieListUiState.Loading -> showLoading()
                        is MovieListUiState.Success -> showSuccess()
                        is MovieListUiState.Error   -> showError(state.message)
                        is MovieListUiState.Empty   -> showEmpty()
                    }
                }
            }
        }
    }

    private fun showLoading() {
        binding.shimmerLayout.visible()
        binding.shimmerLayout.startShimmer()
        binding.rvMovies.gone()
        binding.layoutEmpty.root.gone()
        binding.layoutError.root.gone()
    }

    private fun showSuccess() {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.rvMovies.visible()
        binding.layoutEmpty.root.gone()
        binding.layoutError.root.gone()
    }

    private fun showError(message: String) {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.rvMovies.gone()
        binding.layoutEmpty.root.gone()
        binding.layoutError.root.visible()
        binding.layoutError.tvErrorMessage.text = message
        binding.layoutError.btnRetry.setOnClickListener { movieAdapter.refresh() }
    }

    private fun showEmpty() {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.rvMovies.gone()
        binding.layoutError.root.gone()
        binding.layoutEmpty.root.visible()
    }

    override fun onDestroyView() {
        binding.rvMovies.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
