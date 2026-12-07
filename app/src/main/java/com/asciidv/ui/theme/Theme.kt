package com.asciidv.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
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
 * The system colours of the Human Interface Guidelines.
 *
 * Android has no equivalent of the dynamic iOS system colours, so the palette
 * is hard coded for light and dark and applied through
 * [LocalAppleColors] instead of the Material colour scheme.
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

val LightAppleColors = AppleColors(
    label = Color(0xFF000000),
    secondaryLabel = Color(0x993C3C43),
    tertiaryLabel = Color(0x4D3C3C43),
    background = Color(0xFFFFFFFF),
    secondaryBackground = Color(0xFFF2F2F7),
    groupedBackground = Color(0xFFF2F2F7),
    elevatedBackground = Color(0xFFFFFFFF),
    separator = Color(0x4D3C3C43),
    fill = Color(0x333C3C43),
    secondaryFill = Color(0x293C3C43),
    accent = Color(0xFF007AFF),
    green = Color(0xFF34C759),
    red = Color(0xFFFF3B30),
    orange = Color(0xFFFF9500),
    yellow = Color(0xFFFFCC00),
    purple = Color(0xFFAF52DE),
    isDark = false,
)

val DarkAppleColors = AppleColors(
    label = Color(0xFFFFFFFF),
    secondaryLabel = Color(0x99EBEBF5),
    tertiaryLabel = Color(0x4DEBEBF5),
    background = Color(0xFF000000),
    secondaryBackground = Color(0xFF1C1C1E),
    groupedBackground = Color(0xFF000000),
    elevatedBackground = Color(0xFF2C2C2E),
    separator = Color(0xA6545458),
    fill = Color(0x5C787880),
    secondaryFill = Color(0x3D787880),
    accent = Color(0xFF0A84FF),
    green = Color(0xFF30D158),
    red = Color(0xFFFF453A),
    orange = Color(0xFFFF9F0A),
    yellow = Color(0xFFFFD60A),
    purple = Color(0xFFBF5AF2),
    isDark = true,
)

val LocalAppleColors = staticCompositionLocalOf { LightAppleColors }

/**
 * The type ramp of the Human Interface Guidelines.
 *
 * SF Pro is not available on Android, so the system sans serif is used. If you
 * own the licence, drop the font files into res/font and replace
 * [FontFamily.SansSerif] with your own family.
 */
object AppleText {
    val largeTitle = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 34.sp,
        lineHeight = 41.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.37.sp,
    )
    val title1 = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
    )
    val title2 = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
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
    val callout = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 16.sp,
        lineHeight = 21.sp,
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
    val caption2 = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 11.sp,
        lineHeight = 13.sp,
    )
    val sectionHeader = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
    )
}

@Composable
fun LiquidGlassTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkAppleColors else LightAppleColors

    val materialScheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            secondary = colors.secondaryLabel,
            background = colors.background,
            onBackground = colors.label,
            surface = colors.elevatedBackground,
            onSurface = colors.label,
            surfaceVariant = colors.secondaryBackground,
            onSurfaceVariant = colors.secondaryLabel,
            outline = colors.separator,
            error = colors.red,
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = Color.White,
            secondary = colors.secondaryLabel,
            background = colors.background,
            onBackground = colors.label,
            surface = colors.elevatedBackground,
            onSurface = colors.label,
            surfaceVariant = colors.secondaryBackground,
            onSurfaceVariant = colors.secondaryLabel,
            outline = colors.separator,
            error = colors.red,
        )
    }

    CompositionLocalProvider(LocalAppleColors provides colors) {
        MaterialTheme(colorScheme = materialScheme, content = content)
    }
}
