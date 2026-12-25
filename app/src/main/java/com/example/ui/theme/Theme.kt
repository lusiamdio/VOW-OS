package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.model.ThemeMode

data class VowExtendedColors(
    val calmBlue: Color,
    val accent: Color,
    val alertCoral: Color,
    val cardSurface: Color,
    val subtleSurface: Color,
    val hoverSurface: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val isDark: Boolean,
    val isCorporate: Boolean
)

val LocalVowColors = staticCompositionLocalOf {
    VowExtendedColors(
        calmBlue = LightCalmBlue,
        accent = LightAccentAmber,
        alertCoral = LightCoralRed,
        cardSurface = LightCardSurface,
        subtleSurface = LightSubtleSurface,
        hoverSurface = LightPressedSurface,
        border = LightBorder,
        textPrimary = LightTextPrimary,
        textSecondary = LightTextSecondary,
        isDark = false,
        isCorporate = false
    )
}

private val PersonalLightColorScheme = lightColorScheme(
    primary = LightPrimaryEmerald,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF065F46),
    secondary = LightSecondarySky,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF075985),
    tertiary = LightAccentAmber,
    onTertiary = Color(0xFF111827),
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightCardSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSubtleSurface,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightPressedSurface,
    error = LightCoralRed,
    onError = Color.White
)

private val PersonalDarkColorScheme = darkColorScheme(
    primary = DarkPrimaryEmerald,
    onPrimary = Color(0xFF022C22),
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = DarkSecondarySky,
    onSecondary = Color(0xFF082F49),
    secondaryContainer = Color(0xFF0C4A6E),
    onSecondaryContainer = Color(0xFFE0F2FE),
    tertiary = DarkAccentAmber,
    onTertiary = Color(0xFF111827),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSubtleSurface,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkSubtleSurface,
    error = DarkCoralRed,
    onError = Color(0xFF450A0A)
)

private val CorporateColorScheme = darkColorScheme(
    primary = CorpPrimaryIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = CorpCalmBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF1E3A8A),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = CorpAccentGold,
    onTertiary = Color(0xFF111827),
    background = CorpBackground,
    onBackground = CorpTextPrimary,
    surface = CorpCardSurface,
    onSurface = CorpTextPrimary,
    surfaceVariant = CorpSubtleSurface,
    onSurfaceVariant = CorpTextSecondary,
    outline = CorpBorder,
    outlineVariant = CorpHoverSurface,
    error = CorpCoralRed,
    onError = Color.White
)

val VowShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun VowOsTheme(
    themeMode: ThemeMode = ThemeMode.PERSONAL_LIGHT,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        ThemeMode.PERSONAL_LIGHT -> PersonalLightColorScheme
        ThemeMode.PERSONAL_DARK -> PersonalDarkColorScheme
        ThemeMode.CORPORATE -> CorporateColorScheme
    }

    val extendedColors = when (themeMode) {
        ThemeMode.PERSONAL_LIGHT -> VowExtendedColors(
            calmBlue = LightCalmBlue,
            accent = LightAccentAmber,
            alertCoral = LightCoralRed,
            cardSurface = LightCardSurface,
            subtleSurface = LightSubtleSurface,
            hoverSurface = LightPressedSurface,
            border = LightBorder,
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary,
            isDark = false,
            isCorporate = false
        )
        ThemeMode.PERSONAL_DARK -> VowExtendedColors(
            calmBlue = DarkCalmBlue,
            accent = DarkAccentAmber,
            alertCoral = DarkCoralRed,
            cardSurface = DarkCardSurface,
            subtleSurface = DarkSubtleSurface,
            hoverSurface = Color(0xFF4B5563),
            border = DarkBorder,
            textPrimary = DarkTextPrimary,
            textSecondary = DarkTextSecondary,
            isDark = true,
            isCorporate = false
        )
        ThemeMode.CORPORATE -> VowExtendedColors(
            calmBlue = CorpCalmBlue,
            accent = CorpAccentGold,
            alertCoral = CorpCoralRed,
            cardSurface = CorpCardSurface,
            subtleSurface = CorpSubtleSurface,
            hoverSurface = CorpHoverSurface,
            border = CorpBorder,
            textPrimary = CorpTextPrimary,
            textSecondary = CorpTextSecondary,
            isDark = true,
            isCorporate = true
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !extendedColors.isDark
                controller.isAppearanceLightNavigationBars = !extendedColors.isDark
            }
        }
    }

    CompositionLocalProvider(LocalVowColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = VowTypography,
            shapes = VowShapes,
            content = content
        )
    }
}

object VowTheme {
    val colors: VowExtendedColors
        @Composable get() = LocalVowColors.current
}

fun dwiScoreColor(score: Int, extended: VowExtendedColors): Color = when {
    score > 750 -> extended.calmBlue
    score >= 401 -> extended.accent
    else -> extended.alertCoral
}

fun dwiScoreStatus(score: Int): String = when {
    score > 750 -> "Optimal"
    score >= 401 -> "Moderate"
    else -> "Needs Attention"
}
