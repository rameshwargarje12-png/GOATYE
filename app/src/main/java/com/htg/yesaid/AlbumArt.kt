package com.htg.yesaid

import android.content.Context
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Album artwork for a quote: the album's own cover, fetched once and cached on the
 * device. Artwork embedded in the song file is only a fallback, because files ripped
 * from video sites often carry a padded video thumbnail instead of the cover.
 */
object AlbumArt {

    private val cache = HashMap<String, ImageBitmap?>()

    suspend fun load(context: Context, song: String?, album: String?): ImageBitmap? {
        val key = album ?: song ?: return null
        if (cache.containsKey(key)) return cache[key]
        val art = withContext(Dispatchers.IO) {
            val fetched = album?.let { fetch(context, it) }
            fetched ?: song?.let { AudioLibrary.find(context, it) }?.let { embedded(context, it) }
        }
        cache[key] = art
        return art
    }

    fun forget() = cache.clear()

    private fun embedded(context: Context, uri: Uri): ImageBitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val bytes = retriever.embeddedPicture ?: return null
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (t: Throwable) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    /** The cached cover file for an album, fetched on first use. Also used by the widget. */
    suspend fun coverFile(context: Context, album: String?): File? = withContext(Dispatchers.IO) {
        album?.let { cachedCover(context, it) }
    }

    private fun cachedCover(context: Context, album: String): File? {
        val dir = File(context.filesDir, "art2").apply { mkdirs() }
        val file = File(dir, slug(album) + ".jpg")
        if (file.exists() && file.length() > 0) return file
        val bytes = fromItunes(album) ?: fromCoverArtArchive(album) ?: return null
        if (bytes.isEmpty()) return null
        runCatching { file.writeBytes(bytes) }
        return file
    }

    private fun fetch(context: Context, album: String): ImageBitmap? {
        val file = cachedCover(context, album) ?: return null
        return runCatching { BitmapFactory.decodeFile(file.path)?.asImageBitmap() }.getOrNull()
    }

    /** Apple's catalogue carries most of the albums. */
    private fun fromItunes(album: String): ByteArray? = runCatching {
        val query = URLEncoder.encode("Kanye West $album", "UTF-8")
        val json = text("https://itunes.apple.com/search?term=$query&entity=album&limit=10") ?: return null
        val results = JSONObject(json).optJSONArray("results") ?: return null
        val wanted = slug(album)
        var artwork: String? = null
        // Only accept the same album, never a loosely related one.
        for (pass in 0..1) {
            for (i in 0 until results.length()) {
                val name = slug(results.getJSONObject(i).optString("collectionName"))
                val hit = if (pass == 0) name == wanted else name.startsWith(wanted)
                if (hit && wanted.isNotEmpty()) {
                    artwork = results.getJSONObject(i).optString("artworkUrl100")
                    break
                }
            }
            if (!artwork.isNullOrBlank()) break
        }
        val url = artwork?.replace("100x100bb", "600x600bb") ?: return null
        bytes(url)
    }.getOrNull()

    /** Albums Apple doesn't license (e.g. Yeezus) come from MusicBrainz / Cover Art Archive. */
    private fun fromCoverArtArchive(album: String): ByteArray? = runCatching {
        val query = URLEncoder.encode("releasegroup:\"$album\" AND artist:\"Kanye West\"", "UTF-8")
        val json = text("https://musicbrainz.org/ws/2/release-group/?query=$query&fmt=json&limit=5")
            ?: return null
        val groups = JSONObject(json).optJSONArray("release-groups") ?: return null
        val wanted = slug(album)
        for (i in 0 until groups.length()) {
            val group = groups.getJSONObject(i)
            if (slug(group.optString("title")) != wanted) continue
            val id = group.optString("id")
            if (id.isBlank()) continue
            val image = bytes("https://coverartarchive.org/release-group/$id/front-500")
            if (image != null) return image
        }
        null
    }.getOrNull()

    private fun connection(url: String): HttpURLConnection? = runCatching {
        (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "YeSaid/1.0 (personal Android app)")
        }
    }.getOrNull()

    private fun text(url: String): String? = runCatching {
        val conn = connection(url) ?: return null
        try {
            if (conn.responseCode !in 200..299) return null
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun bytes(url: String): ByteArray? = runCatching {
        val conn = connection(url) ?: return null
        try {
            if (conn.responseCode !in 200..299) return null
            conn.inputStream.use { it.readBytes() }
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun slug(name: String) = name.lowercase().filter { it.isLetterOrDigit() }
}
