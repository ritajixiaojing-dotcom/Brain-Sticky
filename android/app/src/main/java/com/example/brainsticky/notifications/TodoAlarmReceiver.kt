package com.example.brainsticky.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.example.brainsticky.MainActivity
import com.example.brainsticky.data.DataStore
import com.example.brainsticky.model.AppLanguage

class TodoAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val dataStore = DataStore.getInstance(context)
        val lang = dataStore.language
        val hapticsEnabled = dataStore.enableHaptics

        val todoId = intent.getStringExtra("todo_id") ?: ""
        val fallbackTitle = lang.pick(
            "有待办事项需要处理",
            "有待辦事項需要處理",
            "You have a pending todo item",
            "未完了のタスクがあります",
            "완료하지 않은 할 일이 있습니다",
            "Tienes una tarea pendiente",
            "Vous avez une tâche en attente",
            "Du hast eine offene Aufgabe"
        )
        val todoTitle = intent.getStringExtra("todo_title") ?: fallbackTitle

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "brain_sticky_todo_alarms"

        // Sound URI
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        // Create Channel on Android O+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .build()

            val channel = NotificationChannel(
                channelId,
                lang.pick("待办提醒与闹钟", "待辦提醒與鬧鐘", "Todo Reminders", "タスクリマインダー", "할 일 알림", "Recordatorios de tareas", "Rappels de tâches", "Aufgabenerinnerungen"),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = lang.pick(
                    "脑雾收集站 待办事项定时震动提醒",
                    "腦霧收集站 待辦事項定時震動提醒",
                    "Brain Sticky scheduled todo alerts",
                    "Brain Sticky タスク通知アラート",
                    "Brain Sticky 예약된 할 일 알림",
                    "Alertas programadas de tareas de Brain Sticky",
                    "Alertes de tâches programmées Brain Sticky",
                    "Geplante Brain-Sticky-Erinnerungen"
                )
                enableVibration(hapticsEnabled)
                if (hapticsEnabled) {
                    vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 800)
                }
                setSound(soundUri, audioAttributes)
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(channel)
        }

        // Tap Intent
        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("route", "todo")
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            todoId.hashCode(),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Notification Builder
        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(lang.pick("⚡ 待办提醒", "⚡ 待辦提醒", "⚡ Todo Reminder", "⚡ リマインダー", "⚡ 할 일 알림", "⚡ Recordatorio", "⚡ Rappel", "⚡ Erinnerung"))
            .setContentText(todoTitle)
            .setStyle(NotificationCompat.BigTextStyle().bigText(todoTitle))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setSound(soundUri)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (hapticsEnabled) {
            builder.setVibrate(longArrayOf(0, 500, 200, 500, 200, 800))
        }

        val notification = builder.build()

        // Hardware Vibration Trigger (only when user enables haptics/alerts)
        if (hapticsEnabled) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    val vibrator = vibratorManager?.defaultVibrator
                    val effect = VibrationEffect.createWaveform(
                        longArrayOf(0, 500, 200, 500, 200, 800),
                        intArrayOf(0, 255, 0, 255, 0, 255),
                        -1
                    )
                    vibrator?.vibrate(effect)
                } else {
                    @Suppress("DEPRECATION")
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        val effect = VibrationEffect.createWaveform(
                            longArrayOf(0, 500, 200, 500, 200, 800),
                            -1
                        )
                        vibrator?.vibrate(effect)
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator?.vibrate(longArrayOf(0, 500, 200, 500, 200, 800), -1)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        notificationManager.notify(todoId.hashCode(), notification)
    }
}
