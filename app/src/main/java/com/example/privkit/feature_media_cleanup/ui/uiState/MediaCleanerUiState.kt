package com.example.privkit.feature_media_cleanup.ui.uiState

import com.example.privkit.feature_media_cleanup.media.SelectedMediaInfo

sealed interface MediaCleanerUiState {
    data object Idle: MediaCleanerUiState
    data object Loading: MediaCleanerUiState
    data class Selected(val media: SelectedMediaInfo): MediaCleanerUiState
    data class Error(
        val message: String,
        val previousMedia: SelectedMediaInfo? = null
    ): MediaCleanerUiState
}