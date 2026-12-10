package com.example.stash.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun StashRoot(scrollToResurface: Boolean) {
    val vm: StashViewModel = viewModel()
    var settingsOpen by rememberSaveable { mutableStateOf(false) }

    AskForNotificationPermission()

    if (settingsOpen) {
        SettingsScreen(settings = vm.settings, onBack = { settingsOpen = false })
    } else {
        HomeScreen(
            vm = vm,
            scrollToResurface = scrollToResurface,
            onOpenSettings = { settingsOpen = true }
        )
    }
}

/** Android 13 and up needs a runtime permission before a notification can show. */
@Composable
private fun AskForNotificationPermission() {
    val context = LocalContext.current
    var asked by rememberSaveable { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Denied is fine. The app still works, it just stays quiet. */ }

    LaunchedEffect(Unit) {
        if (asked) return@LaunchedEffect
        asked = true
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return@LaunchedEffect

        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED

        if (!granted) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}
