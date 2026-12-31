package dev.bitinstaller.app.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.bitinstaller.app.save.BitLifeSaveSummary
import dev.bitinstaller.app.save.SaveEditableField

internal fun SnapshotStateMap<String, String>.valueFor(field: SaveEditableField): String = this[field.id] ?: field.value

private const val SECTION_HEADER_ALPHA = 0.08f
private const val SECTION_HEADER_PRIMARY_ALPHA = 0.12f
private const val PRIMARY_DIVIDER_ALPHA = 0.15f
private val AccordionSectionShape = RoundedCornerShape(10.dp)

internal data class SaveSlotTabBodyState(
    val save: BitLifeSaveSummary,
    val draftValues: SnapshotStateMap<String, String>,
    val advancedLoadFailed: Boolean,
)

@Immutable
internal data class SaveSlotTabBodyActions(
    val onDraftChange: (SaveEditableField, String) -> Unit,
)

internal data class SectionHeaderContent(
    val title: String,
    val fieldCount: Int?,
    val isPrimary: Boolean = false,
)

@Composable
internal fun AccordionSectionHeader(
    content: SectionHeaderContent,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val bgAlpha = if (content.isPrimary) SECTION_HEADER_PRIMARY_ALPHA else SECTION_HEADER_ALPHA
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = bgAlpha), shape = AccordionSectionShape)
                .heightIn(min = 48.dp)
                .semantics {
                    heading()
                    stateDescription = if (expanded) "Expanded" else "Collapsed"
                }.clickable(
                    onClickLabel = if (expanded) "Collapse section" else "Expand section",
                    role = Role.Button,
                    onClick = onClick,
                ).padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Text(
            text = content.title,
            style =
                if (content.isPrimary) {
                    MaterialTheme.typography.titleSmall
                } else {
                    MaterialTheme.typography.labelMedium
                },
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = if (content.isPrimary) FontWeight.Black else FontWeight.Bold,
            modifier = Modifier.weight(1f),
        )
        if (content.fieldCount != null) {
            Text(
                text = content.fieldCount.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Bold,
            )
        }
        Icon(
            imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
internal fun PrimarySectionDivider() {
    androidx.compose.material3.HorizontalDivider(
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = PRIMARY_DIVIDER_ALPHA),
        thickness = 0.5.dp,
        modifier = Modifier.padding(vertical = 4.dp),
    )
}

@Composable
internal fun SaveStatsTabContent(
    state: SaveSlotTabBodyState,
    actions: SaveSlotTabBodyActions,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SaveFactRows(save = state.save, draftValues = state.draftValues, onFieldChange = actions.onDraftChange)
        SaveAttributeRows(
            attributes = state.save.attributes,
            draftValues = state.draftValues,
            onFieldChange = actions.onDraftChange,
        )
    }
}

internal fun toggleSection(
    expanded: Set<String>,
    id: String,
): Set<String> = if (id in expanded) expanded - id else expanded + id

private const val AVATAR_SIZE = 36
private const val AVATAR_ALPHA = 0.10f
private const val AVATAR_TEXT_ALPHA = 0.70f
private val AvatarShape = RoundedCornerShape(20.dp)

@Composable
internal fun NotionAvatar(
    initials: String,
    modifier: Modifier = Modifier,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            modifier
                .size(AVATAR_SIZE.dp)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = AVATAR_ALPHA), shape = AvatarShape),
    ) {
        Text(
            text = initials.take(2).uppercase(),
            style = MaterialTheme.typography.labelMedium.copy(fontFamily = FontFamily.Monospace),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = AVATAR_TEXT_ALPHA),
            fontWeight = FontWeight.Bold,
        )
    }
}
