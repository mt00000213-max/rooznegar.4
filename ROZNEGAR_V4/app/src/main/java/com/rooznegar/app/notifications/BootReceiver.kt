package com.rooznegar.app.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.rooznegar.app.data.TaskRepository
import com.rooznegar.app.widget.RoozNegarWidgetProvider

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED ||
            action == Intent.ACTION_DATE_CHANGED
        ) {
            val repo = TaskRepository(context)
            NotificationScheduler.rescheduleAll(context, repo.tasks.value, repo.settings.value, repo.moralSettings.value)
            RoozNegarWidgetProvider.refreshAll(context)
        }
    }
}
