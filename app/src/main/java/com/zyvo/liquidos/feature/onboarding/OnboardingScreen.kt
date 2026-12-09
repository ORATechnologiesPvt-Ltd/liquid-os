package com.zyvo.liquidos.feature.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyvo.liquidos.core.deviceSummary
import com.zyvo.liquidos.design.GlassActionButton
import com.zyvo.liquidos.design.LocalPalette
import com.zyvo.liquidos.graphics.GlassCard
import com.zyvo.liquidos.platform.PermissionUtils
import com.zyvo.liquidos.storage.LiquidSettings
import com.zyvo.liquidos.storage.SettingsStore
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(onDone: () -> Unit, settings: LiquidSettings, store: SettingsStore) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val notifPerm = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val asked = remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = p.accent, modifier = Modifier.size(42.dp))
        Text("Liquid OS", color = p.textPrimary, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
        Text("Apple-style liquid glass for your Android. No root, no unlock, fully reversible.", color = p.textSecondary, fontSize = 15.sp, lineHeight = 22.sp)

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Security, null, tint = p.accent)
                    Spacer(Modifier.size(10.dp))
                    Text("Safe by design", color = p.textPrimary, fontWeight = FontWeight.SemiBold)
                }
                Text("• No root / no system partition changes\n• Every permission needs your consent\n• Original launcher can be restored anytime\n• Notification data stays on-device", color = p.textSecondary, fontSize = 13.sp, lineHeight = 19.sp)
                Text("Device: ${deviceSummary()}", color = p.textSecondary, fontSize = 12.sp)
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Recommended setup", color = p.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                SetupRow(Icons.Rounded.Notifications, "Notification access", "Show glass notification cards (optional)") {
                    if (Build.VERSION.SDK_INT >= 33 && !PermissionUtils.hasPostNotifications(context)) {
                        notifPerm.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        PermissionUtils.openNotificationListenerSettings(context)
                    }
                }
                SetupRow(Icons.Rounded.Home, "Set Liquid Home as launcher", "For the custom home screen (optional)") {
                    PermissionUtils.openHomeSettings(context)
                }
            }
        }

        Text("You can skip setup now and enable features later from Settings.", color = p.textSecondary, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        GlassActionButton("Enter Liquid OS", onClick = {
            scope.launch { store.setOnboardingDone(true) }
            onDone()
        }, modifier = Modifier.fillMaxWidth().height(52.dp))
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun SetupRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, sub: String, onClick: () -> Unit) {
    val p = LocalPalette.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = p.accent, modifier = Modifier.size(22.dp))
        Spacer(Modifier.size(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = p.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Text(sub, color = p.textSecondary, fontSize = 12.sp)
        }
        GlassActionButton("Open", onClick = onClick, filled = false)
    }
}
