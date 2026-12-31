package dev.bitinstaller.app.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.bitinstaller.app.save.SaveEditableField

private const val EXPANDABLE_CARD_ALPHA = 0.06f
private const val EXPANDABLE_CARD_EXPANDED_ALPHA = 0.08f
private val ExpandableCardShape = RoundedCornerShape(12.dp)

internal data class ExpandableCardContent(
    val title: String,
    val subtitle: String,
    val leadingContent: @Composable (RowScope.() -> Unit)? = null,
)

@Composable
internal fun NotionExpandableCard(
    content: ExpandableCardContent,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    expandedContent: @Composable ColumnScope.() -> Unit,
) {
    val cardAlpha = if (isExpanded) EXPANDABLE_CARD_EXPANDED_ALPHA else EXPANDABLE_CARD_ALPHA
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    MaterialTheme.colorScheme.onSurface.copy(alpha = cardAlpha),
                    shape = ExpandableCardShape,
                ).padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .semantics { stateDescription = if (isExpanded) "Expanded" else "Collapsed" }
                    .clickable(role = Role.Button, onClick = onToggle),
        ) {
            content.leadingContent?.invoke(this)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = content.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (content.subtitle.isNotEmpty()) {
                    Text(
                        text = content.subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = FontFamily.Monospace),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(
                imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (isExpanded) {
            expandedContent()
        }
    }
}

@Composable
internal fun NotionFilterChips(
    chips: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (chips.isEmpty()) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(vertical = 4.dp),
    ) {
        NotionChip(label = "All", selected = selected == null, onClick = { onSelect(null) })
        for (chip in chips) {
            NotionChip(label = chip, selected = selected == chip, onClick = { onSelect(chip) })
        }
    }
}

@Composable
private fun NotionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        modifier = Modifier.heightIn(min = 48.dp),
    )
}

@Composable
internal fun NotionSubGroupHeader(
    title: String,
    count: Int? = null,
) {
    val display = if (count != null) "$title ($count)" else title
    Text(
        text = display,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
    )
}

@Composable
internal fun NotionEmptyMessage(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(16.dp),
    )
}

internal fun LazyListScope.notionGroupedFieldItems(
    sectionId: String,
    fields: List<SaveEditableField>,
    draftValues: SnapshotStateMap<String, String>,
    onDraftChange: (SaveEditableField, String) -> Unit,
) {
    if (fields.isEmpty()) {
        item(contentType = "empty") { NotionEmptyMessage(text = "No fields found.") }
        return
    }
    val grouped = fields.groupBy { it.group }.toSortedMap()
    grouped.forEach { (groupName, groupFields) ->
        item(contentType = "subgroup-$groupName") {
            NotionSubGroupHeader(title = groupName, count = groupFields.size)
        }
        items(
            items = groupFields,
            key = { field: SaveEditableField -> "$sectionId:${field.id}" },
            contentType = { field: SaveEditableField -> field.valueKind },
        ) { field: SaveEditableField ->
            SaveEditorField(
                field = field,
                value = draftValues.valueFor(field),
                onValueChange = { onDraftChange(field, it) },
            )
        }
    }
}

@Composable
internal fun NotionFieldColumn(
    fields: List<SaveEditableField>,
    draftValues: SnapshotStateMap<String, String>,
    onDraftChange: (SaveEditableField, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        for (field in fields) {
            SaveEditorField(
                field = field,
                value = draftValues.valueFor(field),
                onValueChange = { onDraftChange(field, it) },
            )
        }
    }
}
