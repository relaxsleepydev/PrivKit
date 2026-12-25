package com.example.privkit.feature_media_cleanup.ui.screens.MetaDataInspector

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.privkit.feature_media_cleanup.ui.components.metadata.InspectedCard
import com.example.privkit.feature_media_cleanup.ui.components.metadata.InspectingCard
import com.example.privkit.feature_media_cleanup.ui.components.metadata.InspectionFailedCard
import com.example.privkit.feature_media_cleanup.ui.components.metadata.NotSupportedCard
import com.example.privkit.feature_media_cleanup.ui.uiState.InspectionState

@Composable
fun MetaDataInspectorCard(
    inspection: InspectionState,
    modifier: Modifier = Modifier
) {
    when(inspection) {
        is InspectionState.Inspecting -> InspectingCard(
            modifier = modifier
        )
        is InspectionState.Inspected -> InspectedCard(
            result = inspection.result,
            modifier = modifier
        )
        is  InspectionState.NotSupported -> NotSupportedCard(
            reason = inspection.reason,
            modifier = modifier
        )
        is InspectionState.Failed -> InspectionFailedCard(
            message = inspection.message,
            modifier = modifier
        )
    }
}