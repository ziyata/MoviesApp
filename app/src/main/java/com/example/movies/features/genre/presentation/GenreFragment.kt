package com.example.movies.features.genre.presentation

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
import com.example.movies.core.util.gone
import com.example.movies.core.util.showSnackbar
import com.example.movies.core.util.visible
import com.example.movies.databinding.FragmentGenreBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class GenreFragment : Fragment() {

    private var _binding: FragmentGenreBinding? = null
    private val binding get() = _binding!!

    private val viewModel: GenreViewModel by viewModels()
    private lateinit var adapter: GenreAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGenreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSwipeRefresh()
        observeUiState()
    }

    private fun setupRecyclerView() {
        adapter = GenreAdapter { genre ->
            val action = GenreFragmentDirections
                .actionGenreFragmentToMovieListFragment(genre.id, genre.name)
            findNavController().navigate(action)
        }
        binding.rvGenres.adapter = adapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.swipeRefresh.isRefreshing = false
                    when (state) {
                        is GenreUiState.Loading -> showLoading()
                        is GenreUiState.Success -> showSuccess(state)
                        is GenreUiState.Error -> showError(state.message)
                        is GenreUiState.Empty -> showEmpty()
                    }
                }
            }
        }
    }

    private fun showLoading() {
        binding.shimmerLayout.visible()
        binding.shimmerLayout.startShimmer()
        binding.rvGenres.gone()
        binding.layoutEmpty.root.gone()
        binding.layoutError.root.gone()
    }

    private fun showSuccess(state: GenreUiState.Success) {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.rvGenres.visible()
        binding.layoutEmpty.root.gone()
        binding.layoutError.root.gone()
        adapter.submitList(state.genres)
    }

    private fun showError(message: String) {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.rvGenres.gone()
        binding.layoutEmpty.root.gone()
        binding.layoutError.root.visible()
        binding.layoutError.tvErrorMessage.text = message
        binding.layoutError.btnRetry.setOnClickListener { viewModel.refresh() }
        showSnackbar(message, actionText = "Retry") { viewModel.refresh() }
    }

    private fun showEmpty() {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.rvGenres.gone()
        binding.layoutError.root.gone()
        binding.layoutEmpty.root.visible()
    }

    override fun onDestroyView() {
        binding.rvGenres.adapter = null
        _binding = null
        super.onDestroyView()
    }
}