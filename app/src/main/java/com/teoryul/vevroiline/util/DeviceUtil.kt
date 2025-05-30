package com.teoryul.vevroiline.util

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.getSystemService
import timber.log.Timber

@SuppressLint("ContextCastToActivity")
@Composable
fun isTablet(): Boolean {
    val activity = LocalContext.current as? Activity ?: return false

    val (widthDp, heightDp) = try {
        getRealWindowSizeInDp(activity)
    } catch (e: Exception) {
        Timber.e(e)
        return false
    }

    val swDp = minOf(widthDp, heightDp)
    val isWideEnough = swDp >= 600
    val isAspectTabletLike = widthDp.toFloat() / heightDp.toFloat() > 1.3f
    val orientation = LocalConfiguration.current.orientation

    return isWideEnough && (orientation == Configuration.ORIENTATION_PORTRAIT || isAspectTabletLike)
}

private fun getRealWindowSizeInDp(context: Context): Pair<Int, Int> {
    val windowManager = context.getSystemService<WindowManager>() ?: return 0 to 0

    val metrics = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        val bounds = windowManager.currentWindowMetrics.bounds
        bounds.width() to bounds.height()
    } else {
        val displayMetrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(displayMetrics)
        displayMetrics.widthPixels to displayMetrics.heightPixels
    }

    val density = context.resources.displayMetrics.density
    val widthDp = (metrics.first / density).toInt()
    val heightDp = (metrics.second / density).toInt()

    return widthDp to heightDp
}

@Composable
fun isLandscape(): Boolean {
    val configuration = LocalConfiguration.current
    return configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
}

@Composable
inline fun DynamicOrientationContent(
    contentPortrait: @Composable () -> Unit,
    contentLandscape: @Composable () -> Unit
) {
    if (isLandscape()) {
        contentLandscape()
    } else {
        contentPortrait()
    }
}

@Composable
inline fun HybridDynamicOrientationContent(
    contentPhonePortrait: @Composable () -> Unit,
    contentPhoneLandscape: @Composable () -> Unit,
    contentTabletPortrait: @Composable () -> Unit,
    contentTabletLandscape: @Composable () -> Unit
) {
    if (isTablet()) {
        if (isLandscape()) {
            contentTabletLandscape()
        } else {
            contentTabletPortrait()
        }
    } else {
        if (isLandscape()) {
            contentPhoneLandscape()
        } else {
            contentPhonePortrait()
        }
    }
}