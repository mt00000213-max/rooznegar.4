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
import com.rooznegar.app.calendar.PrayerTimesCalculator
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.data.TaskRepository

class RoozNegarPrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) updateWidget(context, appWidgetManager, id)
    }

    companion object {
        fun refreshAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, RoozNegarPrayerWidgetProvider::class.java))
            for (id in ids) updateWidget(context, mgr, id)
        }

        fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val repo = TaskRepository(context)
            val today = TripleCalendar.todayJalali()
            val city = PrayerTimesCalculator.cityById(repo.settings.value.prayerCityId)
            val pt = PrayerTimesCalculator.calculate(today, city)

            val views = RemoteViews(context.packageName, R.layout.widget_prayer)
            views.setTextViewText(R.id.prayer_widget_city, "اوقات شرعی ${city.nameFa} • ${TripleCalendar.formatJalaliShort(today)}")
            views.setTextViewText(R.id.pw_fajr, "صبح\n${pt.formatFajr()}")
            views.setTextViewText(R.id.pw_dhuhr, "ظهر\n${pt.formatDhuhr()}")
            views.setTextViewText(R.id.pw_sunset, "غروب\n${pt.formatSunset()}")
            views.setTextViewText(R.id.pw_maghrib, "مغرب\n${pt.formatMaghrib()}")
            views.setTextViewText(R.id.pw_midnight, "نیمه‌شب\n${pt.formatMidnight()}")
            WidgetConfigStore.applyCommon(
                context = context,
                views = views,
                widgetId = widgetId,
                rootId = R.id.prayer_widget_root,
                settingsBtnId = R.id.prayer_settings_btn,
                accentTextIds = listOf(R.id.prayer_go_today, R.id.pw_fajr),
                primaryTextIds = listOf(R.id.prayer_widget_city, R.id.pw_dhuhr, R.id.pw_sunset, R.id.pw_maghrib, R.id.pw_midnight)
            )

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(context, 5201, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.prayer_widget_root, pi)
            views.setOnClickPendingIntent(R.id.prayer_go_today, pi)

            manager.updateAppWidget(widgetId, views)
        }
    }
}
