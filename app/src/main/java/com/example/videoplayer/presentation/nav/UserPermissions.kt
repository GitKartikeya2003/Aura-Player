package com.example.videoplayer.presentation.nav // Or your actual package

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.google.accompanist.permissions.isGranted // For individual permission checks if needed

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun HandlePermissionsAndNavigate(navController: NavController) {
    val context = LocalContext.current

    // Define permissions based on Android version
    val permissionsToRequest = rememberMultiplePermissionsState(
        permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.READ_MEDIA_VIDEO)
        } else {
            // For API < 33, READ_EXTERNAL_STORAGE is sufficient for videos.
            // WRITE_EXTERNAL_STORAGE is generally not needed for just reading.
            // If you absolutely need WRITE for some legacy reason on API < 30, add it here.
            listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    )

    // Automatically navigate if permissions are already granted when this screen is shown
    // or become granted after a request.
    if (permissionsToRequest.allPermissionsGranted) {
        LaunchedEffect(Unit) { // Use Unit or a key that changes if re-navigation is needed
            navController.navigate("tabScreen") {
                // Optional: Pop up to the start destination to avoid building up a large back stack
                // if this permission screen is part of the main navigation flow.
                // popUpTo(navController.graph.startDestinationId) { inclusive = true }
                launchSingleTop = true // Avoid multiple copies of tabScreen on top
            }
        }
    }

    // UI to request permissions if not all are granted
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (permissionsToRequest.allPermissionsGranted) {
            Text(
                text = "Permissions Granted!",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "Navigating to the app...",
                style = MaterialTheme.typography.bodyMedium
            )
            // Navigation is handled by the LaunchedEffect above
        } else {
            val revokedPermissions = permissionsToRequest.revokedPermissions
            val shouldShowRationale = permissionsToRequest.shouldShowRationale

            Text(
                text = "Storage Permission Required",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (shouldShowRationale) {
                Text(
                    text = "To play videos from your device, this app needs access to your storage. Please grant the required permissions.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            } else if (revokedPermissions.isNotEmpty() && !shouldShowRationale) {
                // This case means permissions were denied and the user might have checked "Don't ask again".
                Text(
                    text = "You have previously denied storage permissions. To use this app, please enable them in the app settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = {
                    // Open app settings
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    val uri = Uri.fromParts("package", context.packageName, null)
                    intent.data = uri
                    context.startActivity(intent)
                }) {
                    Text("Open App Settings")
                }
            } else {
                // Initial request or if rationale is not needed yet
                Text(
                    text = "Please grant storage permissions to continue.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Show the request button only if we are not in the "permanently denied" state
            // where we guide them to settings.
            if (shouldShowRationale || revokedPermissions.isEmpty() || (revokedPermissions.isNotEmpty() && shouldShowRationale)) {
                Button(onClick = {
                    permissionsToRequest.launchMultiplePermissionRequest()
                }) {
                    Text(text = "Grant Permissions")
                }
            }
        }
    }
}
