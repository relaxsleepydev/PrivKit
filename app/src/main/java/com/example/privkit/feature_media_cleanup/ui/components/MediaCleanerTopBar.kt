package com.example.privkit.feature_media_cleanup.ui.components

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.WindowInsets

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaCleanerTopBar() {
    TopAppBar(
        title = {
            Text(
                text = "PrivKit"
            )
        },
        windowInsets = WindowInsets(0)
    )
}