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
 * Battery-safe countdown engine with persistent user preferences.
 * Remembers last used duration, face, theme, and keep-screen-on setting.
 */
class TimerViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val savedDuration = prefs.getLong(KEY_DURATION, 5 * 60_000L).coerceIn(1_000L, 24 * 3600_000L)
    private val savedFace = runCatching {
        TimerFace.valueOf(prefs.getString(KEY_FACE, TimerFace.RING.name) ?: TimerFace.RING.name)
    }.getOrDefault(TimerFace.RING)
    private val savedDarkMode = prefs.getBoolean(KEY_DARK_MODE, true)
    private val savedKeepScreenOn = prefs.getBoolean(KEY_KEEP_SCREEN_ON, false)

    private val _uiState = MutableStateFlow(
        TimerUiState(
            totalMillis = savedDuration,
            remainingMillis = savedDuration,
            selectedFace = savedFace,
            isDarkMode = savedDarkMode,
            keepScreenOn = savedKeepScreenOn
        )
    )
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
        prefs.edit().putLong(KEY_DURATION, safeDuration).apply()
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
        prefs.edit().putString(KEY_FACE, face.name).apply()
        _uiState.update { it.copy(selectedFace = face) }
    }

    fun nextFace() {
        val faces = TimerFace.entries
        val nextIndex = (faces.indexOf(_uiState.value.selectedFace) + 1) % faces.size
        selectFace(faces[nextIndex])
    }

    fun toggleTheme() {
        val next = !_uiState.value.isDarkMode
        prefs.edit().putBoolean(KEY_DARK_MODE, next).apply()
        _uiState.update { it.copy(isDarkMode = next) }
    }

    fun toggleKeepScreenOn() {
        val next = !_uiState.value.keepScreenOn
        prefs.edit().putBoolean(KEY_KEEP_SCREEN_ON, next).apply()
        _uiState.update { it.copy(keepScreenOn = next) }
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

    companion object {
        private const val PREFS_NAME = "countdown_prefs"
        private const val KEY_DURATION = "last_duration_millis"
        private const val KEY_FACE = "last_face"
        private const val KEY_DARK_MODE = "is_dark_mode"
        private const val KEY_KEEP_SCREEN_ON = "keep_screen_on"
    }
}
