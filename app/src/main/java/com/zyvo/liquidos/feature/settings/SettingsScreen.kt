package com.zyvo.liquidos.feature.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyvo.liquidos.core.deviceSummary
import com.zyvo.liquidos.core.openAppSettings
import com.zyvo.liquidos.core.safeStart
import com.zyvo.liquidos.design.GlassActionButton
import com.zyvo.liquidos.design.GlassSectionTitle
import com.zyvo.liquidos.design.GlassToggleRow
import com.zyvo.liquidos.design.LocalPalette
import com.zyvo.liquidos.feature.widgets.LiquidGlassWidgetProvider
import com.zyvo.liquidos.graphics.GlassCard
import com.zyvo.liquidos.integration.shizuku.ShizukuBridge
import com.zyvo.liquidos.platform.PermissionUtils
import com.zyvo.liquidos.storage.GlassQuality
import com.zyvo.liquidos.storage.LiquidSettings
import com.zyvo.liquidos.storage.SettingsStore
import com.zyvo.liquidos.storage.ThemeMode
import kotlinx.coroutines.launch
import org.json.JSONObject
import android.provider.Settings

@Composable
fun SettingsScreen(settings: LiquidSettings, store: SettingsStore) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                val json = JSONObject().apply {
                    put("glassIntensity", settings.glassIntensity)
                    put("blurIntensity", settings.blurIntensity)
                    put("transparency", settings.transparency)
                    put("cornerRadius", settings.cornerRadius)
                    put("accent", settings.accent)
                    put("themeMode", settings.themeMode.name)
                    put("quality", settings.quality.name)
                    put("animationSpeed", settings.animationSpeed)
                    put("reduceMotion", settings.reduceMotion)
                    put("haptics", settings.haptics)
                    put("safeMode", settings.safeMode)
                }.toString(2)
                runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) }
                }
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText() ?: return@launch
                    val o = JSONObject(text)
                    store.setGlass(o.optDouble("glassIntensity", 0.72).toFloat())
                    store.setBlur(o.optDouble("blurIntensity", 0.65).toFloat())
                    store.setTransparency(o.optDouble("transparency", 0.38).toFloat())
                    store.setRadius(o.optDouble("cornerRadius", 28.0).toFloat())
                    store.setAccent(o.optString("accent", "#0A84FF"))
                    store.setTheme(runCatching { ThemeMode.valueOf(o.optString("themeMode", "LIGHT")) }.getOrDefault(ThemeMode.LIGHT))
                    store.setQuality(runCatching { GlassQuality.valueOf(o.optString("quality", "BALANCED")) }.getOrDefault(GlassQuality.BALANCED))
                    store.setAnimSpeed(o.optDouble("animationSpeed", 1.0).toFloat())
                    store.setReduceMotion(o.optBoolean("reduceMotion", false))
                    store.setHaptics(o.optBoolean("haptics", true))
                    store.setSafeMode(o.optBoolean("safeMode", false))
                }
            }
        }
    }

    val notifAccess = PermissionUtils.notificationListenerEnabled(context)
    val overlayOk = PermissionUtils.canDrawOverlays(context)
    val homeOk = PermissionUtils.isDefaultLauncher(context)
    val shizukuState = remember { ShizukuBridge.status() }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 10.dp)) {
        Text("Settings", color = p.textPrimary, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Text("Make the glass yours. Changes apply instantly.", color = p.textSecondary, fontSize = 13.sp)
        Spacer(Modifier.height(16.dp))

        GlassSectionTitle("Appearance")
        GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
            Column(Modifier.padding(16.dp)) {
                Text("Glass intensity ${(settings.glassIntensity * 100).toInt()}%", color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Slider(settings.glassIntensity, { scope.launch { store.setGlass(it) } }, colors = sliderColors(p.accent))
                Text("Blur ${(settings.blurIntensity * 100).toInt()}%", color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Slider(settings.blurIntensity, { scope.launch { store.setBlur(it) } }, colors = sliderColors(p.accent))
                Text("Transparency ${(settings.transparency * 100).toInt()}%", color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Slider(settings.transparency, { scope.launch { store.setTransparency(it) } }, colors = sliderColors(p.accent))
                Text("Corner radius ${settings.cornerRadius.toInt()}dp", color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Slider(settings.cornerRadius, { scope.launch { store.setRadius(it) } }, valueRange = 16f..36f, colors = sliderColors(p.accent))
            }
        }
        Spacer(Modifier.height(10.dp))
        GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
            Column(Modifier.padding(16.dp)) {
                Text("Accent color", color = p.textPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf("#0A84FF", "#34C759", "#FF9F0A", "#FF375F", "#AF52DE", "#64D2FF").forEach { hex ->
                        val c = runCatching { Color(android.graphics.Color.parseColor(hex)) }.getOrDefault(p.accent)
                        Box(
                            Modifier.size(34.dp).clip(CircleShape).background(c)
                                .clickable { scope.launch { store.setAccent(hex) } },
                            contentAlignment = Alignment.Center
                        ) {
                            if (settings.accent.equals(hex, true)) Box(Modifier.size(12.dp).clip(CircleShape).background(Color.White))
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("Theme", color = p.textPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { m ->
                        ChoiceChip(m.name.lowercase().replaceFirstChar { it.uppercase() }, settings.themeMode == m) {
                            scope.launch { store.setTheme(m) }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))
        GlassSectionTitle("Motion & performance")
        GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
            Column(Modifier.padding(16.dp)) {
                Text("Animation speed ${"%.1f".format(settings.animationSpeed)}x", color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Slider(settings.animationSpeed, { scope.launch { store.setAnimSpeed(it) } }, valueRange = 0.6f..1.4f, colors = sliderColors(p.accent))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassQuality.entries.forEach { q ->
                        ChoiceChip(q.name.lowercase().replaceFirstChar { it.uppercase() }, settings.quality == q) {
                            scope.launch { store.setQuality(q) }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        GlassToggleRow("Reduce motion", "Use calmer transitions and less blur load.", settings.reduceMotion, Icons.Rounded.Speed, { v -> scope.launch { store.setReduceMotion(v) } })
        Spacer(Modifier.height(10.dp))
        GlassToggleRow("Safe mode", "Turns heavy glass effects off for stability/battery.", settings.safeMode, Icons.Rounded.Security, { v -> scope.launch { store.setSafeMode(v) } })

        Spacer(Modifier.height(14.dp))
        GlassSectionTitle("System integration")
        StatusCard("Notification access", if (notifAccess) "Enabled" else "Not enabled", if (notifAccess) p.success else p.danger) { PermissionUtils.openNotificationListenerSettings(context) }
        Spacer(Modifier.height(10.dp))
        StatusCard("Overlay permission", if (overlayOk) "Granted" else "Not granted", if (overlayOk) p.success else p.danger) { PermissionUtils.openOverlaySettings(context) }
        Spacer(Modifier.height(10.dp))
        StatusCard("Default home launcher", if (homeOk) "Liquid OS is default" else "Not default (original launcher still safe)", if (homeOk) p.success else p.accent) { PermissionUtils.openHomeSettings(context) }
        Spacer(Modifier.height(10.dp))
        StatusCard("Shizuku (optional)", shizukuState, p.accent) { ShizukuBridge.requestPermission() }

        Spacer(Modifier.height(14.dp))
        GlassSectionTitle("Backup & restore")
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassActionButton("Export config", onClick = { exportLauncher.launch("liquid-os-config.json") }, modifier = Modifier.weight(1f), filled = false)
            GlassActionButton("Import config", onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) }, modifier = Modifier.weight(1f), filled = false)
        }
        Spacer(Modifier.height(10.dp))
        GlassActionButton("Reset to defaults", onClick = { scope.launch { store.resetDefaults() } }, modifier = Modifier.fillMaxWidth(), tint = p.danger, filled = false)
        Spacer(Modifier.height(10.dp))
        GlassActionButton("Open app settings", onClick = { openAppSettings(context) }, modifier = Modifier.fillMaxWidth(), filled = false)

        Spacer(Modifier.height(14.dp))
        GlassSectionTitle("About & device")
        GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Liquid OS v1.0.0", color = p.textPrimary, fontWeight = FontWeight.SemiBold)
                Text(deviceSummary(), color = p.textSecondary, fontSize = 12.sp)
                Text("No root. No bootloader unlock. No system partition changes. All advanced access is explicit and reversible.", color = p.textSecondary, fontSize = 12.sp, lineHeight = 17.sp)
            }
        }
        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun StatusCard(title: String, status: String, color: Color, onClick: () -> Unit) {
    val p = LocalPalette.current
    GlassCard(Modifier.fillMaxWidth().clickable(onClick = onClick), corner = 20.dp) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, color = p.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(status, color = color, fontSize = 12.sp)
            }
            Text("Manage", color = p.accent, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val p = LocalPalette.current
    Box(
        Modifier.clip(RoundedCornerShape(14.dp))
            .background(if (selected) p.accent else p.accent.copy(alpha = 0.10f))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(label, color = if (selected) Color.White else p.accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun sliderColors(accent: Color) = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent, inactiveTrackColor = accent.copy(alpha = 0.18f))
