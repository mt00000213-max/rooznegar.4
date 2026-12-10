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
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.data.TaskRepository
import com.rooznegar.app.model.AppSettings
import com.rooznegar.app.model.RepeatType
import com.rooznegar.app.model.TaskItem
import java.util.Calendar

object NotificationScheduler {
    const val CHANNEL_TASKS = "rooznegar_tasks"
    const val CHANNEL_MOTIVATIONAL = "rooznegar_motivational"
    const val CHANNEL_SPIRITUAL = "rooznegar_spiritual"

    const val EXTRA_TYPE = "extra_type"
    const val EXTRA_TASK_ID = "extra_task_id"
    const val EXTRA_TASK_TITLE = "extra_task_title"
    const val EXTRA_SLOT_INDEX = "extra_slot_index"
    const val TYPE_TASK = "type_task"
    const val TYPE_MOTIVATIONAL = "type_motivational"
    const val TYPE_SPIRITUAL = "type_spiritual"

    private const val MOTIVATIONAL_REQ_CODE = 900001
    private const val SPIRITUAL_BASE_REQ_CODE = 910000

    private val spiritualHours = listOf(9, 13, 17, 20, 22)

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
        }
    }

    fun sendTestNotification(context: Context, category: String, repository: TaskRepository): Boolean {
        ensureChannels(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }

        val defaultTestBody = "این یک اعلان امتحانی است برای اطمینان از کارکرد صحیح یادآورها و صدای اعلان در روزنگار."
        val (channel, title, body) = when (category) {
            "SPIRITUAL" -> {
                val quotes = repository.loadSpiritualPackQuotes()
                val text = if (quotes.isNotEmpty()) quotes.random() else defaultTestBody
                Triple(CHANNEL_SPIRITUAL, "امتحان اعلان • جرعه معنوی", text)
            }
            "MOTIVATIONAL" -> {
                val custom = repository.settings.value.customQuotes
                val text = if (custom.isNotEmpty()) custom.random() else defaultTestBody
                Triple(CHANNEL_MOTIVATIONAL, "امتحان اعلان • انگیزشی", text)
            }
            "TASK" -> {
                val sampleTask = repository.tasks.value.firstOrNull()?.title
                val text = if (!sampleTask.isNullOrBlank()) "یادآور نمونه: $sampleTask" else defaultTestBody
                Triple(CHANNEL_TASKS, "امتحان اعلان • یادآور کار", text)
            }
            else -> Triple(CHANNEL_TASKS, "امتحان اعلان روزنگار", defaultTestBody)
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context, 9991, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPi)
            .build()

        NotificationManagerCompat.from(context).notify(999123, notification)
        return true
    }

    fun rescheduleAll(context: Context, tasks: List<TaskItem>, settings: AppSettings) {
        ensureChannels(context)
        if (settings.taskNotificationsEnabled) {
            tasks.forEach { task ->
                if (task.reminderEnabled) scheduleNextTaskAlarm(context, task) else cancelTaskAlarm(context, task.id)
            }
        } else {
            tasks.forEach { cancelTaskAlarm(context, it.id) }
        }

        if (settings.motivationalEnabled) {
            scheduleDailyAlarm(context, MOTIVATIONAL_REQ_CODE, TYPE_MOTIVATIONAL, settings.motivationalHour, settings.motivationalMinute, 0)
        } else {
            cancelAlarmByCode(context, MOTIVATIONAL_REQ_CODE)
        }

        for (i in 0 until 5) {
            cancelAlarmByCode(context, SPIRITUAL_BASE_REQ_CODE + i)
        }
        if (settings.spiritualPackEnabled) {
            val count = settings.spiritualDailyCount.coerceIn(1, 5)
            for (i in 0 until count) {
                scheduleDailyAlarm(context, SPIRITUAL_BASE_REQ_CODE + i, TYPE_SPIRITUAL, spiritualHours[i], 0, i)
            }
        }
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
