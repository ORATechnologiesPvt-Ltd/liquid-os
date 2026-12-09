package com.zyvo.liquidos.feature.notifications

import android.text.format.DateUtils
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyvo.liquidos.design.GlassActionButton
import com.zyvo.liquidos.design.LocalPalette
import com.zyvo.liquidos.graphics.GlassCard
import com.zyvo.liquidos.integration.notifications.NotificationStore
import com.zyvo.liquidos.platform.PermissionUtils
import com.zyvo.liquidos.storage.LiquidSettings

@Composable
fun NotificationsScreen(settings: LiquidSettings) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val enabled = remember { PermissionUtils.notificationListenerEnabled(context) }
    val items by NotificationStore.items.collectAsState()

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 10.dp)) {
        Text("Notifications", color = p.textPrimary, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Text("Glass notification cards. Data stays on-device, never uploaded.", color = p.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(16.dp))

        if (!enabled) {
            GlassCard(Modifier.fillMaxWidth(), corner = 24.dp) {
                Column(Modifier.padding(18.dp), horizontalAlignment = Alignment.Start) {
                    Icon(Icons.Rounded.NotificationsActive, null, tint = p.accent, modifier = Modifier.size(30.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("Notification access needed", color = p.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Liquid OS needs Notification Access to mirror your notifications in glass style. We only display them locally on your device.", color = p.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(14.dp))
                    GlassActionButton("Allow notification access", onClick = { PermissionUtils.openNotificationListenerSettings(context) })
                }
            }
            return
        }

        if (items.isEmpty()) {
            Spacer(Modifier.height(60.dp))
            GlassCard(Modifier.fillMaxWidth(), corner = 24.dp) {
                Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.Notifications, null, tint = p.accent, modifier = Modifier.size(40.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("No notifications yet", color = p.textPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("New notifications will appear here as glass cards.", color = p.textSecondary, fontSize = 13.sp)
                }
            }
            return
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(items, key = { it.key }) { n ->
                GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
                    Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.Top) {
                        Box(Modifier.size(38.dp).clip(CircleShape).background(p.accent.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
                            Text(n.packageName.take(1).uppercase(), color = p.accent, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Text(n.title, color = p.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    DateUtils.getRelativeTimeSpanString(n.time, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString(),
                                    color = p.textSecondary, fontSize = 10.sp
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(n.text.ifBlank { n.packageName }, color = p.textSecondary, fontSize = 12.sp, lineHeight = 16.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(6.dp))
                            Text(n.packageName.substringAfterLast('.'), color = p.accent.copy(alpha = 0.9f), fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
