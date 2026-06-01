package com.example.movies.features.genre.presentation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.movies.R
import com.example.movies.databinding.ItemGenreBinding
import com.example.movies.features.genre.domain.model.Genre

class GenreAdapter(
    private val onGenreClick: (Genre) -> Unit
) : ListAdapter<Genre, GenreAdapter.GenreViewHolder>(GenreDiffCallback()) {

    private val cardColors = intArrayOf(
        R.color.genre_0, R.color.genre_1, R.color.genre_2,
        R.color.genre_3, R.color.genre_4, R.color.genre_5,
        R.color.genre_6, R.color.genre_7, R.color.genre_8, R.color.genre_9
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GenreViewHolder {
        val binding = ItemGenreBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GenreViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GenreViewHolder, position: Int) {
        holder.bind(getItem(position), position)
    }

    inner class GenreViewHolder(
        private val binding: ItemGenreBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        init {
            binding.root.setOnClickListener {
                val pos = bindingAdapterPosition
                if (pos != RecyclerView.NO_ID.toInt()) onGenreClick(getItem(pos))
            }
        }

        fun bind(genre: Genre, position: Int) {
            binding.tvGenreName.text = genre.name
            val color = ContextCompat.getColor(
                binding.root.context,
                cardColors[position % cardColors.size]
            )
            binding.root.setCardBackgroundColor(color)
        }
    }

    private class GenreDiffCallback : DiffUtil.ItemCallback<Genre>() {
        override fun areItemsTheSame(oldItem: Genre, newItem: Genre) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Genre, newItem: Genre) = oldItem == newItem
    }
}
