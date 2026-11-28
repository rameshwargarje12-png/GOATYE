package com.htg.yesaid

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val store = Store(app)

    val favorites = store.favorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val themeName = store.theme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), THEMES.first().name)

    val daily = store.daily
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DailySettings())

    val lockQuote = store.lockQuote
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    var current by mutableStateOf(randomQuote())
        private set

    private val history = ArrayDeque<Quote>()

    init {
        viewModelScope.launch {
            if (store.lockQuote.first()) {
                Notifications.showLockQuote(getApplication(), current.text)
            }
        }
    }

    fun nextQuote() {
        history.addLast(current)
        show(randomQuote(exclude = current.text))
    }

    fun previousQuote() {
        if (history.isEmpty()) return
        show(history.removeLast())
    }

    private fun show(quote: Quote) {
        stopQuotePlayback()
        current = quote
        viewModelScope.launch {
            store.setWidgetQuote(current.text)
            QuoteWidget().updateAll(getApplication())
            if (lockQuote.value) {
                Notifications.showLockQuote(getApplication(), current.text)
            }
        }
    }

    fun toggleFavorite(quote: String = current.text) {
        viewModelScope.launch { store.toggleFavorite(quote) }
    }

    fun setTheme(name: String) {
        viewModelScope.launch { store.setTheme(name) }
    }

    fun setDaily(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            store.setDaily(enabled, hour, minute)
            if (enabled) {
                Notifications.schedule(getApplication(), hour, minute)
            } else {
                Notifications.cancel(getApplication())
            }
        }
    }

    fun setLockQuote(enabled: Boolean) {
        viewModelScope.launch {
            store.setLockQuote(enabled)
            if (enabled) {
                Notifications.showLockQuote(getApplication(), current.text)
            } else {
                Notifications.cancelLockQuote(getApplication())
            }
        }
    }
}
