package com.zyvo.liquidos.feature.launcher

import android.content.Intent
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
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyvo.liquidos.design.GlassActionButton
import com.zyvo.liquidos.design.LocalPalette
import com.zyvo.liquidos.design.StatPill
import com.zyvo.liquidos.graphics.GlassCard
import com.zyvo.liquidos.platform.PermissionUtils
import com.zyvo.liquidos.storage.LiquidSettings
import com.zyvo.liquidos.storage.SettingsStore

@Composable
fun HomeDashboard(
    settings: LiquidSettings,
    store: SettingsStore,
    onOpenControl: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val notifOk = remember { PermissionUtils.notificationListenerEnabled(context) }
    val homeOk = remember { PermissionUtils.isDefaultLauncher(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp)
    ) {
        Text("Good evening", color = p.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
        Text("Liquid OS", color = p.textPrimary, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold)
        Text("Your device, beautifully fluid.", color = p.textSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(18.dp))

        GlassCard(modifier = Modifier.fillMaxWidth(), corner = 26.dp) {
            Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Glass mode active", color = p.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Launcher, control centre, alerts and widgets — one Apple-like liquid style.", color = p.textSecondary, fontSize = 12.sp, lineHeight = 17.sp)
                }
                Box(
                    Modifier.clip(RoundedCornerShape(14.dp)).background(p.accent.copy(alpha = 0.14f)).padding(horizontal = 12.dp, vertical = 8.dp)
                ) { Text("LIVE", color = p.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
        }

        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatPill("Blur", "${(settings.blurIntensity * 100).toInt()}%", Modifier.weight(1f))
            StatPill("Motion", if (settings.reduceMotion) "Reduced" else "Smooth", Modifier.weight(1f))
            StatPill("Mode", settings.quality.name.lowercase().replaceFirstChar { it.uppercase() }, Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))
        Text("MODULES", color = p.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp)
        Spacer(Modifier.height(10.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ModuleCard("Home", "Glass launcher & dock", Icons.Rounded.Apps, if (homeOk) "ON" else "SETUP", Modifier.weight(1f)) {
                context.startActivity(Intent(context, LauncherActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            ModuleCard("Control", "Quick tiles & sliders", Icons.Rounded.Tune, "ON", Modifier.weight(1f), onOpenControl)
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ModuleCard("Alerts", "Glass notifications", Icons.Rounded.Notifications, if (notifOk) "ON" else "SETUP", Modifier.weight(1f)) {
                if (!notifOk) PermissionUtils.openNotificationListenerSettings(context) else onOpenSettings()
            }
            ModuleCard("Widgets", "Clock & system glance", Icons.Rounded.Widgets, "ADD", Modifier.weight(1f), onOpenSettings)
        }

        Spacer(Modifier.height(20.dp))
        GlassCard(modifier = Modifier.fillMaxWidth(), corner = 22.dp) {
            Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(p.accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.Palette, null, tint = p.accent)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Personalize the glass", color = p.textPrimary, fontWeight = FontWeight.SemiBold)
                    Text("Accent, blur, transparency, motion, safe mode", color = p.textSecondary, fontSize = 12.sp)
                }
                Icon(Icons.Rounded.ChevronRight, null, tint = p.textSecondary)
            }
        }

        Spacer(Modifier.height(14.dp))
        GlassActionButton("Open Control Centre", onClick = onOpenControl, modifier = Modifier.fillMaxWidth().height(52.dp))
        Spacer(Modifier.height(10.dp))
        GlassActionButton("Appearance & Settings", onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().height(52.dp), filled = false)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ModuleCard(title: String, sub: String, icon: androidx.compose.ui.graphics.vector.ImageVector, badge: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val p = LocalPalette.current
    GlassCard(modifier = modifier.clickable(onClick = onClick), corner = 22.dp) {
        Column(Modifier.fillMaxWidth().padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Box(Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(p.accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = p.accent, modifier = Modifier.size(18.dp))
                }
                Box(Modifier.clip(RoundedCornerShape(10.dp)).background(p.accent.copy(alpha = 0.12f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Text(badge, color = p.accent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(title, color = p.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(3.dp))
            Text(sub, color = p.textSecondary, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}
