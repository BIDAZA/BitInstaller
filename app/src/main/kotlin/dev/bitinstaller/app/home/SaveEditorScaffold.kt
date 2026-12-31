package dev.bitinstaller.app.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.bitinstaller.app.save.BitLifeSaveSummary

private const val SAVE_EDITOR_SCREEN_BACKGROUND_ARGB = 0xFF070707
private const val SAVE_EDITOR_SCREEN_BACKGROUND_ALPHA = 0.60f
private const val SAVE_EDITOR_DIVIDER_ARGB = 0x14FFFFFF

internal data class SaveEditorFrameConfig(
    val selectedTarget: SaveTargetUiState?,
    val selectedSave: BitLifeSaveSummary?,
    val successPopup: SaveSuccessPopup?,
)

internal val SaveEditorHorizontalPadding = 24.dp

@Composable
internal fun SaveEditorFullscreenFrame(
    config: SaveEditorFrameConfig,
    onDismissPopup: (SaveSuccessPopup) -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    Color(SAVE_EDITOR_SCREEN_BACKGROUND_ARGB).copy(
                        alpha = SAVE_EDITOR_SCREEN_BACKGROUND_ALPHA,
                    ),
                ),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .safeDrawingPadding(),
        ) {
            SaveEditorHeaderSection(
                selectedTarget = config.selectedTarget,
                selectedSave = config.selectedSave,
            )
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = SaveEditorHorizontalPadding),
                color = Color(SAVE_EDITOR_DIVIDER_ARGB),
            )
            content()
        }
        SaveEditorSuccessPopup(
            popup = config.successPopup,
            onDismiss = onDismissPopup,
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 8.dp),
        )
    }
}

@Composable
private fun SaveEditorHeaderSection(
    selectedTarget: SaveTargetUiState?,
    selectedSave: BitLifeSaveSummary?,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = SaveEditorHorizontalPadding, vertical = 12.dp),
    ) {
        if (selectedTarget != null && selectedSave == null) {
            SaveAppGlyph(icon = selectedTarget.icon, name = selectedTarget.name, size = 36.dp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text =
                    when {
                        selectedSave != null -> selectedTarget?.name ?: "Save editor"
                        selectedTarget != null -> "Save slots"
                        else -> "Save editor"
                    },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = if (selectedSave == null) Modifier.semantics { heading() } else Modifier,
            )
            if (selectedTarget != null && selectedSave == null) {
                Text(
                    text = selectedTarget.name,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
