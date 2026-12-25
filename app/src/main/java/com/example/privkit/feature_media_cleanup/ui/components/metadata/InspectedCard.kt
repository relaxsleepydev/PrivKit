package com.example.privkit.feature_media_cleanup.ui.components.metadata

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.privkit.feature_media_cleanup.media.metadata.MetaDataFinding
import com.example.privkit.feature_media_cleanup.media.metadata.MetaDataInspectionResult

@Composable
fun InspectedCard(
    result: MetaDataInspectionResult,
    modifier: Modifier = Modifier
) {
    val hasSensitive = result.hasSensitiveMetaData
    val statusColor = if(hasSensitive) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.primary
    }
    val statusIcon = if (hasSensitive) {
        Icons.Outlined.WarningAmber
    } else {
        Icons.Outlined.CheckCircleOutline
    }
    val statusTitle = if (hasSensitive) {
        "Sensitive Metadata Found (${result.sensitiveFindings.size})"
    } else {
        "No Sensitive Metadata Found"
    }

    Card(
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = statusColor
                )
                Text(
                    text = statusTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = statusColor
                )
            }
            if(result.sensitiveFindings.isNotEmpty()) {
                HorizontalDivider()
                FindingSelection(
                    title = "Sensitive Details",
                    findings = result.sensitiveFindings
                )
            }
            if(result.technicalFindings.isNotEmpty()) {
                HorizontalDivider()
                FindingSelection(
                    title = "Technical Details",
                    findings = result.technicalFindings
                )
            }

            if(result.caveatNote != null) {
                HorizontalDivider()
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = modifier.size(18.dp)
                    )
                    Text(
                        text = result.caveatNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun FindingSelection(
    title: String,
    findings: List<MetaDataFinding>
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        findings.forEach { (_, label, value, _) ->
            FindingRow(
                label = label,
                value = value
            )
        }
    }
}

@Composable
private fun FindingRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}