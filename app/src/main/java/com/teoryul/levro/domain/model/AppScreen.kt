package com.teoryul.levro.domain.model

enum class AppScreen {
    CAMERA, CALCULATOR
}

fun AppScreen.toggle(): AppScreen = when (this) {
    AppScreen.CAMERA -> AppScreen.CALCULATOR
    AppScreen.CALCULATOR -> AppScreen.CAMERA
}