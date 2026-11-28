package com.htg.yesaid

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object PlaybackUi {
    var quoteText by mutableStateOf<String?>(null)
    var isPlaying by mutableStateOf(false)
    var isLoading by mutableStateOf(false)
    // Bumped when a song file is added, so the bar re-checks its song.
    var libraryVersion by mutableIntStateOf(0)
}

/** Plays the quoted line from a song file already stored on the phone. */
private object InAppPlayer {

    private var player: ExoPlayer? = null

    private fun ensurePlayer(context: Context): ExoPlayer {
        player?.let { return it }
        val created = ExoPlayer.Builder(context.applicationContext)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(C.USAGE_MEDIA)
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true
            )
            .setHandleAudioBecomingNoisy(true)
            .build()
        created.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                PlaybackUi.isPlaying = isPlaying
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) PlaybackUi.isLoading = false
                if (playbackState == Player.STATE_ENDED) PlaybackUi.isPlaying = false
            }
        })
        player = created
        return created
    }

    fun toggle(context: Context, quote: Quote, startSeconds: Int) {
        val current = player
        if (current != null && current.isPlaying && PlaybackUi.quoteText == quote.text) {
            current.pause()
            PlaybackUi.isPlaying = false
            return
        }
        play(context, quote, startSeconds, AudioLibrary.find(context, quote.song.orEmpty()))
    }

    fun play(context: Context, quote: Quote, startSeconds: Int, uri: Uri?) {
        if (uri == null) {
            PlaybackUi.libraryVersion++
            return
        }
        val exo = ensurePlayer(context)
        PlaybackUi.quoteText = quote.text
        PlaybackUi.isLoading = true

        runCatching {
            exo.setMediaItem(MediaItem.fromUri(uri))
            exo.prepare()
            exo.seekTo(startSeconds * 1000L)
            exo.play()
        }.onFailure {
            PlaybackUi.isLoading = false
            PlaybackUi.isPlaying = false
            return
        }
        // The line is only the entry point: the song keeps playing past the clip.
    }

    fun stop() {
        runCatching { player?.pause() }
        PlaybackUi.isPlaying = false
        PlaybackUi.isLoading = false
    }

    fun release() {
        runCatching { player?.release() }
        player = null
        PlaybackUi.isPlaying = false
        PlaybackUi.isLoading = false
        PlaybackUi.quoteText = null
    }
}

fun stopQuotePlayback() = InAppPlayer.stop()

fun releaseQuotePlayer() = InAppPlayer.release()

@Composable
fun QuotePlayerBar(quote: Quote, startSeconds: Int, accent: Color, fg: Color) {
    val context = LocalContext.current
    val song = quote.song.orEmpty()
    val onAccent = if (accent.luminance() > 0.5f) Color(0xFF111111) else Color.White

    val isPlaying = PlaybackUi.isPlaying && PlaybackUi.quoteText == quote.text
    val isLoading = PlaybackUi.isLoading && PlaybackUi.quoteText == quote.text
    var resolved by remember(song, PlaybackUi.libraryVersion) { mutableStateOf<Uri?>(null) }
    var checked by remember(song, PlaybackUi.libraryVersion) { mutableStateOf(false) }

    LaunchedEffect(song, PlaybackUi.libraryVersion) {
        val found = withContext(Dispatchers.IO) { AudioLibrary.find(context, song) }
        resolved = found
        checked = true
    }

    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            AudioLibrary.setPicked(context, song, uri)
            resolved = uri
            PlaybackUi.libraryVersion++
            InAppPlayer.play(context, quote, startSeconds, uri)
        }
    }

    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        PlaybackUi.libraryVersion++
        if (granted) {
            val uri = AudioLibrary.find(context, song)
            if (uri != null) InAppPlayer.play(context, quote, startSeconds, uri)
            else pickFile.launch(arrayOf("audio/*"))
        }
    }

    fun onTap() {
        if (isPlaying) {
            InAppPlayer.stop()
            return
        }
        val uri = resolved
        when {
            !AudioLibrary.hasPermission(context) -> askPermission.launch(AudioLibrary.permission())
            uri != null -> InAppPlayer.play(context, quote, startSeconds, uri)
            else -> pickFile.launch(arrayOf("audio/*"))
        }
    }

    Surface(
        onClick = { onTap() },
        shape = RoundedCornerShape(22.dp),
        color = fg.copy(alpha = 0.08f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(38.dp).background(accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = onAccent
                    )
                } else {
                    Icon(
                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play this line",
                        tint = onAccent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = song,
                    color = fg,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = when {
                        isLoading -> "Cueing the song\u2026"
                        isPlaying -> "Playing the song"
                        checked && resolved == null -> "Not on this phone \u00B7 tap to pick the file"
                        startSeconds > 0 -> "Play from this line \u00B7 from your phone"
                        else -> "Play the song \u00B7 from your phone"
                    },
                    color = fg.copy(alpha = 0.55f),
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
