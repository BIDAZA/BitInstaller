package dev.bitinstaller.app.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.bitinstaller.app.save.BitLifeSaveSummary
import dev.bitinstaller.app.save.SaveFieldEdit

private val DraftValuesSaver =
    mapSaver<SnapshotStateMap<String, String>>(
        save = { it.toMap() },
        restore = { saved ->
            mutableStateMapOf<String, String>().apply {
                saved.forEach { (id, value) -> if (value is String) put(id, value) }
            }
        },
    )

internal data class SaveSlotEditorDetailActions(
    val onBackClick: () -> Unit,
    val onSaveChanges: (List<SaveFieldEdit>) -> Unit,
    val onLoadAdvancedFields: () -> Unit,
)

@Composable
internal fun SaveSlotEditorDetail(
    target: SaveTargetUiState,
    save: BitLifeSaveSummary,
    actions: SaveSlotEditorDetailActions,
    modifier: Modifier = Modifier,
    transitionState: SaveSlotSharedTransitionState = SaveSlotSharedTransitionState(),
) {
    var showDiscardPrompt by rememberSaveable(save.path) { mutableStateOf(false) }
    val draftValues = rememberSaveable(save.path, saver = DraftValuesSaver) { mutableStateMapOf() }
    val submittedValues = rememberSaveable(save.path, saver = DraftValuesSaver) { mutableStateMapOf() }
    val editToken = target.editMessageTokens[save.path]
    var acknowledgedToken by rememberSaveable(save.path) { mutableStateOf(editToken) }
    val fieldsById = remember(save) { save.editableFields().associateBy { it.id } }
    val edits by remember(draftValues, fieldsById) {
        derivedStateOf { draftValues.collectSaveEdits(fieldsById) }
    }
    val saving = target.editingSavePath == save.path
    val onBack = {
        if (!saving) {
            if (edits.isNotEmpty() || draftValues.keys.any { it !in fieldsById }) {
                showDiscardPrompt = true
            } else {
                actions.onBackClick()
            }
        }
    }

    LaunchedEffect(editToken) {
        if (editToken != null && editToken != acknowledgedToken) {
            draftValues.removeSavedDrafts(submittedValues)
            submittedValues.clear()
            acknowledgedToken = editToken
        }
    }
    LaunchedEffect(save.path, save.advancedFieldsParsed) {
        if (!save.advancedFieldsParsed && save.errorMessage == null) actions.onLoadAdvancedFields()
    }

    BackHandler(enabled = !showDiscardPrompt, onBack = onBack)
    if (showDiscardPrompt) {
        DiscardPrompt(
            onDismiss = { showDiscardPrompt = false },
            onDiscard = {
                draftValues.clear()
                showDiscardPrompt = false
                actions.onBackClick()
            },
        )
    }

    SaveSlotEditorBody(
        state = SaveSlotTabBodyState(save, draftValues, advancedLoadFailed = target.fieldLoadErrors[save.path] != null),
        target = target,
        controls =
            SaveSlotControls(
                dirtyCount = edits.size,
                onBack = onBack,
                onSave = {
                    if (edits.isNotEmpty()) {
                        submittedValues.clear()
                        submittedValues.putAll(edits.associate { it.field.id to it.rawValue })
                        actions.onSaveChanges(edits)
                    }
                },
            ),
        transitionState = transitionState,
        modifier = modifier,
    )
}

private data class SaveSlotControls(
    val dirtyCount: Int,
    val onBack: () -> Unit,
    val onSave: () -> Unit,
)

@Composable
private fun SaveSlotEditorBody(
    state: SaveSlotTabBodyState,
    target: SaveTargetUiState,
    controls: SaveSlotControls,
    transitionState: SaveSlotSharedTransitionState,
    modifier: Modifier = Modifier,
) {
    val save = state.save
    val draftValues = state.draftValues
    val saving = target.editingSavePath == save.path
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier.fillMaxSize().padding(horizontal = SaveEditorHorizontalPadding, vertical = 8.dp),
    ) {
        SaveSlotEditorHeader(save, transitionState)
        SaveAccordionEditor(
            state = state,
            actions =
                SaveSlotTabBodyActions(
                    onDraftChange = { field, value ->
                        if (!saving && value == field.value) {
                            draftValues.remove(field.id)
                        } else {
                            draftValues[field.id] = value
                        }
                    },
                ),
            modifier = Modifier.weight(1f),
        )
        val error = target.editErrors[save.path] ?: save.errorMessage ?: target.fieldLoadErrors[save.path]
        if (!saving && error != null) SaveSlotStatus(text = error, isError = true)
        SaveDetailActions(
            saving = saving,
            dirtyCount = controls.dirtyCount,
            onSave = controls.onSave,
            onBack = controls.onBack,
        )
    }
}

@Composable
private fun DiscardPrompt(
    onDismiss: () -> Unit,
    onDiscard: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Discard changes?") },
        text = { Text("Your edits to this save will be lost.") },
        confirmButton = { TextButton(onClick = onDiscard) { Text("Discard") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Keep editing") } },
    )
}

@Composable
private fun SaveSlotEditorHeader(
    save: BitLifeSaveSummary,
    transitionState: SaveSlotSharedTransitionState,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier =
            Modifier
                .fillMaxWidth()
                .saveSlotSharedBounds(save = save, transitionState = transitionState)
                .padding(vertical = 4.dp),
    ) {
        Text(
            text = save.heroName,
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.semantics { heading() },
        )
        SaveFileMetaLine(save = save)
    }
}

@Composable
private fun SaveDetailActions(
    saving: Boolean,
    dirtyCount: Int,
    onSave: () -> Unit,
    onBack: () -> Unit,
) {
    if (saving || dirtyCount > 0) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            TextButton(enabled = !saving, onClick = onBack, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Discard")
            }
            Button(
                enabled = !saving,
                onClick = onSave,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
            ) {
                Text(
                    when {
                        saving -> "Saving…"
                        dirtyCount == 1 -> "Save 1 change"
                        else -> "Save $dirtyCount changes"
                    },
                )
            }
        }
    } else {
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("Back to save slots")
        }
    }
}
