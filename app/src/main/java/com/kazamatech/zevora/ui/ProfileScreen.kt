package com.kazamatech.zevora.ui

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazamatech.zevora.ResumeBus
import com.kazamatech.zevora.core.Config
import com.kazamatech.zevora.core.Perms
import com.kazamatech.zevora.core.Snap
import com.kazamatech.zevora.core.SystemStats
import com.kazamatech.zevora.core.statusText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.util.Locale

fun buyRoleUrl(role: String? = null): String {
    val text = "Halo, saya mau beli role Zevora" + (if (role.isNullOrBlank()) "." else ". Role saat ini: $role.") + " Role dan durasi yang saya mau: "
    return Config.TELEGRAM_URL + "?text=" + URLEncoder.encode(text, "UTF-8")
}

@Composable
fun Ring(progress: Float, modifier: Modifier, center: String, sub: String) {
    val accent = LocalAccent.current.color
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = 10.dp.toPx()
            val tl = Offset(sw / 2, sw / 2)
            val sz = Size(size.width - sw, size.height - sw)
            drawArc(Z.Surface2, -90f, 360f, false, tl, sz, style = Stroke(sw))
            drawArc(accent, -90f, 360f * progress.coerceIn(0f, 1f), false, tl, sz, style = Stroke(sw, cap = StrokeCap.Round))
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(center, color = Z.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = Z.Steel, fontSize = 12.sp)
        }
    }
}

@Composable
fun LevelBars(level: Int, total: Int = 3) {
    val accent = LocalAccent.current.color
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { i -> Box(Modifier.width(34.dp).height(5.dp).clip(RoundedCornerShape(3.dp)).background(if (i < level) accent else Z.Surface2)) }
    }
}

