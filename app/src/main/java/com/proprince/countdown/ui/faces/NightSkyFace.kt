package com.proprince.countdown.ui.faces

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.proprince.countdown.model.formatTimeString
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

private data class StarPoint(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val isAccent: Boolean
)

/**
 * Royal Night Sky face: deep royal-indigo sky with gently twinkling stars (no moon),
 * designed for calm focus and low visual fatigue.
 */
@Composable
fun NightSkyFace(
    remainingMillis: Long,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val stars = remember {
        val rng = Random(42)
        List(36) {
            StarPoint(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat() * 0.85f,
                radiusDp = 1.0f + rng.nextFloat() * 2.0f,
                phaseOffset = rng.nextFloat() * (2f * PI.toFloat()),
                isAccent = rng.nextFloat() > 0.72f
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "sky_twinkle")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "twinkle_phase"
    )

    val skyBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0A122E),
            Color(0xFF152456),
            Color(0xFF0B1024)
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(skyBrush),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            stars.forEach { star ->
                val twinkle = 0.35f + 0.65f * ((sin(phase + star.phaseOffset) + 1f) / 2f)
                val cx = star.xFraction * size.width
                val cy = star.yFraction * size.height
                val r = star.radiusDp.dp.toPx()

                // Soft shimmer halo
                drawCircle(
                    color = if (star.isAccent) Color(0xFFAEC2FF) else Color.White,
                    radius = r * 2.4f,
                    center = Offset(cx, cy),
                    alpha = twinkle * 0.16f
                )
                // Crisp star core
                drawCircle(
                    color = if (star.isAccent) Color(0xFFD6E0FF) else Color.White,
                    radius = r,
                    center = Offset(cx, cy),
                    alpha = twinkle
                )
            }

            // Subtle horizon progress line
            val barY = size.height - 24.dp.toPx()
            val padX = 36.dp.toPx()
            val barWidth = (size.width - padX * 2f).coerceAtLeast(0f)
            drawLine(
                color = Color.White.copy(alpha = 0.14f),
                start = Offset(padX, barY),
                end = Offset(padX + barWidth, barY),
                strokeWidth = 3.dp.toPx()
            )
            drawLine(
                color = Color(0xFF8AA4FF),
                start = Offset(padX, barY),
                end = Offset(padX + barWidth * progress, barY),
                strokeWidth = 3.dp.toPx()
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = formatTimeString(remainingMillis),
                style = MaterialTheme.typography.displayLarge,
                color = Color(0xFFF4F7FF)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Royal Night",
                style = MaterialTheme.typography.labelMedium,
                color = Color(0xFFA6B8E8)
            )
        }
    }
}
