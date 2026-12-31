package dev.bitinstaller.app.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.bitinstaller.app.save.BitLifeSaveSummary
import dev.bitinstaller.app.save.SaveCharacterSummary
import dev.bitinstaller.app.save.SaveEditableField
import dev.bitinstaller.app.save.SaveEditableValueKind
import java.util.Locale

private data class AccordionSection(
    val id: String,
    val title: String,
    val fieldCount: Int? = null,
    val isPrimary: Boolean = false,
)

private data class AccordionState(
    val expandedSections: Set<String>,
    val onToggle: (String) -> Unit,
)

private data class FieldListContent(
    val fields: List<SaveEditableField>,
    val metadataMap: Map<String, FieldMetadata>,
    val draftValues: SnapshotStateMap<String, String>,
    val onDraftChange: (SaveEditableField, String) -> Unit,
)

private data class ChipState(
    val activeChips: Map<String, String>,
    val onChipSet: (String, String?) -> Unit,
    val expandedPersons: Set<String>,
    val onTogglePerson: (String) -> Unit,
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SaveAccordionEditor(
    state: SaveSlotTabBodyState,
    actions: SaveSlotTabBodyActions,
    modifier: Modifier = Modifier,
) {
    val save = state.save
    val draftValues = state.draftValues
    val onDraftChange = actions.onDraftChange

    var query by rememberSaveable(save.path) { mutableStateOf("") }
    val accordion = rememberAccordionState(save.path)
    val chipState = rememberChipState(save.path)

    val metadata = rememberSearchMetadata(save)
    val searchResults = rememberSearchResults(query, save, metadata.orEmpty())
    val pathSectionContent =
        rememberPathSectionContent(save, draftValues, onDraftChange, metadata.orEmpty())

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 18.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        if (save.errorMessage == null) {
            stickyHeader(key = "search", contentType = "search-bar") {
                Box(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)) {
                    SaveAdvancedSearch(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }

        if (save.errorMessage != null) return@LazyColumn
        if (metadata == null && !state.advancedLoadFailed) {
            item(contentType = "search-loading") {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize().padding(vertical = 40.dp),
                ) {
                    Text(
                        text = "Loading advanced fields…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (query.isBlank()) {
            browseSections(
                state = state,
                actions = actions,
                content =
                    BrowseContent(
                        accordion = accordion,
                        pathSectionContent = pathSectionContent,
                        advancedContent =
                            FieldListContent(
                                fields = save.advancedFields,
                                metadataMap = metadata.orEmpty(),
                                draftValues = draftValues,
                                onDraftChange = onDraftChange,
                            ),
                        chipState = chipState,
                        showAdvanced = metadata != null,
                    ),
            )
        } else if (searchResults != null) {
            searchResultItems(searchResults, metadata.orEmpty(), draftValues, onDraftChange)
        } else {
            item(contentType = "search-pending") { NotionEmptyMessage(text = "Searching…") }
        }
    }
}

@Composable
private fun rememberAccordionState(savePath: String): AccordionState {
    var expandedSections by rememberSaveable(savePath) { mutableStateOf(setOf(SECTION_STATS, SECTION_FAMILY)) }
    return AccordionState(
        expandedSections = expandedSections,
        onToggle = { id -> expandedSections = toggleSection(expandedSections, id) },
    )
}

@Composable
private fun rememberChipState(savePath: String): ChipState {
    var activeChips by remember(savePath) { mutableStateOf<Map<String, String>>(emptyMap()) }
    var expandedPersons by remember(savePath) { mutableStateOf<Set<String>>(emptySet()) }
    return ChipState(
        activeChips = activeChips,
        onChipSet = { sectionId, chipLabel ->
            activeChips = if (chipLabel == null) activeChips - sectionId else activeChips + (sectionId to chipLabel)
        },
        expandedPersons = expandedPersons,
        onTogglePerson = { key ->
            expandedPersons = if (key in expandedPersons) expandedPersons - key else expandedPersons + key
        },
    )
}

@Composable
private fun rememberPathSectionContent(
    save: BitLifeSaveSummary,
    draftValues: SnapshotStateMap<String, String>,
    onDraftChange: (SaveEditableField, String) -> Unit,
    metadata: Map<String, FieldMetadata>,
): Map<String, FieldListContent> =
    remember(save.advancedFields, draftValues, onDraftChange, metadata) {
        ACCORDION_PATH_SECTIONS.associate { def ->
            def.id to
                FieldListContent(
                    fields = save.advancedFields.filterByPathPrefixes(def.prefixes),
                    metadataMap = metadata,
                    draftValues = draftValues,
                    onDraftChange = onDraftChange,
                )
        }
    }

private data class BrowseContent(
    val accordion: AccordionState,
    val pathSectionContent: Map<String, FieldListContent>,
    val advancedContent: FieldListContent,
    val chipState: ChipState,
    val showAdvanced: Boolean,
)

@OptIn(ExperimentalFoundationApi::class)
private fun LazyListScope.browseSections(
    state: SaveSlotTabBodyState,
    actions: SaveSlotTabBodyActions,
    content: BrowseContent,
) {
    accordionSection(
        section = AccordionSection(SECTION_STATS, "Stats", isPrimary = true),
        accordion = content.accordion,
    ) {
        item(contentType = "stats-panel") { SaveStatsTabContent(state = state, actions = actions) }
    }
    accordionSection(
        section = AccordionSection(SECTION_FAMILY, "Family", isPrimary = true),
        accordion = content.accordion,
    ) {
        familyItems(state = state, actions = actions, chipState = content.chipState)
    }
    item(contentType = "primary-divider") { PrimarySectionDivider() }
    val visibleSections =
        ACCORDION_PATH_SECTIONS.filter { def ->
            val sectionContent = content.pathSectionContent[def.id]
            sectionContent != null && sectionContent.fields.isNotEmpty()
        }
    for (def in visibleSections) {
        pathFilterSection(def, content.accordion, content.pathSectionContent[def.id]!!, content.chipState)
    }
    if (!content.showAdvanced) return
    accordionSection(
        section =
            AccordionSection(
                SECTION_ADVANCED,
                "Advanced",
                content.advancedContent.fields.size,
            ),
        accordion = content.accordion,
    ) {
        items(
            items = content.advancedContent.fields,
            key = { field: SaveEditableField -> "advanced:${field.id}" },
            contentType = { field: SaveEditableField -> field.valueKind },
        ) { field: SaveEditableField ->
            SaveAdvancedFieldCard(
                field = field,
                draftValue = content.advancedContent.draftValues.valueFor(field),
                metadata = content.advancedContent.metadataMap[field.id] ?: field.computeMetadata(),
                onDraftChange = content.advancedContent.onDraftChange,
            )
        }
    }
}

private fun LazyListScope.familyItems(
    state: SaveSlotTabBodyState,
    actions: SaveSlotTabBodyActions,
    chipState: ChipState,
) {
    val characters = state.save.characters
    if (characters.isEmpty()) {
        item(contentType = "empty-family") { NotionEmptyMessage(text = "No characters in this save.") }
        return
    }
    characters.forEachIndexed { index, character ->
        val personKey = "${character.role}-$index"
        val isExpanded = personKey in chipState.expandedPersons
        item(key = "person-$personKey", contentType = "person-card") {
            PersonCard(
                character = character,
                isExpanded = isExpanded,
                onToggle = { chipState.onTogglePerson(personKey) },
                draftValues = state.draftValues,
                onDraftChange = actions.onDraftChange,
            )
        }
    }
}

@Composable
private fun PersonCard(
    character: SaveCharacterSummary,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    draftValues: SnapshotStateMap<String, String>,
    onDraftChange: (SaveEditableField, String) -> Unit,
) {
    NotionExpandableCard(
        content =
            ExpandableCardContent(
                title = character.name.ifBlank { character.role },
                subtitle = character.relationshipMeta(),
                leadingContent = { NotionAvatar(initials = character.name.ifBlank { character.role }) },
            ),
        isExpanded = isExpanded,
        onToggle = onToggle,
    ) {
        val identityFields = character.fields.filter { it.group != "Attributes" }
        val attributeFields = character.fields.filter { it.group == "Attributes" }
        if (identityFields.isNotEmpty()) {
            NotionSubGroupHeader(title = "Identity", count = identityFields.size)
            NotionFieldColumn(fields = identityFields, draftValues = draftValues, onDraftChange = onDraftChange)
        }
        if (attributeFields.isNotEmpty()) {
            NotionSubGroupHeader(title = "Attributes", count = attributeFields.size)
            NotionFieldColumn(fields = attributeFields, draftValues = draftValues, onDraftChange = onDraftChange)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
private fun LazyListScope.pathFilterSection(
    def: AccordionSectionDef,
    accordion: AccordionState,
    content: FieldListContent,
    chipState: ChipState,
) {
    val expanded = def.id in accordion.expandedSections
    stickyHeader(key = "section:${def.id}", contentType = "section-${def.id}") {
        AccordionSectionHeader(
            content = SectionHeaderContent(title = def.title, fieldCount = content.fields.size),
            expanded = expanded,
            onClick = { accordion.onToggle(def.id) },
        )
    }
    if (expanded) {
        if (def.chips.isNotEmpty()) {
            item(contentType = "chips-${def.id}") {
                NotionFilterChips(
                    chips = def.chips.map { it.label },
                    selected = chipState.activeChips[def.id],
                    onSelect = { chipLabel -> chipState.onChipSet(def.id, chipLabel) },
                )
            }
        }
        val selectedChip = chipState.activeChips[def.id]
        val filteredFields =
            if (selectedChip != null) {
                val chipDef = def.chips.find { it.label == selectedChip }
                if (chipDef != null) content.fields.filterByPathPrefixes(chipDef.prefixes) else content.fields
            } else {
                content.fields
            }
        val booleanFields = filteredFields.filter { it.valueKind == SaveEditableValueKind.BOOLEAN }
        if (booleanFields.isNotEmpty()) {
            item(contentType = "bulk-${def.id}") {
                NotionBulkActions(
                    booleanCount = booleanFields.size,
                    onAllTrue = { booleanFields.forEach { content.onDraftChange(it, "True") } },
                    onAllFalse = { booleanFields.forEach { content.onDraftChange(it, "False") } },
                    onReset = { filteredFields.forEach { content.onDraftChange(it, it.value) } },
                )
            }
        }
        notionGroupedFieldItems(
            sectionId = def.id,
            fields = filteredFields,
            draftValues = content.draftValues,
            onDraftChange = content.onDraftChange,
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
private fun LazyListScope.accordionSection(
    section: AccordionSection,
    accordion: AccordionState,
    content: LazyListScope.() -> Unit,
) {
    val expanded = section.id in accordion.expandedSections
    stickyHeader(key = "section:${section.id}", contentType = "section-${section.id}") {
        AccordionSectionHeader(
            content =
                SectionHeaderContent(
                    title = section.title,
                    fieldCount = section.fieldCount,
                    isPrimary = section.isPrimary,
                ),
            expanded = expanded,
            onClick = { accordion.onToggle(section.id) },
        )
    }
    if (expanded) {
        content()
    }
}

@Composable
private fun NotionBulkActions(
    booleanCount: Int,
    onAllTrue: () -> Unit,
    onAllFalse: () -> Unit,
    onReset: () -> Unit,
) {
    if (booleanCount == 0) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
        for ((label, onClick) in listOf(
            "Set flags on" to onAllTrue,
            "Set flags off" to onAllFalse,
            "Reset fields" to onReset,
        )) {
            TextButton(
                onClick = onClick,
                shape = BulkActionShape,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier =
                    Modifier
                        .weight(1f)
                        .background(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = BULK_ACTION_ALPHA),
                            shape = BulkActionShape,
                        ),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private val BulkActionShape = RoundedCornerShape(8.dp)
private const val BULK_ACTION_ALPHA = 0.06f

private fun SaveCharacterSummary.relationshipMeta(): String =
    listOfNotNull(
        age?.let { "Age $it" },
        relationship?.let { String.format(Locale.US, "%.0f%%", it) },
        isAlive?.let { alive -> if (alive) "Alive" else "Deceased" },
    ).joinToString(" · ").ifBlank { role }
