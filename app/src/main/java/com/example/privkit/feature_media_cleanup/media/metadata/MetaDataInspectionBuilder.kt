package com.example.privkit.feature_media_cleanup.media.metadata

import com.example.privkit.feature_media_cleanup.media.CleaningCapability
import java.util.Locale

object MetaDataInspectionBuilder {
    fun build(
        raw: RawImageMetaData,
        capability: CleaningCapability
    ): MetaDataInspectionResult {
        val sensitive = mutableListOf<MetaDataFinding>()
        val technical = mutableListOf<MetaDataFinding>()

        if(raw.latitude != null && raw.longitude != null)
        {
            val coords = String.format(Locale.US, "%.5f, %.5f", raw.latitude, raw.longitude)
            sensitive += MetaDataFinding(MetaDataCategory.LOCATION, "GPS Coordinates", coords, true)
        }
        raw.gpsAltitude.clean()?.let {
            sensitive += MetaDataFinding(MetaDataCategory.LOCATION, "GPS Altitude", it, true)
        }

        val camera = listOfNotNull(raw.cameraMake.clean(), raw.cameraModel.clean())
            .distinct()
            .joinToString(" ")
            .takeIf { it.isNotEmpty() }
        camera?.let {
            sensitive += MetaDataFinding(MetaDataCategory.CAMERA, "Camera/Device", it, true)
        }
        raw.lensModel.clean()?.let {
            sensitive += MetaDataFinding(MetaDataCategory.CAMERA, "Lens", it, true)
        }

        raw.dateTimeOriginal.clean()?.let {
            sensitive += MetaDataFinding(MetaDataCategory.TIMESTAMP, "Capture Time", it, true)
        }
        raw.dateTime.clean()?.takeIf { it != raw.dateTimeOriginal.clean() }?.let {
            sensitive += MetaDataFinding(MetaDataCategory.TIMESTAMP, "Modified Time", it, true)
        }
        raw.dateTimeDigitized.clean()?.takeIf {
            it != raw.dateTime.clean() && it != raw.dateTimeOriginal.clean()
        }?.let {
            sensitive += MetaDataFinding(MetaDataCategory.TIMESTAMP, "Digitized Time", it, true)
        }

        raw.software.clean()?.let {
            sensitive += MetaDataFinding(MetaDataCategory.AUTHOR_SOFTWARE, "Software", it, true)
        }
        raw.artist.clean()?.let {
            sensitive += MetaDataFinding(MetaDataCategory.AUTHOR_SOFTWARE, "Artist", it, true)
        }
        raw.copyright.clean()?.let {
            sensitive += MetaDataFinding(MetaDataCategory.AUTHOR_SOFTWARE, "Copyright", it, true)
        }
        raw.imageDescription.clean()?.let {
            sensitive += MetaDataFinding(MetaDataCategory.AUTHOR_SOFTWARE, "Description", it, true)
        }
        raw.userComment.clean()?.let {
            sensitive += MetaDataFinding(MetaDataCategory.AUTHOR_SOFTWARE, "User comment", it, true)
        }

        if(raw.hasXmpData) {
            sensitive += MetaDataFinding(MetaDataCategory.EMBEDDED_DATA, "XMP Block", "Present", true)
        }
        if(raw.hasEmbeddedThumbnail) {
            sensitive += MetaDataFinding(
                MetaDataCategory.EMBEDDED_DATA,
                "Embedded Thumbnail",
                "Present (may still show uncropped image)",
                true
            )
        }

        if(raw.widthPx != null && raw.heightPx != null && raw.widthPx > 0 && raw.heightPx > 0) {
            technical += MetaDataFinding(
                MetaDataCategory.TECHNICAL,
                "Dimensions",
                "${raw.widthPx} = ${raw.heightPx} px",
                false
            )
        }
        raw.orientationLabel.clean()?.let {
            technical += MetaDataFinding(
                MetaDataCategory.TECHNICAL,
                "Orientation",
                it,
                true
            )
        }

        val caveat = when(capability) {
            CleaningCapability.PARTIAL_OR_INSPECT_ONLY -> {
                "Format Caveat: EXIF/XMP was checked via ExifInterface. Non-EXIF chunks(such as custom PNG text blocks or container metadata) may still exist."
            }
            else -> null
        }

        return MetaDataInspectionResult(
            sensitiveFindings = sensitive,
            technicalFindings = technical,
            caveatNote = caveat
        )
    }

    private fun String?.clean(): String? = this?.trim()?.takeIf { it.isNotEmpty() }
}