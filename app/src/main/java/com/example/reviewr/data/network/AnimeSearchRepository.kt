package com.example.reviewr.data.network

import android.util.Log
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

// Possible outcomes of a search
sealed interface SearchResult {
    data class Success(val anime: List<JikanAnime>) : SearchResult
    data object Offline : SearchResult
    data object TooManySearches : SearchResult
    data object Failed : SearchResult
}

// Runs searches and turns errors into a SearchResult
class AnimeSearchRepository(private val api: JikanApi = JikanClient.api) {

    suspend fun search(query: String): SearchResult {
        return try {
            SearchResult.Success(api.searchAnime(query).data)
        } catch (e: CancellationException) {
            // The search was cancelled (e.g. the page was closed), so let it stop normally
            throw e
        } catch (e: IOException) {
            // No connection, or the connection dropped
            Log.w(TAG, "Search failed: no connection", e)
            SearchResult.Offline
        } catch (e: HttpException) {
            // The server replied with an error code (429 = too many requests)
            Log.w(TAG, "Search failed: server replied ${e.code()}", e)
            if (e.code() == 429) SearchResult.TooManySearches else SearchResult.Failed
        } catch (e: Exception) {
            // Anything else, such as a reply we couldn't read
            Log.w(TAG, "Search failed", e)
            SearchResult.Failed
        }
    }

    // Name shown next to messages in Logcat
    private companion object {
        const val TAG = "AnimeSearch"
    }
}
