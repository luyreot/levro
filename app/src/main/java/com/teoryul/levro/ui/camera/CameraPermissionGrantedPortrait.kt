package com.teoryul.levro.ui.camera

import android.graphics.RectF
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LegendToggle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LifecycleOwner
import com.teoryul.levro.domain.model.TargetCurrency
import com.teoryul.levro.ui.common.AnimatedScreenHorizontalSwitchToggle
import com.teoryul.levro.ui.common.CurrencyIcon
import com.teoryul.levro.ui.theme.topResultBackgroundColors
import com.teoryul.levro.ui.viewmodel.HomeScreenViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce

@OptIn(FlowPreview::class)
@Composable
fun CameraPermissionGrantedPortrait(
    modifier: Modifier,
    lifecycleOwner: LifecycleOwner,
    viewModel: HomeScreenViewModel
) {
    val context = LocalContext.current
    val density = LocalDensity.current

    val state by viewModel.state.collectAsState()

    var debouncedRoiScale by rememberSaveable { mutableFloatStateOf(state.roiScale) }
    var showRoiValue by rememberSaveable { mutableStateOf(false) }
    var screenRect by remember { mutableStateOf<RectF?>(null) }

    val columns = state.topPrices
        .take(6) // Ensure no more than 6
        .withIndex()
        .groupBy { it.index % 2 }

    LaunchedEffect(Unit) {
        snapshotFlow { state.roiScale }
            .debounce(300) // ms delay after user stops sliding
            .collect { debouncedRoiScale = it }
    }

    LaunchedEffect(debouncedRoiScale) {
        showRoiValue = true
        delay(1000)
        showRoiValue = false
    }

    if (state.showLegendDialog) {
        CameraLegendDialog { viewModel.dispatch(CameraScreenIntent.ToggleLegendDialog) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        CameraView(
            modifier = Modifier.fillMaxSize(),
            lifecycleOwner = lifecycleOwner,
            context = context,
            roiScale = debouncedRoiScale,
            onRectCalculated = { screenRect = it },
            onTextFound = {
                if (state.isRecognizing) {
                    viewModel.dispatch(CameraScreenIntent.OnTextRecognized(it))
                }
            }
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

        // Prices
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .background(Color.Transparent)
                .padding(horizontal = 8.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            // Two columns: 0 = left, 1 = right
            listOf(0, 1).forEach { colIndex ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    columns[colIndex]?.forEach { (index, item) ->
                        val bgColor = topResultBackgroundColors.getOrElse(index) { Color.Gray }

                        AnimatedContent(
                            targetState = item,
                            transitionSpec = {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                            },
                            label = "TopPrice_$index"
                        ) { priceItem ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(bgColor)
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "${priceItem.price} → ${priceItem.convertedPrice}",
                                    color = Color.Black,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 48.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(32.dp, Alignment.CenterVertically)
        ) {
            // Slider
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AnimatedVisibility(
                    visible = showRoiValue,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically()
                ) {
                    Text("${state.roiScale}", color = Color.White)
                }

                Slider(
                    modifier = Modifier
                        .width(200.dp)
                        .clip(CircleShape)
                        .border(1.dp, Color.White, CircleShape)
                        .background(Color.Gray.copy(alpha = 0.9f))
                        .padding(horizontal = 8.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                    ),
                    value = state.roiScale,
                    onValueChange = { viewModel.dispatch(CameraScreenIntent.UpdateRoiScale(it)) },
                    valueRange = 0.1f..1.0f,
                    steps = 8
                )
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Left currency
                    AnimatedContent(
                        targetState = state.isBgnToEur,
                        label = "FromCurrency",
                        transitionSpec = {
                            (slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut())
                                .using(SizeTransform(clip = false))
                        }
                    ) { fromBgn ->
                        //CurrencyText(if (fromBgn) "лв" else "€")
                        //CurrencyEmoji(if (fromBgn) TargetCurrency.BGN else TargetCurrency.EUR)
                        CurrencyIcon(if (fromBgn) TargetCurrency.BGN else TargetCurrency.EUR)
                    }

                    // Swap icon
                    IconButton(
                        modifier = Modifier
                            .border(1.dp, Color.White, CircleShape)
                            .background(Color.Gray.copy(alpha = 0.9f), shape = CircleShape),
                        onClick = { viewModel.dispatch(CameraScreenIntent.ToggleCurrency) }
                    ) {
                        Icon(
                            Icons.Default.SwapHoriz,
                            contentDescription = "Switch",
                            tint = Color.White
                        )
                    }

                    // Right currency
                    AnimatedContent(
                        targetState = state.isBgnToEur,
                        label = "ToCurrency",
                        transitionSpec = {
                            (slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut())
                                .using(SizeTransform(clip = false))
                        }
                    ) { toEur ->
                        //CurrencyText(if (toEur) "€" else "лв")
                        //CurrencyEmoji(if (toEur) TargetCurrency.EUR else TargetCurrency.BGN)
                        CurrencyIcon(if (toEur) TargetCurrency.EUR else TargetCurrency.BGN)
                    }
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        modifier = Modifier
                            .size(64.dp)
                            .border(1.dp, Color.White, CircleShape)
                            .background(Color.White, shape = CircleShape),
                        onClick = { viewModel.dispatch(CameraScreenIntent.ToggleRecognition) }
                    ) {
                        Icon(
                            imageVector = if (state.isRecognizing) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = "Start/Stop",
                            tint = Color.Black
                        )
                    }
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        modifier = Modifier
                            .border(1.dp, Color.White, CircleShape)
                            .background(Color.Gray.copy(alpha = 0.9f), shape = CircleShape),
                        onClick = { viewModel.dispatch(CameraScreenIntent.ResetPrices) }
                    ) {
                        Icon(
                            Icons.Default.Replay,
                            contentDescription = "Reset",
                            tint = Color.White
                        )
                    }
                }
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    IconButton(
                        onClick = { viewModel.dispatch(CameraScreenIntent.ToggleLegendDialog) }
                    ) {
                        Icon(
                            Icons.Default.LegendToggle,
                            contentDescription = "Legend",
                            tint = Color.White
                        )
                    }
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedScreenHorizontalSwitchToggle(
                        selected = state.activeScreen,
                        onSelect = { screen ->
                            viewModel.dispatch(CameraScreenIntent.SwitchScreen(screen))
                        }
                    )
                }

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    IconButton(
                        modifier = Modifier
                            .background(Color.Gray.copy(alpha = 0.3f), shape = CircleShape),
                        onClick = { /* TODO: Navigate to settings */ }
                    ) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }
}