package dev.bitinstaller.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private const val DARK_PRIMARY_ARGB = 0xFF22D3EE
private const val DARK_ON_PRIMARY_ARGB = 0xFF04151B
private const val DARK_PRIMARY_CONTAINER_ARGB = 0xFF0E2A36
private const val DARK_ON_PRIMARY_CONTAINER_ARGB = 0xFFCFFAFE
private const val DARK_SECONDARY_ARGB = 0xFFF59E0B
private const val DARK_ON_SECONDARY_ARGB = 0xFF1A1002
private const val DARK_SECONDARY_CONTAINER_ARGB = 0xFF1B2330
private const val DARK_ON_SECONDARY_CONTAINER_ARGB = 0xFFD6E2F0
private const val DARK_TERTIARY_ARGB = 0xFF34D399
private const val DARK_ON_TERTIARY_ARGB = 0xFF041D15
private const val DARK_BACKGROUND_ARGB = 0xFF070B11
private const val DARK_ON_BACKGROUND_ARGB = 0xFFF1F5F9
private const val DARK_SURFACE_ARGB = 0xFF0E141E
private const val DARK_SURFACE_VARIANT_ARGB = 0xFF16202F
private const val DARK_ON_SURFACE_VARIANT_ARGB = 0xFF8FA3BD
private const val DARK_OUTLINE_ARGB = 0xFF223146

private const val LIGHT_PRIMARY_ARGB = 0xFF0284C7
private const val LIGHT_ON_PRIMARY_ARGB = 0xFFFFFFFF
private const val LIGHT_PRIMARY_CONTAINER_ARGB = 0xFFD4F1FE
private const val LIGHT_ON_PRIMARY_CONTAINER_ARGB = 0xFF082F49
private const val LIGHT_SECONDARY_ARGB = 0xFFB45309
private const val LIGHT_SECONDARY_CONTAINER_ARGB = 0xFFFEF3C7
private const val LIGHT_ON_SECONDARY_CONTAINER_ARGB = 0xFF451A03
private const val LIGHT_TERTIARY_ARGB = 0xFF059669
private const val LIGHT_BACKGROUND_ARGB = 0xFFF3F7FB
private const val LIGHT_ON_BACKGROUND_ARGB = 0xFF0F172A
private const val LIGHT_SURFACE_ARGB = 0xFFFFFFFF
private const val LIGHT_SURFACE_VARIANT_ARGB = 0xFFE2ECF5
private const val LIGHT_ON_SURFACE_VARIANT_ARGB = 0xFF475569
private const val LIGHT_OUTLINE_ARGB = 0xFF94A3B8

private const val DISPLAY_LARGE_SIZE_SP = 48
private const val DISPLAY_LARGE_LETTER_SPACING = -1.05f
private const val TITLE_LARGE_LINE_HEIGHT_SP = 28
private const val TITLE_LARGE_LETTER_SPACING = -0.3f
private const val TITLE_MEDIUM_LETTER_SPACING = -0.2f
private const val TITLE_SMALL_LINE_HEIGHT_SP = 22
private const val BODY_LARGE_LINE_HEIGHT_SP = 25
private const val BODY_SMALL_LINE_HEIGHT_SP = 19
private const val LABEL_MEDIUM_SIZE_SP = 12
private const val LABEL_MEDIUM_LINE_HEIGHT_SP = 16

private val DarkColorScheme =
    darkColorScheme(
        primary = Color(DARK_PRIMARY_ARGB),
        onPrimary = Color(DARK_ON_PRIMARY_ARGB),
        primaryContainer = Color(DARK_PRIMARY_CONTAINER_ARGB),
        onPrimaryContainer = Color(DARK_ON_PRIMARY_CONTAINER_ARGB),
        secondary = Color(DARK_SECONDARY_ARGB),
        onSecondary = Color(DARK_ON_SECONDARY_ARGB),
        secondaryContainer = Color(DARK_SECONDARY_CONTAINER_ARGB),
        onSecondaryContainer = Color(DARK_ON_SECONDARY_CONTAINER_ARGB),
        tertiary = Color(DARK_TERTIARY_ARGB),
        onTertiary = Color(DARK_ON_TERTIARY_ARGB),
        background = Color(DARK_BACKGROUND_ARGB),
        onBackground = Color(DARK_ON_BACKGROUND_ARGB),
        surface = Color(DARK_SURFACE_ARGB),
        onSurface = Color(DARK_ON_BACKGROUND_ARGB),
        surfaceVariant = Color(DARK_SURFACE_VARIANT_ARGB),
        onSurfaceVariant = Color(DARK_ON_SURFACE_VARIANT_ARGB),
        outline = Color(DARK_OUTLINE_ARGB),
    )

