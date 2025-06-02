package com.teoryul.levro.ui.camera

import com.google.mlkit.vision.text.Text
import com.teoryul.levro.domain.model.AppScreen

sealed class CameraScreenIntent {
    data class UpdateRoiScale(val value: Float) : CameraScreenIntent()
    data object ToggleRecognition : CameraScreenIntent()
    data object ToggleCurrency : CameraScreenIntent()
    data object ResetPrices : CameraScreenIntent()
    data class OnTextRecognized(val text: Text) : CameraScreenIntent()
    data class SwitchScreen(val screen: AppScreen) : CameraScreenIntent()
    data object ToggleLegendDialog : CameraScreenIntent()
}