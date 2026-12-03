package com.proprince.countdown.ui.faces

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.proprince.countdown.model.formatTimeString
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class StarPoint(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val speedMultiplier: Float,
    val tint: Color,
    val hasSparkle: Boolean
)

/**
 * Full-screen realistic Night Sky background:
 * Deep midnight black with faint, slowly drifting purple & deep-blue nebula light
 * and multi-depth shimmering stars (no moon).
 */
@Composable
fun NightSkyBackground(
    modifier: Modifier = Modifier
) {
    val stars = remember {
        val rng = Random(108)
        val tints = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFD8E4FF),
            Color(0xFFEAD9FF),
            Color(0xFFFFF1D6)
        )
        List(85) { idx ->
            val isBright = idx < 10
            StarPoint(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat() * 0.92f,
                radiusDp = if (isBright) 1.4f + rng.nextFloat() * 1.1f else 0.55f + rng.nextFloat() * 1.0f,
                phaseOffset = rng.nextFloat() * (2f * PI.toFloat()),
                speedMultiplier = if (idx % 3 == 0) 2f else 1f,
                tint = tints[idx % tints.size],
                hasSparkle = isBright && idx % 2 == 0
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "realistic_night_sky")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_shimmer"
    )

    val nebulaDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 28000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "nebula_drift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF020308),
                        Color(0xFF060916),
                        Color(0xFF0A0D1E),
                        Color(0xFF03040A)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Faint, slow-flowing purple & deep-blue nebula glow in the middle-upper sky
            val purpleCenter = Offset(
                x = size.width * (0.45f + 0.12f * cos(nebulaDrift)),
                y = size.height * (0.38f + 0.06f * sin(nebulaDrift))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF3B1D6A).copy(alpha = 0.22f),
                        Color(0xFF1A1B4B).copy(alpha = 0.10f),
                        Color.Transparent
                    ),
                    center = purpleCenter,
                    radius = size.maxDimension * 0.55f
                ),
                radius = size.maxDimension * 0.55f,
                center = purpleCenter
            )

            val blueCenter = Offset(
                x = size.width * (0.60f - 0.10f * sin(nebulaDrift)),
                y = size.height * (0.52f + 0.05f * cos(nebulaDrift))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF142A66).copy(alpha = 0.20f),
                        Color(0xFF0D1838).copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = blueCenter,
                    radius = size.maxDimension * 0.50f
                ),
                radius = size.maxDimension * 0.50f,
                center = blueCenter
            )

            // Multi-depth shimmering stars
            stars.forEach { star ->
                val wave = (sin(phase * star.speedMultiplier + star.phaseOffset) + 1f) / 2f
                val twinkle = 0.22f + 0.78f * wave
                val cx = star.xFraction * size.width
                val cy = star.yFraction * size.height
                val r = star.radiusDp.dp.toPx()

                if (star.hasSparkle) {
                    // Subtle 4-point starlight diffraction cross
                    val arm = r * (2.2f + 1.4f * wave)
                    drawLine(
                        color = star.tint.copy(alpha = twinkle * 0.35f),
                        start = Offset(cx - arm, cy),
                        end = Offset(cx + arm, cy),
                        strokeWidth = 0.9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = star.tint.copy(alpha = twinkle * 0.35f),
                        start = Offset(cx, cy - arm),
                        end = Offset(cx, cy + arm),
                        strokeWidth = 0.9.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Soft atmospheric halo
                drawCircle(
                    color = star.tint,
                    radius = r * 2.1f,
                    center = Offset(cx, cy),
                    alpha = twinkle * 0.12f
                )
                // Pinpoint star core
                drawCircle(
                    color = star.tint,
                    radius = r,
                    center = Offset(cx, cy),
                    alpha = twinkle
                )
            }
        }
    }
}

@Composable
fun NightSkyFace(
    remainingMillis: Long,
    progress: Float,
    canEditTime: Boolean,
    onTimeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp)
                .clickable(
                    enabled = canEditTime,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onTimeClick
                )
        ) {
            Text(
                text = formatTimeString(remainingMillis),
                style = MaterialTheme.typography.displayLarge,
                color = Color(0xFFF5F7FF)
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Minimal starlight progress line
            Canvas(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(4.dp)
            ) {
                drawLine(
                    color = Color.White.copy(alpha = 0.14f),
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF8FA8FF).copy(alpha = 0.85f),
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width * progress, size.height / 2f),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            if (canEditTime) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Tap time to change",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFF9BA8D6)
                )
            }
        }
    }
}
