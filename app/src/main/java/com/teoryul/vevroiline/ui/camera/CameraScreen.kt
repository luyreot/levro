package com.teoryul.vevroiline.ui.camera

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

@Composable
fun CameraScreen(
    modifier: Modifier
) {
    var grantedPermission by rememberSaveable { mutableStateOf(false) }

    if (grantedPermission) {
        CameraPermissionGranted(modifier = modifier)
    } else {
        CameraPermissionRequested(
            onPermissionGranted = { grantedPermission = true }
        )
    }
}