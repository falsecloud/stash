package com.example.stash.reminder

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.stash.MainActivity
import com.example.stash.R
import com.example.stash.StashApp
import com.example.stash.util.shortLink
import java.util.concurrent.TimeUnit

/** Picks up to three old, unopened saves and posts one small notification. */
class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val stash = applicationContext as StashApp
        val dao = stash.database.saves()

        val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(3)
        val picks = dao.oldNew(cutoff, 3)
        if (picks.isEmpty()) return Result.success()
        if (!NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
            return Result.success()
        }

        val count = picks.size
        val title = if (count == 1) "1 save you forgot about" else "$count saves you forgot about"
        val preview = picks.first().let { save ->
            save.caption.ifBlank { shortLink(save.url) }
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_RESURFACE, true)
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, Reminders.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_stash)
            .setContentTitle(title)
            .setContentText(preview.take(90))
            .setStyle(NotificationCompat.BigTextStyle().bigText(preview.take(180)))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(applicationContext).notify(2001, notification)
        } catch (e: SecurityException) {
            // POST_NOTIFICATIONS was denied. Nothing to show, nothing breaks.
            return Result.success()
        }

        dao.markReminded(picks.map { it.id }, System.currentTimeMillis())
        return Result.success()
    }
}
