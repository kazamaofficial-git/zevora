package com.kazamatech.zevora.ui

import android.app.Activity
import android.content.pm.ActivityInfo
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SportsEsports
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kazamatech.zevora.ResumeBus
import com.kazamatech.zevora.core.AppItem

enum class Tab(val label: String, val icon: ImageVector) {
    Profil("Profil", Icons.Rounded.Person),
    Lobi("Lobi", Icons.Rounded.SportsEsports),
    Labs("Game-Labs", Icons.Rounded.Science),
}

enum class Phase { Main, Intro, GameSpace }

@Composable
fun ZevoraApp() {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val st = remember { AppState(ctx.applicationContext, scope) }
    var phase by remember { mutableStateOf(Phase.Main) }
    var tab by remember { mutableStateOf(Tab.Lobi) }
    var showSettings by remember { mutableStateOf(false) }
    var showLicense by remember { mutableStateOf(false) }
    var showSelector by remember { mutableStateOf(false) }
    var showActivation by remember { mutableStateOf(false) }
    var launchApp by remember { mutableStateOf<AppItem?>(null) }

    LaunchedEffect(Unit) { st.init() }
    LaunchedEffect(phase) {
        (ctx as? Activity)?.requestedOrientation =
            if (phase == Phase.Main) ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED else ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
    }
    LaunchedEffect(st.toast) {
        st.toast?.let { Toast.makeText(ctx, it, Toast.LENGTH_SHORT).show(); st.toast = null }
    }
    val tick = ResumeBus.tick
    LaunchedEffect(tick) { if (tick > 0) { st.refresh(); st.refreshPlayTime() } }

    ZevoraTheme(st.accent) {
        Box(Modifier.fillMaxSize().background(Z.Obsidian)) {
            when (phase) {
                Phase.Intro -> IntroScreen(onDone = { phase = Phase.GameSpace })
                Phase.GameSpace -> {
                    BackHandler { phase = Phase.Main }
                    GameSpaceScreen(st, onExit = { phase = Phase.Main })
                }
                Phase.Main -> {
                    Box(
                        Modifier.fillMaxWidth().height(320.dp).background(
                            Brush.radialGradient(listOf(st.accent.color.copy(alpha = 0.14f), Color.Transparent), radius = 700f),
                        ),
                    )
                    when (tab) {
                        Tab.Profil -> ProfileScreen(st, onSettings = { showSettings = true }, onLicense = { showLicense = true }, onActivation = { showActivation = true })
                        Tab.Lobi -> LobbyScreen(
                            st,
                            onGameSpace = { phase = if (st.introOn) Phase.Intro else Phase.GameSpace },
                            onSelector = { showSelector = true },
                            onPick = { launchApp = it },
                        )
                        Tab.Labs -> LabsScreen(st, onActivation = { showActivation = true })
                    }
                    PillNav(tab, { tab = it }, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 14.dp))

                    if (showSettings) SettingsSheet(st) { showSettings = false }
                    if (showLicense) LicenseSheet(st) { showLicense = false }
                    if (showSelector) SelectorSheet(st) { showSelector = false }
                    launchApp?.let { app -> LaunchSheet(st, app, onDismiss = { launchApp = null }, onNeedLicense = { showLicense = true }) }
                    if (showActivation) ActivationScreen(st) { showActivation = false }
                }
            }
        }
    }
}

@Composable
private fun PillNav(tab: Tab, onTab: (Tab) -> Unit, modifier: Modifier) {
    val accent = LocalAccent.current.color
    val shape = RoundedCornerShape(26.dp)
    Row(
        modifier.clip(shape).background(Color(0xEB101325)).border(1.dp, Z.Line, shape).padding(6.dp),
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp),
    ) {
        Tab.entries.forEach { t ->
            val sel = t == tab
            Row(
                Modifier.clip(RoundedCornerShape(20.dp)).background(if (sel) accent.copy(alpha = 0.16f) else Color.Transparent)
                    .clickable { onTab(t) }.padding(horizontal = if (sel) 20.dp else 18.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(t.icon, t.label, tint = if (sel) accent else Z.Steel)
                if (sel) {
                    Spacer(Modifier.width(8.dp))
                    Text(t.label, color = accent, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }
}
