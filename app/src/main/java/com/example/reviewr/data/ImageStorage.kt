package com.example.reviewr.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.net.URL
import java.util.UUID

// Saving pictures inside the app
object ImageStorage {

    // Copies a picked picture into the app's own storage, so it still works
    // if the original is deleted from the gallery. Returns the new file's path.
    fun copyIntoApp(context: Context, uri: Uri, folderName: String): String? {
        return try {
            val folder = File(context.filesDir, folderName).apply { mkdirs() }
            val file = File(folder, "${UUID.randomUUID()}.jpg")
            context.contentResolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    // Downloads a cover from the internet into the app's own storage
    // (only https links, so the download is encrypted)
    fun downloadIntoApp(context: Context, url: String, folderName: String): String? {
        if (!url.startsWith("https://")) return null
        return try {
            val folder = File(context.filesDir, folderName).apply { mkdirs() }
            val file = File(folder, "${UUID.randomUUID()}.jpg")
            URL(url).openStream().use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    // Deletes a saved picture
    fun delete(path: String?) {
        if (path != null) File(path).delete()
    }
}
