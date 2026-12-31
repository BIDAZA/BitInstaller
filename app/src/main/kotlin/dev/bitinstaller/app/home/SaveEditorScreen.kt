package dev.bitinstaller.app.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import dev.bitinstaller.app.save.BitLifeSaveSummary

private val SaveGameIconShape = RoundedCornerShape(12.dp)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SaveEditorTargetList(
    targets: List<SaveTargetUiState>,
    onTargetClick: (SaveTargetUiState) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        contentPadding = PaddingValues(vertical = 8.dp),
        modifier = modifier.fillMaxWidth(),
    ) {
        if (targets.isEmpty()) {
            item(contentType = "empty") {
                Text(
                    text = "No supported games found on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = SaveEditorHorizontalPadding, vertical = 16.dp),
                )
            }
        }
        items(targets, key = { it.packageName }, contentType = { "target" }) { target ->
            SaveTargetRow(
                target = target,
                onClick = { onTargetClick(target) },
                modifier = Modifier.animateItem(placementSpec = BitInstallerAnimations.listPlacementSpec()),
            )
            if (target.packageName != targets.last().packageName) {
                HorizontalDivider(modifier = Modifier.padding(horizontal = SaveEditorHorizontalPadding))
            }
        }
    }
}

@Composable
private fun SaveTargetRow(
    target: SaveTargetUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ListItem(
        headlineContent = {
            Text(text = target.name, style = MaterialTheme.typography.titleMedium)
        },
        supportingContent = {
            val details =
                listOfNotNull(target.statusLabel, target.versionLabel.takeIf { it.isNotBlank() }?.let { "v$it" })
                    .joinToString(" · ")
            Text(text = details, color = MaterialTheme.colorScheme.onSurfaceVariant)
        },
        leadingContent = { SaveAppGlyph(icon = target.icon, size = 44.dp) },
        trailingContent =
            if (target.actionEnabled) {
                { Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null) }
            } else {
                null
            },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier =
            modifier
                .clickable(
                    enabled = target.actionEnabled,
                    role = Role.Button,
                    onClickLabel = "Open saves for ${target.name}",
                    onClick = onClick,
                ).padding(horizontal = 8.dp),
    )
}

internal data class SaveTargetCardActions(
    val onTargetClick: (SaveTargetUiState) -> Unit,
    val onSaveOpen: (BitLifeSaveSummary) -> Unit,
)

@Composable
internal fun SaveTargetDetail(
    target: SaveTargetUiState,
    actions: SaveTargetCardActions,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    transitionState: SaveSlotSharedTransitionState = SaveSlotSharedTransitionState(),
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize().padding(horizontal = SaveEditorHorizontalPadding, vertical = 12.dp),
    ) {
        if (target.isLoading) {
            SaveScanProgressView(progress = target.scanProgress)
        }
        target.scanError?.let { SaveSlotStatus(text = it, isError = true) }
        val saves = target.saves
        if (saves != null) {
            SaveFileList(
                target = target,
                saves = saves,
                onSaveOpen = actions.onSaveOpen,
                modifier = Modifier.weight(1f),
                transitionState = transitionState,
            )
        } else {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                if (!target.isLoading && target.scanError == null) {
                    Text(
                        text = target.statusLabel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        SaveTargetActions(
            target = target,
            onScan = { actions.onTargetClick(target) },
            onBack = onBackClick,
        )
    }
}

@Composable
private fun SaveTargetActions(
    target: SaveTargetUiState,
    onScan: () -> Unit,
    onBack: () -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        TextButton(onClick = onBack) { Text("Games") }
        OutlinedButton(enabled = target.actionEnabled, onClick = onScan) {
            Text(
                when {
                    target.isLoading -> "Scanning…"
                    target.scanError != null -> "Try again"
                    target.saves != null -> "Rescan"
                    else -> "Scan saves"
                },
            )
        }
    }
}

@Composable
internal fun SaveAppGlyph(
    icon: TargetIcon,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    val logoResId = icon.logoResId
    val drawable = icon.drawable
    when {
        logoResId != null -> {
            Image(
                painter = painterResource(id = logoResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier.size(size).clip(SaveGameIconShape),
            )
        }

        drawable != null -> {
            Image(
                painter = rememberDrawablePainter(drawable),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = modifier.size(size).clip(SaveGameIconShape),
            )
        }

        else -> {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    modifier
                        .size(size)
                        .background(MaterialTheme.colorScheme.surfaceVariant, SaveGameIconShape)
                        .clearAndSetSemantics {},
            ) {
                Text(
                    text = icon.monogram,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
