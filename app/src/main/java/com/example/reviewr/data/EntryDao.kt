package com.example.reviewr.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

// Entry DAO
@Dao
abstract class EntryDao {

    // Reading entries
    @Query("SELECT * FROM entries WHERE type = :type ORDER BY title COLLATE NOCASE")
    abstract fun getEntriesByType(type: MediaType): Flow<List<Entry>>

    @Query("SELECT * FROM entries WHERE id = :id")
    abstract fun getEntry(id: Int): Flow<Entry?>

    @Query("SELECT * FROM entries WHERE isFavourite = 1")
    abstract fun getFavourites(): Flow<List<Entry>>

    @Query("SELECT COUNT(*) FROM entries WHERE type = :type")
    abstract fun countByType(type: MediaType): Flow<Int>

    // Profile stats (average only counts entries that have a rating)
    @Query(
        "SELECT type, COUNT(*) AS entryCount, " +
            "AVG(CASE WHEN rating > 0 THEN rating END) AS avgRating, " +
            "SUM(episodesWatched) AS episodesWatched, " +
            "SUM(hoursPlayed) AS hoursPlayed " +
            "FROM entries GROUP BY type"
    )
    abstract fun getStats(): Flow<List<TypeStats>>

    // Saving and deleting
    @Upsert
    abstract suspend fun save(entry: Entry)

    @Delete
    abstract suspend fun delete(entry: Entry)

    // Favourites
    @Query("UPDATE entries SET isFavourite = 0 WHERE type = :type")
    protected abstract suspend fun clearFavourite(type: MediaType)

    @Query("UPDATE entries SET isFavourite = 1 WHERE id = :id")
    protected abstract suspend fun markFavourite(id: Int)

    @Query("UPDATE entries SET isFavourite = 0 WHERE id = :id")
    protected abstract suspend fun removeFavourite(id: Int)

    @Transaction
    open suspend fun setFavourite(entry: Entry) {
        clearFavourite(entry.type)
        markFavourite(entry.id)
    }

    @Transaction
    open suspend fun toggleFavourite(entry: Entry) {
        if (entry.isFavourite) removeFavourite(entry.id) else setFavourite(entry)
    }

    // Quick +1
    @Query("UPDATE entries SET episodesWatched = episodesWatched + 1 WHERE id = :id AND (totalEpisodes IS NULL OR episodesWatched < totalEpisodes)")
    protected abstract suspend fun addEpisode(id: Int)

    @Query("UPDATE entries SET hoursPlayed = hoursPlayed + 1 WHERE id = :id")
    protected abstract suspend fun addHour(id: Int)

    open suspend fun addOne(entry: Entry) {
        when (entry.type) {
            MediaType.ANIME -> addEpisode(entry.id)
            MediaType.GAME -> addHour(entry.id)
            MediaType.MOVIE -> Unit
        }
    }
}
