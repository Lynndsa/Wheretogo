package com.example.wheretogo.ui.attractions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.wheretogo.ui.theme.ButtonColor

@Composable
fun AudioGuidePlayer(
    modifier: Modifier = Modifier,
    available: Boolean = false,
    isPlaying: Boolean = false,
    positionMs: Long = 0L,
    durationMs: Long = 0L,
    onPlayPause: () -> Unit = {},
    onSeek: (Long) -> Unit = {}
) {
    val duration = durationMs.coerceAtLeast(0L)
    val position = positionMs.coerceIn(0L, duration)
    Column(
        modifier = modifier.clip(RoundedCornerShape(20.dp))
            .background(Color.White).padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Аудиогид", color = ButtonColor,
                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(if (available) "История достопримечательности" else "Аудиогид пока недоступен",
                    color = ButtonColor.copy(alpha = 0.75f), fontSize = 13.sp)
            }
            IconButton(onClick = onPlayPause, enabled = available,
                modifier = Modifier.size(48.dp).background(
                    ButtonColor.copy(alpha = if (available) 1f else 0.35f), CircleShape)) {
                if (isPlaying) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(2) { Box(Modifier.width(4.dp).height(18.dp).background(Color.White)) }
                    }
                } else {
                    Icon(Icons.Default.PlayArrow, "Воспроизвести", tint = Color.White)
                }
            }
        }
        Slider(value = if (duration > 0) position.toFloat() / duration.toFloat() else 0f,
            onValueChange = { onSeek((it * duration.toDouble()).toLong()) },
            enabled = available && duration > 0,
            colors = SliderDefaults.colors(thumbColor = ButtonColor, activeTrackColor = ButtonColor,
                inactiveTrackColor = ButtonColor.copy(alpha = 0.15f)))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(audioTime(position), color = ButtonColor, fontSize = 12.sp)
            Text(audioTime(duration), color = ButtonColor, fontSize = 12.sp)
        }
    }
}

private fun audioTime(ms: Long): String {
    val seconds = ms / 1000
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
