package com.htg.yesaid

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

enum class Screen { Quote, Favorites, Settings }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Notifications.ensureChannel(this)
        setContent { YeSaidApp() }
    }

    override fun onDestroy() {
        releaseQuotePlayer()
        super.onDestroy()
    }
}

@Composable
fun YeSaidApp(vm: AppViewModel = viewModel()) {
    var screen by remember { mutableStateOf(Screen.Quote) }
    val themeName by vm.themeName.collectAsStateWithLifecycle()
    // Song quotes follow their album; quotes without a song use the picked theme.
    val theme = themeForQuote(vm.current, themeName)
    val bg by animateColorAsState(theme.bg, tween(400), label = "background")
    val fg by animateColorAsState(theme.fg, tween(400), label = "foreground")
    val activity = LocalContext.current as? Activity

    LaunchedEffect(theme.name) {
        activity?.window?.let { window ->
            WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = theme.lightStatus
                isAppearanceLightNavigationBars = theme.lightStatus
            }
        }
    }

    BackHandler(enabled = screen != Screen.Quote) { screen = Screen.Quote }

    Box(Modifier.fillMaxSize().background(bg)) {
        val mono = LocalTextStyle.current.copy(fontFamily = AppFont)
        CompositionLocalProvider(LocalTextStyle provides mono) {
            when (screen) {
                Screen.Quote -> QuoteScreen(
                    vm = vm,
                    theme = theme,
                    fg = fg,
                    onSettings = { screen = Screen.Settings }
                )
                Screen.Favorites -> FavoritesScreen(
                    vm = vm,
                    theme = theme,
                    fg = fg,
                    onBack = { screen = Screen.Quote }
                )
                Screen.Settings -> SettingsScreen(
                    vm = vm,
                    theme = theme,
                    fg = fg,
                    onFavorites = { screen = Screen.Favorites },
                    onBack = { screen = Screen.Quote }
                )
            }
        }
    }
}
