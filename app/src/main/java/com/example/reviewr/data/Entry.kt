package com.example.reviewr.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Media types
enum class MediaType(val label: String) {
    ANIME("Anime"),
    GAME("Games"),
    MOVIE("Movies")
}

// Statuses
enum class EntryStatus {
    IN_PROGRESS,
    COMPLETED,
    ON_HOLD,
    DROPPED,
    PLANNED;

    // Status name shown for each type
    fun label(type: MediaType): String = when (this) {
        IN_PROGRESS -> if (type == MediaType.GAME) "Playing" else "Watching"
        COMPLETED -> if (type == MediaType.MOVIE) "Watched" else "Completed"
        ON_HOLD -> "On hold"
        DROPPED -> "Dropped"
        PLANNED -> if (type == MediaType.GAME) "Plan to play" else "Plan to watch"
    }

    companion object {
        // Statuses each type can use
        fun optionsFor(type: MediaType): List<EntryStatus> = when (type) {
            MediaType.MOVIE -> listOf(COMPLETED, PLANNED)
            else -> EntryStatus.entries.toList()
        }
    }
}

// Entry table
@Entity(tableName = "entries")
data class Entry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,

    // Basic info
    val title: String,
    val type: MediaType,
    val status: EntryStatus,
    val coverUri: String? = null,

    // Review
    val rating: Float = 0f,
    val comment: String = "",
    val dateFinished: Long? = null,

    // Progress
    val episodesWatched: Int = 0,
    val totalEpisodes: Int? = null,
    val hoursPlayed: Int = 0,

    // Favourite (The Big 3)
    val isFavourite: Boolean = false
)