package com.proprince.countdown.model

enum class TimerFace(val label: String) {
    FLIP("Flip"),
    RING("Ring"),
    ANALOG("Analog"),
    NIGHT_SKY("Night Sky")
}

enum class TimerStatus {
    IDLE,
    RUNNING,
    PAUSED,
    COMPLETED
}

data class TimerPreset(
    val label: String,
    val durationMillis: Long
)

val DEFAULT_PRESETS = listOf(
    TimerPreset("1m", 60_000L),
    TimerPreset("5m", 5 * 60_000L),
    TimerPreset("10m", 10 * 60_000L),
    TimerPreset("15m", 15 * 60_000L),
    TimerPreset("25m", 25 * 60_000L),
    TimerPreset("45m", 45 * 60_000L),
    TimerPreset("1h", 60 * 60_000L),
)

data class TimerUiState(
    val totalMillis: Long = 5 * 60_000L,
    val remainingMillis: Long = 5 * 60_000L,
    val status: TimerStatus = TimerStatus.IDLE,
    val selectedFace: TimerFace = TimerFace.RING,
    val isDarkMode: Boolean = true, // Dark mode by default
    val keepScreenOn: Boolean = false,
    val isAlarmRinging: Boolean = false
) {
    val progress: Float
        get() = if (totalMillis <= 0L) 0f
        else (remainingMillis.toFloat() / totalMillis.toFloat()).coerceIn(0f, 1f)
}

data class TimeParts(
    val hours: Int,
    val minutes: Int,
    val seconds: Int
)

fun formatTimeParts(millis: Long): TimeParts {
    val totalSeconds = ((millis + 999L) / 1000L).coerceAtLeast(0L)
    val hours = (totalSeconds / 3600L).toInt()
    val minutes = ((totalSeconds % 3600L) / 60L).toInt()
    val seconds = (totalSeconds % 60L).toInt()
    return TimeParts(hours, minutes, seconds)
}

fun formatTimeString(millis: Long): String {
    val p = formatTimeParts(millis)
    return if (p.hours > 0) {
        "%02d:%02d:%02d".format(p.hours, p.minutes, p.seconds)
    } else {
        "%02d:%02d".format(p.minutes, p.seconds)
    }
}
