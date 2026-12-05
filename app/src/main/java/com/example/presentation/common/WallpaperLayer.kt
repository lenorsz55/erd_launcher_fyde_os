package com.example.presentation.common

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R
import com.example.core.theme.ErdPalette
import com.example.core.theme.LocalErdVisualConfig
import com.example.domain.models.WallpaperPreset
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ErdWallpaperBackground(
    preset: WallpaperPreset,
    customWallpaperPath: String,
    darkMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val visualConfig = LocalErdVisualConfig.current
    val transition = rememberInfiniteTransition(label = "wallpaper_motion")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wallpaper_phase",
    )

    Box(modifier = modifier.fillMaxSize()) {
        when {
            preset == WallpaperPreset.CUSTOM_PHOTO && customWallpaperPath.isNotBlank() &&
                File(customWallpaperPath).exists() -> {
                AsyncImage(
                    model = File(customWallpaperPath),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            preset == WallpaperPreset.FYDE_AURORA -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_aurora_1796494943482),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            preset == WallpaperPreset.NEON_NEBULA -> {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_nebula_1796494946856),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            else -> {
                ProceduralDynamicWallpaper(
                    preset = preset,
                    phase = phase,
                    primaryAccent = visualConfig.primaryAccent,
                    secondaryAccent = visualConfig.secondaryAccent,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }

        // Subtle dynamic aurora glow + light/dark readability veil
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ox = size.width * (0.5f + 0.25f * cos(phase))
            val oy = size.height * (0.35f + 0.18f * sin(phase))
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        visualConfig.primaryAccent.copy(alpha = 0.16f),
                        Color.Transparent,
                    ),
                    center = Offset(ox, oy),
                    radius = size.maxDimension * 0.45f,
                ),
                center = Offset(ox, oy),
                radius = size.maxDimension * 0.45f,
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (darkMode) {
                        ErdPalette.DeepNavy.copy(alpha = 0.28f)
                    } else {
                        Color.White.copy(alpha = 0.42f)
                    }
                )
        )
    }
}

@Composable
private fun ProceduralDynamicWallpaper(
    preset: WallpaperPreset,
    phase: Float,
    primaryAccent: Color,
    secondaryAccent: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val baseColors = when (preset) {
            WallpaperPreset.ELECTRIC_HORIZON -> listOf(
                Color(0xFF050B24),
                Color(0xFF0A1D4E),
                Color(0xFF1F1247),
            )
            else -> listOf(
                ErdPalette.DeepNavy,
                ErdPalette.MidnightNavy,
                ErdPalette.DeepPurpleSurface,
            )
        }
        drawRect(brush = Brush.verticalGradient(baseColors))

        val c1 = Offset(
            size.width * (0.25f + 0.12f * sin(phase)),
            size.height * (0.24f + 0.08f * cos(phase)),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryAccent.copy(alpha = 0.36f), Color.Transparent),
                center = c1,
                radius = size.maxDimension * 0.5f,
            ),
            center = c1,
            radius = size.maxDimension * 0.5f,
        )

        val c2 = Offset(
            size.width * (0.78f - 0.12f * cos(phase)),
            size.height * (0.76f - 0.08f * sin(phase)),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondaryAccent.copy(alpha = 0.30f), Color.Transparent),
                center = c2,
                radius = size.maxDimension * 0.55f,
            ),
            center = c2,
            radius = size.maxDimension * 0.55f,
        )
    }
}
