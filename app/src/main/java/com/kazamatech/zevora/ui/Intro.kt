package com.kazamatech.zevora.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Intro Zevora (muncul saat masuk Game Space): cincin orbital menyapu, emblem Z tergambar lalu terisi,
 * wordmark metalik muncul, diikuti tagline. Ketuk untuk melewati.
 */
@Composable
fun IntroScreen(onDone: () -> Unit) {
    val p = remember { Animatable(0f) }
    var finished by remember { mutableStateOf(false) }
    val finish = { if (!finished) { finished = true; onDone() } }
    LaunchedEffect(Unit) {
        p.animateTo(1f, tween(2800, easing = LinearEasing))
        delay(500)
        finish()
    }
    val accent = LocalAccent.current.color
    val t = p.value

    Box(
        Modifier.fillMaxSize()
            .background(Brush.radialGradient(listOf(Color(0xFF1B1446), Z.Obsidian)))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { finish() },
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(44.dp)) {
            Canvas(Modifier.size(190.dp)) {
                val ringP = (t / 0.6f).coerceIn(0f, 1f)
                val zP = ((t - 0.15f) / 0.5f).coerceIn(0f, 1f)
                val fillA = ((t - 0.6f) / 0.25f).coerceIn(0f, 1f)
                rotate(-22f, Offset(size.width / 2f, size.height / 2f)) {
                    drawArc(
                        brush = Brush.sweepGradient(listOf(Z.Blue.copy(alpha = 0f), Z.Blue, accent), Offset(size.width / 2f, size.height / 2f)),
                        startAngle = -90f, sweepAngle = 360f * ringP, useCenter = false,
                        topLeft = Offset(-size.width * 0.10f, size.height * 0.29f),
                        size = Size(size.width * 1.20f, size.height * 0.42f),
                        style = Stroke(3.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
                val path = emblemPath(size.width, size.height)
                val pm = PathMeasure().apply { setPath(path, false) }
                val seg = Path()
                pm.getSegment(0f, pm.length * zP, seg, true)
                val brush = Brush.linearGradient(listOf(accent, Z.Blue), Offset.Zero, Offset(size.width, size.height))
                drawPath(seg, brush, style = Stroke(2.5.dp.toPx(), join = StrokeJoin.Round))
                drawPath(path, brush, alpha = fillA)
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val wA = ((t - 0.5f) / 0.3f).coerceIn(0f, 1f)
                val tA = ((t - 0.75f) / 0.25f).coerceIn(0f, 1f)
                Text(
                    "ZEVORA",
                    style = TextStyle(
                        brush = Brush.verticalGradient(listOf(Color.White, Z.Steel)), alpha = wA,
                        fontSize = 46.sp, fontWeight = FontWeight.Bold, letterSpacing = (16f - 11f * wA).sp,
                    ),
                )
                Text("NEXT GENERATION GAMING SPACE", color = Z.Blue.copy(alpha = tA), fontSize = 12.sp, letterSpacing = 3.sp, fontWeight = FontWeight.SemiBold)
                Text("PLAY BEYOND LIMITS.", color = Z.Steel.copy(alpha = tA), fontSize = 12.sp, letterSpacing = 3.sp)
            }
        }
        Text("Ketuk untuk melewati", color = Z.Steel.copy(alpha = 0.6f), fontSize = 12.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp))
    }
}
