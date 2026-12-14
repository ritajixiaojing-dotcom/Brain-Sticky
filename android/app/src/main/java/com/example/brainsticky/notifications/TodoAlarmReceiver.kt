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
import android.os.Vibrator
import androidx.core.app.NotificationCompat
import com.example.brainsticky.MainActivity
import com.example.brainsticky.data.DataStore

class TodoAlarmReceiver : BroadcastReceiver() {
    companion object {
        // Fresh channel ID so Android applies the new single-ding + single-short-vibration config
        private const val CHIME_ONCE_CHANNEL_ID = "brain_sticky_chime_once"
        private val SINGLE_SHORT_VIBRATION = longArrayOf(0, 180)
    }

    private fun ensureChimeChannel(context: Context, notificationManager: NotificationManager, lang: com.example.brainsticky.model.AppLanguage, hapticsEnabled: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()
            val channel = NotificationChannel(
                CHIME_ONCE_CHANNEL_ID,
                lang.pick("待办与打卡提醒", "待辦與打卡提醒", "Todo & Habit Reminders", "タスクと習慣通知", "할 일·습관 알림", "Recordatorios", "Rappels", "Erinnerungen"),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = lang.pick(
                    "短促提示音与单次震动提醒",
                    "短促提示音與單次震動提醒",
                    "Short chime with a single vibration",
                    "短い通知音と1回のバイブ通知",
                    "짧은 알림음과 1회 진동",
                    "Tono breve y vibración única",
                    "Son court et vibration unique",
                    "Kurzer Ton und einmalige Vibration"
                )
                setSound(soundUri, audioAttributes)
                enableVibration(hapticsEnabled)
                if (hapticsEnabled) {
                    vibrationPattern = SINGLE_SHORT_VIBRATION
                }
                lockscreenVisibility = NotificationCompat.VISIBILITY_PUBLIC
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val bootStore = DataStore.getInstance(context)
            TodoReminderManager.scheduleHabitDailyReminder(context, forceNextDay = false)
            TodoReminderManager.rescheduleAllPendingTodos(context, bootStore.todos)
            return
        }
        val dataStore = DataStore.getInstance(context)
        val lang = dataStore.language
        val hapticsEnabled = dataStore.enableHaptics
        val reminderType = intent.getStringExtra("reminder_type") ?: "todo_due"

        // Ignore legacy advance alarms if any remained scheduled before upgrade
        if (reminderType == "todo_soon") return

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        ensureChimeChannel(context, notificationManager, lang, hapticsEnabled)

        if (reminderType == "habit_daily") {
            // Re-schedule tomorrow's check-in reminder automatically
            TodoReminderManager.scheduleHabitDailyReminder(context, forceNextDay = true)
            val pendingCount = dataStore.activePendingHabits().size
            if (pendingCount <= 0) return

            val tapIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("route", "habits")
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                TodoReminderManager.HABIT_ALARM_REQUEST_CODE,
                tapIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val body = lang.pick(
                "今日还有 $pendingCount 项习惯未打卡，别忘记完成哦 ✨",
                "今日還有 $pendingCount 項習慣未打卡，別忘記完成喔 ✨",
                "$pendingCount habits still unchecked today. Don't forget ✨",
                "今日の習慣があと $pendingCount 件残っています ✨",
                "오늘 ${pendingCount}개 습관이 아직 남았어요 ✨",
                "Quedan $pendingCount hábitos por completar hoy ✨",
                "Il reste $pendingCount habitudes à valider aujourd'hui ✨",
                "Heute sind noch $pendingCount Gewohnheiten offen ✨"
            )
            val builder = NotificationCompat.Builder(context, CHIME_ONCE_CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle(lang.pick("✨ 打卡临期提醒", "✨ 打卡臨期提醒", "✨ Habit Check-in Reminder", "✨ 習慣チェックイン通知", "✨ 습관 체크인 알림", "✨ Recordatorio de hábitos", "✨ Rappel d'habitudes", "✨ Gewohnheiten-Erinnerung"))
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setSound(soundUri)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)

            if (hapticsEnabled) {
                builder.setVibrate(SINGLE_SHORT_VIBRATION)
            }
            if (hapticsEnabled && Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
                try {
                    @Suppress("DEPRECATION")
                    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(SINGLE_SHORT_VIBRATION, -1)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            notificationManager.notify(TodoReminderManager.HABIT_ALARM_REQUEST_CODE, builder.build())
            return
        }

        val todoId = intent.getStringExtra("todo_id") ?: ""
        val existingTodo = dataStore.todos.find { it.id == todoId }
        if (existingTodo != null && existingTodo.isCompleted) return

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
        val rawTitle = intent.getStringExtra("todo_title") ?: fallbackTitle
        val todoBody = lang.pick(
            "「$rawTitle」设定时间已到，快去完成吧～",
            "「$rawTitle」設定時間已到，快去完成吧～",
            "Time's up for \"$rawTitle\" ✨",
            "「$rawTitle」の時間になりました ✨",
            "\"$rawTitle\" 예정 시간이 되었습니다 ✨",
            "¡Llegó la hora de \"$rawTitle\"! ✨",
            "C'est l'heure pour « $rawTitle » ✨",
            "Zeit für „$rawTitle“ ✨"
        )
        val notifTitle = lang.pick("🫧 待办提醒", "🫧 待辦提醒", "🫧 Todo Reminder", "🫧 リマインダー", "🫧 할 일 알림", "🫧 Recordatorio", "🫧 Rappel", "🫧 Erinnerung")
        val notifId = todoId.hashCode()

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

        val builder = NotificationCompat.Builder(context, CHIME_ONCE_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_popup_reminder)
            .setContentTitle(notifTitle)
            .setContentText(todoBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(todoBody))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setSound(soundUri)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        if (hapticsEnabled) {
            builder.setVibrate(SINGLE_SHORT_VIBRATION)
        }

        val notification = builder.build()

        // Fallback for pre-Oreo devices where channels don't handle vibration
        if (hapticsEnabled && Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            try {
                @Suppress("DEPRECATION")
                val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                @Suppress("DEPRECATION")
                vibrator?.vibrate(SINGLE_SHORT_VIBRATION, -1)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        notificationManager.notify(notifId, notification)
    }
}
