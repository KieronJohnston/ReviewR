package com.example.reviewr.data.network

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Anime search requests (Retrofit writes the code behind this)
// Uses Tenrai, which replaced the Jikan public API (shut down 1 October 2026)
// and serves the same "Jikan v4" format, so the class names keep "Jikan".
// Docs: https://api.tenrai.org/documentation
interface JikanApi {

    // Search anime: https://api.tenrai.org/v1/anime?q=frieren&limit=15&sfw=true
    @GET("anime")
    suspend fun searchAnime(
        @Query("q") query: String,
        @Query("limit") limit: Int = 15,
        @Query("sfw") safeForWork: Boolean = true
    ): JikanSearchResponse
}

// Tenrai connection (one shared copy for the whole app)
object JikanClient {

    private const val BASE_URL = "https://api.tenrai.org/v1/"

    // Ignore the parts of the reply we didn't describe
    private val json = Json { ignoreUnknownKeys = true }

    val api: JikanApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(JikanApi::class.java)
    }
}
