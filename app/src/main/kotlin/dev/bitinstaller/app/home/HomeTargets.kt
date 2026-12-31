package dev.bitinstaller.app.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import kotlinx.coroutines.delay

private val TargetCardShape = RoundedCornerShape(24.dp)
private val TargetButtonShape = RoundedCornerShape(16.dp)
private val TargetGlyphShape = RoundedCornerShape(16.dp)
private const val TARGET_CARD_SURFACE_ALPHA = 0.86f
private const val TARGET_CARD_BORDER_ALPHA = 0.55f
private const val TARGET_GLYPH_BORDER_ALPHA = 0.65f
private const val TARGET_SUBTLE_BUTTON_ALPHA = 0.55f
private const val TARGET_PRESSED_SCALE = 0.97f
private const val TARGET_REST_SCALE = 1f
private const val TARGET_DISABLED_ALPHA = 0.45f
private const val TARGET_MONOGRAM_ACCENT_ALPHA = 0.16f
internal const val TARGET_CARD_ENTRANCE_SLIDE_DIVISOR = 4
internal const val TARGET_CARD_ENTRANCE_STAGGER_MS = 35L
private const val STAGGER_ENTRANCE_COMPLETE_DELAY_MS = 500L

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun PatchTargetsSection(
    targets: List<PatchTargetUiState>,
    onPatchClick: (PatchTargetUiState) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
) {
    var entrancePlayed by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(targets.size * TARGET_CARD_ENTRANCE_STAGGER_MS + STAGGER_ENTRANCE_COMPLETE_DELAY_MS)
        entrancePlayed = true
    }
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 96.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        item(contentType = "header") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Games",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    text = "Pick an installed app to inspect or update its MonetizationVars patch.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        itemsIndexed(
            targets,
            key = { _, target -> target.packageName },
            contentType = { _, _ -> "patch-target" },
        ) { index, target ->
            if (entrancePlayed) {
                PatchTargetCard(target, onPatchClick, sharedTransitionScope, animatedVisibilityScope)
            } else {
                TargetCardEntrance(index, target, onPatchClick, sharedTransitionScope, animatedVisibilityScope)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun TargetCardEntrance(
    index: Int,
    target: PatchTargetUiState,
    onPatchClick: (PatchTargetUiState) -> Unit,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * TARGET_CARD_ENTRANCE_STAGGER_MS)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter =
            fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
                slideInVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()) {
                    it / TARGET_CARD_ENTRANCE_SLIDE_DIVISOR
                },
    ) {
        PatchTargetCard(target, onPatchClick, sharedTransitionScope, animatedVisibilityScope)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun PatchTargetCard(
    target: PatchTargetUiState,
    onPatchClick: (PatchTargetUiState) -> Unit,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
) {
    val accent = targetAccentColor(target.patchState.supportState)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && target.patchState.actionEnabled) TARGET_PRESSED_SCALE else TARGET_REST_SCALE,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "target_card_scale",
    )
    val textWeight by animateExpressiveFontWeight(
        isActive = isPressed && target.patchState.actionEnabled,
        restWeight = FontWeight.SemiBold.weight,
        activeWeight = FontWeight.Black.weight,
    )
    Card(
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = TARGET_CARD_SURFACE_ALPHA),
            ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = TARGET_CARD_BORDER_ALPHA)),
        shape = TargetCardShape,
        modifier =
            Modifier
                .fillMaxWidth()
                .patchTargetSharedBounds(
                    target = target,
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                ).graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                },
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth(),
            ) {
                AppGlyph(icon = target.icon, name = target.name, accent = accent)
                TargetTextBlock(target = target, titleWeight = textWeight)
            }

            if (target.isInstalled) {
                TargetActionButton(
                    target = target,
                    interactionSource = interactionSource,
                    textWeight = textWeight,
                    onClick = { onPatchClick(target) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun TargetActionButton(
    target: PatchTargetUiState,
    interactionSource: MutableInteractionSource,
    textWeight: Int,
    onClick: () -> Unit,
) {
    val isSolid = target.patchState.presenceState != PatchPresenceState.PATCHED
    val containerColor =
        when {
            !target.patchState.actionEnabled -> {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = TARGET_SUBTLE_BUTTON_ALPHA)
            }

            isSolid -> {
                MaterialTheme.colorScheme.primary
            }

            else -> {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = TARGET_SUBTLE_BUTTON_ALPHA)
            }
        }
    val contentColor =
        when {
            !target.patchState.actionEnabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = TARGET_DISABLED_ALPHA)
            isSolid -> MaterialTheme.colorScheme.onPrimary
            else -> MaterialTheme.colorScheme.onSurface
        }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .background(color = containerColor, shape = TargetButtonShape)
                .border(
                    width = 1.dp,
                    color =
                        if (isSolid && target.patchState.actionEnabled) {
                            Color.Transparent
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = TARGET_CARD_BORDER_ALPHA)
                        },
                    shape = TargetButtonShape,
                ).clip(TargetButtonShape)
                .clickable(
                    enabled = target.patchState.actionEnabled,
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!target.patchState.actionEnabled && target.patchState.actionLabel == "Opening") {
                LoadingIndicator(
                    modifier = Modifier.size(18.dp),
                    color = contentColor,
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = target.patchState.actionLabel,
                color = contentColor,
                fontSize = 14.sp,
                fontWeight = FontWeight(textWeight),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TargetTextBlock(
    target: PatchTargetUiState,
    titleWeight: Int,
) {
    val statusAccent = patchPresenceColors(target.patchState.presenceState).first

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = target.name,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight(titleWeight),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (target.versionLabel.isNotEmpty()) {
                Text(
                    text = "v${target.versionLabel}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PatchStateChip(
                label = target.patchState.presenceLabel,
                patchPresenceState = target.patchState.presenceState,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = statusAccent,
                shape = CircleShape,
                modifier = Modifier.size(5.dp),
            ) {}
            Text(
                text = target.patchState.statusLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AppGlyph(
    icon: TargetIcon,
    name: String,
    accent: Color,
) {
    val glyphModifier =
        Modifier
            .size(56.dp)
            .clip(TargetGlyphShape)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = TARGET_GLYPH_BORDER_ALPHA),
                shape = TargetGlyphShape,
            )
    when {
        icon.logoResId != null -> {
            Image(
                painter = painterResource(id = icon.logoResId),
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = glyphModifier,
            )
        }

        icon.drawable != null -> {
            val painter =
                remember(icon.drawable) {
                    BitmapPainter(icon.drawable.toBitmap().asImageBitmap())
                }
            Image(
                painter = painter,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = glyphModifier,
            )
        }

        else -> {
            MonogramGlyph(monogram = icon.monogram, accent = accent)
        }
    }
}

@Composable
private fun MonogramGlyph(
    monogram: String,
    accent: Color,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier =
            Modifier
                .size(56.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = TargetGlyphShape,
                ).border(1.dp, MaterialTheme.colorScheme.outline, TargetGlyphShape),
    ) {
        Surface(
            color = accent.copy(alpha = TARGET_MONOGRAM_ACCENT_ALPHA),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.size(32.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = monogram,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                )
            }
        }
    }
}

@Composable
private fun PatchStateChip(
    label: String,
    patchPresenceState: PatchPresenceState,
) {
    val (contentColor, containerColor) = patchPresenceColors(patchPresenceState)

    Surface(
        color = containerColor,
        shape = RoundedCornerShape(999.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun targetAccentColor(supportState: PatchSupportState): Color =
    when (supportState) {
        PatchSupportState.READY -> MaterialTheme.colorScheme.primary
        PatchSupportState.BACKEND_REQUIRED -> MaterialTheme.colorScheme.secondary
        PatchSupportState.UNSUPPORTED -> MaterialTheme.colorScheme.outline
    }

@Composable
private fun patchPresenceColors(state: PatchPresenceState): Pair<Color, Color> =
    when (state) {
        PatchPresenceState.NOT_PATCHED -> {
            MaterialTheme.colorScheme.onSurfaceVariant to
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = TARGET_SUBTLE_BUTTON_ALPHA)
        }

        PatchPresenceState.PATCHED -> {
            MaterialTheme.colorScheme.tertiary to
                MaterialTheme.colorScheme.tertiary.copy(alpha = TARGET_MONOGRAM_ACCENT_ALPHA)
        }

        PatchPresenceState.UNKNOWN -> {
            MaterialTheme.colorScheme.onSurfaceVariant to Color.Transparent
        }
    }
