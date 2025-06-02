package com.teoryul.levro.ui.common

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.teoryul.levro.domain.model.AppScreen

@Composable
fun AnimatedScreenHorizontalSwitchToggle(
    selected: AppScreen,
    onSelect: (AppScreen) -> Unit
) {
    val density = LocalDensity.current

    val selectedIndex = when (selected) {
        AppScreen.CAMERA -> 0
        AppScreen.CALCULATOR -> 1
    }

    val pillOffset by animateDpAsState(
        targetValue = if (selectedIndex == 0) 0.dp else 48.dp,
        label = "PillOffset"
    )

    Box(
        modifier = Modifier
            .width(96.dp)
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.Gray.copy(alpha = 0.3f))
    ) {
        // Sliding highlight behind selected icon
        Box(
            modifier = Modifier
                .offset { IntOffset(x = with(density) { pillOffset.toPx().toInt() }, y = 0) }
                .size(48.dp)
                .background(Color.White, CircleShape)
        )

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconToggleOption(
                icon = Icons.Default.PhotoCamera,
                contentDescription = "Camera",
                selected = selected == AppScreen.CAMERA,
                onClick = { onSelect(AppScreen.CAMERA) }
            )
            IconToggleOption(
                icon = Icons.Default.Calculate,
                contentDescription = "Calculator",
                selected = selected == AppScreen.CALCULATOR,
                onClick = { onSelect(AppScreen.CALCULATOR) }
            )
        }
    }
}

@Composable
fun AnimatedScreenVerticalSwitchToggle(
    selected: AppScreen,
    onSelect: (AppScreen) -> Unit
) {
    val density = LocalDensity.current

    val selectedIndex = when (selected) {
        AppScreen.CAMERA -> 0
        AppScreen.CALCULATOR -> 1
    }

    val pillOffset by animateDpAsState(
        targetValue = if (selectedIndex == 0) 0.dp else 48.dp,
        label = "PillOffset"
    )

    Box(
        modifier = Modifier
            .height(96.dp)
            .width(48.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.Gray.copy(alpha = 0.3f))
    ) {
        // Sliding highlight behind selected icon
        Box(
            modifier = Modifier
                .offset { IntOffset(x = 0, y = with(density) { pillOffset.toPx().toInt() }) }
                .size(48.dp)
                .background(Color.White, CircleShape)
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            IconToggleOption(
                icon = Icons.Default.PhotoCamera,
                contentDescription = "Camera",
                selected = selected == AppScreen.CAMERA,
                onClick = { onSelect(AppScreen.CAMERA) }
            )
            IconToggleOption(
                icon = Icons.Default.Calculate,
                contentDescription = "Calculator",
                selected = selected == AppScreen.CALCULATOR,
                onClick = { onSelect(AppScreen.CALCULATOR) }
            )
        }
    }
}

@Composable
fun IconToggleOption(
    icon: ImageVector,
    contentDescription: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier.size(48.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (selected) Color.Black else Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}