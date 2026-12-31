package dev.bitinstaller.app.home

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.bitinstaller.app.save.BitLifeSaveSummary
import dev.bitinstaller.app.save.SaveEditableField
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
internal fun SaveAdvancedSearch(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text("Search fields") },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        },
        trailingIcon = value.clearSearchIcon { onValueChange("") },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )
}

private fun String.clearSearchIcon(onClear: () -> Unit): (@Composable () -> Unit)? =
    if (isNotEmpty()) {
        {
            IconButton(onClick = onClear) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear search",
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    } else {
        null
    }

private const val ADVANCED_DEBOUNCE_MS = 120L

@Composable
internal fun rememberSearchMetadata(save: BitLifeSaveSummary): Map<String, FieldMetadata>? =
    key(save.path, save.advancedFieldsParsed, save.advancedFields) {
        produceState<Map<String, FieldMetadata>?>(initialValue = null) {
            if (save.advancedFieldsParsed) {
                value =
                    withContext(Dispatchers.Default) {
                        save.advancedFields.associate { it.id to it.computeMetadata() }
                    }
            }
        }.value
    }

@Composable
internal fun rememberSearchResults(
    query: String,
    save: BitLifeSaveSummary,
    metadata: Map<String, FieldMetadata>,
): List<SaveEditableField>? =
    key(query, save, metadata) {
        produceState<List<SaveEditableField>?>(initialValue = null) {
            if (query.isNotBlank()) {
                delay(ADVANCED_DEBOUNCE_MS)
                value =
                    withContext(Dispatchers.Default) {
                        save.editableFields().searchSaveFields(query, metadata)
                    }
            }
        }.value
    }

internal fun LazyListScope.searchResultItems(
    results: List<SaveEditableField>,
    metadataMap: Map<String, FieldMetadata>,
    draftValues: SnapshotStateMap<String, String>,
    onDraftChange: (SaveEditableField, String) -> Unit,
) {
    val resultLabel =
        when (results.size) {
            0 -> "No matching fields"
            1 -> "1 result"
            else -> "${results.size} results"
        }
    item(contentType = "search-count") {
        Text(
            text = resultLabel,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
    }
    items(
        items = results,
        key = { field: SaveEditableField -> field.id },
        contentType = { field: SaveEditableField -> field.valueKind },
    ) { field: SaveEditableField ->
        SaveAdvancedFieldCard(
            field = field,
            draftValue = draftValues.valueFor(field),
            metadata = metadataMap[field.id] ?: field.computeMetadata(),
            onDraftChange = onDraftChange,
        )
    }
}
