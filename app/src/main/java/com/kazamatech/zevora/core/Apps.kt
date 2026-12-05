package com.kazamatech.zevora.core

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

data class AppItem(
    val pkg: String,
    val label: String,
    val icon: ImageBitmap?,
    val isGame: Boolean,
    val version: String,
)

object AppRepo {
    @Suppress("DEPRECATION")
    private fun isGame(ai: ApplicationInfo) =
        ai.category == ApplicationInfo.CATEGORY_GAME || (ai.flags and ApplicationInfo.FLAG_IS_GAME) != 0

    private fun versionOf(pm: PackageManager, pkg: String): String =
        try { pm.getPackageInfo(pkg, 0).versionName ?: "-" } catch (e: Exception) { "-" }

    fun load(ctx: Context): List<AppItem> {
        val pm = ctx.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return pm.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != ctx.packageName }
            .distinctBy { it.activityInfo.packageName }
            .map { ri ->
                val ai = ri.activityInfo.applicationInfo
                AppItem(
                    pkg = ai.packageName,
                    label = ri.loadLabel(pm).toString(),
                    icon = runCatching { ri.loadIcon(pm).toBitmap(96, 96).asImageBitmap() }.getOrNull(),
                    isGame = isGame(ai),
                    version = versionOf(pm, ai.packageName),
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    fun launch(ctx: Context, pkg: String): Boolean {
        val i = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return false
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
        return true
    }

    /** Total waktu di layar 30 hari terakhir (ms) per paket. Kosong bila izin Usage Access belum diberikan. */
    fun playTime(ctx: Context): Map<String, Long> = runCatching {
        val m = ctx.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        m.queryAndAggregateUsageStats(now - 30L * 86_400_000L, now).mapValues { it.value.totalTimeInForeground }
    }.getOrDefault(emptyMap())

    fun formatDuration(ms: Long): String {
        val m = ms / 60_000
        val h = m / 60
        return if (h > 0) "${h}j ${m % 60}m" else "${m}m"
    }
}

/** Izin-izin khusus yang dihitung sebagai "Level" aktivasi (0 sampai 3). */
object Perms {
    fun overlay(ctx: Context) = Settings.canDrawOverlays(ctx)

    fun usage(ctx: Context): Boolean = try {
        val ops = ctx.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        @Suppress("DEPRECATION")
        val mode = if (Build.VERSION.SDK_INT >= 29) {
            ops.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        } else {
            ops.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        }
        mode == AppOpsManager.MODE_ALLOWED
    } catch (e: Exception) { false }

    fun secure(ctx: Context) =
        ctx.checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    fun level(ctx: Context) = listOf(overlay(ctx), usage(ctx), secure(ctx)).count { it }

    fun shizukuInstalled(ctx: Context) = try {
        ctx.packageManager.getPackageInfo("moe.shizuku.privileged.api", 0); true
    } catch (e: Exception) { false }

    const val ADB_COMMAND = "adb shell pm grant ${Config.PACKAGE} android.permission.WRITE_SECURE_SETTINGS"
}
