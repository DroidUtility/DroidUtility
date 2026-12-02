package com.frostre1997.droidutility.engine

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.frostre1997.droidutility.ShizukuShellManager
import com.frostre1997.droidutility.data.BloatAppModel
import com.frostre1997.droidutility.data.UadRepository
import android.util.Log

data class DebloatResult(
    val packageName: String,
    val action: String,
    val success: Boolean,
    val message: String
)

object DebloatEngine {
    private const val TAG = "DebloatEngine"

    suspend fun disablePackage(packageName: String): DebloatResult {
        if (!ShizukuShellManager.checkAvailability())
            return DebloatResult(packageName, "disable", false, "Shizuku not available")
        if (!ShizukuShellManager.hasPermission())
            return DebloatResult(packageName, "disable", false, "Permission not granted")

        val result = ShizukuShellManager.executeCommand("pm disable-user --user 0 $packageName")
        val message = if (result.success) result.output else result.error.takeIf { it.isNotBlank() } ?: "Command failed"
        return DebloatResult(packageName, "disable", result.success, message)
    }

    suspend fun uninstallPackage(packageName: String): DebloatResult {
        if (!ShizukuShellManager.checkAvailability())
            return DebloatResult(packageName, "uninstall", false, "Shizuku not available")
        if (!ShizukuShellManager.hasPermission())
            return DebloatResult(packageName, "uninstall", false, "Permission not granted")

        val result = ShizukuShellManager.executeCommand("pm uninstall --user 0 $packageName")
        val message = if (result.success) result.output else result.error.takeIf { it.isNotBlank() } ?: "Command failed"
        return DebloatResult(packageName, "uninstall", result.success, message)
    }

    suspend fun enablePackage(packageName: String): DebloatResult {
        if (!ShizukuShellManager.checkAvailability())
            return DebloatResult(packageName, "enable", false, "Shizuku not available")
        if (!ShizukuShellManager.hasPermission())
            return DebloatResult(packageName, "enable", false, "Permission not granted")

        val result = ShizukuShellManager.executeCommand("pm enable $packageName")
        val message = if (result.success) result.output else result.error.takeIf { it.isNotBlank() } ?: "Command failed"
        return DebloatResult(packageName, "enable", result.success, message)
    }

    suspend fun clearAppData(packageName: String): DebloatResult {
        if (!ShizukuShellManager.checkAvailability())
            return DebloatResult(packageName, "clear", false, "Shizuku not available")
        if (!ShizukuShellManager.hasPermission())
            return DebloatResult(packageName, "clear", false, "Permission not granted")

        val result = ShizukuShellManager.executeCommand("pm clear $packageName")
        val message = if (result.success) result.output else result.error.takeIf { it.isNotBlank() } ?: "Command failed"
        return DebloatResult(packageName, "clear", result.success, message)
    }

    // NEW FUNCTION: Fetch and merge apps with UAD data
    suspend fun getInstalledAppsWithUad(context: Context): List<BloatAppModel> {
        val uadList = UadRepository.fetchUadList()
        val pm = context.packageManager
        val installedApps = pm.getInstalledApplications(PackageManager.GET_META_DATA)

        return installedApps.mapNotNull { app ->
            try {
                BloatAppModel(
                    packageName = app.packageName,
                    appName = pm.getApplicationLabel(app).toString(),
                    isSystemApp = (app.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) != 0,
                    isEnabled = app.enabled,
                    icon = app.loadIcon(pm),
                    uadInfo = uadList[app.packageName] // Attach UAD data
                )
            } catch (_: Exception) { null }
        }
    }
}
