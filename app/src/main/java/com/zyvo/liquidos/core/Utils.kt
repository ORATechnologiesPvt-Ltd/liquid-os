package com.zyvo.liquidos.core

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.ui.graphics.Color

fun Color.Companion.fromHex(hex: String, fallback: Color = Color(0xFF0A84FF)): Color = runCatching {
    val clean = hex.removePrefix("#")
    val argb = when (clean.length) {
        6 -> 0xFF000000.toInt() or clean.toLong(16).toInt()
        8 -> clean.toLong(16).toInt()
        else -> return fallback
    }
    Color(argb)
}.getOrDefault(fallback)

fun openAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    context.startActivity(intent)
}

fun safeStart(context: Context, intent: Intent, failMsg: String = "Not available on this device") {
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .onFailure { Toast.makeText(context, failMsg, Toast.LENGTH_SHORT).show() }
}

fun deviceSummary(): String = "${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
