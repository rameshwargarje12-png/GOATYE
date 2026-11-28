package com.htg.yesaid

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Spacer
import androidx.glance.layout.size
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

class QuoteWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val store = Store(context)
        val saved = store.widgetQuote.first()
        val quote = QUOTES.firstOrNull { it.text == saved } ?: randomQuote()
        // Same theme the quote gets on the quote screen: its album, or the white
        // tweet card for quotes that don't come from a song.
        val theme = themeForQuote(quote, store.theme.first())
        val cover = AlbumArt.coverFile(context, albumFor(quote))?.let { file ->
            withContext(Dispatchers.IO) { BitmapFactory.decodeFile(file.path) }
        }
        provideContent {
            Box(
                modifier = GlanceModifier.fillMaxSize()
                    .background(ColorProvider(theme.bg))
                    .cornerRadius(20.dp)
                    .padding(16.dp)
                    .clickable(actionStartActivity<MainActivity>()),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = GlanceModifier.fillMaxSize(),
                    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    if (quote.song == null) {
                        // Old Twitter bird, as on the quote screen.
                        Image(
                            provider = ImageProvider(R.drawable.twitter_bird),
                            contentDescription = "Twitter",
                            modifier = GlanceModifier.size(34.dp),
                            colorFilter = ColorFilter.tint(ColorProvider(theme.accent))
                        )
                    } else if (cover != null) {
                        Image(
                            provider = ImageProvider(cover),
                            contentDescription = "Album cover",
                            contentScale = ContentScale.Crop,
                            modifier = GlanceModifier.size(64.dp).cornerRadius(12.dp)
                        )
                    }
                    Spacer(GlanceModifier.height(8.dp))
                    Text(
                        text = "\u201C${quote.text}\u201D",
                        style = TextStyle(
                            color = ColorProvider(theme.fg),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        maxLines = 5
                    )
                    Spacer(GlanceModifier.height(6.dp))
                    Text(
                        text = "— YE",
                        style = TextStyle(
                            color = ColorProvider(theme.fg.copy(alpha = 0.6f)),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(GlanceModifier.height(8.dp))
                    Text(
                        text = "Tap for more",
                        modifier = GlanceModifier.clickable(actionRunCallback<NextQuoteAction>()),
                        style = TextStyle(
                            color = ColorProvider(theme.accent),
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

class NextQuoteAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        val store = Store(context)
        val next = randomQuote(exclude = store.widgetQuote.first())
        store.setWidgetQuote(next.text)
        QuoteWidget().update(context, glanceId)
    }
}

class QuoteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuoteWidget()
}
