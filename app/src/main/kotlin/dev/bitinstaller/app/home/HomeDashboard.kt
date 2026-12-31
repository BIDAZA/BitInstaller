package dev.bitinstaller.app.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.bitinstaller.app.shizuku.PrivilegedBackend

private val DashboardShape = RoundedCornerShape(24.dp)
private val DashboardActionShape = RoundedCornerShape(14.dp)
private const val DASHBOARD_SURFACE_ALPHA = 0.86f
private const val DASHBOARD_BORDER_ALPHA = 0.55f
private const val DASHBOARD_QUIET_ACTION_ALPHA = 0.55f
private const val DASHBOARD_EYEBROW_ALPHA = 0.78f
private const val DASHBOARD_BODY_ALPHA = 0.82f
private const val DASHBOARD_MARK_CONTAINER_ALPHA = 0.12f
private const val DASHBOARD_MARK_ACCENT_ALPHA = 0.22f

@Composable
internal fun DashboardSection(
    status: BackendStatus,
    onActionClick: () -> Unit,
    onSecondaryActionClick: () -> Unit = {},
) {
    val card = dashboardCardState(status)

    Surface(
        shape = DashboardShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = DASHBOARD_SURFACE_ALPHA),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = DASHBOARD_BORDER_ALPHA)),
        shadowElevation = 0.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        DashboardCardBody(
            card = card,
            onActionClick = onActionClick,
            onSecondaryActionClick = onSecondaryActionClick,
        )
    }
}

@Composable
private fun DashboardCardBody(
    card: DashboardCardState,
    onActionClick: () -> Unit,
    onSecondaryActionClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth(),
        ) {
            BackendStatusMark(accent = card.accent, icon = card.icon)
            DashboardTextBlock(card = card)
        }

        DashboardActionRow(
            card = card,
            onActionClick = onActionClick,
            onSecondaryActionClick = onSecondaryActionClick,
        )
    }
}

@Composable
private fun DashboardActionRow(
    card: DashboardCardState,
    onActionClick: () -> Unit,
    onSecondaryActionClick: () -> Unit,
) {
    val isSolid = !card.isQuietAction

    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Button(
            onClick = onActionClick,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor =
                        if (isSolid) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = DASHBOARD_QUIET_ACTION_ALPHA)
                        },
                    contentColor =
                        if (isSolid) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                ),
            shape = DashboardActionShape,
            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
        ) {
            Icon(imageVector = card.icon, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = card.action, fontWeight = FontWeight.SemiBold)
        }

        if (card.secondaryAction != null) {
            OutlinedButton(
                onClick = onSecondaryActionClick,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = DashboardActionShape,
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    text = card.secondaryAction,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun DashboardTextBlock(card: DashboardCardState) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(
            text = card.eyebrow.uppercase(),
            style =
                MaterialTheme.typography.labelMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.2.sp,
                ),
            color = card.accent.copy(alpha = DASHBOARD_EYEBROW_ALPHA),
        )
        Text(
            text = card.headline,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.Black,
        )
        Text(
            text = card.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = DASHBOARD_BODY_ALPHA),
        )
        StatusLine(label = card.supporting, accent = card.accent)
    }
}

@Composable
private fun BackendStatusMark(
    accent: Color,
    icon: ImageVector,
) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
        Surface(
            color = accent.copy(alpha = DASHBOARD_MARK_CONTAINER_ALPHA),
            shape = RoundedCornerShape(15.dp),
            modifier = Modifier.size(52.dp),
        ) {}
        Surface(
            color = accent.copy(alpha = DASHBOARD_MARK_ACCENT_ALPHA),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(34.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

private data class DashboardCardState(
    val eyebrow: String,
    val headline: String,
    val description: String,
    val supporting: String,
    val action: String,
    val accent: Color,
    val icon: ImageVector,
    val secondaryAction: String? = null,
    val isQuietAction: Boolean = false,
)

@Composable
private fun dashboardCardState(status: BackendStatus): DashboardCardState =
    when (status) {
        is BackendStatus.Unavailable -> {
            DashboardCardState(
                eyebrow = "Root or Shizuku",
                headline = "Grant privileged access",
                description = "Approve direct root in Magisk/KernelSU or start Shizuku.",
                supporting = "Not connected",
                action = "Grant Root",
                secondaryAction = "Open Shizuku",
                accent = MaterialTheme.colorScheme.secondary,
                icon = Icons.Outlined.Key,
            )
        }

        is BackendStatus.PermissionRequired -> {
            if (status.backend == PrivilegedBackend.ROOT) {
                DashboardCardState(
                    eyebrow = "Root Access",
                    headline = "Approve superuser",
                    description = "Grant root in Magisk or your superuser manager. No Shizuku needed.",
                    supporting = "Root binary detected",
                    action = "Grant Root",
                    secondaryAction = "Open Shizuku",
                    accent = MaterialTheme.colorScheme.secondary,
                    icon = Icons.Outlined.Shield,
                )
            } else {
                DashboardCardState(
                    eyebrow = "Shizuku",
                    headline = "Allow BitInstaller",
                    description = "Approve once to patch your games, or grant direct root.",
                    supporting = "Needs approval",
                    action = "Allow Shizuku",
                    secondaryAction = "Try Root",
                    accent = MaterialTheme.colorScheme.primary,
                    icon = Icons.Outlined.Shield,
                )
            }
        }

        is BackendStatus.Ready -> {
            if (status.backend == PrivilegedBackend.ROOT) {
                DashboardCardState(
                    eyebrow = "Root Access",
                    headline = "Root ready",
                    description = "Direct superuser access via Magisk or su. No Shizuku required.",
                    supporting = "Connected (uid 0)",
                    action = "Recheck Root",
                    accent = MaterialTheme.colorScheme.tertiary,
                    icon = Icons.Outlined.Refresh,
                    isQuietAction = true,
                )
            } else {
                DashboardCardState(
                    eyebrow = "Shizuku",
                    headline = "Ready to patch",
                    description = "Choose a game below.",
                    supporting = "Connected via Shizuku",
                    action = "Manage Shizuku",
                    accent = MaterialTheme.colorScheme.tertiary,
                    icon = Icons.Outlined.Settings,
                    isQuietAction = true,
                )
            }
        }
    }

@Composable
private fun StatusLine(
    label: String,
    accent: Color,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            color = accent,
            shape = CircleShape,
            modifier = Modifier.size(6.dp),
        ) {}
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
