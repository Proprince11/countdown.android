package com.proprince.countdown.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.proprince.countdown.model.TimerFace
import com.proprince.countdown.model.TimerStatus
import com.proprince.countdown.model.TimerUiState
import com.proprince.countdown.ui.faces.AnalogDialFace
import com.proprince.countdown.ui.faces.FlipClockFace
import com.proprince.countdown.ui.faces.NightSkyBackground
import com.proprince.countdown.ui.faces.NightSkyFace
import com.proprince.countdown.ui.faces.ProgressRingFace

@Composable
fun CountdownScreen(
    state: TimerUiState,
    onTogglePlayPause: () -> Unit,
    onReset: () -> Unit,
    onSelectDuration: (Long) -> Unit,
    onSelectFace: (TimerFace) -> Unit,
    onNextFace: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val faces = TimerFace.entries
    var showTimePicker by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    val canEditTime = state.status == TimerStatus.IDLE || state.status == TimerStatus.PAUSED
    val isNightSky = state.selectedFace == TimerFace.NIGHT_SKY
    val effectiveControlsVisible = controlsVisible || state.isAlarmRinging

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (!state.isAlarmRinging) {
                        controlsVisible = !controlsVisible
                    }
                }
                .pointerInput(state.selectedFace) {
                    detectHorizontalDragGestures(
                        onDragStart = { dragAccumulator = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            dragAccumulator += dragAmount
                        },
                        onDragEnd = {
                            val currentIdx = faces.indexOf(state.selectedFace)
                            if (dragAccumulator < -90f && currentIdx < faces.lastIndex) {
                                onSelectFace(faces[currentIdx + 1])
                            } else if (dragAccumulator > 90f && currentIdx > 0) {
                                onSelectFace(faces[currentIdx - 1])
                            }
                        }
                    )
                }
        ) {
            // Full-screen Milky Way Night Sky ONLY when Night Sky face is active
            if (isNightSky) {
                NightSkyBackground()
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top face selector pills (auto-hide on empty-space tap)
                AnimatedVisibility(
                    visible = effectiveControlsVisible,
                    enter = fadeIn(tween(180)) + slideInVertically { -it / 2 },
                    exit = fadeOut(tween(180)) + slideOutVertically { -it / 2 }
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(24.dp))
                            .background(
                                if (isNightSky) Color.White.copy(alpha = 0.08f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        faces.forEach { face ->
                            val selected = state.selectedFace == face
                            val bg by animateColorAsState(
                                targetValue = when {
                                    selected && isNightSky -> Color.White.copy(alpha = 0.16f)
                                    selected -> MaterialTheme.colorScheme.surfaceVariant
                                    else -> Color.Transparent
                                },
                                label = "face_tab_bg"
                            )
                            val textColor by animateColorAsState(
                                targetValue = when {
                                    selected && isNightSky -> Color.White
                                    isNightSky -> Color.White.copy(alpha = 0.65f)
                                    selected -> MaterialTheme.colorScheme.onSurface
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                label = "face_tab_text"
                            )

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(bg)
                                    .clickable { onSelectFace(face) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = face.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = textColor
                                )
                            }
                        }
                    }
                }

                // Single active face
                AnimatedContent(
                    targetState = state.selectedFace,
                    transitionSpec = {
                        fadeIn(tween(220)).togetherWith(fadeOut(tween(180)))
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    label = "active_timer_face"
                ) { activeFace ->
                    when (activeFace) {
                        TimerFace.FLIP -> FlipClockFace(
                            remainingMillis = state.remainingMillis,
                            canEditTime = canEditTime && effectiveControlsVisible,
                            onTimeClick = { showTimePicker = true }
                        )
                        TimerFace.RING -> ProgressRingFace(
                            remainingMillis = state.remainingMillis,
                            progress = state.progress,
                            isAlarmRinging = state.isAlarmRinging,
                            canEditTime = canEditTime && effectiveControlsVisible,
                            onTimeClick = { showTimePicker = true }
                        )
                        TimerFace.ANALOG -> AnalogDialFace(
                            remainingMillis = state.remainingMillis,
                            progress = state.progress,
                            canEditTime = canEditTime && effectiveControlsVisible,
                            onTimeClick = { showTimePicker = true }
                        )
                        TimerFace.NIGHT_SKY -> NightSkyFace(
                            remainingMillis = state.remainingMillis,
                            progress = state.progress,
                            canEditTime = canEditTime && effectiveControlsVisible,
                            onTimeClick = { showTimePicker = true }
                        )
                    }
                }

                // Bottom 4-button dock (auto-hides on empty-space tap)
                AnimatedVisibility(
                    visible = effectiveControlsVisible,
                    enter = fadeIn(tween(180)) + slideInVertically { it / 2 },
                    exit = fadeOut(tween(180)) + slideOutVertically { it / 2 }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ControlDock(
                            status = state.status,
                            isAlarmRinging = state.isAlarmRinging,
                            keepScreenOn = state.keepScreenOn,
                            isDarkMode = state.isDarkMode,
                            onTogglePlayPause = onTogglePlayPause,
                            onReset = onReset,
                            onOpenTimePicker = { showTimePicker = true },
                            onToggleKeepScreenOn = onToggleKeepScreenOn,
                            onToggleTheme = onToggleTheme
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    if (showTimePicker) {
        TimePickerSheet(
            currentDurationMillis = state.totalMillis,
            onSelectDuration = onSelectDuration,
            onDismiss = { showTimePicker = false }
        )
    }
}
