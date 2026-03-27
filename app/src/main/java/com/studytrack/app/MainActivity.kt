package com.studytrack.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.studytrack.app.notifications.NotificationHelper
import com.studytrack.app.notifications.ReminderWorker
import com.studytrack.app.ui.navigation.StudyTrackBottomBar
import com.studytrack.app.ui.navigation.StudyTrackNavHost
import com.studytrack.app.ui.screens.settings.SettingsViewModel
import com.studytrack.app.ui.theme.StudyTrackTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) scheduleReminder()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificationHelper.createChannels(this)
        requestNotificationPermission()

        setContent {
            val settingsVm: SettingsViewModel = hiltViewModel()
            val settings by settingsVm.settings.collectAsState()

            StudyTrackTheme(darkModeOption = settings.darkModeOption) {
                val navController = rememberNavController()
                Scaffold(
                    bottomBar = { StudyTrackBottomBar(navController) }
                ) { innerPadding ->
                    StudyTrackNavHost(
                        navController = navController,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        == PackageManager.PERMISSION_GRANTED -> scheduleReminder()
                else -> requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        } else {
            scheduleReminder()
        }
    }

    private fun scheduleReminder() {
        ReminderWorker.scheduleNextReminder(this, 8, 0)
    }
}
