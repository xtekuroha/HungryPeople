package io.github.tekuroha.hungrypeople.core.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

data class ServiceWindow(
    val start: ZonedDateTime,
    val endExclusive: ZonedDateTime
) {
    fun contains(at: ZonedDateTime): Boolean = !at.isBefore(start) && at.isBefore(endExclusive)
}

sealed interface RestaurantStatus {
    data class Open(val until: ZonedDateTime) : RestaurantStatus
    data class Closed(val nextOpening: ZonedDateTime) : RestaurantStatus
}

data class BookingSlot(val start: ZonedDateTime)

data class BookingDay(
    val date: LocalDate,
    val slots: List<BookingSlot>
)

/**
 * Restaurant-local service schedule. Weekend service crosses midnight, so early-morning
 * slots are grouped with the previous service date.
 */
class RestaurantSchedule(private val zoneId: ZoneId) {

    fun windowsForServiceDate(serviceDate: LocalDate): List<ServiceWindow> {
        val start = serviceDate.atTime(20, 0).atZone(zoneId)
        val end = when (serviceDate.dayOfWeek) {
            DayOfWeek.SATURDAY, DayOfWeek.SUNDAY ->
                serviceDate.plusDays(1).atTime(3, 0).atZone(zoneId)

            else -> serviceDate.atTime(22, 0).atZone(zoneId)
        }
        return listOf(ServiceWindow(start, end))
    }

    fun bookableDays(now: ZonedDateTime, daysAhead: Int = 14): List<BookingDay> {
        val firstServiceDate = now.toLocalDate().minusDays(1)
        val lastServiceDate = now.toLocalDate().plusDays(daysAhead.toLong())
        val latestSlot = now.plusDays(daysAhead.toLong())
        val slotsByDate = linkedMapOf<LocalDate, MutableList<BookingSlot>>()

        var serviceDate = firstServiceDate
        while (!serviceDate.isAfter(lastServiceDate)) {
            windowsForServiceDate(serviceDate).forEach { window ->
                var cursor = window.start
                while (cursor.isBefore(window.endExclusive)) {
                    if (cursor.isAfter(now) && cursor.isBefore(latestSlot)) {
                        slotsByDate.getOrPut(cursor.toLocalDate()) { mutableListOf() }
                            .add(BookingSlot(cursor))
                    }
                    cursor = cursor.plusHours(1)
                }
            }
            serviceDate = serviceDate.plusDays(1)
        }

        return slotsByDate.map { (date, slots) ->
            BookingDay(date = date, slots = slots.sortedBy { it.start.toLocalTime() })
        }.sortedBy { it.date }
    }

    fun statusAt(now: ZonedDateTime): RestaurantStatus {
        val today = now.toLocalDate()
        val activeWindow = sequenceOf(today.minusDays(1), today)
            .flatMap { windowsForServiceDate(it).asSequence() }
            .firstOrNull { it.contains(now) }
        if (activeWindow != null) {
            return RestaurantStatus.Open(activeWindow.endExclusive)
        }

        var serviceDate = today.minusDays(1)
        repeat(10) {
            val next = windowsForServiceDate(serviceDate).firstOrNull { it.start.isAfter(now) }
            if (next != null) return RestaurantStatus.Closed(next.start)
            serviceDate = serviceDate.plusDays(1)
        }
        return RestaurantStatus.Closed(today.plusDays(1).atTime(20, 0).atZone(zoneId))
    }

    fun isBookable(slot: BookingSlot, now: ZonedDateTime): Boolean {
        if (!slot.start.isAfter(now)) return false
        return windowsForServiceDate(slot.start.toLocalDate()).any { it.contains(slot.start) } ||
            windowsForServiceDate(slot.start.toLocalDate().minusDays(1)).any { it.contains(slot.start) }
    }

    fun firstSlot(now: ZonedDateTime): BookingSlot? =
        bookableDays(now).firstOrNull()?.slots?.firstOrNull()
}
