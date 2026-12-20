package com.example.privkit.feature_media_cleanup.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.privkit.feature_media_cleanup.media.CleaningCapability
import com.example.privkit.feature_media_cleanup.media.MediaKind
import com.example.privkit.feature_media_cleanup.media.SelectedMediaInfo
import com.example.privkit.feature_media_cleanup.ui.screens.MediaCleanerScreen
import com.example.privkit.feature_media_cleanup.ui.uiState.MediaCleanerUiState
import com.example.privkit.ui.theme.PrivKitTheme

@Preview(
    showBackground = true
)
@Composable
fun MediaCleanerIdlePreview() {
    PrivKitTheme {
        MediaCleanerScreen(
            uiState = MediaCleanerUiState.Idle,
            onPickMediaClick = { },
            onClearClick = { }
        )
    }
}

@Preview(
    showBackground = true
)
@Composable
fun MediaCleanerSelectedPreview() {
    PrivKitTheme {
        MediaCleanerScreen(
            uiState = MediaCleanerUiState.Selected(
                media = SelectedMediaInfo(
                    uriString = "content://media/picker/0/com.android.providers.media.photopicker/media/1",
                    displayName = "IMG_20261219.jpg",
                    mimeType = "image/jpeg",
                    sizeBytes = 2_450_120L,
                    kind = MediaKind.IMAGE,
                    capability = CleaningCapability.SUPPORTED_IMAGE_EXIF,
                    capabilityNote = "JPEG image: ready for EXIF/XMP/IPTC inspection and metadata-stripped copy export."
                )
            ),
            onPickMediaClick = { },
            onClearClick = { }
        )
    }
}

@Preview(
    showBackground = true
)
@Composable
fun MediaCleanerErrorPreview() {
    PrivKitTheme {
        MediaCleanerScreen(
            uiState = MediaCleanerUiState.Error(
                message = "Permission to read this file is no longer available."
            ),
            onPickMediaClick = { },
            onClearClick = { }
        )
    }
}