package com.teoryul.levro.ui.camera

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.RectF
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import androidx.camera.core.Camera
import androidx.camera.core.FocusMeteringAction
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
import com.google.mlkit.vision.text.Text
import com.teoryul.levro.util.startCamera
import java.util.concurrent.TimeUnit

@SuppressLint("ClickableViewAccessibility") // TODO check and remove annotation
@Composable
fun CameraView(
    modifier: Modifier = Modifier,
    lifecycleOwner: LifecycleOwner,
    context: Context,
    roiScale: Float,
    onRectCalculated: (RectF) -> Unit,
    onTextFound: (Text) -> Unit
) {
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var camera by remember { mutableStateOf<Camera?>(null) }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PreviewView(ctx).apply {
                this.scaleType = PreviewView.ScaleType.FIT_CENTER
                this.layoutParams = ViewGroup.LayoutParams(MATCH_PARENT, MATCH_PARENT)
                setOnTouchListener { _, event ->
                    if (event.action == MotionEvent.ACTION_UP) {
                        val factory = this.meteringPointFactory
                        val point = factory.createPoint(event.x, event.y)

                        val action = FocusMeteringAction.Builder(point)
                            .setAutoCancelDuration(3, TimeUnit.SECONDS)
                            .build()

                        camera?.cameraControl?.startFocusAndMetering(action)
                    }
                    true
                }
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
                onTextFound = onTextFound,
                onCameraInitialized = { camera = it }
            )
        }
    }
}