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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.LifecycleOwner
import com.teoryul.levro.domain.model.TargetCurrency
import com.teoryul.levro.ui.common.AnimatedScreenVerticalSwitchToggle
import com.teoryul.levro.ui.common.CurrencyIcon
import com.teoryul.levro.ui.theme.topResultBackgroundColors
import com.teoryul.levro.ui.viewmodel.HomeScreenViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce

@OptIn(FlowPreview::class)
@Composable
fun CameraPermissionGrantedLandscape(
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

        Row(
            modifier = Modifier
                .fillMaxHeight()
                .padding(start = 16.dp, top = 24.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Report / Switch / Settings
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceAround,
                horizontalAlignment = Alignment.CenterHorizontally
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
                    AnimatedScreenVerticalSwitchToggle(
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

            // Swap + Start/Stop + Reset
            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceAround,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.weight(0.5f),
                    horizontalArrangement = Arrangement.spacedBy(
                        8.dp,
                        Alignment.CenterHorizontally
                    ),
                    verticalAlignment = Alignment.CenterVertically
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

                // Swap icon
                Box(
                    modifier = Modifier.weight(0.5f),
                    contentAlignment = Alignment.Center
                ) {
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
                }

                // Start/stop button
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

                // Reset button
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        modifier = Modifier
                            .size(48.dp)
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

            //Slider + value label
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = modifier
                            .graphicsLayer {
                                rotationZ = 270f
                                transformOrigin = TransformOrigin(0f, 0f)
                            }
                            .layout { measurable, constraints ->
                                val placeable = measurable.measure(
                                    Constraints(
                                        minWidth = constraints.minHeight,
                                        maxWidth = constraints.maxHeight,
                                        minHeight = constraints.minWidth,
                                        maxHeight = constraints.maxHeight
                                    )
                                )
                                layout(placeable.height, placeable.width) {
                                    placeable.place(-placeable.width, 0)
                                }
                            }
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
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
                            onValueChange = {
                                viewModel.dispatch(CameraScreenIntent.UpdateRoiScale(it))
                            },
                            valueRange = 0.1f..1.0f,
                            steps = 8
                        )
                    }

                    AnimatedVisibility(
                        visible = showRoiValue,
                        enter = fadeIn() + slideInVertically(),
                        exit = fadeOut() + slideOutVertically()
                    ) {
                        Text("${state.roiScale}", color = Color.White)
                    }
                }
            }
        }

        // Prices (Landscape)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .background(Color.Transparent)
                .padding(32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            state.topPrices
                .take(6)
                .forEachIndexed { index, priceItem ->
                    val bgColor = topResultBackgroundColors.getOrElse(index) { Color.Gray }

                    AnimatedContent(
                        targetState = priceItem,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                        },
                        label = "TopPrice_Landscape_$index"
                    ) { item ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(bgColor)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${item.price} → ${item.convertedPrice}",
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