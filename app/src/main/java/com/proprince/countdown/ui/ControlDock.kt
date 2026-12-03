package com.proprince.countdown.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

/**
 * Minimalist 4-button dock:
 * 1. Primary Action Pill: Tap = Start / Pause / Stop Bell | Long press = Reset
 * 2. Timer Button: Tap = Set Time | Long press = Next Face
 * 3. Keep Screen On Toggle
 * 4. Day / Night Mode Toggle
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
    onNextFace: () -> Unit,
    onToggleKeepScreenOn: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current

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
        targetValue = if (status == TimerStatus.RUNNING || isAlarmRinging) 136.dp else 116.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "primary_btn_width"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(36.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(36.dp))
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 1. Primary Action Pill (Start / Pause / Stop Bell + Long press Reset)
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
                            onReset()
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

            // 2. Timer Set / Long press Next Face
            DockIconButton(
                icon = Icons.Rounded.Schedule,
                contentDescription = "Set timer (hold to switch face)",
                isActive = false,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onOpenTimePicker()
                },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onNextFace()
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
    onLongClick: (() -> Unit)? = null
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
