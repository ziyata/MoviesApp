package com.example.movies.core.data.remote.interceptor

import com.example.movies.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val url = original.url.newBuilder()
            .addQueryParameter("api_key", BuildConfig.MDB_API_KEY)
            .addQueryParameter("language", "en-US")
            .build()
        return chain.proceed(original.newBuilder().url(url).build())
    }
}
