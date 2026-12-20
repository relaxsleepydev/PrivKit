package com.example.privkit.feature_media_cleanup.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.privkit.feature_media_cleanup.media.SelectedMediaInfo
import com.example.privkit.feature_media_cleanup.platform.MediaReader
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
    private val mediaReader: MediaReader
): ViewModel() {
    private val _uiState = MutableStateFlow<MediaCleanerUiState>(MediaCleanerUiState.Idle)
    val uiState: StateFlow<MediaCleanerUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun onMediaPicked(uriString: String?) {
        if(uriString == null)
        {
            return
        }

        val previousMedia = currentMedia()
        loadJob?.cancel()
        _uiState.value = MediaCleanerUiState.Loading

        loadJob = viewModelScope.launch {
            mediaReader.readMediaInfo(uriString)
                .onSuccess { info ->
                    _uiState.value = MediaCleanerUiState.Selected(info)
                }
                .onFailure { error ->
                    _uiState.value = MediaCleanerUiState.Error(
                        message = error.message ?: "Could not read selected file.",
                        previousMedia = previousMedia
                    )
                }
        }
    }

    fun onClearSelection() {
        loadJob?.cancel()
        _uiState.value = MediaCleanerUiState.Idle
    }

    private fun currentMedia(): SelectedMediaInfo? = when(val state = _uiState.value) {
        is MediaCleanerUiState.Selected -> state.media
        is MediaCleanerUiState.Error -> state.previousMedia
        MediaCleanerUiState.Idle, MediaCleanerUiState.Loading -> null
    }
}