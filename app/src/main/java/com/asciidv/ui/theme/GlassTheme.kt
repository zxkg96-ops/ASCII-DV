package com.asciidv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * The brand palette of ASCII DV.
 *
 * The values are the ones from the current build (ui/theme/Color.kt), so the
 * glass material sits on exactly the same colours as the rest of the app.
 */
@Immutable
data class AsciiDVColors(
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val primary: Color,
    val primaryDark: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val success: Color,
    val error: Color,
)

val AsciiDVBrandColors = AsciiDVColors(
    background = Color(0xFF09090D),
    surface = Color(0xFF14141B),
    surfaceVariant = Color(0xFF1D1D27),
    border = Color(0xFF292833),
    primary = Color(0xFF9B7BFF),
    primaryDark = Color(0xFF7654DB),
    textPrimary = Color(0xFFF4F1FA),
    textSecondary = Color(0xFF92909F),
    success = Color(0xFF65D6A3),
    error = Color(0xFFFF647C),
)

val LocalAsciiDVColors = staticCompositionLocalOf { AsciiDVBrandColors }

/**
 * The type ramp of the Human Interface Guidelines.
 *
 * SF Pro is not available on Android, so the system sans serif is used.
 */
object HigText {
    val largeTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 34.sp,
        lineHeight = 41.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.37.sp,
    )
    val title3 = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.SemiBold,
    )
    val headline = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
    )
    val body = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
    )
    val subheadline = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    )
    val footnote = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    )
    val caption = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    )
    val sectionHeader = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
    )
}


/**
 * The system colours used by the glass components.
 *
 * They are derived from the brand palette, so the glass surfaces, the inset
 * lists and the tab bar all sit in the same colour space as the rest of the
 * app. The app is dark only, so there is a single set of values.
 */
@Immutable
data class AppleColors(
    val label: Color,
    val secondaryLabel: Color,
    val tertiaryLabel: Color,
    val background: Color,
    val secondaryBackground: Color,
    val groupedBackground: Color,
    val elevatedBackground: Color,
    val separator: Color,
    val fill: Color,
    val secondaryFill: Color,
    val accent: Color,
    val green: Color,
    val red: Color,
    val orange: Color,
    val yellow: Color,
    val purple: Color,
    val isDark: Boolean,
)

private val AsciiDVSystemColors = AppleColors(
    label = Color(0xFFF4F1FA),
    secondaryLabel = Color(0xFF92909F),
    tertiaryLabel = Color(0x6692909F),
    background = Color(0xFF09090D),
    secondaryBackground = Color(0xFF14141B),
    groupedBackground = Color(0xFF09090D),
    elevatedBackground = Color(0xFF14141B),
    separator = Color(0xFF292833),
    fill = Color(0xFF1D1D27),
    secondaryFill = Color(0x99292933),
    accent = Color(0xFF9B7BFF),
    green = Color(0xFF65D6A3),
    red = Color(0xFFFF647C),
    orange = Color(0xFFFFB86B),
    yellow = Color(0xFFFFD60A),
    purple = Color(0xFF9B7BFF),
    isDark = true,
)

val LocalAppleColors = staticCompositionLocalOf { AsciiDVSystemColors }

/**
 * The theme of the app with the glass material applied.
 *
 * Replace the body of setContent { } with:
 *
 *     AsciiDVGlassTheme {
 *         GlassAppShell()
 *     }
 */
@Composable
fun AsciiDVGlassTheme(content: @Composable () -> Unit) {
    val colors = AsciiDVBrandColors

    CompositionLocalProvider(LocalAsciiDVColors provides colors) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = colors.primary,
                onPrimary = Color(0xFF0B0B12),
                secondary = colors.primaryDark,
                onSecondary = Color(0xFFFFFFFF),
                background = colors.background,
                onBackground = colors.textPrimary,
                surface = colors.surface,
                onSurface = colors.textPrimary,
                surfaceVariant = colors.surfaceVariant,
                onSurfaceVariant = colors.textSecondary,
                outline = colors.border,
                outlineVariant = colors.border,
                error = colors.error,
                onError = Color(0xFF1A0A0E),
            ),
            content = content,
        )
    }
}
