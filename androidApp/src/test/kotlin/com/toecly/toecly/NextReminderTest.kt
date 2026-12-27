package com.toecly.toecly

import java.time.LocalTime
import java.time.ZonedDateTime
import kotlin.test.Test
import kotlin.test.assertEquals

class NextReminderTest {
    private fun next(now: String, time: String = "19:00") =
        nextReminder(ZonedDateTime.parse("$now[Europe/Paris]"), LocalTime.parse(time)).toOffsetDateTime().toString()

    @Test
    fun `later today when the time has not come yet`() = assertEquals("2026-12-26T19:00+01:00", next("2026-12-26T18:59:59+01:00"))

    @Test
    fun `tomorrow once it has rung`() {
        assertEquals("2026-12-27T19:00+01:00", next("2026-12-26T19:00+01:00"))
        assertEquals("2027-01-01T19:00+01:00", next("2026-12-31T19:02:10+01:00"))
    }

    @Test
    fun `stays at the same hour when the clocks change`() = assertEquals("2026-03-29T19:00+02:00", next("2026-03-28T20:00+01:00"))
}
