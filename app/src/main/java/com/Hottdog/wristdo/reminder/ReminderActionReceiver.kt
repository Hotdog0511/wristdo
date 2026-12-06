package com.Hottdog.wristdo.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.Hottdog.wristdo.data.TodoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val todoId = intent.getLongExtra(ReminderReceiver.EXTRA_TODO_ID, -1L)
        if (todoId <= 0) return
        val repo = TodoRepository.create(context.applicationContext)
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val todo = repo.getById(todoId) ?: return@launch
                when (intent.action) {
                    ReminderReceiver.ACTION_MARK_DONE -> {
                        repo.setDone(todo, true)
                    }
                    ReminderReceiver.ACTION_SNOOZE -> {
                        val snoozeTime = System.currentTimeMillis() + 10 * 60 * 1000L
                        ReminderScheduler(context).schedule(todoId, todo.title, snoozeTime)
                    }
                    ReminderReceiver.ACTION_SNOOZE_HOUR -> { // 处理1小时延后
                        val snoozeTime = System.currentTimeMillis() + 60 * 60 * 1000L
                        ReminderScheduler(context).schedule(todoId, todo.title, snoozeTime)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
