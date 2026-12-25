package com.rooznegar.app.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rooznegar.app.MainActivity
import com.rooznegar.app.R
import com.rooznegar.app.calendar.CalendarDate
import com.rooznegar.app.calendar.PrayerTimesCalculator
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.model.AppSettings
import com.rooznegar.app.model.MoralModuleSettings
import com.rooznegar.app.model.RepeatType
import com.rooznegar.app.model.TaskItem
import java.util.Calendar

object NotificationScheduler {
    const val CHANNEL_TASKS = "rooznegar_tasks"
    const val CHANNEL_MOTIVATIONAL = "rooznegar_motivational"
    const val CHANNEL_SPIRITUAL = "rooznegar_spiritual"
    const val CHANNEL_MORAL = "rooznegar_moral"
    const val CHANNEL_PRAYER = "rooznegar_prayer"
    const val CHANNEL_DAILY_REVIEW = "rooznegar_daily_review"
    const val CHANNEL_TEST = "rooznegar_test_high"

    const val EXTRA_TYPE = "extra_type"
    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_TASK_TITLE = "extra_task_title"
    const val EXTRA_SLOT_INDEX = "extra_slot_index"
    const val TYPE_TASK = "type_task"
    const val TYPE_MOTIVATIONAL = "type_motivational"
    const val TYPE_SPIRITUAL = "type_spiritual"
    const val TYPE_MUSHARATAH = "type_musharatah"
    const val TYPE_MURAQABAH = "type_muraqabah"
    const val TYPE_MUHASABAH = "type_muhasabah"
    const val TYPE_PRAYER_TIME = "type_prayer_time"
    const val TYPE_DAILY_REVIEW = "type_daily_review"
    const val TYPE_MIDNIGHT_REFRESH = "type_midnight_refresh"
    const val TYPE_COVENANT_REMINDER = "type_covenant_reminder"
    const val TYPE_SLEEP = "type_sleep"
    const val EXTRA_OPEN_SLEEP = "extra_open_sleep"

    private const val MOTIVATIONAL_BASE_REQ_CODE = 900000
    private const val SPIRITUAL_BASE_REQ_CODE = 910000
    private const val MUSHARATAH_REQ_CODE = 920001
    private const val MUHASABAH_REQ_CODE = 920002
    private const val MURAQABAH_BASE_REQ_CODE = 920100
    private const val PRAYER_BASE_REQ_CODE = 930000
    private const val DAILY_REVIEW_REQ_CODE = 930010
    private const val MIDNIGHT_REFRESH_REQ_CODE = 930020
    private const val COVENANT_REMINDER_BASE_REQ_CODE = 940000

    fun defaultSpiritualTimes(count: Int): List<Pair<Int, Int>> = when (count.coerceIn(1, 5)) {
        1 -> listOf(10 to 0)
        2 -> listOf(9 to 0, 19 to 0)
        3 -> listOf(9 to 0, 14 to 30, 20 to 30)
        4 -> listOf(8 to 30, 13 to 0, 17 to 30, 21 to 30)
        else -> listOf(8 to 0, 11 to 30, 15 to 0, 18 to 30, 22 to 0)
    }

