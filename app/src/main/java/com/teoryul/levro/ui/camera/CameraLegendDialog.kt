package com.teoryul.levro.ui.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.teoryul.levro.R
import com.teoryul.levro.ui.theme.topResultBackgroundColors
import com.teoryul.levro.util.Constants.PRICE_TOP_RESULTS_SIZE

@Composable
fun CameraLegendDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onDismiss() },
        confirmButton = {
            TextButton(onClick = { onDismiss() }) {
                Text(stringResource(R.string.price_legend_dialog_btn_close))
            }
        },
        title = { Text(stringResource(R.string.price_legend_dialog_title)) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                topResultBackgroundColors
                    .take(PRICE_TOP_RESULTS_SIZE)
                    .forEachIndexed { index, color ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .background(color, RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = when (index) {
                                    0 -> stringResource(R.string.price_legend_dialog_best)
                                    1 -> stringResource(R.string.price_legend_dialog_middle)
                                    else -> stringResource(R.string.price_legend_dialog_worst)
                                },
                                color = Color.Black
                            )
                        }
                    }
            }
        }
    )
}