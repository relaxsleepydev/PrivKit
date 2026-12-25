package com.example.privkit.feature_media_cleanup.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.privkit.feature_media_cleanup.ui.components.ActionButtonsRow
import com.example.privkit.feature_media_cleanup.ui.components.ErrorBannerCard
import com.example.privkit.feature_media_cleanup.ui.components.MediaCleanerTopBar
import com.example.privkit.feature_media_cleanup.ui.components.PickMediaButton
import com.example.privkit.feature_media_cleanup.ui.components.PrivacyGuaranteeCard
import com.example.privkit.feature_media_cleanup.ui.components.SelectedMediaCard
import com.example.privkit.feature_media_cleanup.ui.screens.MetaDataInspector.MetaDataInspectorCard
import com.example.privkit.feature_media_cleanup.ui.uiState.MediaCleanerUiState

@Composable
fun MediaCleanerScreen(
    uiState: MediaCleanerUiState,
    onPickMediaClick: () -> Unit,
    onClearClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0),
        topBar = {
            MediaCleanerTopBar()
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PrivacyGuaranteeCard()

            when(uiState) {
                is MediaCleanerUiState.Idle -> {
                    PickMediaButton(
                        label = "Select Photo or Video",
                        onClick = onPickMediaClick
                    )
                }

                is MediaCleanerUiState.Loading -> {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator()

                            Text(
                                text = "Reading selected file details...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                is MediaCleanerUiState.Selected -> {
                    SelectedMediaCard(media = uiState.media)
                    MetaDataInspectorCard(inspection = uiState.inspection)
                    ActionButtonsRow(
                        onClearClick = onClearClick,
                        onPickedMediaClick = onPickMediaClick
                    )
                }

                is MediaCleanerUiState.Error -> {
                    ErrorBannerCard(message = uiState.message)
                    val previous = uiState.previousMedia
                    if(previous != null) {
                        SelectedMediaCard(media = previous)
                        uiState.previousInspection?.let { previousInspection ->
                            MetaDataInspectorCard(inspection = previousInspection)
                        }
                        ActionButtonsRow(
                            onPickedMediaClick = onPickMediaClick,
                            onClearClick = onClearClick
                        )
                    } else {
                        PickMediaButton(
                            label = "Select Photo or Video",
                            onClick = onPickMediaClick
                        )
                    }
                }
            }
        }
    }
}