private val LightColorScheme =
    lightColorScheme(
        primary = Color(LIGHT_PRIMARY_ARGB),
        onPrimary = Color(LIGHT_ON_PRIMARY_ARGB),
        primaryContainer = Color(LIGHT_PRIMARY_CONTAINER_ARGB),
        onPrimaryContainer = Color(LIGHT_ON_PRIMARY_CONTAINER_ARGB),
        secondary = Color(LIGHT_SECONDARY_ARGB),
        onSecondary = Color(LIGHT_ON_PRIMARY_ARGB),
        secondaryContainer = Color(LIGHT_SECONDARY_CONTAINER_ARGB),
        onSecondaryContainer = Color(LIGHT_ON_SECONDARY_CONTAINER_ARGB),
        tertiary = Color(LIGHT_TERTIARY_ARGB),
        onTertiary = Color(LIGHT_ON_PRIMARY_ARGB),
        background = Color(LIGHT_BACKGROUND_ARGB),
        onBackground = Color(LIGHT_ON_BACKGROUND_ARGB),
        surface = Color(LIGHT_SURFACE_ARGB),
        onSurface = Color(LIGHT_ON_BACKGROUND_ARGB),
        surfaceVariant = Color(LIGHT_SURFACE_VARIANT_ARGB),
        onSurfaceVariant = Color(LIGHT_ON_SURFACE_VARIANT_ARGB),
        outline = Color(LIGHT_OUTLINE_ARGB),
    )

private val BaseTypography = Typography()

private val VariableSansSerif =
    FontFamily(
        Font(
            DeviceFontFamilyName("sans-serif"),
            variationSettings = FontVariation.Settings(FontVariation.weight(FontWeight.Normal.weight)),
        ),
    )

private val BitInstallerTypography =
    Typography(
        displayLarge =
            BaseTypography.displayLarge.copy(
                fontFamily = VariableSansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = DISPLAY_LARGE_SIZE_SP.sp,
                lineHeight = DISPLAY_LARGE_SIZE_SP.sp,
                letterSpacing = DISPLAY_LARGE_LETTER_SPACING.sp,
            ),
        titleLarge =
            BaseTypography.titleLarge.copy(
                fontFamily = VariableSansSerif,
                fontWeight = FontWeight.Normal,
                lineHeight = TITLE_LARGE_LINE_HEIGHT_SP.sp,
                letterSpacing = TITLE_LARGE_LETTER_SPACING.sp,
            ),
        titleMedium =
            BaseTypography.titleMedium.copy(
                fontFamily = VariableSansSerif,
                fontWeight = FontWeight.Medium,
                letterSpacing = TITLE_MEDIUM_LETTER_SPACING.sp,
            ),
        titleSmall =
            BaseTypography.titleSmall.copy(
                fontFamily = VariableSansSerif,
                fontWeight = FontWeight.Medium,
                lineHeight = TITLE_SMALL_LINE_HEIGHT_SP.sp,
            ),
        bodyLarge =
            BaseTypography.bodyLarge.copy(
                fontFamily = VariableSansSerif,
                lineHeight = BODY_LARGE_LINE_HEIGHT_SP.sp,
            ),
        bodyMedium =
            BaseTypography.bodyMedium.copy(
                fontFamily = VariableSansSerif,
                lineHeight = TITLE_SMALL_LINE_HEIGHT_SP.sp,
            ),
        bodySmall =
            BaseTypography.bodySmall.copy(
                fontFamily = VariableSansSerif,
                lineHeight = BODY_SMALL_LINE_HEIGHT_SP.sp,
            ),
        labelLarge =
            BaseTypography.labelLarge.copy(
                fontFamily = VariableSansSerif,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.sp,
            ),
        labelMedium =
            TextStyle(
                fontFamily = VariableSansSerif,
                fontWeight = FontWeight.Medium,
                fontSize = LABEL_MEDIUM_SIZE_SP.sp,
                lineHeight = LABEL_MEDIUM_LINE_HEIGHT_SP.sp,
                letterSpacing = 0.sp,
            ),
    )

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BitInstallerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        typography = BitInstallerTypography,
        motionScheme = MotionScheme.expressive(),
        content = content,
    )
}
