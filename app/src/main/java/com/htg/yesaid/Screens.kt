package com.htg.yesaid

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun QuoteScreen(
    vm: AppViewModel,
    theme: AlbumTheme,
    fg: Color,
    onSettings: () -> Unit
) {
    val context = LocalContext.current
    val quote = vm.current
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val liked = favorites.contains(quote.text)
    val likedNow = rememberUpdatedState(liked)
    val art by produceState<ImageBitmap?>(null, quote.song) {
        value = AlbumArt.load(context, quote.song, albumFor(quote))
    }

    // Instagram-style heart that pops in the middle of the quote on a double tap.
    var heartBurst by remember { mutableStateOf(0) }
    val heartScale = remember { Animatable(0.4f) }
    val heartAlpha = remember { Animatable(0f) }
    LaunchedEffect(heartBurst) {
        if (heartBurst == 0) return@LaunchedEffect
        heartScale.snapTo(0.4f)
        heartAlpha.snapTo(1f)
        heartScale.animateTo(1.15f, tween(150, easing = FastOutSlowInEasing))
        heartScale.animateTo(1f, tween(120))
        heartAlpha.animateTo(0f, tween(320))
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GOATYE",
                color = fg.copy(alpha = 0.65f),
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp
            )
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { shareQuote(context, quote.text) }) {
                Icon(Icons.Filled.Share, contentDescription = "Share quote", tint = fg)
            }
            IconButton(onClick = onSettings) {
                Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = fg)
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            if (!likedNow.value) vm.toggleFavorite()
                            heartBurst++
                        }
                    )
                }
                .pointerInput(Unit) {
                    var drag = 0f
                    detectVerticalDragGestures(
                        onDragStart = { drag = 0f },
                        onVerticalDrag = { _, amount -> drag += amount },
                        onDragEnd = {
                            if (drag > 140f) vm.nextQuote()
                            else if (drag < -140f) vm.previousQuote()
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            if (quote.song == null) {
                TweetBird(
                    color = theme.accent,
                    modifier = Modifier
                        .fillMaxWidth(0.62f)
                        .aspectRatio(1.2f)
                        .graphicsLayer { alpha = 0.45f }
                )
            }
            art?.let { image ->
                Image(
                    bitmap = image,
                    contentDescription = "Album cover",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .graphicsLayer { alpha = 0.45f }
                )
            }
            AnimatedContent(
                targetState = quote,
                transitionSpec = {
                    (fadeIn(tween(350)) + scaleIn(initialScale = 0.94f, animationSpec = tween(350)))
                        .togetherWith(fadeOut(tween(150)))
                },
                label = "quote"
            ) { current ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val size = quoteFontSize(current.text.length)
                    Text(
                        text = "\u201C${current.text}\u201D",
                        color = fg,
                        fontSize = size,
                        lineHeight = size * 1.18f,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = "— YE",
                        color = fg.copy(alpha = 0.6f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.Favorite,
                contentDescription = null,
                tint = theme.accent,
                modifier = Modifier
                    .size(150.dp)
                    .graphicsLayer {
                        scaleX = heartScale.value
                        scaleY = heartScale.value
                        alpha = heartAlpha.value
                    }
            )
        }

        if (quote.song != null) {
            Spacer(Modifier.height(12.dp))
            QuotePlayerBar(
                quote = quote,
                startSeconds = clipFor(quote)?.start ?: 0,
                accent = theme.accent,
                fg = fg
            )
        }

        Spacer(Modifier.height(18.dp))
    }

}

// Old Twitter bird, shown behind the tweet quotes.
@Composable
private fun TweetBird(color: Color, modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.twitter_bird),
        contentDescription = null,
        modifier = modifier,
        colorFilter = ColorFilter.tint(color, BlendMode.SrcIn)
    )
}

@Composable
private fun RoundIcon(icon: ImageVector, label: String, tint: Color, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(icon, contentDescription = label, tint = tint)
    }
}

private fun quoteFontSize(length: Int) = when {
    length <= 45 -> 40.sp
    length <= 90 -> 32.sp
    length <= 150 -> 27.sp
    length <= 220 -> 22.sp
    else -> 19.sp
}

private fun shareQuote(context: Context, quote: String) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, "\u201C$quote\u201D\n— YE")
    }
    context.startActivity(Intent.createChooser(intent, "Share quote"))
}

