package com.kazamatech.zevora.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

object Z {
    val Obsidian = Color(0xFF080A14)
    val Deep = Color(0xFF0D1022)
    val Surface = Color(0xFF121629)
    val Surface2 = Color(0xFF1A1F38)
    val Sheet = Color(0xFF101325)
    val Purple = Color(0xFF8B5CF6)
    val Blue = Color(0xFF25C6FF)
    val White = Color(0xFFF4F6FF)
    val Steel = Color(0xFF9AA4C3)
    val Danger = Color(0xFFE5384B)
    val Ok = Color(0xFF34D399)
    val Line = Color(0x1AFFFFFF)
}

enum class Accent(val id: String, val label: String, val color: Color) {
    Ungu("ungu", "Ungu Elektrik", Color(0xFF8B5CF6)),
    Biru("biru", "Biru Listrik", Color(0xFF25C6FF)),
    Tosca("tosca", "Tosca Neon", Color(0xFF1CF2C8)),
    Crimson("crimson", "Merah Crimson", Color(0xFFE5384B));

    companion object {
        fun from(id: String?) = entries.firstOrNull { it.id == id } ?: Ungu
    }
}

val LocalAccent = staticCompositionLocalOf { Accent.Ungu }

@Composable
fun ZevoraTheme(accent: Accent, content: @Composable () -> Unit) {
    val scheme = darkColorScheme(
        primary = accent.color, onPrimary = Z.Obsidian,
        background = Z.Obsidian, onBackground = Z.White,
        surface = Z.Surface, onSurface = Z.White,
        surfaceVariant = Z.Surface2, onSurfaceVariant = Z.Steel,
        secondary = Z.Blue, outline = Color(0xFF2A3050),
    )
    CompositionLocalProvider(LocalAccent provides accent) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
