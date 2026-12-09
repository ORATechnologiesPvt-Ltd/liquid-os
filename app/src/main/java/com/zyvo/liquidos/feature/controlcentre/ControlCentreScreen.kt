package com.zyvo.liquidos.feature.controlcentre

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.provider.Settings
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyvo.liquidos.core.safeStart
import com.zyvo.liquidos.design.LocalPalette
import com.zyvo.liquidos.graphics.GlassCard
import com.zyvo.liquidos.platform.PermissionUtils
import com.zyvo.liquidos.storage.LiquidSettings
import com.zyvo.liquidos.storage.SettingsStore
import com.zyvo.liquidos.design.GlassActionButton
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ControlCentreScreen(settings: LiquidSettings, store: SettingsStore) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val audio = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    val wifi = remember { context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager }

    var brightness by remember {
        mutableFloatStateOf(
            runCatching {
                Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS) / 255f
            }.getOrDefault(0.6f)
        )
    }
    var mediaVol by remember {
        mutableFloatStateOf(audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat() / audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1))
    }
    var ringVol by remember {
        mutableFloatStateOf(audio.getStreamVolume(AudioManager.STREAM_RING).toFloat() / audio.getStreamMaxVolume(AudioManager.STREAM_RING).coerceAtLeast(1))
    }
    var batteryPct by remember { mutableIntStateOf(0) }
    var wifiOn by remember { mutableStateOf(runCatching { wifi.isWifiEnabled }.getOrDefault(false)) }

    DisposableEffect(Unit) {
        val filter = android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(c: Context?, i: Intent?) {
                val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
                val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
                if (level >= 0 && scale > 0) batteryPct = (level * 100 / scale)
            }
        }
        val sticky = context.registerReceiver(receiver, filter)
        sticky?.let { receiver.onReceive(context, it) }
        onDispose { runCatching { context.unregisterReceiver(receiver) } }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text("Control Centre", color = p.textPrimary, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Text("Quick controls in liquid glass. Real system changes only happen through supported Android panels.", color = p.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(18.dp))

        FlowRow(maxItemsInEachRow = 2, horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ControlTile("Wi-Fi", if (wifiOn) "On (open panel)" else "Off (open panel)", if (wifiOn) Icons.Rounded.Wifi else Icons.Rounded.WifiOff, wifiOn, Modifier.weight(1f)) {
                val intent = if (android.os.Build.VERSION.SDK_INT >= 29) Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY) else Intent(Settings.ACTION_WIFI_SETTINGS)
                safeStart(context, intent, "Wi-Fi panel not available")
            }
            ControlTile("Bluetooth", "Open panel", Icons.Rounded.Bluetooth, false, Modifier.weight(1f)) {
                val ok = runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
                if (!ok) safeStart(context, Intent(Settings.ACTION_SETTINGS), "Bluetooth settings not available")
            }
            ControlTile("Airplane", "Open settings", Icons.Rounded.AirplanemodeActive, false, Modifier.weight(1f)) {
                safeStart(context, Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS), "Not available")
            }
            ControlTile("Flashlight", "Open camera/torch", Icons.Rounded.FlashlightOn, false, Modifier.weight(1f)) {
                val cam = Intent("android.media.action.STILL_IMAGE_CAMERA")
                val ok = runCatching { context.startActivity(cam.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess
                if (!ok) safeStart(context, Intent(Settings.ACTION_SETTINGS), "No camera app found")
            }
            ControlTile("Do Not Disturb", "Open panel", Icons.Rounded.DarkMode, false, Modifier.weight(1f)) {
                safeStart(context, Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS), "DND settings not available")
            }
            ControlTile("Lock / Timeout", "Screen settings", Icons.Rounded.Lock, false, Modifier.weight(1f)) {
                safeStart(context, Intent(Settings.ACTION_DISPLAY_SETTINGS), "Not available")
            }
        }

        Spacer(Modifier.height(16.dp))
        GlassCard(modifier = Modifier.fillMaxWidth(), corner = 24.dp) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Brightness6, null, tint = p.accent)
                    Spacer(Modifier.width(10.dp))
                    Text("Brightness", color = p.textPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.weight(1f))
                    Text("${(brightness * 100).toInt()}%", color = p.textSecondary, fontSize = 12.sp)
                }
                Slider(
                    value = brightness,
                    onValueChange = {
                        brightness = it
                        val canWrite = Settings.System.canWrite(context)
                        if (canWrite) {
                            runCatching {
                                Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
                                Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, (it * 255).toInt().coerceIn(1, 255))
                            }
                        }
                    },
                    colors = SliderDefaults.colors(thumbColor = p.accent, activeTrackColor = p.accent, inactiveTrackColor = p.textSecondary.copy(alpha = 0.2f))
                )
                val canWrite = Settings.System.canWrite(context)
                Text(
                    if (canWrite) "System brightness control is enabled." else "To change real brightness from here, allow 'Modify system settings' for Liquid OS.",
                    color = p.textSecondary, fontSize = 11.sp, lineHeight = 15.sp
                )
                if (!canWrite) {
                    Spacer(Modifier.height(8.dp))
                    GlassActionButton("Allow brightness control", onClick = {
                        safeStart(context, Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).setData(android.net.Uri.parse("package:${context.packageName}")))
                    }, filled = false)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassCard(modifier = Modifier.fillMaxWidth(), corner = 24.dp) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.VolumeUp, null, tint = p.accent)
                    Spacer(Modifier.width(10.dp))
                    Text("Volume", color = p.textPrimary, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(10.dp))
                Text("Media ${(mediaVol * 100).toInt()}%", color = p.textSecondary, fontSize = 12.sp)
                Slider(value = mediaVol, onValueChange = {
                    mediaVol = it
                    val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                    audio.setStreamVolume(AudioManager.STREAM_MUSIC, (it * max).toInt().coerceIn(0, max), 0)
                }, colors = SliderDefaults.colors(thumbColor = p.accent, activeTrackColor = p.accent, inactiveTrackColor = p.textSecondary.copy(alpha = 0.2f)))
                Text("Ring ${(ringVol * 100).toInt()}%", color = p.textSecondary, fontSize = 12.sp)
                Slider(value = ringVol, onValueChange = {
                    ringVol = it
                    val max = audio.getStreamMaxVolume(AudioManager.STREAM_RING)
                    audio.setStreamVolume(AudioManager.STREAM_RING, (it * max).toInt().coerceIn(0, max), 0)
                }, colors = SliderDefaults.colors(thumbColor = p.accent, activeTrackColor = p.accent, inactiveTrackColor = p.textSecondary.copy(alpha = 0.2f)))
            }
        }

        Spacer(Modifier.height(12.dp))
        GlassCard(modifier = Modifier.fillMaxWidth(), corner = 22.dp) {
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Battery", color = p.textSecondary, fontSize = 12.sp)
                    Text("$batteryPct%", color = p.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text("Status shown locally. System toggles open official Android panels (safe, no fake toggles).", color = p.textSecondary, fontSize = 11.sp, lineHeight = 15.sp)
                }
                GlassActionButton("System settings", onClick = { safeStart(context, Intent(Settings.ACTION_SETTINGS)) }, filled = false)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ControlTile(title: String, subtitle: String, icon: ImageVector, active: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    GlassCard(modifier = modifier.height(108.dp).clickable(onClick = onClick), corner = 22.dp) {
        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(if (active) p.accent else p.accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = if (active) androidx.compose.ui.graphics.Color.White else p.accent, modifier = Modifier.size(18.dp))
            }
            Column {
                Text(title, color = p.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = p.textSecondary, fontSize = 10.sp, lineHeight = 13.sp)
            }
        }
    }
}
