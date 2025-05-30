package com.teoryul.levro.ui.camera

import android.graphics.RectF
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.teoryul.levro.ui.viewmodel.CameraScreenViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import org.koin.androidx.compose.koinViewModel

@OptIn(FlowPreview::class)
@Composable
fun CameraPermissionGranted(
    modifier: Modifier,
    viewModel: CameraScreenViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val density = LocalDensity.current

    var roiScale by rememberSaveable { mutableFloatStateOf(0.55f) }
    var debouncedRoiScale by rememberSaveable { mutableFloatStateOf(0.55f) }

    var screenRect by remember { mutableStateOf<RectF?>(null) }
    val processedText by viewModel.topPrices.collectAsState()

    LaunchedEffect(Unit) {
        snapshotFlow { roiScale }
            .debounce(300) // ms delay after user stops sliding
            .collect { debouncedRoiScale = it }
    }

    Box(modifier = modifier.fillMaxSize()) {
        CameraView(
            modifier = Modifier.fillMaxSize(),
            lifecycleOwner = lifecycleOwner,
            context = context,
            roiScale = debouncedRoiScale,
            onRectCalculated = { screenRect = it },
            onTextFound = { viewModel.handleRecognizedText(it) }
        )

        screenRect?.let { rect ->
            val boxModifier = with(density) {
                Modifier
                    .absoluteOffset(x = rect.left.toDp(), y = rect.top.toDp())
                    .size(rect.width().toDp(), rect.height().toDp())
                    .border(2.dp, Color.White, RoundedCornerShape(12.dp))
            }
            Box(modifier = boxModifier)
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.resetPrices() },
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = "",
                    tint = Color.White
                )

                Text(
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(8.dp)
                        .weight(1f),
                    color = Color.White,
                    text = processedText
                        .joinToString { "${it.price}\n" }
                        .replace(", ", "") // todo update ui
                )

                Spacer(modifier = Modifier.weight(1f))
            }

            // todo save the slider values in shared prefs, restore on next app launch
            Slider(
                modifier = Modifier.fillMaxWidth(),
                value = roiScale,
                onValueChange = { roiScale = it.coerceIn(0.1f, 1.0f) },
                valueRange = 0.1f..1.0f,
                steps = 8
            )
        }
    }
}