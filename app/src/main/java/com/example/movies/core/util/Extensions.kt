package com.example.movies.core.util

import android.view.View
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.movies.BuildConfig
import com.google.android.material.snackbar.Snackbar
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

fun View.visible() { visibility = View.VISIBLE }
fun View.gone() { visibility = View.GONE }
fun View.invisible() { visibility = View.INVISIBLE }

fun View.visibleIf(condition: Boolean) {
    visibility = if (condition) View.VISIBLE else View.GONE
}

fun ImageView.visibleIf(condition: Boolean) {
    visibility = if (condition) View.VISIBLE else View.GONE
}

fun Fragment.showSnackbar(
    message: String,
    duration: Int = Snackbar.LENGTH_LONG,
    actionText: String? = null,
    action: (() -> Unit)? = null
) {
    val snackbar = Snackbar.make(requireView(), message, duration)
    if (actionText != null && action != null) {
        snackbar.setAction(actionText) { action() }
    }
    snackbar.show()
}

fun ImageView.loadImage(path: String?, size: String = Constants.IMAGE_SIZE_W500) {
    val url = if (path.isNullOrEmpty()) null
    else "${BuildConfig.MDB_IMAGE_BASE_URL}$size$path"
    Glide.with(this)
        .load(url)
        .transition(DrawableTransitionOptions.withCrossFade())
        .into(this)
}

fun Throwable.toUserMessage(): String = when (this) {
    is UnknownHostException -> "No internet connection. Please check your network."
    is SocketTimeoutException -> "Connection timed out. Please try again."
    is IOException -> "Network error. Please try again."
    is HttpException -> when (code()) {
        401 -> "Unauthorized. Invalid API key."
        404 -> "Resource not found."
        429 -> "Too many requests. Please slow down."
        in 500..599 -> "Server error. Please try again later."
        else -> "HTTP error ${code()}."
    }
    else -> message ?: "An unexpected error occurred."
}
