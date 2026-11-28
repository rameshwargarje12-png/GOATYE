package com.htg.yesaid

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat

// A song file the user already has on the phone.
data class AudioTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val uri: Uri
)

/**
 * Finds the audio file for a song in the phone's own music library, so playback
 * happens inside this app instead of being handed to another player.
 */
object AudioLibrary {

    private const val PREFS = "song_files"
    private const val LIBRARY_TTL_MS = 60_000L

    private var cache: List<AudioTrack> = emptyList()
    private var cacheAt = 0L

    fun permission(): String =
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_AUDIO
        else Manifest.permission.READ_EXTERNAL_STORAGE

    fun hasPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, permission()) == PackageManager.PERMISSION_GRANTED

    fun tracks(context: Context, force: Boolean = false): List<AudioTrack> {
        val now = System.currentTimeMillis()
        if (!force && cache.isNotEmpty() && now - cacheAt < LIBRARY_TTL_MS) return cache
        val found = mutableListOf<AudioTrack>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION
        )
        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                "${MediaStore.Audio.Media.IS_MUSIC} != 0",
                null,
                null
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    found += AudioTrack(
                        id = id,
                        title = cursor.getString(titleCol).orEmpty(),
                        artist = cursor.getString(artistCol).orEmpty(),
                        durationMs = cursor.getLong(durationCol),
                        uri = Uri.withAppendedPath(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                            id.toString()
                        )
                    )
                }
            }
        }
        cache = found
        cacheAt = now
        return found
    }

    /** The file the user picked by hand for this song, if any. */
    fun picked(context: Context, song: String): Uri? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(key(song), null)
            ?.let { runCatching { Uri.parse(it) }.getOrNull() }

    fun setPicked(context: Context, song: String, uri: Uri) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(key(song), uri.toString()).apply()
    }

    /** Best match for [song] in the phone's library. */
    fun find(context: Context, song: String): Uri? {
        picked(context, song)?.let { return it }
        if (!hasPermission(context)) return null
        val wanted = normalize(song)
        if (wanted.isEmpty()) return null
        val scored = tracks(context).mapNotNull { track ->
            val score = score(wanted, track)
            if (score > 0) track to score else null
        }
        return scored.maxWithOrNull(
            compareBy<Pair<AudioTrack, Int>> { it.second }.thenBy { -it.first.title.length }
        )?.first?.uri
    }

    private fun key(song: String) = "song_" + normalize(song).replace(' ', '_')

    private val FILLER = setOf(
        "official", "audio", "video", "music", "lyrics", "lyric", "hd", "hq", "explicit",
        "clean", "album", "single", "main", "version", "bonus", "track", "remaster",
        "remastered", "original", "the", "a", "mix", "radio", "grammy", "edition",
        "feat", "ft", "with", "and", "deluxe", "digital"
    )

    private val BAD = listOf(
        "remix", "cover", "slowed", "reverb", "instrumental", "karaoke", "live",
        "freestyle", "but it will", "mashup", "nightcore", "8d", "sped up"
    )

    private fun normalize(text: String): String {
        val lowered = text.lowercase()
        // Drop anything in brackets/parentheses: "(feat. X)", "[Bonus Track]", ...
        val noBrackets = lowered
            .replace(Regex("\\([^)]*\\)"), " ")
            .replace(Regex("\\[[^]]*]"), " ")
        return noBrackets
            .replace(Regex("[^a-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun score(wanted: String, track: AudioTrack): Int {
        val wantedWords = wanted.split(' ').filter { it.isNotBlank() }
        if (wantedWords.isEmpty()) return 0

        // Titles in the library are either "<song> (feat ...)" or "<uploader> - <song>".
        val plain = normalize(track.title)
        val candidates = mutableListOf(plain)
        plain.split(" - ").lastOrNull()?.let { candidates += it }
        // Some uploads put commentary in a second segment: "SONG - ALBUM NEW MUSIC VIDEO".
        track.title.split(" - ").forEach { candidates += normalize(it) }
        candidates += normalize(track.artist + " " + track.title)

        var best = 0
        for (raw in candidates) {
            var words = raw.split(' ').filter { it.isNotBlank() }
            if (words.isEmpty()) continue
            // Cut the featuring credit: "good life ft t pain".
            val featuring = words.indexOfFirst { it == "ft" || it == "feat" }
            if (featuring > 0) words = words.take(featuring)
            // Uploads put the artist before the song title, or after it.
            while (words.size > wantedWords.size && words.first() in ARTIST) words = words.drop(1)
            while (words.size > wantedWords.size && words.last() in ARTIST) words = words.dropLast(1)
            val match = commonPrefix(words, wantedWords)
            if (match < wantedWords.size) continue
            val rest = words.drop(wantedWords.size)
            if (rest.any { word -> BAD.any { it.split(' ').all { b -> b == word } } }) continue
            if (rest.none { it !in FILLER }) {
                val exact = candidates.any { it == wanted }
                best = maxOf(best, if (exact) 100 else 10 + wantedWords.size)
            }
        }
        return best
    }

    private val ARTIST = setOf("kanye", "ye", "west")

    private fun commonPrefix(a: List<String>, b: List<String>): Int {
        var i = 0
        while (i < a.size && i < b.size && a[i] == b[i]) i++
        return i
    }
}
