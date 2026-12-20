package com.example.privkit.feature_media_cleanup.media

enum class MediaKind {
    IMAGE,
    VIDEO,
    UNSUPPORTED
}

enum class CleaningCapability {
    SUPPORTED_IMAGE_EXIF,
    PARTIAL_OR_INSPECT_ONLY,
    VIDEO_PIPELINE_PENDING,
    UNSUPPORTED
}

data class SupportClassification(
    val kind: MediaKind,
    val capability: CleaningCapability,
    val capabilityNote: String
)

data class SelectedMediaInfo(
    val uriString: String,
    val displayName: String,
    val mimeType: String?,
    val sizeBytes: Long?,
    val kind: MediaKind,
    val capability: CleaningCapability,
    val capabilityNote: String
)