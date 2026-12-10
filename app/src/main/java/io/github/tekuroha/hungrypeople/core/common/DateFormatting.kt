package io.github.tekuroha.hungrypeople.core.common

import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dayFormatter = DateTimeFormatter.ofPattern("EEE", Locale.ENGLISH)
private val monthFormatter = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH)
private val fullDateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.ENGLISH)

fun LocalDate.dayShort(): String = format(dayFormatter).uppercase(Locale.ENGLISH)
fun LocalDate.monthShort(): String = format(monthFormatter).uppercase(Locale.ENGLISH)
fun LocalDate.fullDateLabel(): String = format(fullDateFormatter)

fun dateSelectorEyebrow(date: LocalDate, today: LocalDate): String = when (date) {
    today -> "TODAY"
    today.plusDays(1) -> "TOMORROW"
    else -> date.dayShort()
}


fun LocalTime.timeLabel(): String {
    val suffix = if (hour < 12) "AM" else "PM"
    val displayHour = when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
    }
    return "$displayHour:00 $suffix"
}
