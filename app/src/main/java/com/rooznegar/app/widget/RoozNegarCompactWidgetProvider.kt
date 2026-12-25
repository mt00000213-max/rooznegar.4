package com.rooznegar.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.rooznegar.app.MainActivity
import com.rooznegar.app.R
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.data.TaskRepository
import com.rooznegar.app.model.TaskStatus

class RoozNegarCompactWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) updateWidget(context, appWidgetManager, id)
    }

    companion object {
        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, RoozNegarCompactWidgetProvider::class.java))
            for (id in ids) updateWidget(context, mgr, id)
        }

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val repo = TaskRepository(context)
            val today = TripleCalendar.todayJalali()
            val todayKey = today.toKey()
            val triple = TripleCalendar.getTripleInfo(today)
            val due = repo.tasks.value.filter { it.isDueOn(today) }
            val done = due.count { it.statusOn(todayKey) == TaskStatus.DONE }
            val pct = if (due.isEmpty()) 0 else (done * 100) / due.size

            val views = RemoteViews(context.packageName, R.layout.widget_compact)
            views.setTextViewText(
                R.id.compact_date,
                "${TripleCalendar.weekDaysFull[triple.dayOfWeekIndex]}، ${TripleCalendar.formatJalaliShort(today)}"
            )
            views.setTextViewText(R.id.compact_percent, "${TripleCalendar.toPersianDigits(pct)}٪")
            views.setTextViewText(
                R.id.compact_summary,
                "${TripleCalendar.toPersianDigits(done)} از ${TripleCalendar.toPersianDigits(due.size)} کار انجام شده"
            )
            views.setProgressBar(R.id.compact_progress, 100, pct, false)
            WidgetConfigStore.applyCommon(
                context = context,
                views = views,
                widgetId = widgetId,
                rootId = R.id.compact_root,
                settingsBtnId = R.id.compact_settings_btn,
                accentTextIds = listOf(R.id.compact_go_today, R.id.compact_percent),
                primaryTextIds = listOf(R.id.compact_date, R.id.compact_summary),
                subtitleIds = listOf(R.id.compact_summary)
            )

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(context, 5101, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.compact_root, pi)
            views.setOnClickPendingIntent(R.id.compact_go_today, pi)

            manager.updateAppWidget(widgetId, views)
        }
    }
}
