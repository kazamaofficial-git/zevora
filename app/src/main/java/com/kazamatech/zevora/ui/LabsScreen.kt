package com.kazamatech.zevora.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazamatech.zevora.ResumeBus
import com.kazamatech.zevora.core.DnsTuner
import com.kazamatech.zevora.core.OverlayService
import com.kazamatech.zevora.core.Perms
import kotlinx.coroutines.launch

private val MON_FIELDS = listOf("cpu" to "Kecepatan CPU", "ram" to "RAM", "batt" to "Level Baterai", "temp" to "Suhu Baterai", "clock" to "Jam")

@Composable
fun LabsScreen(st: AppState, onActivation: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = LocalAccent.current.color
    val lic = st.license
    var filter by remember { mutableStateOf("Semua") }
    var dnsOn by remember { mutableStateOf(st.prefs.dnsOn) }
    var dnsIdx by remember { mutableIntStateOf(st.prefs.dnsIndex.coerceIn(0, DnsTuner.providers.lastIndex)) }
    var monOn by remember { mutableStateOf(st.prefs.monitorOn) }
    var fields by remember { mutableStateOf(st.prefs.monFields) }
    var latency by remember { mutableStateOf<Int?>(null) }
    var menu by remember { mutableStateOf(false) }
    var testing by remember { mutableStateOf(false) }
    val level = remember(ResumeBus.tick) { Perms.level(ctx) }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    LaunchedEffect(dnsIdx) { latency = DnsTuner.latency(DnsTuner.providers[dnsIdx]) }

    fun setDns(on: Boolean) {
        if (on) {
            if (!lic.can("labs_dns")) { st.toast = "Fitur ini butuh role Premium atau lebih tinggi"; return }
            if (!Perms.secure(ctx)) { st.toast = "Butuh izin Secure Settings. Buka Pusat Aktivasi."; onActivation(); return }
            if (!DnsTuner.apply(ctx, DnsTuner.providers[dnsIdx])) { st.toast = "Gagal memasang DNS"; return }
        } else if (Perms.secure(ctx)) {
            DnsTuner.apply(ctx, null)
        }
        dnsOn = on
        st.prefs.dnsOn = on
    }

    fun setMonitor(on: Boolean) {
        if (on) {
            if (!lic.can("labs_monitor")) { st.toast = "Butuh license aktif dengan izin Monitor Sesi"; return }
            if (!Perms.overlay(ctx)) {
                st.toast = "Izinkan Zevora tampil di atas aplikasi lain dulu"
                ctx.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            }
            if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            OverlayService.start(ctx)
        } else {
            OverlayService.stop(ctx)
        }
        monOn = on
        st.prefs.monitorOn = on
    }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Game-Labs", color = Z.White, fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text(
                "LV.$level  ${if (dnsOn || monOn) "Aktif" else "Nonaktif"}", color = if (dnsOn || monOn) accent else Z.Steel,
                fontWeight = FontWeight.SemiBold, fontSize = 13.sp,
                modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(Z.Surface).padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Semua", "Visual", "Konfigurasi").forEach { f -> ZChip(f, filter == f) { filter = f } }
        }

        if (dnsOn || monOn) {
            ZCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Rounded.PowerSettingsNew, tint = Z.Danger)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Hentikan Semua Fitur", color = Z.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("Semua fitur yang aktif akan segera ditutup", color = Z.Steel, fontSize = 13.sp)
                    }
                    PrimaryButton("Berhenti", { if (dnsOn) setDns(false); if (monOn) setMonitor(false) }, danger = true)
                }
            }
        }

        SectionTitle("Setelan Fitur")
        ZCard {
            if (filter != "Visual") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Rounded.Wifi)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Pengatur DNS & Latensi", color = Z.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("Jaga koneksi tetap stabil dan kurangi lonjakan ping", color = Z.Steel, fontSize = 13.sp)
                        if (!lic.can("labs_dns")) LockedHint("Butuh role Premium atau lebih tinggi")
                    }
                    ZSwitch(dnsOn) { setDns(it) }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Z.Surface2).clickable { menu = true }.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(DnsTuner.providers[dnsIdx].name, color = Z.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text(DnsTuner.providers[dnsIdx].ip, color = Z.Steel, fontSize = 13.sp)
                            Icon(Icons.Rounded.KeyboardArrowDown, null, tint = Z.Steel)
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DnsTuner.providers.forEachIndexed { i, p ->
                                DropdownMenuItem(text = { Text("${p.name}  ${p.ip}") }, onClick = {
                                    menu = false; dnsIdx = i; st.prefs.dnsIndex = i
                                    if (dnsOn) DnsTuner.apply(ctx, p)
                                })
                            }
                        }
                    }
                    Text(
                        latency?.let { "${it}ms" } ?: "—", color = if (latency == null) Z.Danger else accent, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(Z.Surface2).padding(horizontal = 14.dp, vertical = 14.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(14.dp)).background(Z.Surface2).clickable(enabled = !testing) {
                        testing = true
                        scope.launch {
                            val results = DnsTuner.providers.mapIndexed { i, p -> i to DnsTuner.latency(p) }
                            val best = results.filter { it.second != null }.minByOrNull { it.second!! }
                            if (best != null) {
                                dnsIdx = best.first; st.prefs.dnsIndex = best.first
                                latency = best.second
                                if (dnsOn) DnsTuner.apply(ctx, DnsTuner.providers[best.first])
                                st.toast = "Tercepat: ${DnsTuner.providers[best.first].name} (${best.second}ms)"
                            } else st.toast = "Tidak ada DNS yang terjangkau"
                            testing = false
                        }
                    }.padding(horizontal = 16.dp, vertical = 10.dp),
                ) { Text(if (testing) "Menguji…" else "Pilih yang tercepat", color = accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }
            }
            if (filter == "Semua") Spacer(Modifier.height(18.dp))
            if (filter != "Konfigurasi") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Rounded.Analytics)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Monitor Sesi", color = Z.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text("Pantau performa perangkat saat bermain", color = Z.Steel, fontSize = 13.sp)
                        if (!lic.can("labs_monitor")) LockedHint("Butuh license aktif")
                    }
                    ZSwitch(monOn) { setMonitor(it) }
                }
                Spacer(Modifier.height(8.dp))
                MON_FIELDS.forEach { (id, label) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, color = Z.White, modifier = Modifier.weight(1f))
                        Checkbox(
                            checked = id in fields,
                            onCheckedChange = { c -> fields = if (c) fields + id else fields - id; st.prefs.monFields = fields },
                            colors = CheckboxDefaults.colors(checkedColor = accent, checkmarkColor = Z.Obsidian, uncheckedColor = Z.Steel),
                        )
                    }
                }
                Text("GPU dan FPS tidak tersedia di versi beta (Android tidak mengizinkan app biasa membacanya).", color = Z.Steel, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun LockedHint(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
        Icon(Icons.Rounded.Lock, null, tint = Z.Steel, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(text, color = Z.Steel, fontSize = 12.sp)
    }
}
