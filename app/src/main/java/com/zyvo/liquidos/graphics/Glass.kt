package com.zyvo.liquidos.graphics

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.zyvo.liquidos.design.LocalGlassBackdrop
import com.zyvo.liquidos.design.LocalLiquidSettings
import com.zyvo.liquidos.design.LocalPalette
import com.zyvo.liquidos.design.qualityBlurDp
import com.zyvo.liquidos.design.supportsLiquid
import com.zyvo.liquidos.storage.GlassQuality

@Composable
fun GlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalPalette.current
    if (!supportsLiquid()) {
        Box(modifier = modifier.background(Brush.verticalGradient(listOf(p.bgTop, p.bgMid, p.bgBottom)))) {
            WallpaperBlobs()
            content()
        }
        return
    }
    val backdrop = rememberLayerBackdrop()
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .layerBackdrop(backdrop)
        ) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(Brush.verticalGradient(listOf(p.bgTop, p.bgMid, p.bgBottom)))
            )
            WallpaperBlobs()
        }
        CompositionLocalProvider(LocalGlassBackdrop provides backdrop) {
            Box(Modifier.matchParentSize()) { content() }
        }
    }
}

@Composable
fun WallpaperBlobs() {
    val p = LocalPalette.current
    val a = p.accent
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            color = a.copy(alpha = if (p.isDark) 0.22f else 0.30f),
            radius = size.minDimension * 0.42f,
            center = Offset(size.width * 0.18f, size.height * 0.20f)
        )
        drawCircle(
            color = Color(0xFFFFB7D5).copy(alpha = if (p.isDark) 0.10f else 0.35f),
            radius = size.minDimension * 0.34f,
            center = Offset(size.width * 0.82f, size.height * 0.42f)
        )
        drawCircle(
            color = Color(0xFF8FE3CF).copy(alpha = if (p.isDark) 0.10f else 0.28f),
            radius = size.minDimension * 0.26f,
            center = Offset(size.width * 0.35f, size.height * 0.78f)
        )
    }
}

fun Modifier.liquidGlass(
    shape: Shape,
    fill: Color? = null,
    border: Color? = null,
    blurDp: Dp? = null,
): Modifier = composed {
    val backdrop = LocalGlassBackdrop.current
    val settings = LocalLiquidSettings.current
    val p = LocalPalette.current
    val baseAlpha = if (p.isDark) 0.10f else 0.34f
    val fillColor = fill ?: p.glassFill.copy(
        alpha = when {
            settings.safeMode -> 0.18f
            else -> (baseAlpha * (0.55f + settings.transparency)).coerceIn(0.10f, 0.62f)
        }
    )
    val borderColor = border ?: p.glassBorder
    val radiusBlur = blurDp ?: qualityBlurDp(settings.quality, settings.blurIntensity * 24f).dp

    if (backdrop == null || !supportsLiquid() || settings.safeMode) {
        this
            .clip(shape)
            .background(fillColor)
            .border(1.dp, borderColor, shape)
    } else {
        this
            .drawBackdrop(
                backdrop = backdrop,
                shape = { shape },
                effects = {
                    vibrancy()
                    blur(radiusBlur.toPx())
                    if (Build.VERSION.SDK_INT >= 33 && settings.quality != GlassQuality.PERFORMANCE) {
                        lens(
                            refractionHeight = (radiusBlur.toPx() * 0.55f),
                            refractionAmount = (radiusBlur.toPx() * 0.90f)
                        )
                    }
                },
                shadow = null,
                onDrawSurface = { drawRect(fillColor) }
            )
            .border(1.dp, borderColor, shape)
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = LocalLiquidSettings.current.cornerRadius.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(corner)
    Box(modifier = modifier.liquidGlass(shape).clip(shape)) {
        content()
    }
}

fun Modifier.glassCard(corner: Dp): Modifier = composed {
    val shape = RoundedCornerShape(corner)
    this.liquidGlass(shape).clip(shape)
}
