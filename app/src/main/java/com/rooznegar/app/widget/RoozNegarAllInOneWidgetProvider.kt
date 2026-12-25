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
import com.rooznegar.app.calendar.PrayerTimesCalculator
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.data.TaskRepository

class RoozNegarAllInOneWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TOGGLE_TASK -> {
                val taskId = intent.getStringExtra(EXTRA_TASK_ID) ?: return
                val dateKey = intent.getStringExtra(EXTRA_DATE_KEY) ?: TripleCalendar.todayJalali().toKey()
                TaskRepository(context).toggleTaskDone(taskId, dateKey)
                refreshAll(context)
            }
            ACTION_SELECT_DAY -> {
                val offset = intent.getIntExtra(EXTRA_DAY_OFFSET, 0)
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putInt(KEY_DAY_OFFSET, offset)
                    .apply()
                refreshAll(context)
            }
            ACTION_RESET_TODAY -> {
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                    .putInt(KEY_DAY_OFFSET, 0)
                    .apply()
                refreshAll(context)
            }
        }
    }

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) updateWidget(context, appWidgetManager, id)
    }

    companion object {
        private const val PREFS = "rooznegar_aio_widget_prefs"
        private const val KEY_DAY_OFFSET = "day_offset"
        private const val ACTION_TOGGLE_TASK = "com.rooznegar.app.AIO_WIDGET_TOGGLE_TASK"
        private const val ACTION_SELECT_DAY = "com.rooznegar.app.AIO_WIDGET_SELECT_DAY"
        private const val ACTION_RESET_TODAY = "com.rooznegar.app.AIO_WIDGET_RESET_TODAY"
        private const val EXTRA_TASK_ID = "task_id"
        private const val EXTRA_DATE_KEY = "date_key"
        private const val EXTRA_DAY_OFFSET = "day_offset"

        private val dayIds = intArrayOf(
            R.id.aio_d0, R.id.aio_d1, R.id.aio_d2, R.id.aio_d3, R.id.aio_d4, R.id.aio_d5, R.id.aio_d6
        )

        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, RoozNegarAllInOneWidgetProvider::class.java))
            for (id in ids) updateWidget(context, mgr, id)
            mgr.notifyAppWidgetViewDataChanged(ids, R.id.aio_task_list)
        }

        private fun updateWidget(context: Context, mgr: AppWidgetManager, appWidgetId: Int) {
            val rv = RemoteViews(context.packageName, R.layout.widget_all_in_one)
            val repo = TaskRepository(context)
            val today = TripleCalendar.todayJalali()
            val offset = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_DAY_OFFSET, 0).coerceIn(-3, 3)
            val selectedDate = TripleCalendar.addDays(today, offset)

            val monthName = TripleCalendar.jalaliMonths[selectedDate.month - 1]
            rv.setTextViewText(
                R.id.aio_month_title,
                "${TripleCalendar.toPersianDigits(selectedDate.day)} $monthName"
            )

            // Open app on title click
            val openAppIntent = Intent(context, MainActivity::class.java)
            val openPi = PendingIntent.getActivity(context, 7101, openAppIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            rv.setOnClickPendingIntent(R.id.aio_month_title, openPi)

            // Today reset button
            val resetIntent = Intent(context, RoozNegarAllInOneWidgetProvider::class.java).apply { action = ACTION_RESET_TODAY }
            val resetPi = PendingIntent.getBroadcast(context, 7102, resetIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            rv.setOnClickPendingIntent(R.id.aio_today_btn, resetPi)

            // 7-day strip centered around today (-3 .. +3)
            for (i in 0..6) {
                val dOff = i - 3
                val d = TripleCalendar.addDays(today, dOff)
                val dow = TripleCalendar.getTripleInfo(d, repo.settings.value.hijriOffsetDays).dayOfWeekIndex
                val shortName = TripleCalendar.weekDaysShort[dow].take(1)
                val selected = dOff == offset
                rv.setTextViewText(dayIds[i], "$shortName ${TripleCalendar.toPersianDigits(d.day)}")
                if (selected) {
                    rv.setInt(dayIds[i], "setBackgroundResource", R.drawable.widget_day_selected)
                    rv.setTextColor(dayIds[i], Color.WHITE)
                } else {
                    rv.setInt(dayIds[i], "setBackgroundResource", 0)
                    rv.setTextColor(dayIds[i], if (dOff == 0) Color.parseColor("#9C5A3C") else Color.parseColor("#4A4038"))
                }
                val selIntent = Intent(context, RoozNegarAllInOneWidgetProvider::class.java).apply {
                    action = ACTION_SELECT_DAY
                    putExtra(EXTRA_DAY_OFFSET, dOff)
                }
                val selPi = PendingIntent.getBroadcast(context, 7200 + i, selIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                rv.setOnClickPendingIntent(dayIds[i], selPi)
            }

            // Ultra-slim 6-slot prayer line INCLUDING غروب
            val city = PrayerTimesCalculator.cityById(repo.settings.value.prayerCityId)
            val pt = PrayerTimesCalculator.calculate(selectedDate, city)
            val prayerLine = listOf(
                "صبح ${TripleCalendar.toPersianDigits(pt.formatFajr())}",
                "طلوع ${TripleCalendar.toPersianDigits(pt.formatSunrise())}",
                "ظهر ${TripleCalendar.toPersianDigits(pt.formatDhuhr())}",
                "غروب ${TripleCalendar.toPersianDigits(pt.formatSunset())}",
                "مغرب ${TripleCalendar.toPersianDigits(pt.formatMaghrib())}",
                "نیمه‌شب ${TripleCalendar.toPersianDigits(pt.formatMidnight())}"
            ).joinToString("  •  ")
            rv.setTextViewText(R.id.aio_prayer_line, prayerLine)

            // Checkable tasks list via existing RoozNegarWidgetService
            val svcIntent = Intent(context, RoozNegarAllInOneWidgetService::class.java).apply {
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
                putExtra(EXTRA_DATE_KEY, selectedDate.toKey())
                data = Uri.parse(toUri(Intent.URI_INTENT_SCHEME))
            }
            rv.setRemoteAdapter(R.id.aio_task_list, svcIntent)
            rv.setEmptyView(R.id.aio_task_list, R.id.aio_empty_view)

            val toggleTemplate = Intent(context, RoozNegarAllInOneWidgetProvider::class.java).apply {
                action = ACTION_TOGGLE_TASK
                putExtra(EXTRA_DATE_KEY, selectedDate.toKey())
            }
            val togglePi = PendingIntent.getBroadcast(
                context, 7300 + appWidgetId, toggleTemplate,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            )
            rv.setPendingIntentTemplate(R.id.aio_task_list, togglePi)

            val wCfg = WidgetConfigStore.applyCommon(
                context = context,
                views = rv,
                widgetId = appWidgetId,
                rootId = R.id.aio_root,
                settingsBtnId = R.id.aio_settings_btn,
                primaryTextIds = listOf(R.id.aio_month_title, R.id.aio_prayer_line),
                subtitleIds = listOf(R.id.aio_prayer_line)
            )
            for (i in 0..6) {
                val dOff = i - 3
                if (dOff != offset) {
                    rv.setTextColor(dayIds[i], if (dOff == 0) wCfg.accentColor() else wCfg.textColor())
                }
            }
            mgr.updateAppWidget(appWidgetId, rv)
        }
    }
}
