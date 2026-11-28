package com.htg.yesaid

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ye_said")

data class DailySettings(val enabled: Boolean = false, val hour: Int = 9, val minute: Int = 0)

class Store(private val context: Context) {

    private object Keys {
        val FAVORITES = stringSetPreferencesKey("favorites")
        val THEME = stringPreferencesKey("theme")
        val DAILY_ENABLED = booleanPreferencesKey("daily_enabled")
        val DAILY_HOUR = intPreferencesKey("daily_hour")
        val DAILY_MINUTE = intPreferencesKey("daily_minute")
        val WIDGET_QUOTE = stringPreferencesKey("widget_quote")
        val LOCK_QUOTE = booleanPreferencesKey("lock_quote")
    }

    val favorites: Flow<Set<String>> =
        context.dataStore.data.map { it[Keys.FAVORITES] ?: emptySet() }

    val theme: Flow<String> =
        context.dataStore.data.map { it[Keys.THEME] ?: THEMES.first().name }

    val daily: Flow<DailySettings> = context.dataStore.data.map {
        DailySettings(
            enabled = it[Keys.DAILY_ENABLED] ?: false,
            hour = it[Keys.DAILY_HOUR] ?: 9,
            minute = it[Keys.DAILY_MINUTE] ?: 0
        )
    }

    val widgetQuote: Flow<String?> = context.dataStore.data.map { it[Keys.WIDGET_QUOTE] }

    val lockQuote: Flow<Boolean> = context.dataStore.data.map { it[Keys.LOCK_QUOTE] ?: false }

    suspend fun toggleFavorite(quote: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITES]?.toMutableSet() ?: mutableSetOf()
            if (!current.add(quote)) current.remove(quote)
            prefs[Keys.FAVORITES] = current
        }
    }

    suspend fun setTheme(name: String) {
        context.dataStore.edit { it[Keys.THEME] = name }
    }

    suspend fun setDaily(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.DAILY_ENABLED] = enabled
            it[Keys.DAILY_HOUR] = hour
            it[Keys.DAILY_MINUTE] = minute
        }
    }

    suspend fun setWidgetQuote(quote: String) {
        context.dataStore.edit { it[Keys.WIDGET_QUOTE] = quote }
    }

    suspend fun setLockQuote(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LOCK_QUOTE] = enabled }
    }
}
