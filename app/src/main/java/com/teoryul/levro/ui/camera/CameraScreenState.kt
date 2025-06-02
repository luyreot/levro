package com.teoryul.levro.ui.camera

import com.teoryul.levro.domain.model.AppScreen
import com.teoryul.levro.domain.model.PriceCandidate
import com.teoryul.levro.domain.model.TargetCurrency
import com.teoryul.levro.util.Constants.DEFAULT_ROI_SCALE

data class CameraScreenState(
    val activeScreen: AppScreen = AppScreen.CAMERA,
    val topPrices: Set<PriceCandidate> = mutableSetOf(),
    val isRecognizing: Boolean = true,
    val targetCurrency: TargetCurrency = TargetCurrency.EUR,
    val isBgnToEur: Boolean = targetCurrency == TargetCurrency.EUR,
    val roiScale: Float = DEFAULT_ROI_SCALE,
    val showLegendDialog: Boolean = false
)