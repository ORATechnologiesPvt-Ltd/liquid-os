package com.zyvo.liquidos.design

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.zyvo.liquidos.storage.GlassQuality
import com.zyvo.liquidos.storage.LiquidSettings
import com.zyvo.liquidos.storage.ThemeMode
import com.kyant.backdrop.backdrops.LayerBackdrop

val LocalLiquidSettings = staticCompositionLocalOf { LiquidSettings() }
val LocalGlassBackdrop = staticCompositionLocalOf<LayerBackdrop?> { null }

data class LiquidPalette(
    val accent: Color,
    val bgTop: Color,
    val bgMid: Color,
    val bgBottom: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val glassFill: Color,
    val glassBorder: Color,
    val success: Color,
    val danger: Color,
    val isDark: Boolean
)

val LocalPalette = staticCompositionLocalOf {
    LiquidPalette(
        accent = Color(0xFF0A84FF),
        bgTop = Color(0xFFDDEAF7),
        bgMid = Color(0xFFEEF4FA),
        bgBottom = Color(0xFFE5EDF5),
        textPrimary = Color(0xFF18212B),
        textSecondary = Color(0xFF6B7A8A),
        glassFill = Color.White.copy(alpha = 0.34f),
        glassBorder = Color.White.copy(alpha = 0.72f),
        success = Color(0xFF34C759),
        danger = Color(0xFFFF3B30),
        isDark = false
    )
}

fun paletteFor(settings: LiquidSettings, systemDark: Boolean): LiquidPalette {
    val accent = runCatching { Color(android.graphics.Color.parseColor(settings.accent)) }.getOrDefault(Color(0xFF0A84FF))
    val modeDark = when (settings.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK, ThemeMode.AMOLED -> true
        ThemeMode.SYSTEM -> systemDark
    }
    val amoled = settings.themeMode == ThemeMode.AMOLED
    return if (modeDark) {
        LiquidPalette(
            accent = accent,
            bgTop = if (amoled) Color(0xFF000000) else Color(0xFF0A0C10),
            bgMid = if (amoled) Color(0xFF050607) else Color(0xFF12151B),
            bgBottom = if (amoled) Color(0xFF000000) else Color(0xFF0B0E13),
            textPrimary = Color(0xFFF3F5F8),
            textSecondary = Color(0xFFA2ACB8),
            glassFill = Color.White.copy(alpha = if (amoled) 0.08f else 0.10f),
            glassBorder = Color.White.copy(alpha = 0.16f),
            success = Color(0xFF30D158),
            danger = Color(0xFFFF453A),
            isDark = true
        )
    } else {
        LiquidPalette(
            accent = accent,
            bgTop = Color(0xFFDDEAF7),
            bgMid = Color(0xFFEEF4FA),
            bgBottom = Color(0xFFE5EDF5),
            textPrimary = Color(0xFF18212B),
            textSecondary = Color(0xFF6B7A8A),
            glassFill = Color.White.copy(alpha = 0.34f),
            glassBorder = Color.White.copy(alpha = 0.72f),
            success = Color(0xFF34C759),
            danger = Color(0xFFFF3B30),
            isDark = false
        )
    }
}

@Composable
fun LiquidOSTheme(settings: LiquidSettings, content: @Composable () -> Unit) {
    val systemDark = isSystemInDarkTheme()
    val p = paletteFor(settings, systemDark)
    val scheme = if (p.isDark) darkColorScheme(primary = p.accent, background = p.bgMid, surface = p.bgMid, onPrimary = Color.White, onBackground = p.textPrimary, onSurface = p.textPrimary)
    else lightColorScheme(primary = p.accent, background = p.bgMid, surface = Color.White, onPrimary = Color.White, onBackground = p.textPrimary, onSurface = p.textPrimary)
    CompositionLocalProvider(LocalLiquidSettings provides settings, LocalPalette provides p) {
        MaterialTheme(colorScheme = scheme, typography = MaterialTheme.typography, content = content)
    }
}

fun qualityBlurDp(quality: GlassQuality, base: Float): Float = when (quality) {
    GlassQuality.PERFORMANCE -> (base * 0.35f).coerceAtLeast(2f)
    GlassQuality.BALANCED -> base
    GlassQuality.ULTRA -> (base * 1.35f).coerceAtMost(28f)
}

fun supportsLiquid(): Boolean = Build.VERSION.SDK_INT >= 31
fun supportsRefraction(): Boolean = Build.VERSION.SDK_INT >= 33