    fun parseTime(hhmm: String): Pair<Int, Int>? {
        val parts = hhmm.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull()?.takeIf { it in 0..23 } ?: return null
        val m = parts[1].toIntOrNull()?.takeIf { it in 0..59 } ?: return null
        return h to m
    }

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_TASKS, "یادآور وظایف", NotificationManager.IMPORTANCE_HIGH)
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_MOTIVATIONAL, "جملات انگیزشی روزانه", NotificationManager.IMPORTANCE_DEFAULT)
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_SPIRITUAL, "بسته جملات معنوی", NotificationManager.IMPORTANCE_DEFAULT)
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_MORAL, "مشارطه، مراقبه و محاسبه", NotificationManager.IMPORTANCE_HIGH)
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_PRAYER, "اوقات شرعی و اذان", NotificationManager.IMPORTANCE_HIGH)
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_DAILY_REVIEW, "بررسی شبانه روز", NotificationManager.IMPORTANCE_DEFAULT)
            )
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL_TEST, "اعلان امتحانی", NotificationManager.IMPORTANCE_HIGH).apply {
                    enableVibration(true)
                }
            )
        }
    }

    fun sendTestNotification(context: Context): Boolean {
        ensureChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }

        val body = "این یک اعلان امتحانی است تا مطمئن شوید یادآورهای روزنگار به‌درستی روی گوشی شما نمایش داده می‌شوند."
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context, 9992, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_TEST)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("اعلان امتحانی روزنگار")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .build()

        NotificationManagerCompat.from(context).notify((System.currentTimeMillis() % 100000).toInt(), notification)
        return true
    }

    fun rescheduleAll(
        context: Context,
        tasks: List<TaskItem>,
        settings: AppSettings,
        moralSettings: MoralModuleSettings = MoralModuleSettings()
    ) {
        ensureChannels(context)
        if (settings.taskNotificationsEnabled) {
            tasks.forEach { task ->
                if (task.reminderEnabled) scheduleNextTaskAlarm(context, task) else cancelTaskAlarm(context, task.id)
            }
        } else {
            tasks.forEach { cancelTaskAlarm(context, it.id) }
        }

        for (i in 0 until 20) {
            cancelAlarmByCode(context, MOTIVATIONAL_BASE_REQ_CODE + i)
        }
        if (settings.motivationalEnabled) {
            val times = settings.motivationalTimes.ifEmpty {
                listOf("%02d:%02d".format(settings.motivationalHour, settings.motivationalMinute))
            }.take(20)
            times.forEachIndexed { idx, tStr ->
                val (h, m) = parseTime(tStr) ?: (8 to 0)
                scheduleDailyAlarm(context, MOTIVATIONAL_BASE_REQ_CODE + idx, TYPE_MOTIVATIONAL, h, m, idx)
            }
        }

        for (i in 0 until 5) {
            cancelAlarmByCode(context, SPIRITUAL_BASE_REQ_CODE + i)
        }
        if (settings.spiritualPackEnabled) {
            val count = settings.spiritualDailyCount.coerceIn(1, 5)
            val defaults = defaultSpiritualTimes(count)
            for (i in 0 until count) {
                val custom = settings.spiritualTimes.getOrNull(i)?.let { parseTime(it) }
                val (h, m) = custom ?: defaults[i]
                scheduleDailyAlarm(context, SPIRITUAL_BASE_REQ_CODE + i, TYPE_SPIRITUAL, h, m, i)
            }
        }

        cancelAlarmByCode(context, MUSHARATAH_REQ_CODE)
        if (moralSettings.musharatahNotifEnabled) {
            scheduleDailyAlarm(
                context, MUSHARATAH_REQ_CODE, TYPE_MUSHARATAH,
                moralSettings.musharatahHour, moralSettings.musharatahMinute, 0
            )
        }

        cancelAlarmByCode(context, MUHASABAH_REQ_CODE)
        if (moralSettings.muhasabahNotifEnabled) {
            scheduleDailyAlarm(
                context, MUHASABAH_REQ_CODE, TYPE_MUHASABAH,
                moralSettings.muhasabahHour, moralSettings.muhasabahMinute, 0
            )
        }

        for (i in 0 until 10) {
            cancelAlarmByCode(context, MURAQABAH_BASE_REQ_CODE + i)
        }
        if (moralSettings.muraqabahMiddayEnabled) {
            moralSettings.muraqabahMiddayTimes.take(10).forEachIndexed { idx, tStr ->
                val (h, m) = parseTime(tStr) ?: (13 to 0)
                scheduleDailyAlarm(context, MURAQABAH_BASE_REQ_CODE + idx, TYPE_MURAQABAH, h, m, idx)
            }
        }

        // اعلان‌های اختصاصی سنجاق‌شده به عهد در مراقبه
        for (i in 0 until 30) {
            cancelAlarmByCode(context, COVENANT_REMINDER_BASE_REQ_CODE + i)
        }
        moralSettings.covenantReminders.take(30).forEachIndexed { idx, rem ->
            if (rem.enabled) {
                scheduleDailyAlarm(context, COVENANT_REMINDER_BASE_REQ_CODE + idx, TYPE_COVENANT_REMINDER, rem.hour, rem.minute, idx)
            }
        }

        // اوقات شرعی انتخابی (صبح، طلوع، ظهر، غروب، مغرب، نیمه‌شب)
        for (i in 0 until 6) {
            cancelAlarmByCode(context, PRAYER_BASE_REQ_CODE + i)
        }
        if (settings.prayerNotifEnabled && settings.prayerNotifSlots.isNotEmpty()) {
            val today = TripleCalendar.todayJalali()
            val city = PrayerTimesCalculator.cityById(settings.prayerCityId)
            val pt = PrayerTimesCalculator.calculate(today, city)
            val offset = settings.prayerNotifOffsetMinutes.coerceIn(0, 60)
            val allSlots = listOf(
                "FAJR" to pt.fajrMinutes,
                "SUNRISE" to pt.sunriseMinutes,
                "DHUHR" to pt.dhuhrMinutes,
                "SUNSET" to pt.sunsetMinutes,
                "MAGHRIB" to pt.maghribMinutes,
                "MIDNIGHT" to pt.midnightMinutes
            )
            allSlots.forEachIndexed { idx, (key, rawMin) ->
                if (key in settings.prayerNotifSlots) {
                    val adjusted = ((rawMin - offset) % 1440 + 1440) % 1440
                    scheduleDailyAlarm(context, PRAYER_BASE_REQ_CODE + idx, TYPE_PRAYER_TIME, adjusted / 60, adjusted % 60, idx)
                }
            }
        }

        // یادآور اختیاری شبانه بررسی روز
        cancelAlarmByCode(context, DAILY_REVIEW_REQ_CODE)
        if (settings.dailyReviewNotifEnabled) {
            scheduleDailyAlarm(
                context, DAILY_REVIEW_REQ_CODE, TYPE_DAILY_REVIEW,
                settings.dailyReviewNotifHour, settings.dailyReviewNotifMinute, 0
            )
        }

        // به‌روزرسانی خودکار ویجت‌ها در ساعت ۱۲ شب
        cancelAlarmByCode(context, MIDNIGHT_REFRESH_REQ_CODE)
        scheduleDailyAlarm(context, MIDNIGHT_REFRESH_REQ_CODE, TYPE_MIDNIGHT_REFRESH, 0, 1, 0)
    }

    fun scheduleNextTaskAlarm(context: Context, task: TaskItem) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val triggerMillis = computeNextTriggerMillis(task) ?: return
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, TYPE_TASK)
            putExtra(EXTRA_TASK_ID, task.id)
            putExtra(EXTRA_TASK_TITLE, task.title)
        }
        val pi = PendingIntent.getBroadcast(
            context, task.id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setSafeAlarm(alarmManager, triggerMillis, pi)
    }

    fun cancelTaskAlarm(context: Context, taskId: String) {
        cancelAlarmByCode(context, taskId.hashCode())
    }

    fun scheduleDailyAlarm(context: Context, reqCode: Int, type: String, hour: Int, minute: Int, slotIndex: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
        }
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
            putExtra(EXTRA_SLOT_INDEX, slotIndex)
        }
        val pi = PendingIntent.getBroadcast(
            context, reqCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setSafeAlarm(alarmManager, cal.timeInMillis, pi)
    }

    private fun cancelAlarmByCode(context: Context, reqCode: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            context, reqCode, Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pi)
    }

    private fun setSafeAlarm(alarmManager: AlarmManager, triggerAtMillis: Long, pi: PendingIntent) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (alarmManager.canScheduleExactAlarms()) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                } else {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
                }
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
        }
    }

    private fun computeNextTriggerMillis(task: TaskItem): Long? {
        val now = Calendar.getInstance()
        val today = TripleCalendar.todayJalali()
        var jdn = TripleCalendar.jalaliToJdn(today.year, today.month, today.day)
        val start = CalendarDate.fromKey(task.startDateKey) ?: return null
        val startJdn = TripleCalendar.jalaliToJdn(start.year, start.month, start.day)
        if (jdn < startJdn) jdn = startJdn

        for (offset in 0..60) {
            val candidateDate = TripleCalendar.jdnToJalali(jdn + offset)
            if (task.isDueOn(candidateDate)) {
                val greg = TripleCalendar.jdnToGregorian(jdn + offset)
                val cal = Calendar.getInstance().apply {
                    set(greg.year, greg.month - 1, greg.day, task.reminderHour, task.reminderMinute, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (cal.timeInMillis > now.timeInMillis) return cal.timeInMillis
                if (task.repeatType == RepeatType.NONE) return null
            }
        }
        return null
    }
}
