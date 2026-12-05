package com.shahabtech.measuremyland

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.shahabtech.measuremyland.data.AppViewModel
import com.shahabtech.measuremyland.nav.AppRoot
import com.shahabtech.measuremyland.theme.AppTheme
import com.shahabtech.measuremyland.theme.MeasureMyLandTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: AppViewModel = viewModel()
            val settings by vm.settings.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val dark = when (settings.themeMode) {
                "dark" -> true
                "light" -> false
                else -> systemDark
            }
            MeasureMyLandTheme(dark = dark) {
                // Status bar and navigation bar always match the app background,
                // never the phone's default white.
                val palette = AppTheme.colors
                val view = LocalView.current
                SideEffect {
                    val window = (view.context as Activity).window
                    window.statusBarColor = palette.background.toArgb()
                    window.navigationBarColor = palette.background.toArgb()
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !dark
                    controller.isAppearanceLightNavigationBars = !dark
                }
                AppRoot(vm)
            }
        }
    }
}