@Composable
fun ProfileScreen(st: AppState, onSettings: () -> Unit, onLicense: () -> Unit, onActivation: () -> Unit) {
    val ctx = LocalContext.current
    val clip = LocalClipboardManager.current
    val uri = LocalUriHandler.current
    val lic = st.license
    val accent = LocalAccent.current.color
    var snap by remember { mutableStateOf<Snap?>(null) }
    var ping by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(Unit) { while (true) { snap = withContext(Dispatchers.IO) { SystemStats.snapshot(ctx) }; delay(2000) } }
    LaunchedEffect(Unit) { while (true) { ping = SystemStats.pingMs(); delay(6000) } }
    val level = remember(ResumeBus.tick) { Perms.level(ctx) }
    val key = st.prefs.licenseKey

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Profil", color = Z.White, fontSize = 34.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Text("v${st.versionName}", color = Z.Steel, fontSize = 13.sp, modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(Z.Surface).padding(horizontal = 12.dp, vertical = 8.dp))
            Spacer(Modifier.width(8.dp))
            Box(Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(Z.Surface).clickable(onClick = onSettings), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Settings, null, tint = accent)
            }
        }

        // Kartu lisensi
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(accent.copy(alpha = 0.85f), Z.Deep)))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0x33000000)).padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.WorkspacePremium, null, tint = Z.White, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (lic.isActive) lic.roleLabel.uppercase() else "TANPA LISENSI", color = Z.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    key?.let { k -> k.split("-").mapIndexed { i, p -> if (i < 2) p else "••••" }.joinToString("-") } ?: "Belum ada key",
                    color = Z.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f),
                )
                if (key != null) Icon(Icons.Rounded.ContentCopy, null, tint = Z.White, modifier = Modifier.size(22.dp).clickable { clip.setText(AnnotatedString(key)); st.toast = "Key disalin" })
            }
            Text(lic.statusText(), color = Z.White.copy(alpha = 0.8f), fontSize = 14.sp)
            if (lic.isActive) Text("Device ${lic.devicesUsed}/${lic.devicesMax}", color = Z.White.copy(alpha = 0.7f), fontSize = 12.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.clip(RoundedCornerShape(14.dp)).background(Z.White).clickable(onClick = onLicense).padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text(if (key == null) "Masukkan License Key" else "Kelola Key", color = Z.Obsidian, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Box(Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0x33000000)).clickable { uri.openUri(buyRoleUrl(if (lic.isActive) lic.roleLabel else null)) }.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text("Beli Role", color = Z.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        // Pusat Aktivasi
        ZCard(onClick = onActivation) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Rounded.Shield)
                Spacer(Modifier.width(14.dp))
                Text("Pusat Aktivasi", color = Z.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text(if (level == 0) "Belum Aktif" else "Level $level", color = if (level == 0) Z.Steel else accent, fontSize = 13.sp,
                    modifier = Modifier.clip(RoundedCornerShape(14.dp)).background(Z.Surface2).padding(horizontal = 12.dp, vertical = 6.dp))
                Icon(Icons.Rounded.ChevronRight, null, tint = Z.Steel)
            }
            Spacer(Modifier.height(14.dp))
            Text("Level aktivasi", color = Z.Steel, fontSize = 13.sp)
            Row(verticalAlignment = Alignment.Bottom) {
                Text("$level", color = accent, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Text(" / 3", color = Z.Steel, fontSize = 16.sp, modifier = Modifier.padding(bottom = 5.dp))
            }
            LevelBars(level)
        }

        SectionTitle("Pemantauan Real-time")
        val s = snap
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            ZCard(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Kecepatan CPU", color = Z.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.Rounded.Speed, null, tint = accent, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.height(10.dp))
                val ghz = s?.cpuGhz
                val max = s?.cpuMaxGhz
                Ring(
                    progress = if (ghz != null && max != null && max > 0) (ghz / max).toFloat() else 0f,
                    modifier = Modifier.size(120.dp).align(Alignment.CenterHorizontally),
                    center = ghz?.let { String.format(Locale.US, "%.2f", it) } ?: "-", sub = "GHz",
                )
                Spacer(Modifier.height(8.dp))
                Text(if (max != null) String.format(Locale.US, "Maks %.2f GHz", max) else "Tidak tersedia", color = Z.Steel, fontSize = 12.sp)
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                MeterCard("Penggunaan RAM", Icons.Rounded.Memory, s?.ramPct ?: 0, String.format(Locale.US, "Total %.0f GB", s?.ramTotalGb ?: 0.0))
                MeterCard("Penyimpanan", Icons.Rounded.Storage, s?.storagePct ?: 0, String.format(Locale.US, "Total %.0f GB", s?.storageTotalGb ?: 0.0))
            }
        }

        ZCard {
            val net = s?.network ?: "-"
            val label = when {
                net == "Offline" || ping == null -> if (net == "Offline") "Offline" else "Tidak diketahui"
                ping!! < 80 -> "Stabil"
                ping!! < 200 -> "Cukup"
                else -> "Tidak Stabil"
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Rounded.Wifi, box = 40.dp)
                Spacer(Modifier.width(12.dp))
                Text("Jaringan · $net", color = Z.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(label, color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clip(RoundedCornerShape(12.dp)).background(accent.copy(alpha = 0.14f)).padding(horizontal = 10.dp, vertical = 5.dp))
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(if (net == "Offline" || ping == null) "Offline" else "${ping}", color = accent, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                if (net != "Offline" && ping != null) Text(" ms", color = Z.Steel, fontSize = 16.sp, modifier = Modifier.padding(bottom = 5.dp))
                Spacer(Modifier.weight(1f))
                Text("8.8.8.8", color = Z.Steel)
            }
        }

        SectionTitle("Dukung Kami")
        ZCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Rounded.Campaign, box = 52.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Gabung saluran resmi", color = Z.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Pantau pembaruan, informasi penting, dan pengumuman resmi.", color = Z.Steel, fontSize = 13.sp)
                }
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(22.dp)).background(Z.Surface2).clickable { uri.openUri(Config.CHANNEL_URL) }, contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Rounded.Send, null, tint = accent)
                }
            }
        }
        Text(
            "${Build.MODEL} · Android ${Build.VERSION.RELEASE} · ${Build.SUPPORTED_ABIS.firstOrNull() ?: "-"}",
            color = Z.Steel, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun MeterCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, pct: Int, total: String) {
    val accent = LocalAccent.current.color
    ZCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Z.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.weight(1f), maxLines = 1)
            Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$pct", color = accent, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Text(" / 100", color = Z.Steel, fontSize = 12.sp, modifier = Modifier.padding(bottom = 4.dp))
        }
        Text(total, color = Z.Steel, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Z.Surface2)) {
            Box(Modifier.fillMaxWidth(pct.coerceIn(0, 100) / 100f).height(6.dp).background(accent))
        }
    }
}

