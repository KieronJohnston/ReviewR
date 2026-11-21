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

    @Transaction
    open suspend fun setFavourite(entry: Entry) {
        clearFavourite(entry.type)
        markFavourite(entry.id)
    }
}
