package com.zyvo.liquidos.integration.shizuku

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

object ShizukuBridge {
    fun status(): String {
        return runCatching {
            if (!Shizuku.pingBinder()) return "Not running (optional)"
            val granted = if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) "permission granted" else "permission not granted"
            "Running (uid ${Shizuku.getUid()}), $granted"
        }.getOrElse { "Unavailable on this device (${it.javaClass.simpleName})" }
    }

    fun requestPermission() {
        runCatching {
            if (Shizuku.pingBinder() && Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(1001)
            }
        }
    }
}
