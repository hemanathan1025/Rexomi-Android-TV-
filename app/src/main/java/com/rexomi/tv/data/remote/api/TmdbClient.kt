package com.rexomi.tv.data.remote.api

import android.util.Log
import com.rexomi.tv.BuildConfig
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

class MissingTmdbCredentialException : IOException(
    "TMDB credential is not configured. Add TMDB_READ_ACCESS_TOKEN or TMDB_API_KEY to local.properties and rebuild the app."
)

object TmdbClient {
    private const val TAG = "TmdbClient"
    private const val BASE_URL = "https://api.themoviedb.org/3/"

    val apiService: TmdbApiService by lazy {
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val originalUrl = original.url
            val credential = BuildConfig.TMDB_CREDENTIAL.trim()
            if (credential.isEmpty()) throw MissingTmdbCredentialException()
            val requestBuilder = original.newBuilder()
            if (BuildConfig.TMDB_USES_BEARER_TOKEN) {
                val token = credential.replace(Regex("(?i)^Bearer\\s+"), "")
                requestBuilder.header("Authorization", "Bearer $token")
            } else {
                requestBuilder.url(originalUrl.newBuilder().setQueryParameter("api_key", credential).build())
            }
            val request = requestBuilder.build()
            Log.d(TAG, "Requesting ${request.method} ${originalUrl.encodedPath}")
            val response = chain.proceed(request)
            Log.d(TAG, "Response code [${response.code}] for ${originalUrl.encodedPath}")
            if (!response.isSuccessful) {
                Log.e(TAG, "TMDB request failed with HTTP ${response.code}")
            }
            response
        }

        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BuildConfig.TMDB_BASE_URL.ifBlank { BASE_URL })
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TmdbApiService::class.java)
    }
}
