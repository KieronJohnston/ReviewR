package com.example.reviewr.data.network

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Search reply in the Jikan v4 format (only the parts ReviewR uses)
@Serializable
data class JikanSearchResponse(
    val data: List<JikanAnime> = emptyList()
)

// One anime in the results
@Serializable
data class JikanAnime(
    @SerialName("mal_id") val malId: Int,
    val title: String,
    @SerialName("title_english") val titleEnglish: String? = null,
    val episodes: Int? = null,
    val year: Int? = null,
    val images: JikanImages? = null
) {
    // Best cover picture available
    val coverUrl: String?
        get() = images?.jpg?.largeImageUrl ?: images?.jpg?.imageUrl
}

// Cover pictures
@Serializable
data class JikanImages(
    val jpg: JikanImageUrls? = null
)

@Serializable
data class JikanImageUrls(
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("large_image_url") val largeImageUrl: String? = null
)
