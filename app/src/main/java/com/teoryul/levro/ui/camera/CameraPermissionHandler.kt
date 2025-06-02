package com.teoryul.levro.ui.camera

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.teoryul.levro.R

@Composable
fun CameraPermissionHandler(
    onPermissionGranted: @Composable () -> Unit
) {
    val context = LocalContext.current
    val activity = context as Activity
    val lifecycleOwner = LocalLifecycleOwner.current

    var permissionRequested by rememberSaveable { mutableStateOf(false) }
    var permissionGranted by rememberSaveable { mutableStateOf(false) }
    var showRationaleDialog by rememberSaveable { mutableStateOf(false) }
    var permissionDeniedPermanently by rememberSaveable { mutableStateOf(false) }

    val requestLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        permissionRequested = true
        permissionGranted = isGranted
        permissionDeniedPermanently = !ActivityCompat.shouldShowRequestPermissionRationale(
            activity,
            Manifest.permission.CAMERA
        )
    }

    LaunchedEffect(Unit) {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            permissionGranted = true
        } else if (!permissionRequested) {
            showRationaleDialog = true
        }
    }

    // Re-check permission on resume
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                permissionGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    when {
        permissionGranted -> onPermissionGranted()

        showRationaleDialog -> {
            AlertDialog(
                onDismissRequest = {
                    showRationaleDialog = false
                    permissionRequested = true // trigger fallback UI
                },
                title = { Text(stringResource(R.string.home_screen_alert_camera_permission_title)) },
                text = { Text(stringResource(R.string.home_screen_alert_camera_permission_desc)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showRationaleDialog = false
                            permissionRequested = true
                            requestLauncher.launch(Manifest.permission.CAMERA)
                        }
                    ) {
                        Text(stringResource(R.string.home_screen_alert_camera_permission_btn_allow))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showRationaleDialog = false
                            permissionRequested = true // trigger fallback UI
                        }
                    ) {
                        Text(stringResource(R.string.home_screen_alert_camera_permission_btn_cancel))
                    }
                }
            )
        }

        permissionDeniedPermanently || permissionRequested -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        modifier = Modifier.padding(16.dp),
                        text = stringResource(R.string.home_screen_camera_permission_denied_txt),
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = {
                        if (ActivityCompat.shouldShowRequestPermissionRationale(
                                context, Manifest.permission.CAMERA
                            )
                        ) {
                            requestLauncher.launch(Manifest.permission.CAMERA)
                        } else {
                            // Open app settings
                            val intent =
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                            context.startActivity(intent)
                        }
                    }) {
                        Text(stringResource(R.string.home_screen_camera_permission_denied_btn_try_again))
                    }
                }
            }
        }
    }
}