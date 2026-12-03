package com.proprince.countdown.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.proprince.countdown.model.TimerStatus
import kotlinx.coroutines.delay

/**
 * Minimalist 4-button dock:
 * 1. Primary Action Pill: Tap = Start / Pause / Stop Bell | Long press = Info tooltip
 * 2. Timer Button: Tap = Set Time | Long press = Info tooltip
 * 3. Keep Screen On Toggle: Tap = Toggle | Long press = Info tooltip
 * 4. Day / Night Mode Toggle: Tap = Toggle | Long press = Info tooltip
 *
 * Accident-proof Reset: Only shown when PAUSED, and requires a 2-step tap confirmation.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ControlDock(
    status: TimerStatus,
    isAlarmRinging: Boolean,
    keepScreenOn: Boolean,
    isDarkMode: Boolean,
    onTogglePlayPause: () -> Unit,
    onReset: () -> Unit,
    onOpenTimePicker: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    var tooltipText by remember { mutableStateOf<String?>(null) }
    var confirmResetArmed by remember { mutableStateOf(false) }

    LaunchedEffect(tooltipText) {
        if (tooltipText != null) {
            delay(2600L)
            tooltipText = null
        }
    }

    LaunchedEffect(confirmResetArmed, status) {
        if (status != TimerStatus.PAUSED) {
            confirmResetArmed = false
        } else if (confirmResetArmed) {
            delay(3000L)
            confirmResetArmed = false
        }
    }

    val primaryColor by animateColorAsState(
        targetValue = when {
            isAlarmRinging -> MaterialTheme.colorScheme.error
            status == TimerStatus.RUNNING -> MaterialTheme.colorScheme.surfaceVariant
            else -> MaterialTheme.colorScheme.primary
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "primary_btn_color"
    )

    val primaryContentColor by animateColorAsState(
        targetValue = when {
            isAlarmRinging -> Color.White
            status == TimerStatus.RUNNING -> MaterialTheme.colorScheme.onSurface
            else -> Color.White
        },
        label = "primary_btn_content"
    )

    val primaryWidth by animateDpAsState(
        targetValue = if (status == TimerStatus.RUNNING || isAlarmRinging) 132.dp else 116.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "primary_btn_width"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Long-press info tooltip OR accident-proof Reset pill
        AnimatedVisibility(
            visible = tooltipText != null || status == TimerStatus.PAUSED,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 }
        ) {
            Row(
                modifier = Modifier.padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tooltipText?.let { info ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = info,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                if (status == TimerStatus.PAUSED) {
                    val resetBg by animateColorAsState(
                        targetValue = if (confirmResetArmed) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                        },
                        label = "reset_confirm_bg"
                    )
                    val resetFg = if (confirmResetArmed) {
                        Color.White
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(resetBg)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                if (confirmResetArmed) {
                                    confirmResetArmed = false
                                    onReset()
                                } else {
                                    confirmResetArmed = true
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Reset timer",
                            tint = resetFg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (confirmResetArmed) "Tap again to Reset" else "Reset",
                            style = MaterialTheme.typography.labelMedium,
                            color = resetFg
                        )
                    }
                }
            }
        }

        // Main 4-button dock
        Row(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(36.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Primary Action Pill
            Box(
                modifier = Modifier
                    .width(primaryWidth)
                    .height(54.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(primaryColor)
                    .combinedClickable(
                        role = Role.Button,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onTogglePlayPause()
                        },
                        onLongClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            tooltipText = when {
                                isAlarmRinging -> "Stops the ringing alarm bell"
                                status == TimerStatus.RUNNING -> "Pauses the countdown safely"
                                else -> "Starts the countdown timer"
                            }
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = when {
                            isAlarmRinging -> Icons.Rounded.NotificationsOff
                            status == TimerStatus.RUNNING -> Icons.Rounded.Pause
                            else -> Icons.Rounded.PlayArrow
                        },
                        contentDescription = "Start or Pause",
                        tint = primaryContentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            isAlarmRinging -> "Stop"
                            status == TimerStatus.RUNNING -> "Pause"
                            else -> "Start"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = primaryContentColor
                    )
                }
            }

            // 2. Timer Set Button
            DockIconButton(
                icon = Icons.Rounded.Schedule,
                contentDescription = "Set timer duration",
                isActive = false,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenTimePicker()
                },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    tooltipText = "Set Timer: choose presets or custom time"
                }
            )

            // 3. Keep Screen On Toggle
            DockIconButton(
                icon = if (keepScreenOn) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                contentDescription = "Keep screen on",
                isActive = keepScreenOn,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleKeepScreenOn()
                },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    tooltipText = if (keepScreenOn) {
                        "Keep Screen On: Active (display stays awake)"
                    } else {
                        "Keep Screen On: Off (display sleeps normally)"
                    }
                }
            )

            // 4. Day / Night Mode Toggle
            DockIconButton(
                icon = if (isDarkMode) Icons.Rounded.DarkMode else Icons.Rounded.LightMode,
                contentDescription = "Toggle day or night mode",
                isActive = false,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onToggleTheme()
                },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    tooltipText = if (isDarkMode) {
                        "Theme: Night Mode (tap for Day Mode)"
                    } else {
                        "Theme: Day Mode (tap for Night Mode)"
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DockIconButton(
    icon: ImageVector,
    contentDescription: String,
    isActive: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val bg by animateColorAsState(
        targetValue = if (isActive) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        },
        label = "dock_icon_bg"
    )
    val tint by animateColorAsState(
        targetValue = if (isActive) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        label = "dock_icon_tint"
    )

    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(bg)
            .combinedClickable(
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
    }
}
