package com.proprince.countdown

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import com.proprince.countdown.engine.TimerViewModel
import com.proprince.countdown.theme.CountdownTheme
import com.proprince.countdown.ui.CountdownScreen

class MainActivity : ComponentActivity() {

    private val viewModel: TimerViewModel by viewModels()

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsState()

            // Toggle Android Keep-Screen-On flag reactively
            LaunchedEffect(state.keepScreenOn) {
                if (state.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            CountdownTheme(darkTheme = state.isDarkMode) {
                CountdownScreen(
                    state = state,
                    onTogglePlayPause = {
                        requestNotificationPermissionIfNeeded()
                        viewModel.togglePlayPause()
                    },
                    onReset = viewModel::reset,
                    onSelectDuration = viewModel::setDuration,
                    onSelectFace = viewModel::selectFace,
                    onNextFace = viewModel::nextFace,
                    onToggleKeepScreenOn = viewModel::toggleKeepScreenOn,
                    onToggleTheme = viewModel::toggleTheme
                )
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
