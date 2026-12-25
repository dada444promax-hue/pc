package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AccentPreset(
    val id: String,
    val label: String,
    val darkColor: Color,
    val lightColor: Color
) {
    AZURE("azure", "Azure Blue", WinBlueDark, WinBlueLight),
    VIOLET("violet", "Iris Violet", WinVioletDark, WinVioletLight),
    EMERALD("emerald", "Sea Emerald", WinEmeraldDark, WinEmeraldLight),
    AMBER("amber", "Warm Amber", WinAmberDark, WinAmberLight),
    ROSE("rose", "Coral Rose", WinRoseDark, WinRoseLight);

    fun colorFor(isDark: Boolean): Color = if (isDark) darkColor else lightColor

    companion object {
        fun fromId(id: String?): AccentPreset = entries.firstOrNull { it.id == id } ?: AZURE
    }
}

@Immutable
data class FluentColors(
    val isDark: Boolean,
    val accent: Color,
    val onAccent: Color,
    val accentSubtle: Color,
    val windowBg: Color,
    val windowHeaderActive: Color,
    val windowHeaderInactive: Color,
    val glassSurface: Color,
    val taskbarBg: Color,
    val cardBg: Color,
    val cardHover: Color,
    val border: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val shadowColor: Color,
    val iconLabelShadow: Color,
    val closeHoverBg: Color = WinDangerHover
)

val LocalFluentColors = staticCompositionLocalOf {
    FluentColors(
        isDark = true,
        accent = WinBlueDark,
        onAccent = Color(0xFF061E33),
        accentSubtle = WinBlueDark.copy(alpha = 0.22f),
        windowBg = DarkWindowBg,
        windowHeaderActive = DarkWindowHeader,
        windowHeaderInactive = DarkWindowHeaderInactive,
        glassSurface = DarkGlassSurface,
        taskbarBg = DarkTaskbarBg,
        cardBg = DarkCardBg,
        cardHover = DarkCardHover,
        border = DarkBorder,
        borderStrong = DarkBorderStrong,
        textPrimary = DarkTextPrimary,
        textSecondary = DarkTextSecondary,
        textMuted = DarkTextMuted,
        shadowColor = Color(0xAA000000),
        iconLabelShadow = Color(0xCC000000)
    )
}

private val WinShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

@Composable
fun WindowsDesktopTheme(
    darkTheme: Boolean = true,
    accentPreset: AccentPreset = AccentPreset.AZURE,
    content: @Composable () -> Unit
) {
    val accent = accentPreset.colorFor(darkTheme)
    val onAccent = if (darkTheme) Color(0xFF081421) else Color.White

    val fluent = if (darkTheme) {
        FluentColors(
            isDark = true,
            accent = accent,
            onAccent = onAccent,
            accentSubtle = accent.copy(alpha = 0.22f),
            windowBg = DarkWindowBg,
            windowHeaderActive = DarkWindowHeader,
            windowHeaderInactive = DarkWindowHeaderInactive,
            glassSurface = DarkGlassSurface,
            taskbarBg = DarkTaskbarBg,
            cardBg = DarkCardBg,
            cardHover = DarkCardHover,
            border = DarkBorder,
            borderStrong = DarkBorderStrong,
            textPrimary = DarkTextPrimary,
            textSecondary = DarkTextSecondary,
            textMuted = DarkTextMuted,
            shadowColor = Color(0xBB000000),
            iconLabelShadow = Color(0xD9000000)
        )
    } else {
        FluentColors(
            isDark = false,
            accent = accent,
            onAccent = onAccent,
            accentSubtle = accent.copy(alpha = 0.14f),
            windowBg = LightWindowBg,
            windowHeaderActive = LightWindowHeader,
            windowHeaderInactive = LightWindowHeaderInactive,
            glassSurface = LightGlassSurface,
            taskbarBg = LightTaskbarBg,
            cardBg = LightCardBg,
            cardHover = LightCardHover,
            border = LightBorder,
            borderStrong = LightBorderStrong,
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary,
            textMuted = LightTextMuted,
            shadowColor = Color(0x400F172A),
            iconLabelShadow = Color(0xCC000000)
        )
    }

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.25f),
            onPrimaryContainer = DarkTextPrimary,
            secondary = WinBlueDark,
            background = DarkCanvas,
            onBackground = DarkTextPrimary,
            surface = DarkWindowBg,
            onSurface = DarkTextPrimary,
            surfaceVariant = DarkCardBg,
            onSurfaceVariant = DarkTextSecondary,
            outline = DarkBorderStrong,
            error = WinDanger
        )
    } else {
        lightColorScheme(
            primary = accent,
            onPrimary = onAccent,
            primaryContainer = accent.copy(alpha = 0.15f),
            onPrimaryContainer = LightTextPrimary,
            secondary = WinBlueLight,
            background = LightCanvas,
            onBackground = LightTextPrimary,
            surface = LightWindowBg,
            onSurface = LightTextPrimary,
            surfaceVariant = LightCardBg,
            onSurfaceVariant = LightTextSecondary,
            outline = LightBorderStrong,
            error = WinDanger
        )
    }

    CompositionLocalProvider(LocalFluentColors provides fluent) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = WinShapes,
            content = content
        )
    }
}
