package com.kazamatech.zevora.ui

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.kazamatech.zevora.core.AppItem
import com.kazamatech.zevora.core.AppRepo
import com.kazamatech.zevora.core.License
import kotlinx.coroutines.launch

@Composable
fun RoleBadge(lic: License) {
    val accent = LocalAccent.current.color
    Row(
        Modifier.clip(RoundedCornerShape(18.dp)).background(Z.Surface).padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Verified, null, tint = if (lic.isActive) accent else Z.Steel, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(if (lic.isActive) lic.roleLabel else "Tanpa lisensi", color = Z.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun LobbyScreen(st: AppState, onGameSpace: () -> Unit, onSelector: () -> Unit, onPick: (AppItem) -> Unit) {
    val lic = st.license
    val games = st.libraryApps
    val activity = LocalContext.current as? Activity
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 130.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Lobi", color = Z.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Text("Zevora Beta", color = Z.Steel, fontSize = 14.sp)
            }
            RoleBadge(lic)
        }

        ZCard {
            Box(Modifier.fillMaxWidth()) {
                ZEmblem(Modifier.align(Alignment.TopEnd).size(120.dp), alpha = 0.16f)
                Column {
                    Text("GAME", color = Z.Steel, fontSize = 15.sp, letterSpacing = 2.sp)
                    Text("ZEVORA", color = Z.White, fontSize = 34.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Text("v${st.versionName}", color = Z.Steel, fontSize = 13.sp)
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBox(Icons.Rounded.Bolt, box = 50.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Energi", color = Z.Steel, fontSize = 13.sp)
                    Text(
                        when { !lic.isActive -> "-"; lic.unlimited -> "∞"; else -> "${lic.remaining}" },
                        color = Z.White, fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    )
                }
                Row(
                    Modifier.clip(RoundedCornerShape(20.dp)).background(LocalAccent.current.color.copy(alpha = 0.18f)).clickable(onClick = onGameSpace).padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("Game", color = Z.White, fontSize = 13.sp)
                        Text("Space", color = Z.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Icon(Icons.Rounded.RocketLaunch, null, tint = LocalAccent.current.color, modifier = Modifier.size(28.dp))
                }
            }
            if (lic.canWatchAds) {
                Spacer(Modifier.height(14.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Z.Surface2)
                        .clickable { activity?.let { st.watchAd(it) } }.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.PlayCircle, null, tint = LocalAccent.current.color)
                    Spacer(Modifier.width(10.dp))
                    Text("Tonton iklan, dapat +${lic.adReward} Energi", color = Z.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Text("${lic.adsLeft} tersisa", color = Z.Steel, fontSize = 12.sp)
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            SectionTitle("Perpustakaan Game")
            Spacer(Modifier.width(8.dp))
            Text("${games.size} / ${st.maxGames}", color = Z.Steel, fontSize = 14.sp)
            Spacer(Modifier.weight(1f))
            Row(
                Modifier.clip(RoundedCornerShape(20.dp)).background(Z.Surface).clickable(onClick = onSelector).padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Tambah Game", color = Z.Steel, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Rounded.Add, null, tint = LocalAccent.current.color, modifier = Modifier.size(18.dp))
            }
        }

        if (games.isEmpty()) {
            ZCard { Text("Belum ada game. Ketuk Tambah Game untuk memilih dari aplikasi yang terpasang.", color = Z.Steel) }
        }
        games.forEach { g ->
            ZCard(onClick = { onPick(g) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GameIcon(g.icon, 56.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(g.label, color = Z.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(AppRepo.formatDuration(st.playTime[g.pkg] ?: 0L), color = Z.Steel, fontSize = 13.sp)
                    }
                    Icon(Icons.Rounded.ChevronRight, null, tint = Z.Steel)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaunchSheet(st: AppState, app: AppItem, onDismiss: () -> Unit, onNeedLicense: () -> Unit) {
    val scope = rememberCoroutineScope()
    val activity = LocalContext.current as? Activity
    var mode by remember { mutableStateOf("gamespace") }
    var launching by remember { mutableStateOf(false) }
    val lic = st.license
    val cost = st.costOf(mode)
    val permitted = lic.can("launch_$mode")
    val enough = lic.unlimited || lic.remaining >= cost

    ZSheet(onDismiss) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            GameIcon(app.icon, 64.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(app.label, color = Z.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(app.pkg, color = Z.Steel, fontSize = 12.sp, maxLines = 1)
                Text("Main ${AppRepo.formatDuration(st.playTime[app.pkg] ?: 0L)}", color = Z.Steel, fontSize = 12.sp)
            }
            Text("v${app.version}", color = LocalAccent.current.color, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Text("Pilih Mode Peluncuran", color = Z.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ModeCard("gamespace", "Game Space", st.meta.costGameSpace, mode == "gamespace", Icons.Rounded.RocketLaunch, Modifier.weight(1f)) { mode = "gamespace" }
            ModeCard("direct", "Buka Langsung", st.meta.costDirect, mode == "direct", Icons.Rounded.PlayCircle, Modifier.weight(1f)) { mode = "direct" }
        }
        when {
            !lic.isActive -> {
                Text(
                    if (st.prefs.licenseKey == null) "Masukkan license key untuk meluncurkan game." else lic.statusText2(),
                    color = Z.Steel, fontSize = 14.sp,
                )
                PrimaryButton("Masukkan License Key", { onDismiss(); onNeedLicense() }, Modifier.fillMaxWidth())
            }
            !permitted -> Text("Role ${lic.roleLabel} tidak punya izin untuk mode ini.", color = Z.Danger, fontSize = 14.sp)
            !enough -> {
                Text("Energi tidak cukup (butuh $cost, sisa ${lic.remaining}).", color = Z.Danger, fontSize = 14.sp)
                if (lic.canWatchAds) PrimaryButton("Tonton iklan +${lic.adReward} Energi", { activity?.let { st.watchAd(it) } }, Modifier.fillMaxWidth())
            }
            else -> SlideToOpen(if (launching) "Membuka…" else "Geser untuk Membuka", enabled = !launching) {
                launching = true
                scope.launch {
                    val err = st.launch(app.pkg, mode)
                    launching = false
                    if (err != null) st.toast = err else onDismiss()
                }
            }
        }
    }
}

private fun License.statusText2(): String = when (status) {
    "pending" -> "Menunggu persetujuan admin. Mode peluncuran aktif setelah disetujui."
    "expired" -> "Masa berlaku license sudah habis."
    "revoked" -> "License ini sudah dicabut."
    "offline" -> "Tidak ada koneksi ke server."
    else -> message ?: "License belum aktif."
}

@Composable
private fun ModeCard(id: String, title: String, cost: Int, selected: Boolean, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier, onClick: () -> Unit) {
    val accent = LocalAccent.current.color
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier.clip(shape).background(if (selected) accent.copy(alpha = 0.12f) else Z.Surface)
            .clickable(onClick = onClick).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, null, tint = if (selected) accent else Z.Steel, modifier = Modifier.size(34.dp))
        Text(title, color = if (selected) accent else Z.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Row(
            Modifier.clip(RoundedCornerShape(12.dp)).background(Z.Surface2).padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Bolt, null, tint = if (selected) accent else Z.Steel, modifier = Modifier.size(14.dp))
            Text("$cost Energi", color = Z.Steel, fontSize = 12.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectorSheet(st: AppState, onDismiss: () -> Unit) {
    var query by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Semua") }
    val list = st.apps.filter { a ->
        (query.isBlank() || a.label.contains(query, true) || a.pkg.contains(query, true)) &&
            when (filter) {
                "Game" -> a.isGame
                "Aplikasi" -> !a.isGame
                "Ditambahkan" -> a.pkg in st.library
                "Belum" -> a.pkg !in st.library
                else -> true
            }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Z.Sheet, contentColor = Z.White,
    ) {
        Column(Modifier.fillMaxHeight(0.92f).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Text("App Selector", color = Z.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("${st.library.size} Ditambahkan (maks ${st.maxGames})", color = LocalAccent.current.color, fontSize = 13.sp)
            }
            ZTextField(query, { query = it }, "Cari aplikasi", leading = Icons.Rounded.Search)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Semua", "Game", "Aplikasi", "Ditambahkan", "Belum").forEach { f -> ZChip(if (f == "Belum") "Belum Ditambahkan" else f, filter == f) { filter = f } }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(list, key = { it.pkg }) { a ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Z.Surface).padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GameIcon(a.icon, 46.dp)
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(a.label, color = Z.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, maxLines = 1)
                            Text(
                                if ((st.playTime[a.pkg] ?: 0L) > 0L) "Waktu bermain: ${AppRepo.formatDuration(st.playTime[a.pkg] ?: 0L)}" else a.pkg,
                                color = Z.Steel, fontSize = 12.sp, maxLines = 1,
                            )
                        }
                        ZSwitch(a.pkg in st.library) { st.toggleLibrary(a.pkg) }
                    }
                }
            }
        }
    }
}
