package com.example.privkit.feature_media_cleanup.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.privkit.feature_media_cleanup.media.CleaningCapability
import com.example.privkit.feature_media_cleanup.media.MediaKind
import com.example.privkit.feature_media_cleanup.media.SelectedMediaInfo
import com.example.privkit.feature_media_cleanup.platform.ImageMetaDataInspector
import com.example.privkit.feature_media_cleanup.platform.MediaReader
import com.example.privkit.feature_media_cleanup.ui.uiState.InspectionState
import com.example.privkit.feature_media_cleanup.ui.uiState.MediaCleanerUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MediaCleanerViewModel @Inject constructor(
    private val mediaReader: MediaReader,
    private val imageMetaDataInspector: ImageMetaDataInspector
) : ViewModel() {
    private val _uiState = MutableStateFlow<MediaCleanerUiState>(MediaCleanerUiState.Idle)
    val uiState: StateFlow<MediaCleanerUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun onMediaPicked(uriString: String?) {
        if (uriString == null) {
            return
        }

        val previousMedia = currentMedia()
        val previousInspection = currentInspection()
        loadJob?.cancel()
        _uiState.value = MediaCleanerUiState.Loading

        loadJob = viewModelScope.launch {
            mediaReader.readMediaInfo(uriString)
                .onSuccess { info ->
                    when {
                        info.capability == CleaningCapability.SUPPORTED_IMAGE_EXIF ||
                                info.capability == CleaningCapability.PARTIAL_OR_INSPECT_ONLY -> {
                            _uiState.value = MediaCleanerUiState.Selected(
                                media = info,
                                inspection = InspectionState.Inspecting
                            )
                            imageMetaDataInspector.inspect(
                                info.uriString,
                                info.capability
                            )
                                .onSuccess { result ->
                                    _uiState.value = MediaCleanerUiState.Selected(
                                        media = info,
                                        inspection = InspectionState.Inspected(result)
                                    )
                                }
                                .onFailure { error ->
                                    _uiState.value = MediaCleanerUiState.Selected(
                                        media = info,
                                        inspection = InspectionState.Failed(
                                            error.message ?: "Could not inspect metadata."
                                        )
                                    )
                                }
                        }
                        info.kind == MediaKind.VIDEO -> {
                            _uiState.value = MediaCleanerUiState.Selected(
                                media = info,
                                inspection = InspectionState.NotSupported(
                                    "Video metadata inspection arrives later."
                                )
                            )
                        }
                        else -> {
                            _uiState.value = MediaCleanerUiState.Selected(
                                media = info,
                                inspection = InspectionState.NotSupported(
                                    "This format is not supported for metadata inspection."
                                )
                            )
                        }
                    }
                }
                .onFailure { error ->
                    _uiState.value = MediaCleanerUiState.Error(
                        message = error.message ?: "Could not read selected file.",
                        previousMedia = previousMedia,
                        previousInspection = previousInspection
                    )
                }
        }
    }

    fun onClearSelection() {
        loadJob?.cancel()
        _uiState.value = MediaCleanerUiState.Idle
    }

    private fun currentMedia(): SelectedMediaInfo? = when (val state = _uiState.value) {
        is MediaCleanerUiState.Selected -> state.media
        is MediaCleanerUiState.Error -> state.previousMedia
        MediaCleanerUiState.Idle, MediaCleanerUiState.Loading -> null
    }

    private fun currentInspection(): InspectionState? = when (val state = _uiState.value) {
        is MediaCleanerUiState.Selected -> state.inspection
        is MediaCleanerUiState.Error -> state.previousInspection
        MediaCleanerUiState.Idle, MediaCleanerUiState.Loading -> null
    }
}