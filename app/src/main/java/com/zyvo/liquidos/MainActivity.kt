package com.zyvo.liquidos

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zyvo.liquidos.design.LiquidOSTheme
import com.zyvo.liquidos.feature.LiquidAppRoot
import com.zyvo.liquidos.storage.SettingsStore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val store = (application as LiquidOSApp).settings
        setContent {
            val settings by store.flow.collectAsStateWithLifecycle(initialValue = com.zyvo.liquidos.storage.LiquidSettings())
            LiquidOSTheme(settings = settings) {
                Surface(modifier = Modifier.fillMaxSize(), color = androidx.compose.ui.graphics.Color.Transparent) {
                    LiquidAppRoot(settings = settings, store = store)
                }
            }
        }
    }
}
