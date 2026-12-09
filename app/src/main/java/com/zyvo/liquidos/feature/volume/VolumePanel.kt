package com.zyvo.liquidos.feature.volume

import android.content.Context
import android.media.AudioManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.RingVolume
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyvo.liquidos.design.LocalPalette
import com.zyvo.liquidos.graphics.GlassCard

@Composable
fun VolumePanel(modifier: Modifier = Modifier) {
    val p = LocalPalette.current
    val context = LocalContext.current
    val audio = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    GlassCard(modifier = modifier.fillMaxWidth(), corner = 24.dp) {
        Column(Modifier.padding(16.dp)) {
            Text("Volume", color = p.textPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(8.dp))
            VolumeRow("Media", Icons.Rounded.MusicNote, AudioManager.STREAM_MUSIC, audio)
            VolumeRow("Ring", Icons.Rounded.RingVolume, AudioManager.STREAM_RING, audio)
            VolumeRow("Notifications", Icons.Rounded.Notifications, AudioManager.STREAM_NOTIFICATION, audio)
            VolumeRow("Alarm", Icons.Rounded.Alarm, AudioManager.STREAM_ALARM, audio)
        }
    }
}

@Composable
private fun VolumeRow(label: String, icon: ImageVector, stream: Int, audio: AudioManager) {
    val p = LocalPalette.current
    val max = audio.getStreamMaxVolume(stream).coerceAtLeast(1)
    val state = remember(stream) { mutableFloatStateOf(audio.getStreamVolume(stream).toFloat() / max) }
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = p.accent)
            Spacer(Modifier.width(10.dp))
            Text(label, color = p.textPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
            Text("${(state.floatValue * 100).toInt()}%", color = p.textSecondary, fontSize = 11.sp)
        }
        Slider(
            value = state.floatValue,
            onValueChange = {
                state.floatValue = it
                audio.setStreamVolume(stream, (it * max).toInt().coerceIn(0, max), 0)
            },
            colors = SliderDefaults.colors(thumbColor = p.accent, activeTrackColor = p.accent, inactiveTrackColor = p.textSecondary.copy(alpha = 0.2f))
        )
    }
}
