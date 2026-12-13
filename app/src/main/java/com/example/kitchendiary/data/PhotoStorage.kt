package com.example.kitchendiary.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * Keeps recipe photos in the app's private storage so they stay available
 * after the gallery's temporary access to the picked image expires.
 */
object PhotoStorage {

    private const val FOLDER_NAME = "photos"
    private const val ORPHAN_MIN_AGE_MS = 24L * 60 * 60 * 1000

    private fun photoFolder(context: Context): File =
        File(context.filesDir, FOLDER_NAME).apply { mkdirs() }

    /** Copies the picked image into private storage. Returns its path, or null if copying failed. */
    suspend fun copyToInternalStorage(context: Context, source: Uri): String? =
        withContext(Dispatchers.IO) {
            try {
                val input = context.contentResolver.openInputStream(source)
                    ?: return@withContext null
                val target = File(photoFolder(context), "recipe_${System.currentTimeMillis()}.jpg")
                input.use { stream ->
                    target.outputStream().use { output -> stream.copyTo(output) }
                }
                target.absolutePath
            } catch (e: IOException) {
                null
            } catch (e: SecurityException) {
                null
            }
        }


    suspend fun delete(context: Context, path: String?) {
        if (path == null) return
        withContext(Dispatchers.IO) {
            val file = File(path)
            if (file.parentFile == photoFolder(context)) file.delete()
        }
    }


    suspend fun deleteUnreferenced(context: Context, pathsInUse: Set<String>) {
        withContext(Dispatchers.IO) {
            val cutoff = System.currentTimeMillis() - ORPHAN_MIN_AGE_MS
            photoFolder(context).listFiles()?.forEach { file ->
                if (file.absolutePath !in pathsInUse && file.lastModified() < cutoff) {
                    file.delete()
                }
            }
        }
    }
}