package com.kazamatech.zevora.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazamatech.zevora.ResumeBus
import com.kazamatech.zevora.core.Perms

/** Pusat Aktivasi: tiga level izin khusus. Level 3 (Secure Settings) hanya bisa diberikan lewat ADB. */
@Composable
fun ActivationScreen(st: AppState, onClose: () -> Unit) {
    BackHandler(onBack = onClose)
    val ctx = LocalContext.current
    val clip = LocalClipboardManager.current
    val accent = LocalAccent.current.color
    var tab by remember { mutableStateOf("Cepat") }
    val overlay = remember(ResumeBus.tick) { Perms.overlay(ctx) }
    val usage = remember(ResumeBus.tick) { Perms.usage(ctx) }
    val secure = remember(ResumeBus.tick) { Perms.secure(ctx) }
    val shizuku = remember(ResumeBus.tick) { Perms.shizukuInstalled(ctx) }
    val level = listOf(overlay, usage, secure).count { it }

    fun open(intent: Intent) { ctx.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }

    Column(
        Modifier.fillMaxSize().background(Z.Obsidian).statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Pusat Aktivasi", color = Z.White, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(22.dp)).background(Z.Surface).clickable(onClick = onClose), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Close, null, tint = Z.White)
            }
        }
        Box(Modifier.size(150.dp).align(Alignment.CenterHorizontally), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val sw = 9.dp.toPx()
                val tl = Offset(sw / 2, sw / 2)
                val sz = Size(size.width - sw, size.height - sw)
                val seg = 360f / 3
                for (i in 0 until 3) {
                    drawArc(if (i < level) accent else Z.Surface2, -90f + i * seg + 12f, seg - 24f, false, tl, sz, style = Stroke(sw, cap = StrokeCap.Round))
                }
            }
            Row(verticalAlignment = Alignment.Bottom) {
                Text("$level", color = Z.White, fontSize = 44.sp, fontWeight = FontWeight.Bold)
                Text(" / 3", color = Z.Steel, fontSize = 18.sp, modifier = Modifier.padding(bottom = 8.dp))
            }
        }
        Text(
            when (level) { 0 -> "BELUM AKTIF"; 3 -> "AKTIF PENUH"; else -> "SEBAGIAN AKTIF" },
            color = if (level == 0) Z.Steel else accent, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).clip(RoundedCornerShape(20.dp)).background(Z.Surface).padding(horizontal = 18.dp, vertical = 10.dp),
        )

        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(Z.Surface).padding(5.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("Cepat", "Pairing Manual").forEach { t ->
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(18.dp)).background(if (tab == t) accent else Z.Surface).clickable { tab = t }.padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(t, color = if (tab == t) Z.Obsidian else Z.Steel, fontWeight = FontWeight.Bold) }
            }
        }

        if (tab == "Cepat") {
            StepCard(Icons.Rounded.Layers, "Tampil di atas aplikasi lain", "Dibutuhkan untuk overlay Monitor Sesi.", overlay, "Izinkan") {
                open(Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}")))
            }
            StepCard(Icons.Rounded.Timer, "Akses penggunaan", "Dibutuhkan untuk menampilkan waktu bermain tiap game.", usage, "Izinkan") {
                open(Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }
            StepCard(Icons.Rounded.Shield, "Secure Settings", "Dibutuhkan untuk Pengatur DNS. Hanya bisa diberikan lewat ADB.", secure, "Lihat caranya") { tab = "Pairing Manual" }
            ZCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Rounded.Android, box = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("Akses Shizuku", color = Z.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(if (shizuku) "Shizuku terdeteksi, tetapi belum didukung di versi beta." else "Shizuku belum terpasang. Dukungan menyusul di versi berikutnya.", color = Z.Steel, fontSize = 13.sp)
                    }
                }
            }
        } else {
            ZCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(Icons.Rounded.Usb, box = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Text("Beri izin lewat ADB", color = Z.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Spacer(Modifier.height(12.dp))
                Text("Android tidak mengizinkan aplikasi memberi izin ini ke dirinya sendiri. Cukup dilakukan sekali dari komputer.", color = Z.Steel, fontSize = 14.sp)
                Spacer(Modifier.height(14.dp))
                listOf(
                    "Aktifkan Opsi developer di HP, lalu nyalakan USB debugging.",
                    "Sambungkan HP ke komputer dengan kabel USB dan setujui dialog debugging.",
                    "Di komputer (yang sudah terpasang ADB), jalankan perintah di bawah.",
                    "Kembali ke Zevora. Level ke-3 akan otomatis menyala.",
                ).forEachIndexed { i, text ->
                    Row(Modifier.padding(bottom = 10.dp)) {
                        Box(Modifier.size(26.dp).clip(RoundedCornerShape(13.dp)).background(accent.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                            Text("${i + 1}", color = accent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(text, color = Z.White, fontSize = 14.sp)
                    }
                }
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Z.Surface2).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(Perms.ADB_COMMAND, color = Z.Blue, fontFamily = FontFamily.Monospace, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.Rounded.ContentCopy, null, tint = Z.White, modifier = Modifier.size(22.dp).clickable { clip.setText(AnnotatedString(Perms.ADB_COMMAND)); st.toast = "Perintah disalin" })
                }
                Spacer(Modifier.height(10.dp))
                Text("Status: ${if (secure) "izin sudah diberikan" else "izin belum diberikan"}", color = if (secure) accent else Z.Steel, fontSize = 13.sp)
            }
            Text("ADB lewat kabel OTG antar-HP belum tersedia di versi beta.", color = Z.Steel, fontSize = 12.sp)
        }
    }
}

@Composable
private fun StepCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, desc: String, done: Boolean, action: String, onAction: () -> Unit) {
    val accent = LocalAccent.current.color
    ZCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(icon, box = 44.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Z.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(desc, color = Z.Steel, fontSize = 13.sp)
            }
            Spacer(Modifier.width(10.dp))
            if (done) Box(Modifier.size(36.dp).clip(RoundedCornerShape(18.dp)).background(accent.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Check, null, tint = accent)
            } else PrimaryButton(action, onAction)
        }
    }
}
