package com.example.privkit.feature_media_cleanup.media.metadata

enum class MetaDataCategory {
    LOCATION,
    CAMERA,
    TIMESTAMP,
    AUTHOR_SOFTWARE,
    EMBEDDED_DATA,
    TECHNICAL
}

data class MetaDataFinding (
    val category: MetaDataCategory,
    val label: String,
    val value: String,
    val isSensitive: Boolean
)

data class RawImageMetaData(
    val latitude: Double? = null,
    val longitude: Double? = null,
    val gpsAltitude: String? = null,
    val cameraMake: String? = null,
    val cameraModel: String? = null,
    val lensModel: String? = null,
    val dateTimeOriginal: String? = null,
    val dateTime: String? = null,
    val dateTimeDigitized: String? = null,
    val software: String? = null,
    val artist: String? = null,
    val copyright: String? = null,
    val userComment: String? = null,
    val imageDescription: String? = null,
    val hasXmpData: Boolean = false,
    val hasEmbeddedThumbnail: Boolean = false,
    val widthPx: Int? = null,
    val heightPx: Int? = null,
    val orientationLabel: String? = null
)

data class MetaDataInspectionResult(
    val sensitiveFindings: List<MetaDataFinding>,
    val technicalFindings: List<MetaDataFinding>,
    val caveatNote: String? = null
) {
    val hasSensitiveMetaData: Boolean
        get() = sensitiveFindings.isNotEmpty()
}