package com.proprince.countdown.engine

import android.app.AlarmManager
import android.app.Application
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.proprince.countdown.model.TimerFace
import com.proprince.countdown.model.TimerStatus
import com.proprince.countdown.model.TimerUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Battery-safe countdown engine.
 * Uses SystemClock.elapsedRealtime() timestamps instead of waking the CPU every millisecond.
 * Schedules an exact AlarmManager broadcast for 00:00 so it works even when locked.
 */
class TimerViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(TimerUiState())
    val uiState: StateFlow<TimerUiState> = _uiState.asStateFlow()

    private var endElapsedRealtime: Long = 0L
    private var tickerJob: Job? = null

    init {
        TimerAlarmState.onAlarmChanged = { ringing ->
            _uiState.update { state ->
                state.copy(
                    isAlarmRinging = ringing,
                    status = if (ringing) TimerStatus.COMPLETED else state.status,
                    remainingMillis = if (ringing) 0L else state.remainingMillis
                )
            }
        }
    }

    fun togglePlayPause() {
        val current = _uiState.value
        if (current.isAlarmRinging) {
            stopAlarm()
            return
        }
        when (current.status) {
            TimerStatus.IDLE, TimerStatus.PAUSED -> startTimer()
            TimerStatus.RUNNING -> pauseTimer()
            TimerStatus.COMPLETED -> {
                reset()
                startTimer()
            }
        }
    }

    private fun startTimer() {
        val current = _uiState.value
        val startFrom = if (current.remainingMillis > 0L) current.remainingMillis else current.totalMillis
        if (startFrom <= 0L) return

        endElapsedRealtime = SystemClock.elapsedRealtime() + startFrom
        scheduleBackgroundAlarm(startFrom)

        _uiState.update { it.copy(status = TimerStatus.RUNNING, remainingMillis = startFrom) }
        startTicker()
    }

    private fun pauseTimer() {
        tickerJob?.cancel()
        cancelBackgroundAlarm()
        val left = (endElapsedRealtime - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        _uiState.update { it.copy(status = TimerStatus.PAUSED, remainingMillis = left) }
    }

    fun reset() {
        tickerJob?.cancel()
        cancelBackgroundAlarm()
        stopAlarmInternal()
        _uiState.update {
            it.copy(
                status = TimerStatus.IDLE,
                remainingMillis = it.totalMillis,
                isAlarmRinging = false
            )
        }
    }

    fun setDuration(durationMillis: Long) {
        val safeDuration = durationMillis.coerceIn(1_000L, 24 * 3600_000L)
        tickerJob?.cancel()
        cancelBackgroundAlarm()
        stopAlarmInternal()
        _uiState.update {
            it.copy(
                totalMillis = safeDuration,
                remainingMillis = safeDuration,
                status = TimerStatus.IDLE,
                isAlarmRinging = false
            )
        }
    }

    fun selectFace(face: TimerFace) {
        _uiState.update { it.copy(selectedFace = face) }
    }

    fun nextFace() {
        val faces = TimerFace.entries
        val nextIndex = (faces.indexOf(_uiState.value.selectedFace) + 1) % faces.size
        selectFace(faces[nextIndex])
    }

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkMode = !it.isDarkMode) }
    }

    fun toggleKeepScreenOn() {
        _uiState.update { it.copy(keepScreenOn = !it.keepScreenOn) }
    }

    fun stopAlarm() {
        stopAlarmInternal()
        _uiState.update {
            it.copy(
                isAlarmRinging = false,
                status = TimerStatus.IDLE,
                remainingMillis = it.totalMillis
            )
        }
    }

    private fun stopAlarmInternal() {
        AlarmAudioPlayer.stop()
        val nm = getApplication<Application>().getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.cancel(AlarmReceiver.NOTIFICATION_ID)
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = viewModelScope.launch {
            while (true) {
                val left = endElapsedRealtime - SystemClock.elapsedRealtime()
                if (left <= 0L) {
                    cancelBackgroundAlarm()
                    AlarmAudioPlayer.start(getApplication())
                    _uiState.update {
                        it.copy(
                            remainingMillis = 0L,
                            status = TimerStatus.COMPLETED,
                            isAlarmRinging = true
                        )
                    }
                    break
                } else {
                    _uiState.update { it.copy(remainingMillis = left) }
                }
                // 50ms cadence: smooth for analog/sky animations while gentle on battery
                delay(50L)
            }
        }
    }

    private fun scheduleBackgroundAlarm(delayMillis: Long) {
        val context = getApplication<Application>()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerAt = SystemClock.elapsedRealtime() + delayMillis
        val pendingIntent = alarmPendingIntent(context)

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pendingIntent)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pendingIntent)
        }
    }

    private fun cancelBackgroundAlarm() {
        val context = getApplication<Application>()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(alarmPendingIntent(context))
    }

    private fun alarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = AlarmReceiver.ACTION_ALARM_TRIGGER
        }
        return PendingIntent.getBroadcast(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    override fun onCleared() {
        super.onCleared()
        tickerJob?.cancel()
        TimerAlarmState.onAlarmChanged = null
    }
}
