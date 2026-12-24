package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class PixoAccentTokens(
    val gradientStart: Color,
    val gradientEnd: Color,
    val success: Color,
    val warning: Color,
    val glowBorder: Color
) {
    val primaryBrush: Brush
        get() = Brush.linearGradient(listOf(gradientStart, gradientEnd))
}

val LocalPixoAccents = staticCompositionLocalOf {
    PixoAccentTokens(
        gradientStart = NightPrimary,
        gradientEnd = NightSecondary,
        success = Color(0xFF10B981),
        warning = Color(0xFFF59E0B),
        glowBorder = NightPrimary.copy(alpha = 0.35f)
    )
}

private val PixoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

private fun colorSchemeFor(themeId: PixoThemeId): ColorScheme = when (themeId) {
    PixoThemeId.CINEMATIC_NIGHT -> darkColorScheme(
        primary = NightPrimary,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF1C2D52),
        onPrimaryContainer = Color(0xFFDBEAFE),
        secondary = NightSecondary,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF2D214F),
        onSecondaryContainer = Color(0xFFEDE9FE),
        tertiary = Color(0xFF22D3EE),
        onTertiary = Color(0xFF002A33),
        background = NightBg,
        onBackground = Color(0xFFF1F5F9),
        surface = NightSurface,
        onSurface = Color(0xFFF1F5F9),
        surfaceVariant = NightSurfaceVariant,
        onSurfaceVariant = Color(0xFF94A3B8),
        surfaceContainerLowest = Color(0xFF080B14),
        surfaceContainerLow = NightSurface,
        surfaceContainer = Color(0xFF151C2C),
        surfaceContainerHigh = NightSurfaceVariant,
        surfaceContainerHighest = Color(0xFF222D45),
        outline = NightOutline,
        outlineVariant = Color(0xFF1E293B),
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A)
    )

    PixoThemeId.AMOLED_BLACK -> darkColorScheme(
        primary = AmoledPrimary,
        onPrimary = Color(0xFF001F26),
        primaryContainer = Color(0xFF0A323B),
        onPrimaryContainer = Color(0xFFCFFAFE),
        secondary = AmoledSecondary,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF0C2A3E),
        onSecondaryContainer = Color(0xFFE0F2FE),
        tertiary = Color(0xFFA855F7),
        background = AmoledBg,
        onBackground = Color(0xFFF8FAFC),
        surface = AmoledSurface,
        onSurface = Color(0xFFF8FAFC),
        surfaceVariant = AmoledSurfaceVariant,
        onSurfaceVariant = Color(0xFF94A3B8),
        surfaceContainerLowest = Color(0xFF000000),
        surfaceContainerLow = Color(0xFF07090B),
        surfaceContainer = AmoledSurface,
        surfaceContainerHigh = AmoledSurfaceVariant,
        surfaceContainerHighest = Color(0xFF1B242D),
        outline = AmoledOutline,
        outlineVariant = Color(0xFF161F26),
        error = Color(0xFFFB7185)
    )

    PixoThemeId.PURE_LIGHT -> lightColorScheme(
        primary = LightPrimary,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFDBEAFE),
        onPrimaryContainer = Color(0xFF1E3A8A),
        secondary = LightSecondary,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE0E7FF),
        onSecondaryContainer = Color(0xFF312E81),
        tertiary = Color(0xFF0891B2),
        background = LightBg,
        onBackground = Color(0xFF0F172A),
        surface = LightSurface,
        onSurface = Color(0xFF0F172A),
        surfaceVariant = LightSurfaceVariant,
        onSurfaceVariant = Color(0xFF475569),
        surfaceContainerLowest = Color(0xFFFFFFFF),
        surfaceContainerLow = Color(0xFFF4F7FB),
        surfaceContainer = LightSurfaceVariant,
        surfaceContainerHigh = Color(0xFFE5ECF5),
        surfaceContainerHighest = Color(0xFFDCE4F0),
        outline = LightOutline,
        outlineVariant = Color(0xFFE2E8F0),
        error = Color(0xFFDC2626),
        onError = Color.White
    )

    PixoThemeId.WARM_SUNSET -> darkColorScheme(
        primary = SunsetPrimary,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF4A2511),
        onPrimaryContainer = Color(0xFFFFEDD5),
        secondary = SunsetSecondary,
        onSecondary = Color.White,
        secondaryContainer = Color(0xFF4A1832),
        onSecondaryContainer = Color(0xFFFCE7F3),
        tertiary = Color(0xFFFBBF24),
        background = SunsetBg,
        onBackground = Color(0xFFFAF5FF),
        surface = SunsetSurface,
        onSurface = Color(0xFFFAF5FF),
        surfaceVariant = SunsetSurfaceVariant,
        onSurfaceVariant = Color(0xFFC4B5CC),
        surfaceContainerLowest = Color(0xFF120D17),
        surfaceContainerLow = SunsetSurface,
        surfaceContainer = Color(0xFF261D30),
        surfaceContainerHigh = SunsetSurfaceVariant,
        surfaceContainerHighest = Color(0xFF372A44),
        outline = SunsetOutline,
        outlineVariant = Color(0xFF2E223B),
        error = Color(0xFFFB7185)
    )

    PixoThemeId.TECH_EMERALD -> darkColorScheme(
        primary = EmeraldPrimary,
        onPrimary = Color(0xFF022C22),
        primaryContainer = Color(0xFF0A3A2D),
        onPrimaryContainer = Color(0xFFD1FAE5),
        secondary = EmeraldSecondary,
        onSecondary = Color(0xFF002A33),
        secondaryContainer = Color(0xFF0C353D),
        onSecondaryContainer = Color(0xFFCFFAFE),
        tertiary = Color(0xFF34D399),
        background = EmeraldBg,
        onBackground = Color(0xFFECFDF5),
        surface = EmeraldSurface,
        onSurface = Color(0xFFECFDF5),
        surfaceVariant = EmeraldSurfaceVariant,
        onSurfaceVariant = Color(0xFF8FB8AC),
        surfaceContainerLowest = Color(0xFF040D0B),
        surfaceContainerLow = EmeraldSurface,
        surfaceContainer = Color(0xFF102521),
        surfaceContainerHigh = EmeraldSurfaceVariant,
        surfaceContainerHighest = Color(0xFF1B3B35),
        outline = EmeraldOutline,
        outlineVariant = Color(0xFF142F2A),
        error = Color(0xFFF87171)
    )

    PixoThemeId.LUXURY_GOLD -> darkColorScheme(
        primary = GoldPrimary,
        onPrimary = Color(0xFF1C1600),
        primaryContainer = Color(0xFF3D3008),
        onPrimaryContainer = Color(0xFFFEF9C3),
        secondary = GoldSecondary,
        onSecondary = Color(0xFF211400),
        secondaryContainer = Color(0xFF422A08),
        onSecondaryContainer = Color(0xFFFEF3C7),
        tertiary = Color(0xFFFDE047),
        background = GoldBg,
        onBackground = Color(0xFFFAF6EE),
        surface = GoldSurface,
        onSurface = Color(0xFFFAF6EE),
        surfaceVariant = GoldSurfaceVariant,
        onSurfaceVariant = Color(0xFFB8AD96),
        surfaceContainerLowest = Color(0xFF0A0908),
        surfaceContainerLow = GoldSurface,
        surfaceContainer = Color(0xFF1F1C17),
        surfaceContainerHigh = GoldSurfaceVariant,
        surfaceContainerHighest = Color(0xFF2F2A22),
        outline = GoldOutline,
        outlineVariant = Color(0xFF2A261E),
        error = Color(0xFFF87171)
    )
}

private fun accentsFor(themeId: PixoThemeId): PixoAccentTokens = PixoAccentTokens(
    gradientStart = themeId.previewAccent,
    gradientEnd = themeId.previewSecondary,
    success = if (themeId.isDark) Color(0xFF10B981) else Color(0xFF059669),
    warning = if (themeId.isDark) Color(0xFFF59E0B) else Color(0xFFD97706),
    glowBorder = themeId.previewAccent.copy(alpha = if (themeId.isDark) 0.42f else 0.30f)
)

@Composable
fun PixoGiTheme(
    themeId: PixoThemeId = PixoThemeId.CINEMATIC_NIGHT,
    useCairoForBody: Boolean = false,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = colorSchemeFor(themeId)
    val accents = accentsFor(themeId)
    val typography = buildPixoTypography(useCairoForBody = useCairoForBody, fontScale = fontScale)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !themeId.isDark
                controller.isAppearanceLightNavigationBars = !themeId.isDark
            }
        }
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalPixoAccents provides accents
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = PixoShapes,
            content = content
        )
    }
}
