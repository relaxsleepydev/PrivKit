package com.example.privkit.feature_media_cleanup.platform

import android.content.Context
import android.os.Build
import android.provider.OpenableColumns
import androidx.annotation.RequiresApi
import com.example.privkit.feature_media_cleanup.media.SelectedMediaInfo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.core.net.toUri
import com.example.privkit.feature_media_cleanup.media.MediaSupportClassifier
import kotlinx.coroutines.CancellationException

interface MediaReader {
    suspend fun readMediaInfo(uriString: String): Result<SelectedMediaInfo>
}

class ContentResolverMediaReader(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
): MediaReader {
    private val appContext = context.applicationContext
    override suspend fun readMediaInfo(uriString: String): Result<SelectedMediaInfo> = withContext(ioDispatcher) {
        try {
            val uri = uriString.toUri()
            val resolver = appContext.contentResolver // it talks to the provider owning the uri
            var displayName: String? = null
            var sizeBytes: Long? = null

            val projection = arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)

            // runs the request and hands back a cursor (pointer positioned before row 1)
            resolver.query(uri, projection, null, null, null)?.use { cursor ->
                if(cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if(nameIndex >= 0 && !cursor.isNull(nameIndex)) {
                        displayName = cursor.getString(nameIndex)
                    }

                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if(sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                        sizeBytes = cursor.getLong(sizeIndex).takeIf { it >= 0L }
                    }
                }
            }

            if(sizeBytes == null) {
                sizeBytes = resolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
                    afd.length.takeIf { it >= 0L }
                }
            }

            val resolvedName = displayName?.takeIf { it.isNotBlank() } ?: "Selected media"
            val mimeType = resolver.getType(uri)
            val classification = MediaSupportClassifier.classify(mimeType, resolvedName)

            Result.success(
                SelectedMediaInfo(
                    uriString = uri.toString(),
                    displayName = resolvedName,
                    mimeType = mimeType,
                    sizeBytes = sizeBytes,
                    kind = classification.kind,
                    capability = classification.capability,
                    capabilityNote = classification.capabilityNote
                )
            )
        } catch(ce: CancellationException) {
            throw ce
        } catch (se: SecurityException) {
            Result.failure(IllegalStateException("Permission to read this file is no longer available", se))
        } catch(t: Throwable) {
            Result.failure(IllegalStateException("Unable to inspect selected file details.", t))
        }

    }

}