package com.teoryul.vevroiline.ui.camera

import android.graphics.RectF
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner

@Composable
fun CameraPermissionGranted(
    modifier: Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current

    var screenRect by remember { mutableStateOf<RectF?>(null) }
    var detectedText by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize()) {
        CameraView(
            modifier = Modifier.fillMaxSize(),
            lifecycleOwner = lifecycleOwner,
            context = context,
            onRectCalculated = { screenRect = it },
            onTextFound = { detectedText = it }
        )

        screenRect?.let { rect ->
            val boxModifier = with(density) {
                Modifier
                    .absoluteOffset(x = rect.left.toDp(), y = rect.top.toDp())
                    .size(rect.width().toDp(), rect.height().toDp())
                    .border(2.dp, Color.Green, RoundedCornerShape(12.dp))
            }
            Box(modifier = boxModifier)
        }

        Text(
            text = detectedText,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(8.dp),
            color = Color.White
        )
    }
}