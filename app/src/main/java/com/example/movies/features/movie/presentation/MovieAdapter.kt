package com.example.movies.features.movie.presentation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.movies.core.util.loadImage
import com.example.movies.databinding.ItemMovieBinding
import com.example.movies.features.movie.domain.model.Movie

class MovieAdapter(
    private val onMovieClick: (Movie) -> Unit
) : PagingDataAdapter<Movie, MovieAdapter.MovieViewHolder>(MovieDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovieViewHolder {
        val binding = ItemMovieBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return MovieViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MovieViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }

    inner class MovieViewHolder(
        private val binding: ItemMovieBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_ID.toInt()) getItem(pos)?.let { onMovieClick(it) }
            }
        }

        fun bind(movie: Movie) {
            binding.ivMoviePoster.loadImage(movie.posterPath)
            binding.tvMovieTitle.text = movie.title
            binding.tvMovieYear.text = movie.releaseDate.take(4).ifEmpty { "—" }
            binding.tvMovieRating.text = String.format("%.1f", movie.voteAverage)
        }
    }

    private class MovieDiffCallback : DiffUtil.ItemCallback<Movie>() {
        override fun areItemsTheSame(oldItem: Movie, newItem: Movie) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Movie, newItem: Movie) = oldItem == newItem
    }
}
