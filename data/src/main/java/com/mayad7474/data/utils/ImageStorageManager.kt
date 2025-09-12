package com.mayad7474.data.utils

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID

internal class ImageStorageManager(
    private val context: Context,
    private val fileProviderAuthority: String,
) {
    private val imagesDir: File by lazy {
        File(context.filesDir, "images").also { if (!it.exists()) it.mkdirs() }
    }

    /**
     * Copy content from source Uri into app private images directory.
     * Returns the stored filename (not full path).
     */
    suspend fun copyFromUri(source: Uri): String = withContext(Dispatchers.IO) {
        val resolver: ContentResolver = context.contentResolver
        val ext = resolveExtension(resolver, source) ?: "jpg"
        val filename =
            "img_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.$ext"
        val dest = File(imagesDir, filename)

        resolver.openInputStream(source)?.use { input ->
            dest.outputStream().use { out -> input.copyTo(out) }
        } ?: throw IOException("Cannot open input stream for uri: $source")

        return@withContext filename
    }

    /**
     * Delete single image file by filename. Return true if deleted or file already absent.
     */
    suspend fun deleteImage(filename: String): Boolean = withContext(Dispatchers.IO) {
        val f = File(imagesDir, filename)
        if (!f.exists()) return@withContext true
        return@withContext f.delete()
    }

    fun getImageFile(filename: String): File = File(imagesDir, filename)

    /**
     * Create a content:// URI via FileProvider for the file, safe to share with other apps.
     */
    fun getContentUriForFile(filename: String): Uri {
        val file = getImageFile(filename)
        return FileProvider.getUriForFile(context, fileProviderAuthority, file)
    }

    private fun resolveExtension(resolver: ContentResolver, uri: Uri): String? {
        val type = resolver.getType(uri)
        if (type != null) {
            return when (type) {
                "image/jpeg" -> "jpg"
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> type.substringAfterLast('/')
            }
        }
        return uri.path?.substringAfterLast('.', missingDelimiterValue = "jpg")
    }
}