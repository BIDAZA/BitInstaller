package dev.bitinstaller.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.bitinstaller.app.save.BitLifeSaveSummary
import dev.bitinstaller.app.save.SaveAttributeSummary
import dev.bitinstaller.app.save.SaveEditableField
import java.util.Locale

private const val BYTES_PER_KIB = 1024f
private const val BYTES_PER_MIB = BYTES_PER_KIB * BYTES_PER_KIB
private const val MAX_ATTRIBUTE_PREVIEW_COUNT = 8
private const val SAVE_DETAIL_LABEL_ALPHA = 0.4f

@Composable
internal fun SaveFileMetaLine(save: BitLifeSaveSummary) {
    Text(
        text =
            listOfNotNull(
                save.slotName,
                save.age?.let { "Age $it" },
                save.gender,
                formatBytes(save.sizeBytes),
            ).joinToString(" · "),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
internal fun SaveFactRows(
    save: BitLifeSaveSummary,
    draftValues: SnapshotStateMap<String, String>,
    onFieldChange: (SaveEditableField, String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        save.bankBalanceField?.let { field ->
            SaveEditorField(
                field = field,
                value = draftValues.valueFor(field),
                onValueChange = { onFieldChange(field, it) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        save.facts.forEach { fact ->
            if (fact.field != null) {
                SaveEditorField(
                    field = fact.field,
                    value = draftValues.valueFor(fact.field),
                    onValueChange = { onFieldChange(fact.field, it) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun SaveAttributeRows(
    attributes: List<SaveAttributeSummary>,
    draftValues: SnapshotStateMap<String, String>,
    onFieldChange: (SaveEditableField, String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        attributes.take(MAX_ATTRIBUTE_PREVIEW_COUNT).forEach { attribute ->
            SaveAttributeMeterRow(attribute = attribute, draftValues = draftValues, onFieldChange = onFieldChange)
        }
        if (attributes.size > MAX_ATTRIBUTE_PREVIEW_COUNT) {
            Text(
                text = "+${attributes.size - MAX_ATTRIBUTE_PREVIEW_COUNT} more attributes in Advanced Editor",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = SAVE_DETAIL_LABEL_ALPHA),
            )
        }
    }
}

private fun formatBytes(sizeBytes: Int): String =
    when {
        sizeBytes <= 0 -> "unknown size"
        sizeBytes >= BYTES_PER_MIB -> String.format(Locale.US, "%.1f MB", sizeBytes / BYTES_PER_MIB)
        else -> String.format(Locale.US, "%.0f KB", sizeBytes / BYTES_PER_KIB)
    }
