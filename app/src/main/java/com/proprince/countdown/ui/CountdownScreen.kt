package com.proprince.countdown.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.proprince.countdown.model.TimerFace
import com.proprince.countdown.model.TimerUiState
import com.proprince.countdown.ui.faces.AnalogDialFace
import com.proprince.countdown.ui.faces.FlipClockFace
import com.proprince.countdown.ui.faces.NightSkyFace
import com.proprince.countdown.ui.faces.ProgressRingFace
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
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
    val pagerState = rememberPagerState(
        initialPage = faces.indexOf(state.selectedFace),
        pageCount = { faces.size }
    )
    val scope = rememberCoroutineScope()
    var showTimePicker by remember { mutableStateOf(false) }

    // Keep pager & ViewModel face selection synchronized
    LaunchedEffect(pagerState.currentPage) {
        onSelectFace(faces[pagerState.currentPage])
    }
    LaunchedEffect(state.selectedFace) {
        val targetIndex = faces.indexOf(state.selectedFace)
        if (pagerState.currentPage != targetIndex) {
            pagerState.animateScrollToPage(
                page = targetIndex,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
            )
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Subtle top face selector pills (swipe or tap)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                faces.forEachIndexed { index, face ->
                    val selected = pagerState.currentPage == index
                    val bg by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        label = "face_tab_bg"
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        label = "face_tab_text"
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(bg)
                            .clickable {
                                scope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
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

            // Swipeable 4-face showcase
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                when (faces[page]) {
                    TimerFace.FLIP -> FlipClockFace(remainingMillis = state.remainingMillis)
                    TimerFace.RING -> ProgressRingFace(
                        remainingMillis = state.remainingMillis,
                        progress = state.progress,
                        isAlarmRinging = state.isAlarmRinging
                    )
                    TimerFace.ANALOG -> AnalogDialFace(
                        remainingMillis = state.remainingMillis,
                        progress = state.progress
                    )
                    TimerFace.NIGHT_SKY -> NightSkyFace(
                        remainingMillis = state.remainingMillis,
                        progress = state.progress
                    )
                }
            }

            Text(
                text = "Tap Start · Hold to Reset",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Minimal 4-button dock
            ControlDock(
                status = state.status,
                isAlarmRinging = state.isAlarmRinging,
                keepScreenOn = state.keepScreenOn,
                isDarkMode = state.isDarkMode,
                onTogglePlayPause = onTogglePlayPause,
                onReset = onReset,
                onOpenTimePicker = { showTimePicker = true },
                onNextFace = onNextFace,
                onToggleKeepScreenOn = onToggleKeepScreenOn,
                onToggleTheme = onToggleTheme
            )

            Spacer(modifier = Modifier.height(8.dp))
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
