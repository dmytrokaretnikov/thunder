package com.dakar.thunder.feature.tasklist.presentation.list

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private val SAME_YEAR_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d")
private val OTHER_YEAR_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

/**
 * Today/Tomorrow/Yesterday, "In N days"/"N days overdue" out to 6 days either side, then falls
 * back to an absolute date (year omitted if it's the current year).
 */
fun formatRelativeDueDate(
    dueDate: LocalDate,
    today: LocalDate,
): String {
    val daysUntil = ChronoUnit.DAYS.between(today, dueDate)
    return when (daysUntil) {
        0L -> "Today"
        1L -> "Tomorrow"
        -1L -> "Yesterday"
        in 2L..6L -> "In $daysUntil days"
        in -6L..-2L -> "${-daysUntil} days overdue"
        else -> {
            val format = if (dueDate.year == today.year) SAME_YEAR_FORMAT else OTHER_YEAR_FORMAT
            dueDate.format(format)
        }
    }
}
