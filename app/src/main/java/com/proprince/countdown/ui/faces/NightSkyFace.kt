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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class MilkyStar(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val phaseOffset: Float,
    val speedMultiplier: Float,
    val baseAlpha: Float,
    val tint: Color,
    val hasSparkle: Boolean
)

private data class NebulaCloud(
    val xFraction: Float,
    val yFraction: Float,
    val radiusFraction: Float,
    val color: Color,
    val alpha: Float
)

/**
 * AMOLED Pitch-Black Milky Way Live Wallpaper:
 * Inspired by deep-sky astrophotography — pure #000000 corners with a diagonal
 * sapphire, violet, and faint rose-magenta Milky Way dust band and 240+ twinkling stars.
 */
@Composable
fun NightSkyBackground(
    modifier: Modifier = Modifier
) {
    val stars = remember {
        val rng = Random(2026)
        val starColors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFFFFFFF),
            Color(0xFF9ED0FF), // Blue-white
            Color(0xFFDCC8FF), // Faint violet-white
            Color(0xFFFFF0D4)  // Warm starlight
        )
        List(240) { idx ->
            // Concentrate ~65% of stars closer to the diagonal Milky Way band (x ~ y)
            val alongBand = idx < 156
            val t = rng.nextFloat()
            val spread = if (alongBand) (rng.nextFloat() - 0.5f) * 0.42f else (rng.nextFloat() - 0.5f) * 1.15f
            val x = (t + spread * 0.7f).coerceIn(0.01f, 0.99f)
            val y = (t - spread * 0.7f).coerceIn(0.01f, 0.99f)
            val isBright = idx < 18

            MilkyStar(
                xFraction = x,
                yFraction = y,
                radiusDp = when {
                    isBright -> 1.1f + rng.nextFloat() * 0.95f
                    alongBand -> 0.4f + rng.nextFloat() * 0.75f
                    else -> 0.35f + rng.nextFloat() * 0.55f
                },
                phaseOffset = rng.nextFloat() * (2f * PI.toFloat()),
                speedMultiplier = if (idx % 4 == 0) 2f else 1f,
                baseAlpha = if (isBright) 0.95f else 0.45f + rng.nextFloat() * 0.45f,
                tint = starColors[idx % starColors.size],
                hasSparkle = idx < 7
            )
        }
    }

    val clouds = remember {
        listOf(
            // Outer diagonal sapphire dust
            NebulaCloud(0.22f, 0.24f, 0.36f, Color(0xFF0C1E4D), 0.34f),
            NebulaCloud(0.45f, 0.46f, 0.44f, Color(0xFF14245E), 0.38f),
            NebulaCloud(0.72f, 0.70f, 0.40f, Color(0xFF0B1C48), 0.35f),
            // Inner violet & subtle warm core
            NebulaCloud(0.38f, 0.40f, 0.28f, Color(0xFF2B1A52), 0.30f),
            NebulaCloud(0.50f, 0.50f, 0.24f, Color(0xFF4D285E), 0.26f),
            NebulaCloud(0.62f, 0.62f, 0.26f, Color(0xFF251A4A), 0.28f),
            // Subtle dark dust rift in the middle (adds depth like real Milky Way)
            NebulaCloud(0.49f, 0.47f, 0.14f, Color(0xFF020308), 0.42f)
        )
    }

    val infiniteTransition = rememberInfiniteTransition(label = "milky_way_live")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_twinkle"
    )

    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI.toFloat()),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 36000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "nebula_drift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black) // True #000000 AMOLED pitch-black base
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val driftX = size.width * 0.018f * cos(drift)
            val driftY = size.height * 0.015f * sin(drift)

            // Diagonal Milky Way dust clouds
            clouds.forEachIndexed { idx, cloud ->
                val sign = if (idx % 2 == 0) 1f else -1f
                val center = Offset(
                    x = cloud.xFraction * size.width + driftX * sign,
                    y = cloud.yFraction * size.height + driftY * sign
                )
                val r = cloud.radiusFraction * size.maxDimension
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            cloud.color.copy(alpha = cloud.alpha),
                            cloud.color.copy(alpha = cloud.alpha * 0.35f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = r
                    ),
                    radius = r,
                    center = center
                )
            }

            // 240+ multi-depth twinkling stars
            stars.forEach { star ->
                val wave = (sin(phase * star.speedMultiplier + star.phaseOffset) + 1f) / 2f
                val twinkle = (0.30f + 0.70f * wave) * star.baseAlpha
                val cx = star.xFraction * size.width
                val cy = star.yFraction * size.height
                val r = star.radiusDp.dp.toPx()

                if (star.hasSparkle) {
                    val arm = r * (2.4f + 1.2f * wave)
                    drawLine(
                        color = star.tint.copy(alpha = twinkle * 0.40f),
                        start = Offset(cx - arm, cy),
                        end = Offset(cx + arm, cy),
                        strokeWidth = 0.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = star.tint.copy(alpha = twinkle * 0.40f),
                        start = Offset(cx, cy - arm),
                        end = Offset(cx, cy + arm),
                        strokeWidth = 0.8.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Tiny soft glow on brighter stars
                if (star.radiusDp > 0.9f) {
                    drawCircle(
                        color = star.tint,
                        radius = r * 2.2f,
                        center = Offset(cx, cy),
                        alpha = twinkle * 0.14f
                    )
                }

                drawCircle(
                    color = star.tint,
                    radius = r,
                    center = Offset(cx, cy),
                    alpha = twinkle
                )
            }

            // Subtle occasional shooting star streak
            val meteorProgress = (phase / (2f * PI.toFloat()))
            if (meteorProgress in 0.15f..0.22f) {
                val localT = (meteorProgress - 0.15f) / 0.07f
                val fade = 1f - abs(localT - 0.5f) * 2f
                val sx = size.width * (0.72f - localT * 0.25f)
                val sy = size.height * (0.18f + localT * 0.12f)
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.75f * fade), Color.Transparent),
                        start = Offset(sx, sy),
                        end = Offset(sx + 56.dp.toPx(), sy - 26.dp.toPx())
                    ),
                    start = Offset(sx, sy),
                    end = Offset(sx + 56.dp.toPx(), sy - 26.dp.toPx()),
                    strokeWidth = 1.4.dp.toPx(),
                    cap = StrokeCap.Round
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
                color = Color(0xFFF6F8FF)
            )
            Spacer(modifier = Modifier.height(14.dp))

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
                    color = Color(0xFF93B0FF).copy(alpha = 0.85f),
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
