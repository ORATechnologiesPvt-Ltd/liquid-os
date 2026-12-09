package com.zyvo.liquidos.feature

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyvo.liquidos.design.LocalPalette
import com.zyvo.liquidos.feature.controlcentre.ControlCentreScreen
import com.zyvo.liquidos.feature.launcher.HomeDashboard
import com.zyvo.liquidos.feature.notifications.NotificationsScreen
import com.zyvo.liquidos.feature.onboarding.OnboardingScreen
import com.zyvo.liquidos.feature.settings.SettingsScreen
import com.zyvo.liquidos.graphics.GlassBackground
import com.zyvo.liquidos.graphics.liquidGlass
import com.zyvo.liquidos.storage.LiquidSettings
import com.zyvo.liquidos.storage.SettingsStore
import kotlinx.coroutines.launch

private data class Tab(val label: String, val icon: ImageVector)

@Composable
fun LiquidAppRoot(settings: LiquidSettings, store: SettingsStore) {
    val scope = rememberCoroutineScope()
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf(
        Tab("Home", Icons.Rounded.Home),
        Tab("Control", Icons.Rounded.Tune),
        Tab("Alerts", Icons.Rounded.Notifications),
        Tab("Settings", Icons.Rounded.Settings),
    )
    val p = LocalPalette.current

    if (!settings.onboardingDone) {
        GlassBackground(Modifier.fillMaxSize()) {
            OnboardingScreen(
                onDone = { scope.launch { store.setOnboardingDone(true) } },
                settings = settings,
                store = store
            )
        }
        return
    }

    GlassBackground(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .liquidGlass(RoundedCornerShape(28.dp))
                            .clip(RoundedCornerShape(28.dp))
                            .padding(horizontal = 10.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEachIndexed { index, t ->
                            val selected = tab == index
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { tab = index }
                                    .padding(vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(t.icon, contentDescription = t.label, tint = if (selected) p.accent else p.textSecondary, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.height(4.dp))
                                Text(t.label, fontSize = 10.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, color = if (selected) p.accent else p.textSecondary)
                                Spacer(Modifier.height(4.dp))
                                Box(Modifier.width(18.dp).height(3.dp).clip(CircleShape).background(if (selected) p.accent else Color.Transparent))
                            }
                        }
                    }
                }
            }
        ) { inner ->
            Box(Modifier.fillMaxSize().padding(inner).statusBarsPadding()) {
                AnimatedContent(
                    targetState = tab,
                    transitionSpec = {
                        if (targetState > initialState) {
                            (slideInHorizontally { it / 10 } + fadeIn()) togetherWith (slideOutHorizontally { -it / 10 } + fadeOut())
                        } else {
                            (slideInHorizontally { -it / 10 } + fadeIn()) togetherWith (slideOutHorizontally { it / 10 } + fadeOut())
                        }
                    },
                    label = "tab"
                ) { t ->
                    when (t) {
                        0 -> HomeDashboard(settings = settings, store = store, onOpenControl = { tab = 1 }, onOpenSettings = { tab = 3 })
                        1 -> ControlCentreScreen(settings = settings, store = store)
                        2 -> NotificationsScreen(settings = settings)
                        3 -> SettingsScreen(settings = settings, store = store)
                    }
                }
            }
        }
    }
}
