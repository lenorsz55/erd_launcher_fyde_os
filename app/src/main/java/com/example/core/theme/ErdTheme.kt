package com.example.core.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.domain.models.ThemeAccentPreset

data class ErdVisualConfig(
    val darkMode: Boolean = true,
    val panelAlpha: Float = 0.66f,
    val accentPreset: ThemeAccentPreset = ThemeAccentPreset.NEON_PURPLE,
    val animationMultiplier: Float = 1.0f,
) {
    val primaryAccent: Color
        get() = when (accentPreset) {
            ThemeAccentPreset.NEON_PURPLE -> ErdPalette.NeonPurple
            ThemeAccentPreset.ELECTRIC_BLUE -> ErdPalette.ElectricBlue
            ThemeAccentPreset.CYBER_PINK -> ErdPalette.PinkAccent
        }

    val secondaryAccent: Color
        get() = when (accentPreset) {
            ThemeAccentPreset.NEON_PURPLE -> ErdPalette.ElectricBlue
            ThemeAccentPreset.ELECTRIC_BLUE -> ErdPalette.NeonPurple
            ThemeAccentPreset.CYBER_PINK -> ErdPalette.SoftNeonPurple
        }
}

val LocalErdVisualConfig = staticCompositionLocalOf { ErdVisualConfig() }

@Composable
fun ErdLauncherTheme(
    darkTheme: Boolean = true,
    accentPreset: ThemeAccentPreset = ThemeAccentPreset.NEON_PURPLE,
    panelAlpha: Float = 0.66f,
    fontScaleMultiplier: Float = 1.0f,
    animationMultiplier: Float = 1.0f,
    content: @Composable () -> Unit,
) {
    val visualConfig = ErdVisualConfig(
        darkMode = darkTheme,
        panelAlpha = panelAlpha,
        accentPreset = accentPreset,
        animationMultiplier = animationMultiplier,
    )

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = visualConfig.primaryAccent,
            onPrimary = Color.White,
            primaryContainer = ErdPalette.DeepPurpleSurface,
            onPrimaryContainer = ErdPalette.SoftNeonPurple,
            secondary = visualConfig.secondaryAccent,
            onSecondary = ErdPalette.DeepNavy,
            secondaryContainer = ErdPalette.IndigoPanel,
            onSecondaryContainer = ErdPalette.ElectricBlue,
            tertiary = ErdPalette.PinkAccent,
            onTertiary = Color.White,
            background = ErdPalette.DeepNavy,
            onBackground = ErdPalette.TextPrimaryDark,
            surface = ErdPalette.MidnightNavy,
            onSurface = ErdPalette.TextPrimaryDark,
            surfaceVariant = ErdPalette.IndigoPanel,
            onSurfaceVariant = ErdPalette.TextMutedDark,
            outline = ErdPalette.GlassBorderDark,
            error = ErdPalette.ErrorCoral,
        )
    } else {
        lightColorScheme(
            primary = when (accentPreset) {
                ThemeAccentPreset.NEON_PURPLE -> Color(0xFF7C3AED)
                ThemeAccentPreset.ELECTRIC_BLUE -> Color(0xFF0284C7)
                ThemeAccentPreset.CYBER_PINK -> Color(0xFFDB2777)
            },
            onPrimary = Color.White,
            primaryContainer = Color(0xFFEDE9FE),
            onPrimaryContainer = Color(0xFF4C1D95),
            secondary = Color(0xFF0284C7),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE0F2FE),
            onSecondaryContainer = Color(0xFF0C4A6E),
            tertiary = Color(0xFFDB2777),
            onTertiary = Color.White,
            background = ErdPalette.LightCanvas,
            onBackground = ErdPalette.TextPrimaryLight,
            surface = ErdPalette.LightSurface,
            onSurface = ErdPalette.TextPrimaryLight,
            surfaceVariant = Color(0xFFE2E8F0),
            onSurfaceVariant = ErdPalette.TextSecondaryLight,
            outline = ErdPalette.GlassBorderLight,
        )
    }

    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale * fontScaleMultiplier,
    )

    CompositionLocalProvider(
        LocalErdVisualConfig provides visualConfig,
        LocalDensity provides scaledDensity,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ErdTypography,
            shapes = ErdShapes,
            content = content,
        )
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    alpha: Float? = null,
    highlighted: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val config = LocalErdVisualConfig.current
    val resolvedAlpha = (alpha ?: config.panelAlpha).coerceIn(0.25f, 0.96f)
    val shape = RoundedCornerShape(cornerRadius)

    val fillBrush = if (config.darkMode) {
        if (highlighted) {
            Brush.linearGradient(
                colors = listOf(
                    config.primaryAccent.copy(alpha = (resolvedAlpha * 0.42f).coerceAtMost(0.5f)),
                    ErdPalette.IndigoPanel.copy(alpha = resolvedAlpha),
                    config.secondaryAccent.copy(alpha = 0.16f),
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    ErdPalette.IndigoPanel.copy(alpha = resolvedAlpha),
                    ErdPalette.MidnightNavy.copy(alpha = resolvedAlpha),
                )
            )
        }
    } else {
        if (highlighted) {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (resolvedAlpha + 0.18f).coerceAtMost(0.95f)),
                    Color(0xFFEDE9FE).copy(alpha = resolvedAlpha),
                )
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = (resolvedAlpha + 0.12f).coerceAtMost(0.92f)),
                    Color(0xFFF1F5FF).copy(alpha = resolvedAlpha),
                )
            )
        }
    }

    val borderBrush = if (highlighted) {
        Brush.linearGradient(
            colors = listOf(
                config.primaryAccent.copy(alpha = 0.8f),
                config.secondaryAccent.copy(alpha = 0.65f),
            )
        )
    } else if (config.darkMode) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.08f),
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF7C3AED).copy(alpha = 0.28f),
                Color(0xFF0284C7).copy(alpha = 0.18f),
            )
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (highlighted) 10.dp else 4.dp,
                shape = shape,
                ambientColor = config.primaryAccent.copy(alpha = 0.20f),
                spotColor = config.secondaryAccent.copy(alpha = 0.16f),
            )
            .clip(shape)
            .background(brush = fillBrush)
            .border(BorderStroke(1.dp, borderBrush), shape),
        content = content,
    )
}
