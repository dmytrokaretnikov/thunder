package com.dakar.thunder.feature.tasklist.presentation.list

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class RelativeDueDateFormatterTest {
    private val today = LocalDate.of(2026, 7, 23)

    @Test
    fun `today, tomorrow, and yesterday`() {
        assertEquals("Today", formatRelativeDueDate(today, today))
        assertEquals("Tomorrow", formatRelativeDueDate(today.plusDays(1), today))
        assertEquals("Yesterday", formatRelativeDueDate(today.minusDays(1), today))
    }

    @Test
    fun `up to 6 days ahead uses relative phrasing`() {
        assertEquals("In 2 days", formatRelativeDueDate(today.plusDays(2), today))
        assertEquals("In 6 days", formatRelativeDueDate(today.plusDays(6), today))
    }

    @Test
    fun `up to 6 days overdue uses relative phrasing`() {
        assertEquals("2 days overdue", formatRelativeDueDate(today.minusDays(2), today))
        assertEquals("6 days overdue", formatRelativeDueDate(today.minusDays(6), today))
    }

    @Test
    fun `7 or more days ahead falls back to an absolute date, omitting the year when it's this year`() {
        assertEquals("Jul 30", formatRelativeDueDate(today.plusDays(7), today))
    }

    @Test
    fun `7 or more days overdue falls back to an absolute date, omitting the year when it's this year`() {
        assertEquals("Jul 16", formatRelativeDueDate(today.minusDays(7), today))
    }

    @Test
    fun `absolute date includes the year when it isn't the current year`() {
        assertEquals("Jan 1, 2027", formatRelativeDueDate(LocalDate.of(2027, 1, 1), today))
        assertEquals("Dec 1, 2025", formatRelativeDueDate(LocalDate.of(2025, 12, 1), today))
    }
}
