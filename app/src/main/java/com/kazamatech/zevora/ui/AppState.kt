package com.kazamatech.zevora.ui

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.kazamatech.zevora.core.AdManager
import com.kazamatech.zevora.core.Api
import com.kazamatech.zevora.core.AppItem
import com.kazamatech.zevora.core.AppRepo
import com.kazamatech.zevora.core.License
import com.kazamatech.zevora.core.Meta
import com.kazamatech.zevora.core.OverlayService
import com.kazamatech.zevora.core.Perms
import com.kazamatech.zevora.core.Prefs
import com.kazamatech.zevora.core.statusText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AppState(val ctx: Context, private val scope: CoroutineScope) {
    val prefs = Prefs(ctx)

    var license by mutableStateOf(License())
    var meta by mutableStateOf(Meta())
    var apps by mutableStateOf<List<AppItem>>(emptyList())
    var playTime by mutableStateOf<Map<String, Long>>(emptyMap())
    var accent by mutableStateOf(Accent.from(prefs.accent))
    var library by mutableStateOf(prefs.library)
    var introOn by mutableStateOf(prefs.intro)
    var toast by mutableStateOf<String?>(null)
    var busy by mutableStateOf(false)

    val versionName: String = try { ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "-" } catch (e: Exception) { "-" }
    val libraryApps: List<AppItem> get() = library.mapNotNull { p -> apps.firstOrNull { it.pkg == p } }
    val maxGames: Int get() = license.maxGames.coerceAtLeast(1)

    fun init() {
        AdManager.init(ctx)
        refresh()
        loadApps()
        // Pulihkan overlay Monitor Sesi bila sebelumnya diaktifkan (dipanggil saat app di layar depan).
        if (prefs.monitorOn && Perms.overlay(ctx)) OverlayService.start(ctx)
    }

    fun refresh() {
        scope.launch {
            Api.meta()?.let { meta = it }
            val key = prefs.licenseKey ?: return@launch
            busy = true
            val r = Api.status(key, prefs.deviceId)
            // Saat offline, pertahankan status aktif terakhir agar tampilan tidak berubah.
            license = if (r.status == "offline" && license.isActive) license else r
            busy = false
        }
    }

    fun loadApps() {
        scope.launch {
            val (a, p) = withContext(Dispatchers.IO) { AppRepo.load(ctx) to AppRepo.playTime(ctx) }
            apps = a
            playTime = p
            // Buang game yang sudah dihapus dari perangkat
            val valid = library.filter { pkg -> a.any { it.pkg == pkg } }
            if (valid.size != library.size) { library = valid; prefs.library = valid }
        }
    }

    fun refreshPlayTime() {
        scope.launch { playTime = withContext(Dispatchers.IO) { AppRepo.playTime(ctx) } }
    }

    suspend fun activate(raw: String): String {
        val key = raw.trim().uppercase()
        if (key.length < 8) return "Masukkan license key yang valid"
        val r = Api.activate(key, prefs.deviceId, "${Build.MANUFACTURER} ${Build.MODEL}")
        return when (r.status) {
            "active", "pending" -> {
                prefs.licenseKey = key
                license = r
                if (r.status == "pending") "Key diterima. Menunggu persetujuan admin." else "License aktif!"
            }
            else -> r.message ?: r.statusText()
        }
    }

    fun updateAccent(a: Accent) { accent = a; prefs.accent = a.id }
    fun setIntro(v: Boolean) { introOn = v; prefs.intro = v }

    /** @return false bila perpustakaan penuh. */
    fun toggleLibrary(pkg: String): Boolean {
        if (pkg in library) { library = library - pkg; prefs.library = library; return true }
        if (library.size >= maxGames) { toast = "Perpustakaan penuh (maks $maxGames game)"; return false }
        library = library + pkg
        prefs.library = library
        return true
    }

    fun costOf(mode: String) = if (mode == "gamespace") meta.costGameSpace else meta.costDirect

    /** @return pesan galat, atau null bila berhasil. */
    suspend fun launch(pkg: String, mode: String): String? {
        val key = prefs.licenseKey ?: return "Masukkan license key dulu di halaman Profil"
        if (!license.isActive) return license.statusText()
        val r = Api.consume(key, prefs.deviceId, mode)
        if (!r.ok) return r.message ?: "Gagal memakai Energi"
        license = license.copy(remaining = r.remaining)
        if (mode == "gamespace" && prefs.monitorOn && Perms.overlay(ctx)) OverlayService.start(ctx)
        return if (AppRepo.launch(ctx, pkg)) null else "Game tidak bisa dibuka"
    }

    fun watchAd(activity: Activity) {
        val key = prefs.licenseKey ?: run { toast = "Masukkan license key dulu"; return }
        if (!license.canWatchAds) { toast = "Batas iklan hari ini sudah tercapai"; return }
        var rewarded = false
        val shown = AdManager.show(
            activity,
            onReward = { rewarded = true },
            onClosed = {
                if (rewarded) scope.launch {
                    val r = Api.reward(key, prefs.deviceId)
                    if (r.ok) {
                        license = license.copy(remaining = r.remaining, adsLeft = (license.adsLeft - 1).coerceAtLeast(0))
                        toast = "+${license.adReward} Energi"
                    } else toast = r.message ?: "Gagal menambah Energi"
                }
            },
        )
        if (!shown) { toast = "Iklan belum siap, coba lagi sebentar"; AdManager.load(ctx) }
    }
}
