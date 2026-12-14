package com.example.brainsticky.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.brainsticky.model.TodoItem
import java.util.Calendar

object TodoReminderManager {
    private const val TAG = "TodoReminderManager"
    const val PREF_HABIT_REMINDER_ENABLED = "habit_reminder_enabled"
    const val PREF_HABIT_REMINDER_HOUR = "habit_reminder_hour"
    const val PREF_HABIT_REMINDER_MINUTE = "habit_reminder_minute"
    const val HABIT_ALARM_REQUEST_CODE = 900200

    private fun scheduleExactOrFallback(context: Context, alarmManager: AlarmManager, triggerAtMillis: Long, pendingIntent: PendingIntent) {
        try {
            val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                alarmManager.canScheduleExactAlarms()
            } else {
                true
            }
            if (canScheduleExact) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                // Deliver exact on-time alerts without forcing the user into a second System Settings screen
                val showIntent = PendingIntent.getActivity(
                    context,
                    0,
                    Intent(context, com.example.brainsticky.MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent), pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (e: SecurityException) {
            Log.w(TAG, "Exact alarm denied, falling back: ${e.message}")
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                }
            } catch (fallbackEx: Exception) {
                Log.e(TAG, "Fallback alarm failed: ${fallbackEx.message}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to schedule alarm: ${e.message}")
        }
    }

    fun scheduleTodoReminder(context: Context, item: TodoItem) {
        val minutes = item.reminderMinutes ?: return
        if (minutes <= 0 || item.isCompleted) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()
        val triggerAt = item.dueAtMillis ?: (now + (minutes * 60_000L))
        if (triggerAt <= now) return

        // 1) 仅在所选时间触发单次「叮」声 + 轻震提醒（并清除旧版提前预警）
        cancelSoonAlarm(context, item.id)
        val dueIntent = Intent(context, TodoAlarmReceiver::class.java).apply {
            putExtra("todo_id", item.id)
            putExtra("todo_title", item.title)
            putExtra("reminder_type", "todo_due")
        }
        val duePending = PendingIntent.getBroadcast(
            context,
            item.id.hashCode(),
            dueIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrFallback(context, alarmManager, triggerAt, duePending)
    }

    fun rescheduleAllPendingTodos(context: Context, todos: List<TodoItem>) {
        val now = System.currentTimeMillis()
        todos.forEach { item ->
            if (!item.isCompleted && item.reminderMinutes != null && item.reminderMinutes > 0) {
                val target = item.dueAtMillis ?: (item.createdAt + item.reminderMinutes * 60_000L)
                if (target > now) {
                    scheduleTodoReminder(context, item.copy(dueAtMillis = target))
                }
            }
        }
    }

    private fun cancelSoonAlarm(context: Context, itemId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val soonPending = PendingIntent.getBroadcast(
            context,
            ("soon_" + itemId).hashCode(),
            Intent(context, TodoAlarmReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try { alarmManager.cancel(soonPending) } catch (_: Exception) {}
    }

    fun cancelTodoReminder(context: Context, itemId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            itemId.hashCode(),
            Intent(context, TodoAlarmReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try { alarmManager.cancel(pendingIntent) } catch (_: Exception) {}
        cancelSoonAlarm(context, itemId)
    }

    fun isHabitReminderEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences("brain_sticky_data", Context.MODE_PRIVATE)
        return prefs.getBoolean(PREF_HABIT_REMINDER_ENABLED, true)
    }

    fun getHabitReminderTime(context: Context): Pair<Int, Int> {
        val prefs = context.getSharedPreferences("brain_sticky_data", Context.MODE_PRIVATE)
        return prefs.getInt(PREF_HABIT_REMINDER_HOUR, 20) to prefs.getInt(PREF_HABIT_REMINDER_MINUTE, 0)
    }

    fun saveHabitReminderSettings(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        context.getSharedPreferences("brain_sticky_data", Context.MODE_PRIVATE).edit()
            .putBoolean(PREF_HABIT_REMINDER_ENABLED, enabled)
            .putInt(PREF_HABIT_REMINDER_HOUR, hour)
            .putInt(PREF_HABIT_REMINDER_MINUTE, minute)
            .apply()
        if (enabled) {
            scheduleHabitDailyReminder(context, forceNextDay = false)
        } else {
            cancelHabitDailyReminder(context)
        }
    }

    fun scheduleHabitDailyReminder(context: Context, forceNextDay: Boolean = false) {
        if (!isHabitReminderEnabled(context)) {
            cancelHabitDailyReminder(context)
            return
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val (hour, minute) = getHabitReminderTime(context)
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (forceNextDay || timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        val intent = Intent(context, TodoAlarmReceiver::class.java).apply {
            putExtra("reminder_type", "habit_daily")
        }
        val pending = PendingIntent.getBroadcast(
            context,
            HABIT_ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleExactOrFallback(context, alarmManager, cal.timeInMillis, pending)
        Log.d(TAG, "Scheduled daily habit reminder at $hour:%02d -> ${cal.time}".format(minute))
    }

    fun cancelHabitDailyReminder(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pending = PendingIntent.getBroadcast(
            context,
            HABIT_ALARM_REQUEST_CODE,
            Intent(context, TodoAlarmReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        try { alarmManager.cancel(pending) } catch (_: Exception) {}
    }
}
