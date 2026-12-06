package com.Hottdog.wristdo.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimeFormat {
    private val dateFormat = SimpleDateFormat("M月d日", Locale.CHINA)

    fun formatDue(dueAt: Long?): String? {
        if (dueAt == null) return null
        return dateFormat.format(Date(dueAt))
    }

    fun isFuture(timestamp: Long?): Boolean {
        return timestamp != null && timestamp > System.currentTimeMillis()
    }
}
