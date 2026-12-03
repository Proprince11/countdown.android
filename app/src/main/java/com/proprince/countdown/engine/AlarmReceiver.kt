package com.proprince.countdown.engine

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.proprince.countdown.MainActivity

/**
 * Triggered by Android AlarmManager when the timer reaches 00:00,
 * even if the user switched apps or locked the phone.
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            ACTION_STOP_ALARM -> {
                AlarmAudioPlayer.stop()
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.cancel(NOTIFICATION_ID)
                TimerAlarmState.notifyStopped()
            }
            else -> {
                AlarmAudioPlayer.start(context)
                TimerAlarmState.notifyRinging()
                showAlarmNotification(context)
            }
        }
    }

    private fun showAlarmNotification(context: Context) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Countdown Complete",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts when your countdown reaches zero"
            enableVibration(true)
        }
        nm.createNotificationChannel(channel)

        val openIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getBroadcast(
            context,
            1,
            Intent(context, AlarmReceiver::class.java).apply {
                action = ACTION_STOP_ALARM
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("Time's Up")
            .setContentText("Your countdown has finished.")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(false)
            .setOngoing(true)
            .setContentIntent(openIntent)
            .addAction(0, "Stop Bell", stopIntent)
            .build()

        nm.notify(NOTIFICATION_ID, notification)
    }

    companion object {
        const val CHANNEL_ID = "countdown_alarm_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_ALARM_TRIGGER = "com.proprince.countdown.ACTION_ALARM_TRIGGER"
        const val ACTION_STOP_ALARM = "com.proprince.countdown.ACTION_STOP_ALARM"
    }
}

/**
 * Lightweight bridge so AlarmReceiver (background) and TimerViewModel (UI) stay in sync.
 */
object TimerAlarmState {
    var onAlarmChanged: ((Boolean) -> Unit)? = null

    fun notifyRinging() {
        onAlarmChanged?.invoke(true)
    }

    fun notifyStopped() {
        onAlarmChanged?.invoke(false)
    }
}
