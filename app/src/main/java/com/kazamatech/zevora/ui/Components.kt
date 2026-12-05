package com.kazamatech.zevora.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun ZCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(22.dp)
    var m = modifier.fillMaxWidth().clip(shape).background(Z.Surface).border(1.dp, Z.Line, shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Column(m.padding(18.dp), content = content)
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Row(modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(20.dp).background(LocalAccent.current.color, RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(10.dp))
        Text(text, color = Z.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun IconBox(icon: ImageVector, modifier: Modifier = Modifier, tint: Color = LocalAccent.current.color, box: Dp = 44.dp) {
    Box(modifier.size(box).clip(RoundedCornerShape(14.dp)).background(tint.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(box * 0.5f))
    }
}

@Composable
fun ZSwitch(checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    val accent = LocalAccent.current.color
    Switch(
        checked = checked, onCheckedChange = onChange, enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = Z.Obsidian, checkedTrackColor = accent,
            uncheckedThumbColor = Z.Steel, uncheckedTrackColor = Z.Surface2, uncheckedBorderColor = Z.Surface2,
            disabledCheckedTrackColor = accent.copy(alpha = 0.4f), disabledUncheckedTrackColor = Z.Surface2,
        ),
    )
}

@Composable
fun ZChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val accent = LocalAccent.current.color
    Box(
        Modifier.clip(RoundedCornerShape(50)).background(if (selected) accent else Z.Surface2).clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) { Text(text, color = if (selected) Z.Obsidian else Z.Steel, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, danger: Boolean = false) {
    val accent = LocalAccent.current.color
    val bg = if (danger) Brush.horizontalGradient(listOf(Z.Danger, Color(0xFF9B1C2E)))
    else Brush.horizontalGradient(listOf(accent, accent.copy(alpha = 0.75f)))
    Box(
        modifier.clip(RoundedCornerShape(16.dp)).background(if (enabled) bg else Brush.horizontalGradient(listOf(Z.Surface2, Z.Surface2)))
            .clickable(enabled = enabled, onClick = onClick).padding(horizontal = 22.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = if (enabled) (if (danger) Z.White else Z.Obsidian) else Z.Steel, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
}

@Composable
fun GameIcon(bitmap: ImageBitmap?, size: Dp, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(size * 0.24f)
    if (bitmap != null) Image(bitmap, null, modifier.size(size).clip(shape))
    else Box(modifier.size(size).clip(shape).background(Z.Surface2))
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZSheet(onDismiss: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Z.Sheet, contentColor = Z.White,
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp), content = content,
        )
    }
}

/** Geser untuk membuka. onComplete dipanggil saat tombol digeser lebih dari 85%. */
@Composable
fun SlideToOpen(label: String, enabled: Boolean = true, onComplete: () -> Unit) {
    val accent = LocalAccent.current.color
    val thumbPx = with(LocalDensity.current) { 60.dp.toPx() }
    var widthPx by remember { mutableIntStateOf(0) }
    var off by remember { mutableFloatStateOf(0f) }
    Box(Modifier.fillMaxWidth().height(60.dp).clip(RoundedCornerShape(18.dp)).background(Z.Surface2).onSizeChanged { widthPx = it.width }) {
        Text(label, Modifier.align(Alignment.Center), color = Z.Steel, fontWeight = FontWeight.SemiBold)
        Box(
            Modifier.offset { IntOffset(off.roundToInt(), 0) }.padding(4.dp).size(52.dp).clip(RoundedCornerShape(14.dp))
                .background(if (enabled) accent else Z.Steel.copy(alpha = 0.3f))
                .pointerInput(enabled) {
                    if (!enabled) return@pointerInput
                    detectHorizontalDragGestures(
                        onDragEnd = { if (off > (widthPx - thumbPx) * 0.85f) onComplete(); off = 0f },
                        onDragCancel = { off = 0f },
                    ) { change, drag ->
                        change.consume()
                        off = (off + drag).coerceIn(0f, (widthPx - thumbPx).coerceAtLeast(0f))
                    }
                },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Rounded.PlayArrow, null, tint = Z.Obsidian) }
    }
}

/** Emblem Z geometris (bentuk sama dengan logo/ikon aplikasi). */
fun emblemPath(w: Float, h: Float): Path {
    val pts = listOf(14f to 16f, 86f to 16f, 86f to 30f, 40f to 70f, 86f to 70f, 86f to 84f, 14f to 84f, 14f to 70f, 60f to 30f, 14f to 30f)
    return Path().apply {
        pts.forEachIndexed { i, (x, y) -> if (i == 0) moveTo(x * w / 100f, y * h / 100f) else lineTo(x * w / 100f, y * h / 100f) }
        close()
    }
}

@Composable
fun ZEmblem(modifier: Modifier = Modifier, alpha: Float = 1f) {
    val c = LocalAccent.current.color
    Canvas(modifier) {
        drawPath(emblemPath(size.width, size.height), Brush.linearGradient(listOf(c, Z.Blue), Offset.Zero, Offset(size.width, size.height)), alpha = alpha)
    }
}
