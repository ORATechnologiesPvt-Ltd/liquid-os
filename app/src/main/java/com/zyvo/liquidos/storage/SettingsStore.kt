package com.zyvo.liquidos.storage

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "liquid_settings")

enum class GlassQuality { PERFORMANCE, BALANCED, ULTRA }
enum class ThemeMode { LIGHT, DARK, AMOLED, SYSTEM }

data class LiquidSettings(
    val glassIntensity: Float = 0.72f,
    val blurIntensity: Float = 0.65f,
    val transparency: Float = 0.38f,
    val cornerRadius: Float = 28f,
    val accent: String = "#0A84FF",
    val themeMode: ThemeMode = ThemeMode.LIGHT,
    val quality: GlassQuality = GlassQuality.BALANCED,
    val animationSpeed: Float = 1.0f,
    val reduceMotion: Boolean = false,
    val haptics: Boolean = true,
    val safeMode: Boolean = false,
    val onboardingDone: Boolean = false,
    val launcherHintsDismissed: Boolean = false,
    val wallpaperUri: String = ""
)

class SettingsStore(private val context: Context) {
    private object K {
        val GLASS = floatPreferencesKey("glass_intensity")
        val BLUR = floatPreferencesKey("blur_intensity")
        val TRANS = floatPreferencesKey("transparency")
        val RADIUS = floatPreferencesKey("corner_radius")
        val ACCENT = stringPreferencesKey("accent")
        val THEME = stringPreferencesKey("theme_mode")
        val QUALITY = stringPreferencesKey("quality")
        val ANIM = floatPreferencesKey("anim_speed")
        val REDUCE = booleanPreferencesKey("reduce_motion")
        val HAPTICS = booleanPreferencesKey("haptics")
        val SAFE = booleanPreferencesKey("safe_mode")
        val ONBOARD = booleanPreferencesKey("onboarding_done")
        val HINTS = booleanPreferencesKey("launcher_hints")
        val WALL = stringPreferencesKey("wallpaper_uri")
    }

    val flow: Flow<LiquidSettings> = context.dataStore.data.map { p ->
        LiquidSettings(
            glassIntensity = p[K.GLASS] ?: 0.72f,
            blurIntensity = p[K.BLUR] ?: 0.65f,
            transparency = p[K.TRANS] ?: 0.38f,
            cornerRadius = p[K.RADIUS] ?: 28f,
            accent = p[K.ACCENT] ?: "#0A84FF",
            themeMode = runCatching { ThemeMode.valueOf(p[K.THEME] ?: "LIGHT") }.getOrDefault(ThemeMode.LIGHT),
            quality = runCatching { GlassQuality.valueOf(p[K.QUALITY] ?: "BALANCED") }.getOrDefault(GlassQuality.BALANCED),
            animationSpeed = p[K.ANIM] ?: 1.0f,
            reduceMotion = p[K.REDUCE] ?: false,
            haptics = p[K.HAPTICS] ?: true,
            safeMode = p[K.SAFE] ?: false,
            onboardingDone = p[K.ONBOARD] ?: false,
            launcherHintsDismissed = p[K.HINTS] ?: false,
            wallpaperUri = p[K.WALL] ?: ""
        )
    }

    suspend fun setGlass(v: Float) = context.dataStore.edit { it[K.GLASS] = v }
    suspend fun setBlur(v: Float) = context.dataStore.edit { it[K.BLUR] = v }
    suspend fun setTransparency(v: Float) = context.dataStore.edit { it[K.TRANS] = v }
    suspend fun setRadius(v: Float) = context.dataStore.edit { it[K.RADIUS] = v }
    suspend fun setAccent(v: String) = context.dataStore.edit { it[K.ACCENT] = v }
    suspend fun setTheme(v: ThemeMode) = context.dataStore.edit { it[K.THEME] = v.name }
    suspend fun setQuality(v: GlassQuality) = context.dataStore.edit { it[K.QUALITY] = v.name }
    suspend fun setAnimSpeed(v: Float) = context.dataStore.edit { it[K.ANIM] = v }
    suspend fun setReduceMotion(v: Boolean) = context.dataStore.edit { it[K.REDUCE] = v }
    suspend fun setHaptics(v: Boolean) = context.dataStore.edit { it[K.HAPTICS] = v }
    suspend fun setSafeMode(v: Boolean) = context.dataStore.edit { it[K.SAFE] = v }
    suspend fun setOnboardingDone(v: Boolean) = context.dataStore.edit { it[K.ONBOARD] = v }
    suspend fun setWallpaper(v: String) = context.dataStore.edit { it[K.WALL] = v }

    suspend fun resetDefaults() = context.dataStore.edit {
        it.clear()
        it[K.ONBOARD] = true
    }

}
