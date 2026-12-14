package com.example.wheretogo.ui.routes

import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.wheretogo.data.model.PlaceItem
import com.example.wheretogo.ui.theme.*
import java.util.Locale
import java.util.UUID

@Composable
internal fun RouteAudioGuide(routeName: String, places: List<PlaceItem>) {
    if (places.isEmpty()) return
    val context = LocalContext.current.applicationContext
    val clips = remember(places, context) {
        AudioGuideTextBuilder.playlist(places, context.assets.list("guides").orEmpty().toSet())
    }
    key(routeName, clips) {
        var cursor by remember { mutableIntStateOf(0) }
        var playing by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        val clip = clips[cursor]
        val index = clip.stop
        val player = remember { ExoPlayer.Builder(context).build().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH).build(), true)
            setHandleAudioBecomingNoisy(true)
        } }
        DisposableEffect(player) { onDispose { player.release() } }
        val tts = if (clips.any { it.speech != null }) rememberRussianVoice() else null

        fun advance() {
            if (cursor == clips.lastIndex) {
                playing = false
                cursor = 0
            } else cursor++
        }
        fun fail(message: String) {
            playing = false
            error = message
        }

        if (clip.asset != null) {
            DisposableEffect(cursor, error) {
                val listener = object : Player.Listener {
                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_ENDED && playing) advance()
                    }
                    override fun onPlayWhenReadyChanged(value: Boolean, reason: Int) {
                        if (!value && reason != Player.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST) playing = false
                    }
                    override fun onPlayerError(e: PlaybackException) {
                        fail("Не удалось открыть аудиозапись. Повторите попытку.")
                    }
                }
                player.addListener(listener)
                player.setMediaItem(MediaItem.fromUri("asset:///${clip.asset}"))
                onDispose {
                    player.removeListener(listener)
                    player.stop()
                }
            }
            LaunchedEffect(cursor, playing) {
                if (playing) {
                    if (player.playbackState == Player.STATE_IDLE) player.prepare()
                    player.play()
                } else player.pause()
            }
        } else if (playing && tts != null) {
            val engine = tts.engine
            if (tts.failed) {
                LaunchedEffect(cursor) { fail("Для этой остановки нужен русский синтез речи Android.") }
            } else if (engine != null) {
                DisposableEffect(cursor, engine) {
                    val token = UUID.randomUUID().toString()
                    val handler = Handler(Looper.getMainLooper())
                    var active = true
                    engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(id: String?) = Unit
                        override fun onDone(id: String?) {
                            handler.post { if (active && playing && id == token) advance() }
                        }
                        @Deprecated("Required by Android TTS")
                        override fun onError(id: String?) {
                            handler.post { if (active && id == token) fail("Ошибка синтеза речи") }
                        }
                    })
                    if (engine.speak(clip.speech.orEmpty(), TextToSpeech.QUEUE_FLUSH, null, token) != TextToSpeech.SUCCESS) {
                        fail("Не удалось запустить озвучку")
                    }
                    onDispose {
                        active = false
                        engine.setOnUtteranceProgressListener(null)
                        engine.stop()
                    }
                }
            }
        }

        fun select(stop: Int) {
            error = null
            cursor = clips.indexOfFirst { it.stop == stop }
        }
        Card(Modifier.fillMaxWidth().padding(top = 8.dp), shape = AppShapes.Card,
            colors = CardDefaults.cardColors(containerColor = SurfaceColor)) {
            Column(Modifier.fillMaxWidth().padding(8.dp)) {
                Text("Аудиоэкскурсия · ${index + 1} из ${places.size}", color = ButtonColor, style = RouteTitleStyle)
                Text(if (cursor == clips.lastIndex) "Завершение экскурсии" else places[index].name.orEmpty(),
                    color = ButtonColor, style = RouteDescriptionStyle)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically) {
                    TextButton(enabled = index > 0, onClick = { select(index - 1) }) { Text("Назад") }
                    Button(onClick = { error = null; playing = !playing }, colors = primaryButtonColors()) {
                        Text(if (playing) "Пауза" else "Слушать")
                    }
                    TextButton(enabled = index < places.lastIndex, onClick = { select(index + 1) }) { Text("Далее") }
                }
                error?.let { Text(it, color = ErrorColor, style = RouteMetaStyle) }
            }
        }
    }
}

private data class Voice(val engine: TextToSpeech? = null, val failed: Boolean = false)

@Composable
private fun rememberRussianVoice(): Voice {
    val context = LocalContext.current.applicationContext
    var voice by remember { mutableStateOf(Voice()) }
    DisposableEffect(context) {
        val handler = Handler(Looper.getMainLooper())
        var disposed = false
        lateinit var engine: TextToSpeech
        engine = TextToSpeech(context) { status ->
            handler.post {
                if (!disposed) {
                    voice = if (status == TextToSpeech.SUCCESS &&
                        engine.setLanguage(Locale.forLanguageTag("ru-RU")) >= TextToSpeech.LANG_AVAILABLE) {
                        engine.setSpeechRate(0.9f)
                        Voice(engine)
                    } else Voice(failed = true)
                }
            }
        }
        onDispose {
            disposed = true
            engine.stop()
            engine.shutdown()
        }
    }
    return voice
}
