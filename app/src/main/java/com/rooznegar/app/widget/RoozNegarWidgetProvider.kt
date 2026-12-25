package com.rooznegar.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.widget.RemoteViews
import com.rooznegar.app.MainActivity
import com.rooznegar.app.R
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.data.TaskRepository

class RoozNegarWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (widgetId in appWidgetIds) updateWidget(context, appWidgetManager, widgetId)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = TripleCalendar.todayJalali()
        val currentWeekOffset = prefs.getInt(KEY_WEEK_OFFSET, 0)

        when (intent.action) {
            ACTION_TOGGLE_TASK -> {
                val taskId = intent.getStringExtra(EXTRA_TASK_ID) ?: return
                val dateKey = intent.getStringExtra(EXTRA_DATE_KEY) ?: today.toKey()
                val repo = TaskRepository(context)
                repo.toggleTaskDone(taskId, dateKey)
            }
            ACTION_SELECT_DAY -> {
                val dateKey = intent.getStringExtra(EXTRA_DATE_KEY) ?: return
                prefs.edit().putString(KEY_SELECTED_DATE, dateKey).apply()
                refreshAll(context)
            }
            ACTION_PREV_WEEK -> {
                prefs.edit().putInt(KEY_WEEK_OFFSET, currentWeekOffset - 1).apply()
                refreshAll(context)
            }
            ACTION_NEXT_WEEK -> {
                prefs.edit().putInt(KEY_WEEK_OFFSET, currentWeekOffset + 1).apply()
                refreshAll(context)
            }
            ACTION_GO_TODAY -> {
                prefs.edit()
                    .putString(KEY_SELECTED_DATE, today.toKey())
                    .putInt(KEY_WEEK_OFFSET, 0)
                    .apply()
                refreshAll(context)
            }
        }
    }

    companion object {
        const val PREFS_NAME = "rooznegar_widget_prefs"
        const val KEY_SELECTED_DATE = "selected_date"
        const val KEY_WEEK_OFFSET = "week_offset"

        const val ACTION_TOGGLE_TASK = "com.rooznegar.app.WIDGET_TOGGLE_TASK"
        const val ACTION_SELECT_DAY = "com.rooznegar.app.WIDGET_SELECT_DAY"
        const val ACTION_PREV_WEEK = "com.rooznegar.app.WIDGET_PREV_WEEK"
        const val ACTION_NEXT_WEEK = "com.rooznegar.app.WIDGET_NEXT_WEEK"
        const val ACTION_GO_TODAY = "com.rooznegar.app.WIDGET_GO_TODAY"
        const val EXTRA_TASK_ID = "extra_task_id"
        const val EXTRA_DATE_KEY = "extra_date_key"
        const val EXTRA_OPEN_ADD_DATE = "extra_open_add_date"

        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, RoozNegarWidgetProvider::class.java))
            for (id in ids) updateWidget(context, mgr, id)
            RoozNegarCompactWidgetProvider.refreshAll(context)
            RoozNegarPrayerWidgetProvider.refreshAll(context)
            RoozNegarAllInOneWidgetProvider.refreshAll(context)
        }

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val today = TripleCalendar.todayJalali()
            val selectedKey = prefs.getString(KEY_SELECTED_DATE, today.toKey()) ?: today.toKey()
            val selectedDate = CalendarDate.fromKey(selectedKey) ?: today
            val weekOffset = prefs.getInt(KEY_WEEK_OFFSET, 0)

            val views = RemoteViews(context.packageName, R.layout.widget_rooznegar)
            val triple = TripleCalendar.getTripleInfo(selectedDate)
            views.setTextViewText(
                R.id.widget_date_title,
                "${TripleCalendar.weekDaysFull[triple.dayOfWeekIndex]}، ${TripleCalendar.formatJalaliFull(selectedDate)}"
            )

            val addIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_ADD_DATE, selectedDate.toKey())
            }
            views.setOnClickPendingIntent(
                R.id.widget_add_btn,
                PendingIntent.getActivity(context, 1001, addIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            )

            views.setOnClickPendingIntent(
                R.id.widget_go_today_btn,
                PendingIntent.getBroadcast(context, 2003, Intent(context, RoozNegarWidgetProvider::class.java).apply { action = ACTION_GO_TODAY }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            )

            views.setOnClickPendingIntent(
                R.id.widget_prev_week,
                PendingIntent.getBroadcast(context, 2001, Intent(context, RoozNegarWidgetProvider::class.java).apply { action = ACTION_PREV_WEEK }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            )
            views.setOnClickPendingIntent(
                R.id.widget_next_week,
                PendingIntent.getBroadcast(context, 2002, Intent(context, RoozNegarWidgetProvider::class.java).apply { action = ACTION_NEXT_WEEK }, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            )

            val todayJdn = TripleCalendar.jalaliToJdn(today.year, today.month, today.day)
            val todayDow = TripleCalendar.getTripleInfo(today).dayOfWeekIndex
            val startOfWeekJdn = todayJdn - todayDow + (weekOffset * 7)
            val dayIds = listOf(
                R.id.widget_day_0, R.id.widget_day_1, R.id.widget_day_2, R.id.widget_day_3,
                R.id.widget_day_4, R.id.widget_day_5, R.id.widget_day_6
            )

            for (i in 0..6) {
                val d = TripleCalendar.jdnToJalali(startOfWeekJdn + i)
                val dKey = d.toKey()
                val label = "${TripleCalendar.weekDaysShort[i]}\n${TripleCalendar.toPersianDigits(d.day)}"
                views.setTextViewText(dayIds[i], label)
                if (dKey == selectedDate.toKey()) {
                    views.setInt(dayIds[i], "setBackgroundResource", R.drawable.widget_day_selected)
                    views.setTextColor(dayIds[i], Color.WHITE)
                } else {
                    views.setInt(dayIds[i], "setBackgroundResource", 0)
                    views.setTextColor(dayIds[i], Color.parseColor("#334155"))
                }
                val selIntent = Intent(context, RoozNegarWidgetProvider::class.java).apply {
                    action = ACTION_SELECT_DAY
                    putExtra(EXTRA_DATE_KEY, dKey)
                }
                views.setOnClickPendingIntent(dayIds[i], PendingIntent.getBroadcast(context, 3000 + i, selIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            }

            val svcIntent = Intent(context, RoozNegarWidgetService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                putExtra(EXTRA_DATE_KEY, selectedDate.toKey())
                data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
            }
            views.setRemoteAdapter(R.id.widget_task_list, svcIntent)
            views.setEmptyView(R.id.widget_task_list, R.id.widget_empty_view)

            val toggleTemplate = Intent(context, RoozNegarWidgetProvider::class.java).apply { action = ACTION_TOGGLE_TASK }
            views.setPendingIntentTemplate(
                R.id.widget_task_list,
                PendingIntent.getBroadcast(context, 4000, toggleTemplate, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE)
            )

            val wCfg = WidgetConfigStore.applyCommon(
                context = context,
                views = views,
                widgetId = widgetId,
                rootId = R.id.widget_root,
                settingsBtnId = R.id.widget_settings_btn,
                accentTextIds = listOf(R.id.widget_go_today_btn),
                primaryTextIds = listOf(R.id.widget_date_title)
            )
            for (i in 0..6) {
                val d = TripleCalendar.jdnToJalali(startOfWeekJdn + i)
                if (d.toKey() != selectedDate.toKey()) {
                    views.setTextColor(dayIds[i], wCfg.textColor())
                }
            }
            manager.updateAppWidget(widgetId, views)
            manager.notifyAppWidgetViewDataChanged(widgetId, R.id.widget_task_list)
        }
    }
}
