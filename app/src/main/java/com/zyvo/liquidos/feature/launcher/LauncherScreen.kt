package com.zyvo.liquidos.feature.launcher

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.zyvo.liquidos.MainActivity
import com.zyvo.liquidos.core.safeStart
import com.zyvo.liquidos.design.LocalPalette
import com.zyvo.liquidos.graphics.GlassCard
import com.zyvo.liquidos.graphics.liquidGlass
import com.zyvo.liquidos.platform.AppEntry
import com.zyvo.liquidos.platform.AppRepository
import com.zyvo.liquidos.storage.LiquidSettings
import com.zyvo.liquidos.storage.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun LauncherScreen(settings: LiquidSettings, store: SettingsStore) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val repo = remember { AppRepository(context) }
    var query by remember { mutableStateOf("") }
    var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    LaunchedEffect(query) {
        loading = true
        apps = withContext(Dispatchers.IO) { repo.loadApps(query) }
        loading = false
    }

    val dock = apps.take(4)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Liquid Home", color = p.textPrimary, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Text("Your apps, in glass.", color = p.textSecondary, fontSize = 13.sp)
            }
            Box(
                Modifier.size(42.dp).liquidGlass(CircleShape).clip(CircleShape)
                    .clickable { safeStart(context, Intent(context, MainActivity::class.java)) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Settings, null, tint = p.accent)
            }
        }
        Spacer(Modifier.height(14.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search apps", color = p.textSecondary) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = p.textSecondary) },
            singleLine = true,
            shape = RoundedCornerShape(20.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = p.accent.copy(alpha = 0.5f),
                unfocusedBorderColor = p.glassBorder,
                focusedContainerColor = p.glassFill,
                unfocusedContainerColor = p.glassFill,
                focusedTextColor = p.textPrimary,
                unfocusedTextColor = p.textPrimary,
                cursorColor = p.accent
            )
        )

        Spacer(Modifier.height(14.dp))

        if (loading) {
            GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
                Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                    Text("Loading apps…", color = p.textSecondary)
                }
            }
        } else if (apps.isEmpty()) {
            GlassCard(Modifier.fillMaxWidth(), corner = 22.dp) {
                Column(Modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("No apps found", color = p.textPrimary, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("Try a different search.", color = p.textSecondary, fontSize = 12.sp)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(apps, key = { it.packageName }) { app ->
                    AppIconItem(app = app, onLaunch = { safeStart(context, app.launchIntent, "Can't open ${app.label}") }, onLongPress = {
                        safeStart(context, Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${app.packageName}")))
                    })
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        GlassCard(modifier = Modifier.fillMaxWidth(), corner = 30.dp) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dock.forEach { app ->
                    val bmp = remember(app.packageName) { app.icon.toBitmap(96, 96).asImageBitmap() }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(64.dp).clickable {
                        safeStart(context, app.launchIntent, "Can't open ${app.label}")
                    }) {
                        Image(bitmap = bmp, contentDescription = app.label, modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)))
                        Spacer(Modifier.height(4.dp))
                        Text(app.label, color = p.textPrimary, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                    }
                }
                if (dock.isEmpty()) {
                    Text("Dock will show your apps", color = p.textSecondary, fontSize = 12.sp)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("Long-press an app for App Info. Set Liquid OS as default Home in Settings for full launcher mode.", color = p.textSecondary, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun AppIconItem(app: AppEntry, onLaunch: () -> Unit, onLongPress: () -> Unit) {
    val p = LocalPalette.current
    val bmp = remember(app.packageName) { app.icon.toBitmap(96, 96).asImageBitmap() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .pointerInput(app.packageName) {
                detectTapGestures(onTap = { onLaunch() }, onLongPress = { onLongPress() })
            }
            .padding(vertical = 4.dp)
    ) {
        Box(
            Modifier
                .size(56.dp)
                .liquidGlass(RoundedCornerShape(18.dp))
                .clip(RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(bitmap = bmp, contentDescription = app.label, modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)))
        }
        Spacer(Modifier.height(6.dp))
        Text(app.label, color = p.textPrimary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
    }
}
