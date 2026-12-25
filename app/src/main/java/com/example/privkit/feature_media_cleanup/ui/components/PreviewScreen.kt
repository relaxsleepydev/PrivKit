package com.example.privkit.feature_media_cleanup.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.privkit.feature_media_cleanup.media.CleaningCapability
import com.example.privkit.feature_media_cleanup.media.MediaKind
import com.example.privkit.feature_media_cleanup.media.SelectedMediaInfo
import com.example.privkit.feature_media_cleanup.media.metadata.MetaDataCategory
import com.example.privkit.feature_media_cleanup.media.metadata.MetaDataFinding
import com.example.privkit.feature_media_cleanup.media.metadata.MetaDataInspectionResult
import com.example.privkit.feature_media_cleanup.ui.screens.MediaCleanerScreen
import com.example.privkit.feature_media_cleanup.ui.uiState.InspectionState
import com.example.privkit.feature_media_cleanup.ui.uiState.MediaCleanerUiState
import com.example.privkit.ui.theme.PrivKitTheme

private val previewSampleMedia = SelectedMediaInfo(
    uriString = "content://media/picker/0/com.android.providers.media.photopicker/media/1",
    displayName = "IMG_20261219.jpg",
    mimeType = "image/jpeg",
    sizeBytes = 2_450_120L,
    kind = MediaKind.IMAGE,
    capability = CleaningCapability.SUPPORTED_IMAGE_EXIF,
    capabilityNote = "JPEG image: ready for EXIF/XMP/IPTC inspection and metadata-stripped copy export.",
)

@Preview(showBackground = true)
@Composable
fun MediaCleanerIdlePreview() {
    PrivKitTheme {
        MediaCleanerScreen(
            uiState = MediaCleanerUiState.Idle,
            onPickMediaClick = { },
            onClearClick = { },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MediaCleanerSelectedPreview() {
    PrivKitTheme {
        MediaCleanerScreen(
            uiState = MediaCleanerUiState.Selected(
                media = previewSampleMedia,
                inspection = InspectionState.Inspected(
                    result = MetaDataInspectionResult(
                        sensitiveFindings = listOf(
                            MetaDataFinding(
                                category = MetaDataCategory.LOCATION,
                                label = "GPS Coordinates",
                                value = "37.42199, -122.08405",
                                isSensitive = true,
                            ),
                            MetaDataFinding(
                                category = MetaDataCategory.CAMERA,
                                label = "Camera/Device",
                                value = "Google Pixel 9 Pro",
                                isSensitive = true,
                            ),
                            MetaDataFinding(
                                category = MetaDataCategory.EMBEDDED_DATA,
                                label = "Embedded Thumbnail",
                                value = "Present (may still show uncropped image)",
                                isSensitive = true,
                            ),
                        ),
                        technicalFindings = listOf(
                            MetaDataFinding(
                                category = MetaDataCategory.TECHNICAL,
                                label = "Dimensions",
                                value = "4080 × 3072 px",
                                isSensitive = false,
                            ),
                            MetaDataFinding(
                                category = MetaDataCategory.TECHNICAL,
                                label = "Orientation",
                                value = "Normal",
                                isSensitive = false,
                            ),
                        ),
                    ),
                ),
            ),
            onPickMediaClick = { },
            onClearClick = { },
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MediaCleanerErrorPreview() {
    PrivKitTheme {
        MediaCleanerScreen(
            uiState = MediaCleanerUiState.Error(
                message = "Permission to read this file is no longer available.",
            ),
            onPickMediaClick = { },
            onClearClick = { },
        )
    }
}
