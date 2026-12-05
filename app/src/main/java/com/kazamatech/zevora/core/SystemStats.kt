package com.kazamatech.zevora.core

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Environment
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket

data class Snap(
    val cpuGhz: Double?, val cpuMaxGhz: Double?,
    val ramPct: Int, val ramTotalGb: Double,
    val storagePct: Int, val storageTotalGb: Double,
    val battPct: Int, val battTemp: Float, val charging: Boolean,
    val network: String,
)

object SystemStats {
    private fun readLong(path: String): Long? = try { File(path).readText().trim().toLong() } catch (e: Exception) { null }

    /** Frekuensi CPU tertinggi (cur, max) dalam kHz. Bisa null di perangkat yang memblokir sysfs. */
    private fun cpuKhz(): Pair<Long, Long>? {
        val dirs = File("/sys/devices/system/cpu").listFiles { f -> f.name.matches(Regex("cpu\\d+")) } ?: return null
        var cur = 0L
        var max = 0L
        for (d in dirs) {
            readLong("${d.path}/cpufreq/scaling_cur_freq")?.let { cur = maxOf(cur, it) }
            readLong("${d.path}/cpufreq/cpuinfo_max_freq")?.let { max = maxOf(max, it) }
        }
        return if (max > 0) cur to max else null
    }

    fun snapshot(ctx: Context): Snap {
        val cpu = cpuKhz()
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo().also { am.getMemoryInfo(it) }
        val ramPct = if (mi.totalMem > 0) (((mi.totalMem - mi.availMem) * 100) / mi.totalMem).toInt() else 0
        val st = StatFs(Environment.getDataDirectory().path)
        val total = st.blockCountLong * st.blockSizeLong
        val free = st.availableBlocksLong * st.blockSizeLong
        val stPct = if (total > 0) (((total - free) * 100) / total).toInt() else 0
        val b = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = b?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = b?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val temp = (b?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
        val status = b?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        return Snap(
            cpuGhz = cpu?.let { it.first / 1_000_000.0 }, cpuMaxGhz = cpu?.let { it.second / 1_000_000.0 },
            ramPct = ramPct, ramTotalGb = mi.totalMem / 1e9,
            storagePct = stPct, storageTotalGb = total / 1e9,
            battPct = if (level >= 0) level * 100 / scale else 0, battTemp = temp, charging = charging,
            network = networkLabel(ctx),
        )
    }

    private fun networkLabel(ctx: Context): String {
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return "Offline"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Seluler"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "Ethernet"
            else -> "Online"
        }
    }

    /** Waktu koneksi TCP ke DNS publik (ms), atau null bila gagal. */
    suspend fun pingMs(host: String = "8.8.8.8", port: Int = 53): Int? = withContext(Dispatchers.IO) {
        try {
            Socket().use { s ->
                val t = System.nanoTime()
                s.connect(InetSocketAddress(host, port), 1500)
                ((System.nanoTime() - t) / 1_000_000).toInt()
            }
        } catch (e: Exception) { null }
    }
}
