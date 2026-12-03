package com.proprince.countdown.ui.faces

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.proprince.countdown.model.formatTimeParts

@Composable
fun FlipClockFace(
    remainingMillis: Long,
    canEditTime: Boolean,
    onTimeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parts = formatTimeParts(remainingMillis)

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
        val hasHours = parts.hours > 0
        Row(
            horizontalArrangement = Arrangement.spacedBy(if (hasHours) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (hasHours) {
                FlipCard(value = "%02d".format(parts.hours), label = "HRS", compact = true)
                FlipColon(compact = true)
            }
            FlipCard(value = "%02d".format(parts.minutes), label = "MIN", compact = hasHours)
            FlipColon(compact = hasHours)
            FlipCard(value = "%02d".format(parts.seconds), label = "SEC", compact = hasHours)
        }

        if (canEditTime) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Tap time to change",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FlipCard(value: String, label: String, compact: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .width(if (compact) 82.dp else 104.dp)
                .height(if (compact) 108.dp else 128.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(22.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = value,
                transitionSpec = {
                    (slideInVertically(animationSpec = tween(220)) { -it / 2 } + fadeIn(tween(180)))
                        .togetherWith(
                            slideOutVertically(animationSpec = tween(220)) { it / 2 } + fadeOut(tween(180))
                        )
                },
                label = "flip_digit"
            ) { digit ->
                Text(
                    text = digit,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = if (compact) 46.sp else 58.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
            )
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FlipColon(compact: Boolean = false) {
    Text(
        text = ":",
        style = MaterialTheme.typography.displayLarge.copy(fontSize = if (compact) 34.sp else 44.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 26.dp)
    )
}
