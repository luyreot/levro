package com.teoryul.vevroiline.ui.camera

import android.content.Context
import android.graphics.RectF
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleOwner
import com.teoryul.vevroiline.util.startCamera

@Composable
fun CameraView(
    modifier: Modifier = Modifier,
    lifecycleOwner: LifecycleOwner,
    context: Context,
    onRectCalculated: (RectF) -> Unit,
    onTextFound: (String) -> Unit
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PreviewView(ctx).apply {
                this.scaleType = PreviewView.ScaleType.FIT_CENTER
                this.layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
                post {
                    startCamera(
                        previewView = this,
                        lifecycleOwner = lifecycleOwner,
                        context = context,
                        onRectCalculated = onRectCalculated,
                        onTextFound = onTextFound
                    )
                }
            }
        }
    )
}