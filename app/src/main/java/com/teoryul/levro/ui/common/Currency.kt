package com.teoryul.levro.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.teoryul.levro.R
import com.teoryul.levro.domain.model.TargetCurrency

@Composable
fun CurrencyText(label: String) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .background(Color.Gray.copy(alpha = 0.3f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = label, color = Color.White, fontSize = 14.sp)
    }
}

@Composable
fun CurrencyEmoji(currency: TargetCurrency) {
    val emoji = when (currency) {
        TargetCurrency.BGN -> "🇧🇬"
        TargetCurrency.EUR -> "🇪🇺"
    }
    Box(
        modifier = Modifier.size(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = 18.sp)
    }
}

@Composable
fun CurrencyIcon(currency: TargetCurrency) {
    val icon = when (currency) {
        TargetCurrency.BGN -> painterResource(id = R.drawable.ic_bgn)
        TargetCurrency.EUR -> painterResource(id = R.drawable.ic_eur)
    }
    val tintColor = when (currency) {
        TargetCurrency.BGN -> Color.Green
        TargetCurrency.EUR -> Color.Cyan
    }

    Box(
        modifier = Modifier
            .size(32.dp)
            .background(Color.Gray.copy(alpha = 0.3f), shape = CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            modifier = Modifier.size(20.dp),
            painter = icon,
            contentDescription = currency.name,
            tint = tintColor
        )
    }
}