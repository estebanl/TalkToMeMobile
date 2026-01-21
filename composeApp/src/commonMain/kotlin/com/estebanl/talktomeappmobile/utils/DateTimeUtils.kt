package com.estebanl.talktomeappmobile.utils

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/**
 * Formats an ISO 8601 timestamp string into a human-readable relative time format.
 *
 * @param timestamp ISO 8601 formatted timestamp (e.g., "2026-01-19T21:39:20.4869341Z")
 * @return Formatted string like "5m ago", "2h ago", "Yesterday", or "HH:mm"
 */
fun formatTimestamp(timestamp: String?): String {
    if (timestamp.isNullOrBlank()) return ""

    return try {
        val instant = Instant.parse(timestamp)
        val now = kotlin.time.Clock.System.now()

        val durationSeconds = (now.epochSeconds - instant.epochSeconds)

        val minutes = durationSeconds / 60
        val hours = minutes / 60
        val days = hours / 24

        when {
            minutes < 1 -> "Just now"
            hours < 1 -> "${minutes}m ago"
            hours < 24 -> "${hours}h ago"
            days < 2 -> "Yesterday"
            else -> {
                val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
                val hour = localDateTime.hour.toString().padStart(2, '0')
                val minute = localDateTime.minute.toString().padStart(2, '0')
                "$hour:$minute"
            }
        }
    } catch (_: Exception) {
        ""
    }
}