@Composable
fun LicenseSheet(st: AppState, onDismiss: () -> Unit) {
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val uri = LocalUriHandler.current
    var key by remember { mutableStateOf("") }
    var msg by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val lic = st.license
    ZSheet(onDismiss) {
        Text("License Key", color = Z.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Masukkan key dari admin. Role aktif setelah admin meng-accept key kamu.", color = Z.Steel, fontSize = 14.sp)
        ZTextField(key, { key = it.uppercase() }, "ZEV-XXXX-XXXX-XXXX")
        msg?.let { Text(it, color = LocalAccent.current.color, fontSize = 14.sp) }
        PrimaryButton(if (loading) "Memeriksa…" else "Aktifkan", {
            loading = true
            scope.launch { msg = st.activate(key); loading = false }
        }, Modifier.fillMaxWidth(), enabled = !loading && key.isNotBlank())
        if (st.prefs.licenseKey != null) {
            Text("Status saat ini: ${lic.statusText()}", color = Z.Steel, fontSize = 13.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.clip(RoundedCornerShape(14.dp)).background(Z.Surface2).clickable { st.refresh(); st.toast = "Memeriksa status…" }.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text("Periksa status", color = Z.White, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Z.Surface2).clickable { uri.openUri(buyRoleUrl()) }.padding(14.dp), contentAlignment = Alignment.Center) {
            Text("Belum punya key? Beli role di Telegram", color = LocalAccent.current.color, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun SettingsSheet(st: AppState, onDismiss: () -> Unit) {
    val uri = LocalUriHandler.current
    ZSheet(onDismiss) {
        Text("Pengaturan", color = Z.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        ZCard {
            Text("Warna Tema", color = Z.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("Sesuaikan warna aksen aplikasi", color = Z.Steel, fontSize = 13.sp)
            Spacer(Modifier.height(12.dp))
            Accent.entries.chunked(2).forEach { rowItems ->
                Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowItems.forEach { a ->
                        val sel = st.accent == a
                        Row(
                            Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(if (sel) a.color.copy(alpha = 0.16f) else Z.Surface2)
                                .clickable { st.updateAccent(a) }.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.size(22.dp).clip(RoundedCornerShape(11.dp)).background(a.color))
                            Spacer(Modifier.width(10.dp))
                            Text(a.label, color = if (sel) a.color else Z.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        ZCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Intro Zevora", color = Z.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Putar intro saat masuk ke Game Space", color = Z.Steel, fontSize = 13.sp)
                }
                ZSwitch(st.introOn) { st.setIntro(it) }
            }
        }
        ZCard {
            Text("Legal & Privasi", color = Z.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Spacer(Modifier.height(10.dp))
            LinkRow("Ketentuan Layanan") { uri.openUri(Config.SITE_URL + "/terms") }
            Spacer(Modifier.height(8.dp))
            LinkRow("Kebijakan Privasi") { uri.openUri(Config.SITE_URL + "/privacy") }
            Spacer(Modifier.height(8.dp))
            LinkRow("Cek pembaruan (halaman download)") { uri.openUri(Config.SITE_URL + "/download") }
        }
        Text("Zevora ${st.versionName} · Kazama Tech", color = Z.Steel, fontSize = 12.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun LinkRow(text: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Z.Surface2).clickable(onClick = onClick).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, color = Z.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.ChevronRight, null, tint = Z.Steel)
    }
}
