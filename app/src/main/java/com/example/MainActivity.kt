package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.DesktopScreen
import com.example.ui.state.DesktopViewModel
import com.example.ui.system.SystemControllers
import com.example.ui.theme.WindowsDesktopTheme

class MainActivity : ComponentActivity() {

    private val desktopViewModel: DesktopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureDesktopSystemBars()

        setContent {
            val state by desktopViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.isPcMode, state.orientationMode) {
                val targetOrientation = if (state.isPcMode) state.orientationMode else com.example.ui.model.OrientationMode.PORTRAIT
                SystemControllers.applyOrientation(this@MainActivity, targetOrientation)
                configureSystemBars(hideAll = state.isPcMode)
            }

            WindowsDesktopTheme(
                darkTheme = state.isDarkTheme,
                accentPreset = state.accentPreset
            ) {
                DesktopScreen(
                    viewModel = desktopViewModel,
                    activity = this@MainActivity
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        configureSystemBars(hideAll = desktopViewModel.uiState.value.isPcMode)
        desktopViewModel.refreshTelemetry()
        desktopViewModel.refreshInstalledApps()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            configureSystemBars(hideAll = desktopViewModel.uiState.value.isPcMode)
        }
    }

    private fun configureDesktopSystemBars() = configureSystemBars(hideAll = true)

    private fun configureSystemBars(hideAll: Boolean) {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (hideAll) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