@Composable
fun FavoritesScreen(
    vm: AppViewModel,
    theme: AlbumTheme,
    fg: Color,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val list = remember(favorites) { favorites.sorted() }

    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = fg)
            }
            Text("Saved quotes", color = fg, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(
                text = "${list.size}",
                color = fg.copy(alpha = 0.5f),
                fontSize = 14.sp,
                modifier = Modifier.padding(end = 16.dp)
            )
        }

        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Filled.FavoriteBorder,
                        contentDescription = null,
                        tint = fg.copy(alpha = 0.3f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Nothing saved yet",
                        color = fg.copy(alpha = 0.7f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Tap the heart on a quote to keep it",
                        color = fg.copy(alpha = 0.45f),
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(list, key = { it }) { quote ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(fg.copy(alpha = 0.06f))
                            .padding(start = 18.dp, end = 8.dp, top = 16.dp, bottom = 6.dp)
                    ) {
                        Text(
                            text = "\u201C$quote\u201D",
                            color = fg,
                            fontSize = 15.sp,
                            lineHeight = 21.sp
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            IconButton(onClick = { shareQuote(context, quote) }) {
                                Icon(
                                    Icons.Filled.Share,
                                    contentDescription = "Share",
                                    tint = fg.copy(alpha = 0.7f),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(onClick = { vm.toggleFavorite(quote) }) {
                                Icon(
                                    Icons.Filled.Favorite,
                                    contentDescription = "Remove",
                                    tint = theme.accent,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    vm: AppViewModel,
    theme: AlbumTheme,
    fg: Color,
    onFavorites: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val daily by vm.daily.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()
    val lockQuote by vm.lockQuote.collectAsStateWithLifecycle()
    var showTime by remember { mutableStateOf(false) }
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) pendingAction?.invoke()
        pendingAction = null
    }

    fun withNotificationPermission(action: () -> Unit) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            pendingAction = action
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    fun toggleDaily(enabled: Boolean) {
        withNotificationPermission { vm.setDaily(enabled, daily.hour, daily.minute) }
    }

    fun toggleLockQuote(enabled: Boolean) {
        withNotificationPermission { vm.setLockQuote(enabled) }
    }

    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = fg)
            }
            Text("Settings", color = fg, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column {
                    Spacer(Modifier.height(16.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(fg.copy(alpha = 0.06f))
                            .clickable { onFavorites() }
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = fg)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Liked quotes",
                            color = fg,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            "${favorites.size}",
                            color = fg.copy(alpha = 0.5f),
                            fontSize = 13.sp
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    SectionTitle("Daily quote", fg)
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(fg.copy(alpha = 0.06f))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Notify me daily",
                                    color = fg,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    if (daily.enabled) {
                                        "A new quote every day at %02d:%02d".format(daily.hour, daily.minute)
                                    } else {
                                        "Off"
                                    },
                                    color = fg.copy(alpha = 0.5f),
                                    fontSize = 12.sp
                                )
                            }
                            Switch(
                                checked = daily.enabled,
                                onCheckedChange = { toggleDaily(it) },
                                colors = SwitchDefaults.colors(checkedTrackColor = theme.accent)
                            )
                        }
                        if (daily.enabled) {
                            TextButton(onClick = { showTime = true }) {
                                Text("Change time", color = fg)
                            }
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    SectionTitle("Lock screen / always-on", fg)
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(fg.copy(alpha = 0.06f))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Show quote on lock screen",
                                    color = fg,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    "Posts the current quote as a notification on your lock screen. Always-on displays usually show only the notification icon, not the full text.",
                                    color = fg.copy(alpha = 0.5f),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp
                                )
                            }
                            Switch(
                                checked = lockQuote,
                                onCheckedChange = { toggleLockQuote(it) },
                                colors = SwitchDefaults.colors(checkedTrackColor = theme.accent)
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    SectionTitle("Widget", fg)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Long-press your home screen, open Widgets, and add Ye Said. Tap \"Tap for more\" on the widget for a fresh quote.",
                        color = fg.copy(alpha = 0.6f),
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = "Fan-made app. Not affiliated with Ye, GOOD Music, or any label. Quotes are short excerpts from songs, interviews, and public posts. The bottom bar plays just the quoted line from the song file already on your phone, jumping straight to that lyric.",
                        color = fg.copy(alpha = 0.35f),
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }

    if (showTime) {
        val state = rememberTimePickerState(
            initialHour = daily.hour,
            initialMinute = daily.minute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { showTime = false },
            title = { Text("Daily quote time") },
            text = { TimeInput(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    vm.setDaily(true, state.hour, state.minute)
                    showTime = false
                }) { Text("Set") }
            },
            dismissButton = {
                TextButton(onClick = { showTime = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SectionTitle(text: String, fg: Color) {
    Text(
        text = text.uppercase(),
        color = fg.copy(alpha = 0.45f),
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp
    )
}

