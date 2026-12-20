package com.example.privkit.feature_media_cleanup.media
import org.junit.Assert.assertEquals
import org.junit.Test

class MediaSupportClassifierTest {
    // for general mime type
    @Test
    fun classify_jpegMime_returnsSupportedImageExif() {
        // Arrange + act
        val result = MediaSupportClassifier.classify(
            mimeType = "image/jpeg",
            displayName = "photo.jpg"
        )

        // Assert
        assertEquals(MediaKind.IMAGE, result.kind)
        assertEquals(CleaningCapability.SUPPORTED_IMAGE_EXIF, result.capability)
    }

    // for testing the formatByteSize function
    @Test
    fun formatByteSize_nullOrNegative_returnsUnknownSize() {
        assertEquals("Unknown Size", MediaSupportClassifier.formatByteSize(null))
        assertEquals("Unknown Size", MediaSupportClassifier.formatByteSize(-20L))
    }

    // for testing messy jpeg mime
    @Test
    fun classify_messyJpegMime_returnsSupportedImageExif() {
        val result = MediaSupportClassifier.classify(
            mimeType = " IMAGE/JPEG",
            displayName = "IMAGE.JPG"
        )

        assertEquals(MediaKind.IMAGE, result.kind)
        assertEquals(CleaningCapability.SUPPORTED_IMAGE_EXIF, result.capability)
    }

    // for testing partial-supported image
    @Test
    fun classify_partialImage_returnsPartialOrInspectOnly() {
        val result = MediaSupportClassifier.classify(
            mimeType = "image/png",
            displayName = "image.png"
        )

        assertEquals(MediaKind.IMAGE, result.kind)
        assertEquals(CleaningCapability.PARTIAL_OR_INSPECT_ONLY, result.capability)
    }

    @Test
    fun classify_partialImageSec_returnsPartialOrInspectOnly() {
        val result = MediaSupportClassifier.classify(
            mimeType = "image/heic",
            displayName = "image.heic"
        )

        assertEquals(MediaKind.IMAGE, result.kind)
        assertEquals(CleaningCapability.PARTIAL_OR_INSPECT_ONLY, result.capability)
    }

    @Test
    fun classify_unsupportedImage_returnsUnsupported() {
        val result = MediaSupportClassifier.classify(
            mimeType = "image/gif",
            displayName = " "
        )

        assertEquals(MediaKind.IMAGE, result.kind)
        assertEquals(CleaningCapability.UNSUPPORTED, result.capability)
    }

    @Test
    fun classify_classifyingVideo_returnsVideoPipelinePending() {
        val result = MediaSupportClassifier.classify(
            mimeType = "video/mp4", // or quickTime
            displayName = "video.mp4"
        )

        assertEquals(MediaKind.VIDEO, result.kind)
        assertEquals(CleaningCapability.VIDEO_PIPELINE_PENDING, result.capability)
    }

    @Test
    fun classify_nullMimeWithJpegExtension_returnsSupportedImageExif() {
        val result = MediaSupportClassifier.classify(
            mimeType = null,
            displayName = "pic.JPEG"
        )

        assertEquals(CleaningCapability.SUPPORTED_IMAGE_EXIF, result.capability)
    }

    @Test
    fun classify_blankMimeWithMp4Extension_returnsVideoPipelinePending() {
        val result = MediaSupportClassifier.classify(
            mimeType = " ",
            displayName = "clip.mp4"
        )

        assertEquals(CleaningCapability.VIDEO_PIPELINE_PENDING, result.capability)
    }

    @Test
    fun classify_nullMimeAndNoExtension_returnsUnsupported() {
        val result = MediaSupportClassifier.classify(
            mimeType = null,
            displayName = "no_extension"
        )

        assertEquals(CleaningCapability.UNSUPPORTED, result.capability)
    }

    @Test
    fun classify_nonMedia_returnsUnsupported() {
        val result = MediaSupportClassifier.classify(
            mimeType = "application/pdf",
            displayName = "doc.pdf"
        )

        assertEquals(MediaKind.UNSUPPORTED, result.kind)
        assertEquals(CleaningCapability.UNSUPPORTED, result.capability)
    }

    @Test
    fun formatByteSize_validSizes_formatsExpectedUnits() {
        assertEquals("0 B", MediaSupportClassifier.formatByteSize(0L))
        assertEquals("512 B", MediaSupportClassifier.formatByteSize(512L))
        assertEquals("1.0 KB", MediaSupportClassifier.formatByteSize(1024L))
        assertEquals("1.5 KB", MediaSupportClassifier.formatByteSize(1536L))
        assertEquals("1.0 MB", MediaSupportClassifier.formatByteSize((1024L * 1024L)))
        assertEquals("1.00 GB", MediaSupportClassifier.formatByteSize((1024L * 1024L * 1024L)))
    }
}