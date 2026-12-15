package com.example.data.apps

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppFilterItem(
    val packageName: String,
    val label: String,
    val categoryHint: String
)

class InstalledAppsRepository(private val context: Context) {

    suspend fun getSelectableApps(): List<AppFilterItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        val installed = resolved.mapNotNull { info ->
            val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
            if (pkg == context.packageName) return@mapNotNull null
            val label = info.loadLabel(pm).toString().takeIf { it.isNotBlank() } ?: pkg
            AppFilterItem(
                packageName = pkg,
                label = label,
                categoryHint = hintForPackage(pkg)
            )
        }

        // Ensure key messaging/social apps appear cleanly even if not installed on emulator
        val wellKnown = listOf(
            AppFilterItem("com.whatsapp", "WhatsApp", "Messaging"),
            AppFilterItem("com.instagram.android", "Instagram", "Social"),
            AppFilterItem("com.google.android.apps.messaging", "Messages (SMS)", "SMS"),
            AppFilterItem("org.telegram.messenger", "Telegram", "Messaging"),
            AppFilterItem("com.google.android.gm", "Gmail", "Email")
        )

        val merged = linkedMapOf<String, AppFilterItem>()
        wellKnown.forEach { merged[it.packageName] = it }
        installed.forEach { merged[it.packageName] = it }
        merged.values.sortedWith(
            compareByDescending<AppFilterItem> { it.categoryHint != "App" }
                .thenBy { it.label.lowercase() }
        )
    }

    private fun hintForPackage(pkg: String): String = when {
        pkg.contains("whatsapp", ignoreCase = true) -> "Messaging"
        pkg.contains("instagram", ignoreCase = true) -> "Social"
        pkg.contains("messaging", ignoreCase = true) || pkg.contains("mms", ignoreCase = true) -> "SMS"
        pkg.contains("telegram", ignoreCase = true) -> "Messaging"
        pkg.contains("gm", ignoreCase = true) || pkg.contains("mail", ignoreCase = true) -> "Email"
        else -> "App"
    }
}
