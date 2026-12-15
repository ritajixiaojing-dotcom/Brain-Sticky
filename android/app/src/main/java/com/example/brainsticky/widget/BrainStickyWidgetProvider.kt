package com.example.brainsticky.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.example.brainsticky.MainActivity
import com.example.brainsticky.R
import com.example.brainsticky.data.DataStore

class BrainStickyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        try {
            val dataStore = DataStore.getInstance(context)
            dataStore.refreshHabitCycleStates()
            for (appWidgetId in appWidgetIds) {
                updateWidget(context, appWidgetManager, appWidgetId, dataStore)
            }
        } catch (_: Throwable) {
            // Never crash the system widget host on malformed legacy data
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        try {
            when (intent.action) {
                ACTION_COMPLETE_TODO -> {
                    val todoId = intent.getStringExtra(EXTRA_ITEM_ID) ?: return
                    val dataStore = DataStore.getInstance(context)
                    val todo = dataStore.todos.find { it.id == todoId }
                    if (todo != null && !todo.isCompleted) {
                        dataStore.toggleTodo(todoId)
                    }
                    updateAllWidgets(context, dataStore)
                }
                ACTION_CHECKIN_HABIT -> {
                    val moduleId = intent.getStringExtra(EXTRA_MODULE_ID) ?: return
                    val entryId = intent.getStringExtra(EXTRA_ITEM_ID) ?: return
                    val dataStore = DataStore.getInstance(context)
                    dataStore.incrementHabitEntry(moduleId, entryId)
                    updateAllWidgets(context, dataStore)
                }
            }
        } catch (_: Throwable) {
            // Guard receiver against unexpected OEM broadcast payloads
        }
    }

    companion object {
        const val ACTION_COMPLETE_TODO = "com.ritastudio.brainsticky.ACTION_WIDGET_COMPLETE_TODO"
        const val ACTION_CHECKIN_HABIT = "com.ritastudio.brainsticky.ACTION_WIDGET_CHECKIN_HABIT"
        const val EXTRA_ITEM_ID = "extra_item_id"
        const val EXTRA_MODULE_ID = "extra_module_id"

        fun updateAllWidgets(context: Context, store: DataStore? = null) {
            try {
                val manager = AppWidgetManager.getInstance(context) ?: return
                val component = ComponentName(context, BrainStickyWidgetProvider::class.java)
                val ids = manager.getAppWidgetIds(component) ?: return
                if (ids.isEmpty()) return
                val dataStore = store ?: DataStore.getInstance(context)
                for (id in ids) {
                    updateWidget(context, manager, id, dataStore)
                }
            } catch (_: Throwable) {
                // Safe no-op in JVM unit tests without Android AppWidgetManager
            }
        }

        private fun launchIntent(context: Context, route: String?, requestCode: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                if (route != null) putExtra("route", route)
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        private fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            dataStore: DataStore
        ) {
            val lang = dataStore.language
            val views = RemoteViews(context.packageName, R.layout.widget_brain_sticky)

            views.setTextViewText(R.id.widget_title, lang.pick("脑雾收集站", "腦霧收集站", "Brain Sticky", "Brain Sticky", "Brain Sticky", "Brain Sticky", "Brain Sticky", "Brain Sticky"))
            val totalClouds = dataStore.totalCloudsCount()
            views.setTextViewText(R.id.widget_clouds_badge, "☁️ $totalClouds")

            views.setOnClickPendingIntent(R.id.widget_header, launchIntent(context, null, 7001))
            views.setOnClickPendingIntent(R.id.widget_quick_add, launchIntent(context, "todo", 7002))
            views.setOnClickPendingIntent(R.id.widget_todo_col, launchIntent(context, "todo", 7003))
            views.setOnClickPendingIntent(R.id.widget_habit_col, launchIntent(context, "habits", 7004))

            val pendingTodos = dataStore.pendingTodos
            views.setTextViewText(R.id.widget_todo_header, lang.pick("待办", "待辦", "Todo", "タスク", "할 일", "Tareas", "Tâches", "Aufgaben") + " (${pendingTodos.size})")

            val todoRowIds = listOf(R.id.widget_todo_row_1, R.id.widget_todo_row_2)
            val todoTextIds = listOf(R.id.widget_todo_text_1, R.id.widget_todo_text_2)
            val todoCheckIds = listOf(R.id.widget_todo_check_1, R.id.widget_todo_check_2)

            if (pendingTodos.isEmpty()) {
                todoRowIds.forEach { views.setViewVisibility(it, View.GONE) }
                views.setViewVisibility(R.id.widget_todo_empty, View.VISIBLE)
                views.setTextViewText(R.id.widget_todo_empty, lang.pick("暂无待办", "暫無待辦", "No Todos ✨", "タスクなし ✨", "할 일 없음 ✨", "Sin tareas ✨", "Aucune tâche ✨", "Keine Aufgaben ✨"))
            } else {
                views.setViewVisibility(R.id.widget_todo_empty, View.GONE)
                for (i in 0 until 2) {
                    val item = pendingTodos.getOrNull(i)
                    if (item == null) {
                        views.setViewVisibility(todoRowIds[i], View.GONE)
                    } else {
                        views.setViewVisibility(todoRowIds[i], View.VISIBLE)
                        val minHint = item.reminderMinutes?.let { " · ${it}m" } ?: ""
                        views.setTextViewText(todoTextIds[i], item.title + minHint)
                        val completeIntent = Intent(context, BrainStickyWidgetProvider::class.java).apply {
                            action = ACTION_COMPLETE_TODO
                            putExtra(EXTRA_ITEM_ID, item.id)
                        }
                        val completePending = PendingIntent.getBroadcast(
                            context,
                            ("wtodo_${appWidgetId}_$i").hashCode(),
                            completeIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        views.setOnClickPendingIntent(todoCheckIds[i], completePending)
                    }
                }
            }

            val habitMod = dataStore.customModules.firstOrNull()
            val pendingHabits = habitMod?.entries?.filter { !it.isCheckedInActive() } ?: emptyList()
            views.setTextViewText(R.id.widget_habit_header, lang.pick("打卡", "打卡", "Check-in", "習慣", "습관", "Hábitos", "Habitudes", "Gewohnheiten") + " (${pendingHabits.size})")

            val habitRowIds = listOf(R.id.widget_habit_row_1, R.id.widget_habit_row_2)
            val habitTextIds = listOf(R.id.widget_habit_text_1, R.id.widget_habit_text_2)
            val habitBtnIds = listOf(R.id.widget_habit_btn_1, R.id.widget_habit_btn_2)

            if (pendingHabits.isEmpty() || habitMod == null) {
                habitRowIds.forEach { views.setViewVisibility(it, View.GONE) }
                views.setViewVisibility(R.id.widget_habit_empty, View.VISIBLE)
                views.setTextViewText(R.id.widget_habit_empty, lang.pick("全部已打卡", "全部已打卡", "All done ✨", "完了 ✨", "모두 완료 ✨", "Todo listo ✨", "Tout fait ✨", "Alles fertig ✨"))
            } else {
                views.setViewVisibility(R.id.widget_habit_empty, View.GONE)
                for (i in 0 until 2) {
                    val entry = pendingHabits.getOrNull(i)
                    if (entry == null) {
                        views.setViewVisibility(habitRowIds[i], View.GONE)
                    } else {
                        views.setViewVisibility(habitRowIds[i], View.VISIBLE)
                        views.setTextViewText(habitTextIds[i], "${entry.icon} ${entry.title}")
                        val checkinIntent = Intent(context, BrainStickyWidgetProvider::class.java).apply {
                            action = ACTION_CHECKIN_HABIT
                            putExtra(EXTRA_MODULE_ID, habitMod.id)
                            putExtra(EXTRA_ITEM_ID, entry.id)
                        }
                        val checkinPending = PendingIntent.getBroadcast(
                            context,
                            ("whabit_${appWidgetId}_$i").hashCode(),
                            checkinIntent,
                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                        )
                        views.setOnClickPendingIntent(habitBtnIds[i], checkinPending)
                    }
                }
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
