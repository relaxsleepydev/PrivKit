package com.example.privkit.feature_media_cleanup.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.privkit.feature_media_cleanup.ui.viewmodel.MediaCleanerViewModel

@Composable
fun MediaCleanerRoute(
    viewModel: MediaCleanerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        viewModel.onMediaPicked(
            uri?.toString()
        )
    }

    MediaCleanerScreen(
        uiState = uiState,
        onPickMediaClick = {
            mediaPickerLauncher.launch(
                PickVisualMediaRequest(
                    ActivityResultContracts.PickVisualMedia.ImageAndVideo
                )
            )
        },
        onClearClick = viewModel::onClearSelection
    )

}