package com.example.proactive.world

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Resolves relative temporal references ("tomorrow", "after lunch", "in 2 hours", "every Monday", "later")
 * using the real device clock.
 */
class TemporalReasoningEngine {

    fun resolveRelativeTime(timePhrase: String): Pair<Long, String> {
        val lower = timePhrase.lowercase().trim()
        val calendar = Calendar.getInstance()

        return when {
            lower.contains("after lunch") -> {
                calendar.set(Calendar.HOUR_OF_DAY, 14)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.DAY_OF_YEAR, 1)
                }
                calendar.timeInMillis to "Today at 2:00 PM (After Lunch)"
            }

            lower.contains("tomorrow morning") -> {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 9)
                calendar.set(Calendar.MINUTE, 0)
                calendar.timeInMillis to "Tomorrow at 9:00 AM"
            }

            lower.contains("tomorrow") || lower.contains("kal") -> {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 10)
                calendar.set(Calendar.MINUTE, 0)
                calendar.timeInMillis to "Tomorrow at 10:00 AM"
            }

            lower.contains("in 2 hours") || lower.contains("do ghante baad") -> {
                calendar.add(Calendar.HOUR_OF_DAY, 2)
                calendar.timeInMillis to "In 2 hours (${formatTime(calendar.time)})"
            }

            lower.contains("in 30 mins") || lower.contains("in 30 minutes") || lower.contains("aadhe ghante baad") -> {
                calendar.add(Calendar.MINUTE, 30)
                calendar.timeInMillis to "In 30 minutes (${formatTime(calendar.time)})"
            }

            lower.contains("tonight") || lower.contains("aaj raat") -> {
                calendar.set(Calendar.HOUR_OF_DAY, 20)
                calendar.set(Calendar.MINUTE, 0)
                calendar.timeInMillis to "Tonight at 8:00 PM"
            }

            lower.contains("later") || lower.contains("baad mein") -> {
                calendar.add(Calendar.HOUR_OF_DAY, 3)
                calendar.timeInMillis to "Later today (${formatTime(calendar.time)})"
            }

            lower.contains("every monday") || lower.contains("har somwar") -> {
                calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                if (calendar.timeInMillis <= System.currentTimeMillis()) {
                    calendar.add(Calendar.WEEK_OF_YEAR, 1)
                }
                calendar.set(Calendar.HOUR_OF_DAY, 9)
                calendar.set(Calendar.MINUTE, 0)
                calendar.timeInMillis to "Every Monday at 9:00 AM"
            }

            else -> {
                calendar.add(Calendar.HOUR_OF_DAY, 1)
                calendar.timeInMillis to "Upcoming (${formatTime(calendar.time)})"
            }
        }
    }

    private fun formatTime(date: Date): String {
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        return sdf.format(date)
    }
}
