package com.jommalay.learning.services

import com.jommalay.learning.services.reminders.Reminders
import java.time.LocalTime
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class RemindersTest {
    private val now = ZonedDateTime.parse("2027-01-01T18:30:00+06:00[Asia/Dhaka]")

    @Test
    fun `a later time today is used today`() =
        assertEquals(now.withHour(19).withMinute(0), Reminders.nextTime(now, LocalTime.of(19, 0)))

    @Test
    fun `a time that has passed moves to tomorrow`() {
        assertEquals(now.plusDays(1).withHour(7).withMinute(0), Reminders.nextTime(now, LocalTime.of(7, 0)))
        assertEquals(now.plusDays(1), Reminders.nextTime(now, LocalTime.of(18, 30)))
    }
}
