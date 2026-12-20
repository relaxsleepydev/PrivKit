package com.example.privkit.feature_media_cleanup.media

import java.util.Locale

object MediaSupportClassifier {
    fun classify(mimeType: String?, displayName: String?): SupportClassification {
        val normalizedMime = normalizeMimeType(mimeType, displayName)
        return when {
            normalizedMime == "image/jpeg" || normalizedMime == "image/jpg" -> {
                SupportClassification(
                    kind = MediaKind.IMAGE,
                    capability = CleaningCapability.SUPPORTED_IMAGE_EXIF,
                    capabilityNote = "JPEG image: ready for EXIF/XMP/IPTC inspection and metadata-stripped copy export."
                )
            }

            normalizedMime in setOf("image/png", "image/webp", "image/heic", "image/heif") -> {
                SupportClassification(
                    kind = MediaKind.IMAGE,
                    capability = CleaningCapability.PARTIAL_OR_INSPECT_ONLY,
                    capabilityNote = "Image format with partial metadata support: metadata inspection will run and cleaning limitations will be checked per format."
                )
            }

            normalizedMime?.startsWith("image/") == true -> {
                SupportClassification(
                    kind = MediaKind.IMAGE,
                    capability = CleaningCapability.UNSUPPORTED,
                    capabilityNote = "Image format ${normalizedMime} is not yet supported for reliable metadata stripping."
                )
            }

            normalizedMime?.startsWith("video/") == true -> {
                SupportClassification(
                    kind = MediaKind.VIDEO,
                    capability = CleaningCapability.VIDEO_PIPELINE_PENDING,
                    capabilityNote = "Video ${normalizedMime} uses a separate container pipeline. Not cleaned yet."
                )
            }

            else -> {
                SupportClassification(
                    kind = MediaKind.UNSUPPORTED,
                    capability = CleaningCapability.UNSUPPORTED,
                    capabilityNote = "Unsupported or unknown file format. We can't inspect or clean safely."
                )
            }
        }
    }

    fun formatByteSize(bytes: Long?): String {
        if(bytes == null || bytes < 0L) return "Unknown Size"
        if(bytes < 1024L) return "$bytes B"

        val kb = bytes/1024.0
        if(kb < 1024.0) return String.format(Locale.US, "%.1f KB", kb)

        val mb = kb/1024.0
        if(mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)

        val gb = mb/1024.0
        return String.format(Locale.US, "%.2f GB", gb)
    }

    private fun normalizeMimeType(mimeType: String?, displayName: String?): String? {
        val cleaned = mimeType?.trim()?.lowercase(Locale.US)?.takeIf { it.isNotEmpty() }
        if(cleaned != null)
        {
            return cleaned
        }

        val extension = displayName
            ?.substringAfterLast('.', missingDelimiterValue = "")
            ?.trim()
            ?.lowercase(Locale.US)
            ?.takeIf { it.isNotEmpty() }
            ?: return null

        return when (extension) {
            "jpg", "jpeg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "heic" -> "image/heic"
            "heif" -> "image/heif"
            "gif" -> "image/gif"
            "mp4" -> "video/mp4"
            "mov" -> "video/quicktime"
            "mkv" -> "video/x-matroska"
            "3gp" -> "video/3gpp"
            else -> null
        }
    }
}