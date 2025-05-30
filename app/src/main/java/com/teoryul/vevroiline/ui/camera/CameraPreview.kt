package com.teoryul.vevroiline.ui.camera

import android.content.Context
import android.graphics.RectF
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleOwner
import com.teoryul.vevroiline.util.startCamera

@Composable
fun CameraView(
    modifier: Modifier = Modifier,
    lifecycleOwner: LifecycleOwner,
    context: Context,
    roiScale: Float,
    onRectCalculated: (RectF) -> Unit,
    onTextFound: (String) -> Unit
) {
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PreviewView(ctx).apply {
                this.scaleType = PreviewView.ScaleType.FIT_CENTER
                this.layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
                previewViewRef = this
            }
        }
    )

    // Restart camera with updated roiScale
    LaunchedEffect(roiScale, previewViewRef) {
        previewViewRef?.let { previewView ->
            startCamera(
                previewView = previewView,
                lifecycleOwner = lifecycleOwner,
                context = context,
                roiScale = roiScale,
                onRectCalculated = onRectCalculated,
                onTextFound = onTextFound
            )
        }
    }
}