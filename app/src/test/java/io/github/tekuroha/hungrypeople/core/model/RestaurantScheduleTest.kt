package io.github.tekuroha.hungrypeople.core.model

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RestaurantScheduleTest {

    private val zone = ZoneId.of("Europe/Bucharest")
    private val schedule = RestaurantSchedule(zone)

    @Test
    fun `weekday service is two hours`() {
        val window = schedule.windowsForServiceDate(LocalDate.of(2026, 12, 9)).single()
        assertEquals("2026-12-09T20:00+02:00[Europe/Bucharest]", window.start.toString())
        assertEquals("2026-12-09T22:00+02:00[Europe/Bucharest]", window.endExclusive.toString())
    }

    @Test
    fun `weekend service crosses midnight`() {
        val window = schedule.windowsForServiceDate(LocalDate.of(2026, 12, 12)).single()
        assertEquals("2026-12-12T20:00+02:00[Europe/Bucharest]", window.start.toString())
        assertEquals("2026-12-13T03:00+02:00[Europe/Bucharest]", window.endExclusive.toString())
    }

    @Test
    fun `monday early hours belong to sunday service`() {
        val mondayOneAm = ZonedDateTime.of(2026, 12, 14, 1, 0, 0, 0, zone)
        assertEquals(
            RestaurantStatus.Open(ZonedDateTime.of(2026, 12, 14, 3, 0, 0, 0, zone)),
            schedule.statusAt(mondayOneAm)
        )
    }

    @Test
    fun `bookable days include after midnight slots only when open`() {
        val saturdayLate = ZonedDateTime.of(2026, 12, 12, 23, 30, 0, 0, zone)
        val days = schedule.bookableDays(saturdayLate)
        val sunday = days.first { it.date == LocalDate.of(2026, 12, 13) }
        assertEquals(
            listOf("00:00", "01:00", "02:00", "20:00", "21:00", "22:00", "23:00"),
            sunday.slots.map { it.start.toLocalTime().toString() }
        )
    }

    @Test
    fun `closed evening reports next opening`() {
        val mondayLate = ZonedDateTime.of(2026, 12, 14, 22, 30, 0, 0, zone)
        assertEquals(
            RestaurantStatus.Closed(ZonedDateTime.of(2026, 12, 15, 20, 0, 0, 0, zone)),
            schedule.statusAt(mondayLate)
        )
    }

    @Test
    fun `slot must be in the future`() {
        val now = ZonedDateTime.of(2026, 12, 9, 19, 0, 0, 0, zone)
        val first = schedule.firstSlot(now)
        assertTrue(first != null)
        assertTrue(first?.start?.isAfter(now) == true)
    }
}
