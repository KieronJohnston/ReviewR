package com.example.reviewr.data

// Profile stats for one type (filled in by a database query)
data class TypeStats(
    val type: MediaType,
    val entryCount: Int,
    val avgRating: Float?,
    val episodesWatched: Int,
    val hoursPlayed: Int
)
