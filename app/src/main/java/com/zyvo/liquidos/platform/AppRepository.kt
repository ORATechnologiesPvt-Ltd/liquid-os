package com.zyvo.liquidos.platform

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable

data class AppEntry(
    val label: String,
    val packageName: String,
    val icon: Drawable,
    val launchIntent: Intent
)

class AppRepository(private val context: Context) {
    fun loadApps(query: String = ""): List<AppEntry> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        return resolved
            .mapNotNull { ri ->
                val pkg = ri.activityInfo.packageName ?: return@mapNotNull null
                val label = ri.loadLabel(pm)?.toString() ?: pkg
                if (query.isNotBlank() && !label.contains(query, ignoreCase = true)) return@mapNotNull null
                val launch = pm.getLaunchIntentForPackage(pkg) ?: Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setPackage(pkg)
                AppEntry(label = label, packageName = pkg, icon = ri.loadIcon(pm), launchIntent = launch)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
}
