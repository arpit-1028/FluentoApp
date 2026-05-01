package com.example.fluentoapp.ui.screens.pronunciation

import android.Manifest
import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.shouldShowRationale
import com.example.fluentoapp.ui.components.FluentoButton
import com.example.fluentoapp.ui.theme.*

// Accompanist permissions library use karenge — simpler API
// build.gradle.kts mein add karo:
// implementation("com.google.accompanist:accompanist-permissions:0.34.0")

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun MicPermissionWrapper(
    onPermissionGranted: @Composable () -> Unit
) {
    val micPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)

    when {
        // Permission already granted — actual screen dikhao
        micPermission.status.isGranted -> {
            onPermissionGranted()
        }

        // User ne pehle deny kiya — rationale dikhao
        micPermission.status.shouldShowRationale -> {
            Column(
                modifier            = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("🎤", style = MaterialTheme.typography.displayLarge)
                Spacer(Modifier.height(16.dp))
                Text(
                    "Microphone Access Needed",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Slate900
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "We need your mic to analyze pronunciation.\nYour audio is sent to Azure and not stored.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Slate400
                )
                Spacer(Modifier.height(32.dp))
                FluentoButton(
                    text    = "Grant Permission",
                    onClick = { micPermission.launchPermissionRequest() }
                )
            }
        }

        // Pehli baar — permission maango
        else -> {
            LaunchedEffect(Unit) {
                micPermission.launchPermissionRequest()
            }
        }
    }
}