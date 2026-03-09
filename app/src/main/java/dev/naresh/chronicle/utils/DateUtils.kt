package dev.naresh.chronicle.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun Long.toDateLabel(): String {
    val cal = Calendar.getInstance()
    val currentDay = cal.get(Calendar.DAY_OF_YEAR)
    val currentYear = cal.get(Calendar.YEAR)
    
    cal.timeInMillis = this
    val targetDay = cal.get(Calendar.DAY_OF_YEAR)
    val targetYear = cal.get(Calendar.YEAR)
    
    return when {
        currentYear == targetYear && currentDay == targetDay -> "TODAY"
        currentYear == targetYear && currentDay - targetDay == 1 -> "YESTERDAY"
        else -> SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(Date(this)).uppercase()
    }
}

fun Long.toTimeLabel(): String {
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(this))
}
