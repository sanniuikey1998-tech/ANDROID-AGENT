package com.example.discovery

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.util.Log

data class InstalledApp(
    val appName: String,
    val packageName: String,
    val isSystemApp: Boolean
)

class AppDiscoveryManager(private val context: Context) {

    private val commonPackageAliases = mapOf(
        "youtube" to "com.google.android.youtube",
        "chrome" to "com.android.chrome",
        "google chrome" to "com.android.chrome",
        "settings" to "com.android.settings",
        "camera" to "com.google.android.GoogleCamera",
        "maps" to "com.google.android.apps.maps",
        "google maps" to "com.google.android.apps.maps",
        "whatsapp" to "com.whatsapp",
        "gmail" to "com.google.android.gm",
        "play store" to "com.android.vending",
        "spotify" to "com.spotify.music",
        "photos" to "com.google.android.apps.photos",
        "messages" to "com.google.android.apps.messaging",
        "contacts" to "com.google.android.contacts",
        "clock" to "com.google.android.deskclock",
        "calculator" to "com.google.android.calculator",
        "files" to "com.google.android.documentsui"
    )

    fun getInstalledApps(): List<InstalledApp> {
        val packageManager = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = try {
            packageManager.queryIntentActivities(mainIntent, 0)
        } catch (e: Exception) {
            emptyList()
        }

        val appList = mutableListOf<InstalledApp>()
        for (info in resolveInfos) {
            val pkg = info.activityInfo.packageName
            val label = info.loadLabel(packageManager).toString()
            val isSystem = (info.activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            appList.add(InstalledApp(appName = label, packageName = pkg, isSystemApp = isSystem))
        }
        return appList.distinctBy { it.packageName }
    }

    fun findPackageForQuery(query: String): String? {
        val clean = query.trim().lowercase()

        // 1. Check known aliases
        if (commonPackageAliases.containsKey(clean)) {
            return commonPackageAliases[clean]
        }
        for ((alias, pkg) in commonPackageAliases) {
            if (clean.contains(alias)) return pkg
        }

        // 2. Search installed apps
        val apps = getInstalledApps()
        val exact = apps.firstOrNull { it.appName.equals(clean, ignoreCase = true) }
        if (exact != null) return exact.packageName

        val contains = apps.firstOrNull { it.appName.contains(clean, ignoreCase = true) }
        if (contains != null) return contains.packageName

        val partial = apps.firstOrNull { clean.contains(it.appName.lowercase()) }
        if (partial != null) return partial.packageName

        return null
    }

    fun getAppNameFromPackage(packageName: String): String {
        return try {
            val pm = context.packageManager
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        } catch (e: Exception) {
            packageName.substringAfterLast(".").replaceFirstChar { it.uppercase() }
        }
    }

    fun launchApp(packageName: String): Boolean {
        return try {
            val intent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                true
            } else {
                Log.w("AppDiscovery", "No launch intent for package: $packageName")
                false
            }
        } catch (e: Exception) {
            Log.e("AppDiscovery", "Failed to launch $packageName", e)
            false
        }
    }
}
