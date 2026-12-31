package dev.bitinstaller.app.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.bitinstaller.app.R
import dev.bitinstaller.app.save.BitLifeSaveSummary

internal val SaveEditorHorizontalPadding = 24.dp
private val SaveEditorMaxWidth = 720.dp

@OptIn(ExperimentalTextApi::class)
private fun lexend(weight: FontWeight) =
    Font(
        resId = R.font.lexend,
        weight = weight,
        variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
    )

private val LexendHeadings =
    FontFamily(
        lexend(FontWeight.Normal),
        lexend(FontWeight.Medium),
        lexend(FontWeight.SemiBold),
        lexend(FontWeight.Bold),
    )

@Composable
internal fun SaveEditorFullscreenFrame(
    selectedTarget: SaveTargetUiState?,
    selectedSave: BitLifeSaveSummary?,
    successPopup: SaveSuccessPopup?,
    onDismissPopup: (SaveSuccessPopup) -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val typography = MaterialTheme.typography
    val editorTypography =
        remember(typography) {
            typography.copy(
                titleLarge = typography.titleLarge.copy(fontFamily = LexendHeadings, fontWeight = FontWeight.SemiBold),
                titleMedium = typography.titleMedium.copy(fontFamily = LexendHeadings, fontWeight = FontWeight.Medium),
                titleSmall = typography.titleSmall.copy(fontFamily = LexendHeadings),
            )
        }
    MaterialTheme(typography = editorTypography) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
            Box {
                Column(
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .safeDrawingPadding()
                            .widthIn(max = SaveEditorMaxWidth)
                            .fillMaxWidth()
                            .fillMaxHeight(),
                ) {
                    SaveEditorHeaderSection(selectedTarget, selectedSave)
                    HorizontalDivider(modifier = Modifier.padding(horizontal = SaveEditorHorizontalPadding))
                    content()
                }
                SaveEditorSuccessPopup(
                    popup = successPopup,
                    onDismiss = onDismissPopup,
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun SaveEditorHeaderSection(
    selectedTarget: SaveTargetUiState?,
    selectedSave: BitLifeSaveSummary?,
) {
    val title =
        when {
            selectedSave != null -> selectedTarget?.name ?: "Save editor"
            selectedTarget != null -> "Save slots"
            else -> "Save editor"
        }
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = SaveEditorHorizontalPadding, vertical = 12.dp),
    ) {
        if (selectedTarget != null && selectedSave == null) {
            SaveAppGlyph(icon = selectedTarget.icon, size = 36.dp)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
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
