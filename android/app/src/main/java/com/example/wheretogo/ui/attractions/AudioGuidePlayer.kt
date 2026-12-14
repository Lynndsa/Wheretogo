package com.example.wheretogo.ui.attractions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.wheretogo.data.remote.RetrofitClient
import com.example.wheretogo.ui.theme.*
import java.net.URI
import kotlinx.coroutines.delay

/** При смене записи освобождаем старый плеер и сбрасываем позицию. */
@Composable
fun AudioGuidePlayer(placeId: Long, modifier: Modifier = Modifier, audioUrl: String? = null) {
    val context = LocalContext.current.applicationContext
    val guides = remember(context) { context.assets.list("guides").orEmpty().toSet() }
    val url = remember(placeId, guides, audioUrl) {
        val filename = "id_custom_place=$placeId.mp3"
        if (filename in guides) "asset:///guides/$filename"
        else audioUrl?.takeIf { it.isNotBlank() }?.let {
            runCatching { URI(RetrofitClient.BASE_URL).resolve(it) }.getOrNull()
                ?.takeIf { it.scheme in listOf("http", "https") && it.host != null }?.toString()
        }
    }
    var player by remember(url) { mutableStateOf<ExoPlayer?>(null) }
    var playing by remember(url) { mutableStateOf(false) }
    var loading by remember(url) { mutableStateOf(false) }
    var error by remember(url) { mutableStateOf(false) }
    var position by remember(url) { mutableLongStateOf(0L) }
    var duration by remember(url) { mutableLongStateOf(0L) }
    var seekable by remember(url) { mutableStateOf(false) }
    var dragging by remember(url) { mutableStateOf(false) }
    var draft by remember(url) { mutableFloatStateOf(0f) }
    val active = player
    DisposableEffect(active) {
        val listener = object : Player.Listener {
            override fun onEvents(p: Player, events: Player.Events) {
                playing = p.playWhenReady && p.playbackState != Player.STATE_ENDED
                loading = p.playbackState == Player.STATE_BUFFERING
                duration = p.duration.coerceAtLeast(0L)
                seekable = p.isCurrentMediaItemSeekable
            }
            override fun onPlayerError(e: PlaybackException) { error = true; loading = false; playing = false }
        }
        active?.addListener(listener)
        onDispose { active?.removeListener(listener); active?.release() }
    }
    LaunchedEffect(active) {
        while (active != null) {
            position = active.currentPosition.coerceAtLeast(0L)
            duration = active.duration.coerceAtLeast(0L)
            seekable = active.isCurrentMediaItemSeekable
            delay(250)
        }
    }
    Column(modifier.clip(AppShapes.Card).background(SurfaceColor).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Аудиогид", color = ButtonColor, style = AudioTitleStyle)
                Text(when { url == null -> "Аудиогид пока недоступен"; error -> "Ошибка загрузки. Повторите попытку"; loading -> "Загрузка аудио…"; else -> "История достопримечательности" }, color = ButtonColor, style = RouteMetaStyle)
            }
            IconButton(enabled = url != null, onClick = {
                if (url != null) {
                    val p = player
                    if (p == null) {
                        val newPlayer = ExoPlayer.Builder(context).build()
                        newPlayer.setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_SPEECH).build(), true)
                        newPlayer.setHandleAudioBecomingNoisy(true)
                        newPlayer.setMediaItem(MediaItem.fromUri(url))
                        player = newPlayer
                        loading = true
                        playing = true
                        newPlayer.prepare()
                        newPlayer.play()
                    } else if (error) {
                        error = false; p.prepare(); p.play()
                    } else if (p.playWhenReady && p.playbackState != Player.STATE_ENDED) p.pause()
                    else { if (p.playbackState == Player.STATE_ENDED) p.seekTo(0); p.play() }
                }
            }, modifier = Modifier.size(48.dp).background(ButtonColor.copy(alpha = if (url != null) 1f else .35f), CircleShape)) {
                if (playing) Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(2) { Box(Modifier.width(4.dp).height(18.dp).background(SurfaceColor)) }
                } else Icon(Icons.Default.PlayArrow, "Воспроизвести", tint = SurfaceColor)
            }
        }
        Slider(value = if (dragging) draft else if (duration > 0) (position.toFloat()/duration).coerceIn(0f,1f) else 0f,
            onValueChange = { dragging = true; draft = it },
            onValueChangeFinished = { player?.seekTo((draft * duration.toDouble()).toLong()); dragging = false },
            enabled = seekable && duration > 0,
            colors = SliderDefaults.colors(thumbColor = ButtonColor, activeTrackColor = ButtonColor))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(audioTime(if (dragging) (draft * duration.toDouble()).toLong() else position), color = ButtonColor, style = RouteCaptionStyle)
            Text(audioTime(duration), color = ButtonColor, style = RouteCaptionStyle)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            TextButton(enabled = seekable, onClick = { player?.let { it.seekTo((it.currentPosition - 10000).coerceAtLeast(0)) } }) { Text("−10 сек", color = ButtonColor) }
            TextButton(enabled = seekable && duration > 0, onClick = { player?.let { it.seekTo((it.currentPosition + 10000).coerceAtMost(duration)) } }) { Text("+10 сек", color = ButtonColor) }
        }
    }
}
private fun audioTime(ms: Long): String {
    val seconds = ms / 1000
    return "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
