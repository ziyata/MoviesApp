package com.example.movies.features.reviews.presentation

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.movies.core.util.loadImage
import com.example.movies.databinding.ItemReviewBinding
import com.example.movies.features.reviews.domain.model.Review

class ReviewAdapter : PagingDataAdapter<Review, ReviewAdapter.ReviewViewHolder>(ReviewDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReviewViewHolder {
        val binding = ItemReviewBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ReviewViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ReviewViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }

    inner class ReviewViewHolder(
        private val binding: ItemReviewBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(review: Review) {
            binding.tvAuthor.text = review.author
            binding.tvContent.text = review.content
            binding.tvDate.text = review.createdAt.take(10)
            binding.ivAvatar.loadImage(review.avatarPath)

            if (review.rating != null) {
                binding.tvRating.visibility = android.view.View.VISIBLE
                binding.tvRatingValue.text = String.format("%.1f", review.rating)
            } else {
                binding.tvRating.visibility = android.view.View.GONE
            }
        }
    }

    private class ReviewDiffCallback : DiffUtil.ItemCallback<Review>() {
        override fun areItemsTheSame(oldItem: Review, newItem: Review) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Review, newItem: Review) = oldItem == newItem
    }
}
