package com.kazamatech.zevora.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazamatech.zevora.core.AppRepo
import com.kazamatech.zevora.core.Perms
import com.kazamatech.zevora.core.Snap
import com.kazamatech.zevora.core.SystemStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/** Dasbor Game Space (landscape): pilih game, lihat kondisi perangkat, lalu luncurkan dengan overlay performa. */
@Composable
fun GameSpaceScreen(st: AppState, onExit: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = LocalAccent.current.color
    val games = st.libraryApps
    val lic = st.license
    var selected by remember { mutableStateOf(games.firstOrNull()?.pkg) }
    var snap by remember { mutableStateOf<Snap?>(null) }
    var ping by remember { mutableStateOf<Int?>(null) }
    var launching by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { while (true) { snap = withContext(Dispatchers.IO) { SystemStats.snapshot(ctx) }; delay(2000) } }
    LaunchedEffect(Unit) { while (true) { ping = SystemStats.pingMs(); delay(5000) } }
    val sel = games.firstOrNull { it.pkg == selected }
    val cost = st.meta.costGameSpace

    Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xFF0E0B2C), Z.Obsidian, Color(0xFF071B2B))))) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 28.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ZEmblem(Modifier.size(32.dp))
                Spacer(Modifier.width(10.dp))
                Column {
                    Text("GAME SPACE", color = Z.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 3.sp)
                    Text("Zevora · LVL ${Perms.level(ctx)}/3", color = Z.Steel, fontSize = 11.sp)
                }
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bolt, null, tint = accent, modifier = Modifier.size(18.dp))
                    Text(
                        when { !lic.isActive -> "-"; lic.unlimited -> "∞"; else -> "${lic.remaining}" },
                        color = Z.White, fontWeight = FontWeight.Bold, fontSize = 15.sp,
                    )
                }
                Spacer(Modifier.width(18.dp))
                Text("${snap?.battPct ?: 0}%${if (snap?.charging == true) " ⚡" else ""}", color = Z.White, fontSize = 14.sp)
                Spacer(Modifier.width(18.dp))
                Box(Modifier.size(38.dp).clip(RoundedCornerShape(19.dp)).background(Z.Surface).clickable(onClick = onExit), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.PowerSettingsNew, null, tint = Z.White, modifier = Modifier.size(20.dp))
                }
            }

            Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                if (games.isEmpty()) {
                    Box(Modifier.fillMaxHeight().width(420.dp).clip(RoundedCornerShape(22.dp)).background(Z.Surface).padding(24.dp), contentAlignment = Alignment.CenterStart) {
                        Text("Belum ada game di perpustakaan. Keluar, lalu tambahkan game dari Lobi.", color = Z.Steel, fontSize = 15.sp)
                    }
                }
                games.forEach { g ->
                    val isSel = g.pkg == selected
                    val shape = RoundedCornerShape(22.dp)
                    Box(
                        Modifier.fillMaxHeight().width(if (isSel) 300.dp else 190.dp).clip(shape)
                            .background(Brush.linearGradient(listOf(if (isSel) accent.copy(alpha = 0.32f) else Z.Surface, Z.Surface)))
                            .border(1.dp, if (isSel) accent.copy(alpha = 0.7f) else Z.Line, shape)
                            .clickable { selected = g.pkg }.padding(16.dp),
                    ) {
                        Column(Modifier.align(Alignment.BottomStart), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            GameIcon(g.icon, if (isSel) 60.dp else 44.dp)
                            Text(g.label, color = Z.White, fontWeight = FontWeight.Bold, fontSize = if (isSel) 18.sp else 14.sp, maxLines = 1)
                            Text("${AppRepo.formatDuration(st.playTime[g.pkg] ?: 0L)} · v${g.version}", color = Z.Steel, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(sel?.label ?: "-", color = Z.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Text(sel?.pkg ?: "", color = Z.Steel, fontSize = 11.sp, maxLines = 1)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        PrimaryButton(
                            if (launching) "Membuka…" else "LUNCURKAN",
                            {
                                val g = sel ?: return@PrimaryButton
                                launching = true
                                scope.launch {
                                    val err = st.launch(g.pkg, "gamespace")
                                    launching = false
                                    if (err != null) st.toast = err
                                }
                            },
                            enabled = sel != null && !launching,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text("$cost Energi", color = Z.Steel, fontSize = 12.sp)
                    }
                }
                val s = snap
                StatTile("Ping", ping?.let { "$it ms" } ?: "Offline")
                StatTile("Suhu", s?.let { String.format(Locale.US, "%.1f°C", it.battTemp) } ?: "-")
                StatTile("CPU", s?.cpuGhz?.let { String.format(Locale.US, "%.2f GHz", it) } ?: "-")
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String) {
    Column(
        Modifier.width(104.dp).clip(RoundedCornerShape(16.dp)).background(Z.Surface).border(1.dp, Z.Line, RoundedCornerShape(16.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(label, color = Z.Steel, fontSize = 11.sp)
        Text(value, color = Z.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
        Spacer(Modifier.height(2.dp))
    }
}
