package com.proprince.countdown.ui.faces

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.proprince.countdown.model.formatTimeString
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun AnalogDialFace(
    remainingMillis: Long,
    progress: Float,
    canEditTime: Boolean,
    onTimeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
    val majorTickColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
    val handColor = MaterialTheme.colorScheme.primary
    val centerColor = MaterialTheme.colorScheme.onBackground

    Column(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                enabled = canEditTime,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onTimeClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Canvas(modifier = Modifier.size(260.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension / 2f - 8.dp.toPx()

            for (i in 0 until 60) {
                val angleRad = (i * 6.0 - 90.0) * PI / 180.0
                val isMajor = i % 5 == 0
                val inner = if (isMajor) radius - 16.dp.toPx() else radius - 8.dp.toPx()
                val start = Offset(
                    x = center.x + (inner * cos(angleRad)).toFloat(),
                    y = center.y + (inner * sin(angleRad)).toFloat()
                )
                val end = Offset(
                    x = center.x + (radius * cos(angleRad)).toFloat(),
                    y = center.y + (radius * sin(angleRad)).toFloat()
                )
                drawLine(
                    color = if (isMajor) majorTickColor else tickColor,
                    start = start,
                    end = end,
                    strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            val sweepAngleRad = ((progress * 360.0) - 90.0) * PI / 180.0
            val handEnd = Offset(
                x = center.x + ((radius - 26.dp.toPx()) * cos(sweepAngleRad)).toFloat(),
                y = center.y + ((radius - 26.dp.toPx()) * sin(sweepAngleRad)).toFloat()
            )
            drawLine(
                color = handColor,
                start = center,
                end = handEnd,
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )

            drawCircle(
                color = centerColor,
                radius = 6.dp.toPx(),
                center = center
            )
        }

        Spacer(modifier = Modifier.height(22.dp))
        Text(
            text = formatTimeString(remainingMillis),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (canEditTime) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tap time to change",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
