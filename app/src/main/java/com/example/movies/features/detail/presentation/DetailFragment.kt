package com.example.movies.features.detail.presentation

import android.content.Intent
import android.net.Uri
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
import com.bumptech.glide.Glide
import com.example.movies.R
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.movies.core.util.gone
import com.example.movies.core.util.loadImage
import com.example.movies.core.util.showSnackbar
import com.example.movies.core.util.visible
import com.example.movies.databinding.FragmentDetailBinding
import com.example.movies.features.detail.domain.model.MovieDetail
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModels()
    private val args: DetailFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupButtons()
        observeDetailState()
        observeTrailerState()
    }

    private fun setupButtons() {
        binding.btnWatchTrailer.setOnClickListener { viewModel.loadTrailer() }
        binding.btnViewReviews.setOnClickListener {
            val action = DetailFragmentDirections
                .actionDetailFragmentToReviewsFragment(args.movieId, args.movieTitle)
            findNavController().navigate(action)
        }
        binding.layoutError.btnRetry.setOnClickListener { viewModel.loadDetail() }
    }

    private fun observeDetailState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.detailState.collect { state ->
                    when (state) {
                        is DetailUiState.Loading -> showDetailLoading()
                        is DetailUiState.Success -> showDetailSuccess(state.detail)
                        is DetailUiState.Error   -> showDetailError(state.message)
                    }
                }
            }
        }
    }

    private fun observeTrailerState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.trailerState.collect { state ->
                    when (state) {
                        is TrailerUiState.Idle         -> Unit
                        is TrailerUiState.Loading      -> {
                            binding.progressTrailer.visible()
                            binding.btnWatchTrailer.isEnabled = false
                        }
                        is TrailerUiState.Success      -> showTrailerThumbnail(state.youtubeKey)
                        is TrailerUiState.NotAvailable -> {
                            binding.progressTrailer.gone()
                            binding.btnWatchTrailer.isEnabled = true
                            showSnackbar(getString(R.string.no_trailer_available))
                        }
                        is TrailerUiState.Error        -> {
                            binding.progressTrailer.gone()
                            binding.btnWatchTrailer.isEnabled = true
                            showSnackbar(state.message, actionText = "Retry") {
                                viewModel.loadTrailer()
                            }
                        }
                    }
                }
            }
        }
    }

    private fun showTrailerThumbnail(youtubeKey: String) {
        binding.progressTrailer.gone()
        binding.btnWatchTrailer.isEnabled = true
        binding.youtubeContainer.visible()

        val thumbnailUrl = "https://img.youtube.com/vi/$youtubeKey/maxresdefault.jpg"
        Glide.with(this)
            .load(thumbnailUrl)
            .transition(DrawableTransitionOptions.withCrossFade())
            .error(
                Glide.with(this)
                    .load("https://img.youtube.com/vi/$youtubeKey/hqdefault.jpg")
            )
            .into(binding.ivYoutubeThumbnail)

        binding.youtubeContainer.setOnClickListener { openInYouTubeApp(youtubeKey) }
    }

    private fun openInYouTubeApp(youtubeKey: String) {
        val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:$youtubeKey"))
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://www.youtube.com/watch?v=$youtubeKey")
        )
        if (appIntent.resolveActivity(requireActivity().packageManager) != null) {
            startActivity(appIntent)
        } else {
            startActivity(webIntent)
        }
    }

    private fun showDetailLoading() {
        binding.shimmerLayout.visible()
        binding.shimmerLayout.startShimmer()
        binding.scrollContent.gone()
        binding.layoutError.root.gone()
    }

    private fun showDetailSuccess(detail: MovieDetail) {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.layoutError.root.gone()
        binding.scrollContent.visible()

        binding.ivBackdrop.loadImage(detail.backdropPath, "w780")
        binding.ivPoster.loadImage(detail.posterPath)
        binding.tvTitle.text = detail.title
        binding.tvTagline.text = detail.tagline
        binding.tvTagline.visibility = if (detail.tagline.isNotEmpty()) View.VISIBLE else View.GONE
        binding.tvOverview.text = detail.overview.ifEmpty { getString(R.string.no_overview) }
        binding.tvRating.text = String.format("%.1f / 10", detail.voteAverage)
        binding.tvVoteCount.text = getString(R.string.vote_count_format, detail.voteCount)
        binding.tvReleaseDate.text = detail.releaseDate.ifEmpty { "N/A" }
        binding.tvRuntime.text = if (detail.runtime > 0)
            getString(R.string.runtime_format, detail.runtime)
        else getString(R.string.unknown)
        binding.tvGenres.text = detail.genres.joinToString(" • ").ifEmpty { "N/A" }
        binding.tvStatus.text = detail.status.ifEmpty { "N/A" }
    }

    private fun showDetailError(message: String) {
        binding.shimmerLayout.stopShimmer()
        binding.shimmerLayout.gone()
        binding.scrollContent.gone()
        binding.layoutError.root.visible()
        binding.layoutError.tvErrorMessage.text = message
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}