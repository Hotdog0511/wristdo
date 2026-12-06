package com.Hottdog.wristdo.reminder

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.Hottdog.wristdo.MainActivity
import com.Hottdog.wristdo.R
import com.Hottdog.wristdo.WristDoApp

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val todoId = intent.getLongExtra(EXTRA_TODO_ID, -1L)
        val title = intent.getStringExtra(EXTRA_TITLE) ?: return
        if (todoId <= 0) return

        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M)
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        else PendingIntent.FLAG_UPDATE_CURRENT

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            putExtra(EXTRA_TODO_ID, todoId)
            this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPending = PendingIntent.getActivity(context, todoId.toInt(), contentIntent, flags)

        val doneIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = ACTION_MARK_DONE
            putExtra(EXTRA_TODO_ID, todoId)
        }
        val donePending = PendingIntent.getBroadcast(context, todoId.toInt() + 1000, doneIntent, flags)

        val snoozeHourIntent = Intent(context, ReminderActionReceiver::class.java).apply {
            action = ACTION_SNOOZE_HOUR
            putExtra(EXTRA_TODO_ID, todoId)
            putExtra(EXTRA_TITLE, title)
        }
        val snoozeHourPending = PendingIntent.getBroadcast(context, todoId.toInt() + 3000, snoozeHourIntent, flags)

        val notification = NotificationCompat.Builder(context, WristDoApp.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("待办提醒")
            .setContentText(title)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .addAction(0, "完成", donePending)
            .addAction(0, "延后1小时", snoozeHourPending)
            .build()

        NotificationManagerCompat.from(context).notify(todoId.toInt(), notification)
    }

    companion object {
        const val EXTRA_TODO_ID = "extra_todo_id"
        const val EXTRA_TITLE = "extra_title"
        const val ACTION_MARK_DONE = "com.Hottdog.wristdo.MARK_DONE"
        const val ACTION_SNOOZE = "com.Hottdog.wristdo.SNOOZE"
        const val ACTION_SNOOZE_HOUR = "com.Hottdog.wristdo.SNOOZE_HOUR"
    }
}
