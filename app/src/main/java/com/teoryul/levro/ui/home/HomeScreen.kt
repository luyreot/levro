package com.teoryul.levro.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.teoryul.levro.ui.camera.CameraPermissionGrantedLandscape
import com.teoryul.levro.ui.camera.CameraPermissionGrantedPortrait
import com.teoryul.levro.ui.camera.CameraPermissionHandler
import com.teoryul.levro.ui.viewmodel.HomeScreenViewModel
import com.teoryul.levro.util.DynamicOrientationContent
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    modifier: Modifier,
    viewModel: HomeScreenViewModel = koinViewModel()
) {
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.addObserver(viewModel)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(viewModel)
        }
    }

    CameraPermissionHandler {
        DynamicOrientationContent(
            contentPortrait = {
                CameraPermissionGrantedPortrait(
                    modifier = modifier,
                    lifecycleOwner = lifecycleOwner,
                    viewModel = viewModel
                )
            },
            contentLandscape = {
                CameraPermissionGrantedLandscape(
                    modifier = modifier,
                    lifecycleOwner = lifecycleOwner,
                    viewModel = viewModel
                )
            }
        )
    }
}