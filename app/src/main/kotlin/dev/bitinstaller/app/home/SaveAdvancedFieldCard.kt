package dev.bitinstaller.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.bitinstaller.app.save.SaveEditableField

@Composable
internal fun SaveAdvancedFieldCard(
    field: SaveEditableField,
    draftValue: String,
    metadata: FieldMetadata,
    onDraftChange: (SaveEditableField, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val breadcrumb = field.formatBreadcrumb()
    val risk = metadata.uiRisk
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth().padding(top = 8.dp),
    ) {
        Text(
            text = if (breadcrumb.isBlank()) metadata.uiCategory.label else breadcrumb,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        SaveEditorField(field = field, value = draftValue, onValueChange = { onDraftChange(field, it) })
        metadata.explanation?.let { explanation ->
            Text(
                text = explanation.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (risk != SaveFieldUiRisk.SAFE) {
            Text(
                text = "${risk.label}: ${risk.noticeText()}",
                style = MaterialTheme.typography.bodySmall,
                color = if (risk == SaveFieldUiRisk.DANGER) MaterialTheme.colorScheme.error else risk.color(),
            )
        }
        HorizontalDivider(modifier = Modifier.padding(top = 4.dp), color = MaterialTheme.colorScheme.outlineVariant)
    }
}

private fun SaveFieldUiRisk.noticeText(): String =
    when (this) {
        SaveFieldUiRisk.DANGER -> "Editing this field can break cloud sync or corrupt your save."
        SaveFieldUiRisk.MEDIUM -> "Invalid values may cause unexpected behavior."
        SaveFieldUiRisk.SAFE -> ""
    }

private fun SaveEditableField.formatBreadcrumb(): String =
    path
        .split(" / ")
        .filterNot { segment ->
            segment.equals("items", ignoreCase = true) || segment.equals(label, ignoreCase = true)
        }.joinToString(" / ")
