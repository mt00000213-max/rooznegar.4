package com.rooznegar.app.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.rooznegar.app.MainActivity
import com.rooznegar.app.R
import com.rooznegar.app.calendar.PrayerTimesCalculator
import com.rooznegar.app.calendar.TripleCalendar
import com.rooznegar.app.widget.RoozNegarWidgetProvider
import com.rooznegar.app.data.TaskRepository
import com.rooznegar.app.model.TaskStatus

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        NotificationScheduler.ensureChannels(context)
        val type = intent.getStringExtra(NotificationScheduler.EXTRA_TYPE) ?: return
        val repo = TaskRepository(context)
        if (type == NotificationScheduler.TYPE_MIDNIGHT_REFRESH) {
            RoozNegarWidgetProvider.refreshAll(context)
            NotificationScheduler.rescheduleAll(context, repo.tasks.value, repo.settings.value, repo.moralSettings.value)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        val settings = repo.settings.value
        val moral = repo.moralSettings.value

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPi = PendingIntent.getActivity(
            context, 0, openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val nm = NotificationManagerCompat.from(context)

        when (type) {
            NotificationScheduler.TYPE_TASK -> if (settings.taskNotificationsEnabled) {
                val taskId = intent.getStringExtra(NotificationScheduler.EXTRA_TASK_ID) ?: return
                val title = intent.getStringExtra(NotificationScheduler.EXTRA_TASK_TITLE) ?: "یادآور وظیفه"
                val notification = NotificationCompat.Builder(context, NotificationScheduler.CHANNEL_TASKS)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("یادآور روزنگار")
                    .setContentText(title)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(contentPi)
                    .build()
                val todayKey = TripleCalendar.todayJalali().toKey()
                val matchedTask = repo.tasks.value.find { it.id == taskId }
                val todayStatus = matchedTask?.statusOn(todayKey)
                // Suppress today's reminder if already completed or excused; keep future alarms active!
                if (todayStatus != TaskStatus.DONE && todayStatus != TaskStatus.EXCUSED) {
                    nm.notify(taskId.hashCode(), notification)
                }
                matchedTask?.let {
                    if (it.reminderEnabled) NotificationScheduler.scheduleNextTaskAlarm(context, it)
                }
            }
            NotificationScheduler.TYPE_MOTIVATIONAL -> if (settings.motivationalEnabled) {
                val quote = repo.nextPersonalQuote()
                val slot = intent.getIntExtra(NotificationScheduler.EXTRA_SLOT_INDEX, 0)
                val notification = NotificationCompat.Builder(context, NotificationScheduler.CHANNEL_MOTIVATIONAL)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("انگیزه امروز")
                    .setContentText(quote)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(quote))
                    .setAutoCancel(true)
                    .setContentIntent(contentPi)
                    .build()
                nm.notify(888111 + slot, notification)
                NotificationScheduler.rescheduleAll(context, repo.tasks.value, repo.settings.value, moral)
            }
            NotificationScheduler.TYPE_SPIRITUAL -> if (settings.spiritualPackEnabled) {
                val quotes = repo.loadSpiritualPackQuotes()
                if (quotes.isNotEmpty()) {
                    val quote = quotes.random()
                    val slot = intent.getIntExtra(NotificationScheduler.EXTRA_SLOT_INDEX, 0)
                    val notification = NotificationCompat.Builder(context, NotificationScheduler.CHANNEL_SPIRITUAL)
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setContentTitle("جرعه معنوی")
                        .setContentText(quote)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(quote))
                        .setAutoCancel(true)
                        .setContentIntent(contentPi)
                        .build()
                    nm.notify(889000 + slot, notification)
                    NotificationScheduler.rescheduleAll(context, repo.tasks.value, settings, moral)
                }
            }
            NotificationScheduler.TYPE_MUSHARATAH -> if (moral.musharatahNotifEnabled) {
                val title = moral.musharatahTitle.ifBlank { "مشارطه صبح" }
                val body = moral.musharatahBody.ifBlank { "امروز با خودت عهد ببند و نیتت را تازه کن" }
                val notification = NotificationCompat.Builder(context, NotificationScheduler.CHANNEL_MORAL)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(contentPi)
                    .build()
                nm.notify(920001, notification)
                NotificationScheduler.rescheduleAll(context, repo.tasks.value, settings, moral)
            }
            NotificationScheduler.TYPE_MUHASABAH -> if (moral.muhasabahNotifEnabled) {
                val title = moral.muhasabahTitle.ifBlank { "محاسبه شب" }
                val body = moral.muhasabahBody.ifBlank { "وقت مرور عهدهای امروز و ثبت محاسبه نفس است" }
                val notification = NotificationCompat.Builder(context, NotificationScheduler.CHANNEL_MORAL)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle(title)
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(contentPi)
                    .build()
                nm.notify(920002, notification)
                NotificationScheduler.rescheduleAll(context, repo.tasks.value, settings, moral)
            }
            NotificationScheduler.TYPE_MURAQABAH -> if (moral.muraqabahMiddayEnabled) {
                val today = TripleCalendar.todayJalali()
                val activeTitles = repo.covenants.value
                    .filter { it.isActiveOn(today) }
                    .take(3)
                    .map { it.title }
                val body = if (activeTitles.isNotEmpty()) {
                    "یادآوری مراقبه امروز: ${activeTitles.joinToString(" • ")}"
                } else {
                    "لحظه‌ای درنگ کن و مراقب عهدهای امروزت باش"
                }
                val slot = intent.getIntExtra(NotificationScheduler.EXTRA_SLOT_INDEX, 0)
                val notification = NotificationCompat.Builder(context, NotificationScheduler.CHANNEL_MORAL)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("مراقبه میان‌روز")
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .setContentIntent(contentPi)
                    .build()
                nm.notify(920100 + slot, notification)
                NotificationScheduler.rescheduleAll(context, repo.tasks.value, settings, moral)
            }
            NotificationScheduler.TYPE_COVENANT_REMINDER -> {
                val slot = intent.getIntExtra(NotificationScheduler.EXTRA_SLOT_INDEX, -1)
                val rem = moral.covenantReminders.getOrNull(slot)
                if (rem != null && rem.enabled) {
                    val covTitle = rem.covenantId?.let { cid -> repo.covenants.value.find { it.id == cid }?.title }
                    val notifTitle = if (!covTitle.isNullOrBlank()) "تلنگر مراقبه • $covTitle" else "تلنگر مراقبه"
                    val body = rem.message.ifBlank { "لحظه‌ای درنگ کن و مراقب عهدت باش" }
                    val notification = NotificationCompat.Builder(context, NotificationScheduler.CHANNEL_MORAL)
                        .setSmallIcon(R.drawable.ic_launcher_foreground)
                        .setContentTitle(notifTitle)
                        .setContentText(body)
                        .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setAutoCancel(true)
                        .setContentIntent(contentPi)
                        .build()
                    nm.notify(940000 + slot, notification)
                    if (!rem.repeatDaily) {
                        repo.toggleCovenantReminder(rem.id)
                    } else {
                        NotificationScheduler.rescheduleAll(context, repo.tasks.value, settings, moral)
                    }
                }
            }
            NotificationScheduler.TYPE_PRAYER_TIME -> if (settings.prayerNotifEnabled) {
                val slot = intent.getIntExtra(NotificationScheduler.EXTRA_SLOT_INDEX, 0)
                val city = PrayerTimesCalculator.cityById(settings.prayerCityId)
                val (slotKey, prayerLabel) = when (slot) {
                    0 -> "FAJR" to "اذان صبح"
                    1 -> "SUNRISE" to "طلوع آفتاب"
                    2 -> "DHUHR" to "اذان ظهر"
                    3 -> "SUNSET" to "غروب آفتاب"
                    4 -> "MAGHRIB" to "اذان مغرب"
                    else -> "MIDNIGHT" to "نیمه‌شب شرعی"
                }
                if (slotKey !in settings.prayerNotifSlots) return
                val offset = settings.prayerNotifOffsetMinutes
                val body = if (offset > 0) {
                    "${TripleCalendar.toPersianDigits(offset)} دقیقه مانده به $prayerLabel به افق ${city.nameFa}"
                } else {
                    "وقت $prayerLabel به افق ${city.nameFa} فرا رسید"
                }
                val notification = NotificationCompat.Builder(context, NotificationScheduler.CHANNEL_PRAYER)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle(prayerLabel)
                    .setContentText(body)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(contentPi)
                    .build()
                nm.notify(930000 + slot, notification)
                NotificationScheduler.rescheduleAll(context, repo.tasks.value, settings, moral)
            }
            NotificationScheduler.TYPE_SLEEP -> if (settings.sleepSettings.bedtimeNotifEnabled) {
                val sleepIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(NotificationScheduler.EXTRA_OPEN_SLEEP, true)
                }
                val sleepPi = PendingIntent.getActivity(
                    context, 935001, sleepIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val body = "زمان آماده‌سازی برای خواب و انجام اعمال و اذکار شبانه است."
                val notification = NotificationCompat.Builder(context, NotificationScheduler.CHANNEL_DAILY_REVIEW)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("وقت خواب و اعمال شبانه")
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(sleepPi)
                    .build()
                nm.notify(935001, notification)
                NotificationScheduler.rescheduleAll(context, repo.tasks.value, settings, moral)
            }
            NotificationScheduler.TYPE_DAILY_REVIEW -> if (settings.dailyReviewNotifEnabled) {
                val body = "چند دقیقه وقت بذار و کارها و محاسبه امروز رو بررسی و ثبت کن."
                val notification = NotificationCompat.Builder(context, NotificationScheduler.CHANNEL_DAILY_REVIEW)
                    .setSmallIcon(R.drawable.ic_launcher_foreground)
                    .setContentTitle("بررسی شبانه روز")
                    .setContentText(body)
                    .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .setAutoCancel(true)
                    .setContentIntent(contentPi)
                    .build()
                nm.notify(930010, notification)
                NotificationScheduler.rescheduleAll(context, repo.tasks.value, settings, moral)
            }
        }
    }
}
