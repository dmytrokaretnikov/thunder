package com.dakar.thunder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dakar.thunder.core.theme.AppThemeViewModel
import com.dakar.thunder.core.theme.ThemeMode
import com.dakar.thunder.navigation.ThunderNavHost
import com.dakar.thunder.core.ui.theme.ThunderTheme
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themeViewModel: AppThemeViewModel = koinViewModel()
            val themeState by themeViewModel.state.collectAsStateWithLifecycle()
            val darkTheme =
                when (themeState.themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
            ThunderTheme(darkTheme = darkTheme) {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                SideEffect {
                    controller.isAppearanceLightStatusBars = !darkTheme
                    controller.isAppearanceLightNavigationBars = !darkTheme
                }
                ThunderNavHost()
            }
        }
    }
}
