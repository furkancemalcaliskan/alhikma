package com.alhikma.android.api

import com.alhikma.android.Logger
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.ExperimentalSerializationApi
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit

@OptIn(ExperimentalSerializationApi::class)
object RetrofitInstance {
    private val client = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request()
            Logger.d(request.url)
            chain.proceed(request)
        }
        .build()

    val content: ContentApi by lazy {
        createRetrofit(ApiConfig.CONTENT_BASE_URL).create(ContentApi::class.java)
    }

    val github: GithubApi by lazy {
        createRetrofit("https://api.github.com/").create(GithubApi::class.java)
    }

    private fun createRetrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(JsonHelper.json.asConverterFactory("application/json".toMediaType()))
        .client(client)
        .build()
}
