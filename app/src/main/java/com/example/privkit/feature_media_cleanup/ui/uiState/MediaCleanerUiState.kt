package com.example.privkit.feature_media_cleanup.ui.uiState

import com.example.privkit.feature_media_cleanup.media.SelectedMediaInfo
import com.example.privkit.feature_media_cleanup.media.metadata.MetaDataInspectionResult

sealed interface InspectionState {
    data object Inspecting: InspectionState
    data class Inspected(val result: MetaDataInspectionResult): InspectionState
    data class NotSupported(val reason: String): InspectionState
    data class Failed(val message: String): InspectionState
}

sealed interface MediaCleanerUiState {
    data object Idle: MediaCleanerUiState
    data object Loading: MediaCleanerUiState
    data class Selected(
        val media: SelectedMediaInfo,
        val inspection: InspectionState = InspectionState.Inspecting
    ): MediaCleanerUiState
    data class Error(
        val message: String,
        val previousMedia: SelectedMediaInfo? = null,
        val previousInspection: InspectionState? = null
    ): MediaCleanerUiState
}