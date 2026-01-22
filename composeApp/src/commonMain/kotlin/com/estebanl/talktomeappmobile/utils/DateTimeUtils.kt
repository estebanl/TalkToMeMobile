package com.estebanl.talktomeappmobile.utils

import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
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

/**
 * Formats a date in milliseconds to a user-friendly display format (MM/dd/yyyy).
 *
 * @param millis Timestamp in milliseconds since epoch
 * @return Formatted date string like "01/22/2000"
 */
fun formatDateForDisplay(millis: Long): String {
    val instant = Instant.fromEpochMilliseconds(millis)
    val localDate = instant.toLocalDateTime(TimeZone.currentSystemDefault()).date
    val pad = { n: Int -> if (n < 10) "0$n" else n.toString() }
    return "${pad(localDate.month.number)}/${pad(localDate.day)}/${localDate.year}"
}

/**
 * Formats a date in milliseconds to ISO 8601 format.
 *
 * @param millis Timestamp in milliseconds since epoch
 * @return ISO 8601 formatted date string like "2000-01-22T12:00:00.000Z"
 */
fun formatDateToIso8601(millis: Long): String {
    return Instant.fromEpochMilliseconds(millis).toString()
}

