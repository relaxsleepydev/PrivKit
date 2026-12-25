package com.example.privkit.feature_media_cleanup.platform

import android.content.Context
import androidx.exifinterface.media.ExifInterface
import android.media.Image
import androidx.core.net.toUri
import com.example.privkit.feature_media_cleanup.media.CleaningCapability
import com.example.privkit.feature_media_cleanup.media.metadata.MetaDataInspectionBuilder
import com.example.privkit.feature_media_cleanup.media.metadata.MetaDataInspectionResult
import com.example.privkit.feature_media_cleanup.media.metadata.RawImageMetaData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

interface ImageMetaDataInspector {
    suspend fun inspect(
        uriString: String,
        capability: CleaningCapability
    ): Result<MetaDataInspectionResult>
}

class ExifImageMetaDataInspector(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
): ImageMetaDataInspector {

    private val appContext = context.applicationContext
    override suspend fun inspect(
        uriString: String,
        capability: CleaningCapability
    ): Result<MetaDataInspectionResult> = withContext(ioDispatcher) {
        try {
            val uri = uriString.toUri()
            val inputStream = appContext.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(
                    IllegalStateException("Could not open image stream for inspection.")
                )

            val raw = inputStream.use { stream ->
                val exif = ExifInterface(stream)
                val latLong = exif.latLong
                val width = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0).takeIf { it > 0 }
                val height = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0).takeIf { it > 0 }
                val orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_UNDEFINED
                )
                val hasXmp = exif.getAttributeBytes(ExifInterface.TAG_XMP)?.isNotEmpty() == true

                RawImageMetaData(
                    latitude = latLong?.getOrNull(0),
                    longitude = latLong?.getOrNull(1),
                    gpsAltitude = exif.getAttribute(ExifInterface.TAG_GPS_ALTITUDE),
                    cameraMake = exif.getAttribute(ExifInterface.TAG_MAKE),
                    cameraModel = exif.getAttribute(ExifInterface.TAG_MODEL),
                    lensModel = exif.getAttribute(ExifInterface.TAG_LENS_MODEL),
                    dateTimeOriginal = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL),
                    dateTime = exif.getAttribute(ExifInterface.TAG_DATETIME),
                    dateTimeDigitized = exif.getAttribute(ExifInterface.TAG_DATETIME_DIGITIZED),
                    software = exif.getAttribute(ExifInterface.TAG_SOFTWARE),
                    artist = exif.getAttribute(ExifInterface.TAG_ARTIST),
                    copyright = exif.getAttribute(ExifInterface.TAG_COPYRIGHT),
                    userComment = exif.getAttribute(ExifInterface.TAG_USER_COMMENT),
                    imageDescription = exif.getAttribute(ExifInterface.TAG_IMAGE_DESCRIPTION),
                    hasXmpData = hasXmp,
                    hasEmbeddedThumbnail = exif.hasThumbnail(),
                    widthPx = width,
                    heightPx = height,
                    orientationLabel = mapOrientation(orientation)
                )
            }
            Result.success(MetaDataInspectionBuilder.build(raw, capability))
        } catch (ce: CancellationException) {
            throw ce
        } catch (se: SecurityException) {
            Result.failure(IllegalStateException("Permission to read this image expired.", se))
        } catch(t: Throwable) {
            Result.failure(IllegalStateException("Unable to inspect image metadata.", t))
        }
    }

    private fun mapOrientation(value: Int): String? = when(value) {
        ExifInterface.ORIENTATION_NORMAL -> "Normal"
        ExifInterface.ORIENTATION_ROTATE_90 -> "Rotated 90"
        ExifInterface.ORIENTATION_ROTATE_180 -> "Rotated 180"
        ExifInterface.ORIENTATION_ROTATE_270 -> "Rotated 270"
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> "Flipped Horizontal"
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> "Flipped Vertical"
        ExifInterface.ORIENTATION_TRANSPOSE -> "Transposed"
        ExifInterface.ORIENTATION_TRANSVERSE -> "Transversed"
        else -> null
    }
}