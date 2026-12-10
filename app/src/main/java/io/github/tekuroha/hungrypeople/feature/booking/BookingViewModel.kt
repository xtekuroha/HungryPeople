package io.github.tekuroha.hungrypeople.feature.booking

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.tekuroha.hungrypeople.core.common.BookingValidator
import io.github.tekuroha.hungrypeople.core.common.timeLabel
import io.github.tekuroha.hungrypeople.core.model.Booking
import io.github.tekuroha.hungrypeople.core.model.BookingDay
import io.github.tekuroha.hungrypeople.core.model.BookingSlot
import io.github.tekuroha.hungrypeople.core.model.RestaurantSchedule
import io.github.tekuroha.hungrypeople.data.booking.BookingRepository
import io.github.tekuroha.hungrypeople.data.booking.BookingResult
import java.time.Clock
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookingViewModel(
    private val repository: BookingRepository,
    private val schedule: RestaurantSchedule,
    private val clock: Clock,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val days: List<BookingDay> = schedule.bookableDays(ZonedDateTime.now(clock))
    private var current: BookingUiState = restoreState()

    private val _uiState = MutableStateFlow(current)
    val uiState: StateFlow<BookingUiState> = _uiState.asStateFlow()

    fun setGuests(guests: Int) {
        val bounded = guests.coerceIn(BookingValidator.MIN_GUESTS, BookingValidator.MAX_GUESTS)
        update { copy(guests = bounded) }
        savedStateHandle[KEY_GUESTS] = bounded
    }

    fun selectDate(date: LocalDate) {
        val day = days.firstOrNull { it.date == date } ?: return
        val slot = day.slots.firstOrNull() ?: return
        update {
            copy(
                selectedDate = date,
                selectedSlot = slot,
                slotsForSelectedDate = day.slots,
                step = BookingStep.WHEN,
                showValidation = false,
                slotError = null
            )
        }
        saveSlot(slot)
    }

    fun selectSlot(slot: BookingSlot) {
        if (slot.start.toLocalDate() != current.selectedDate) return
        update {
            copy(
                selectedSlot = slot,
                slotsForSelectedDate = days.firstOrNull { it.date == selectedDate }
                    ?.slots.orEmpty(),
                showValidation = false,
                slotError = null
            )
        }
        saveSlot(slot)
    }

    fun updateName(value: String) {
        update { copy(name = value) }
        savedStateHandle[KEY_NAME] = value
    }

    fun updateEmail(value: String) {
        update { copy(email = value) }
        savedStateHandle[KEY_EMAIL] = value
    }

    fun updatePhone(value: String) {
        update { copy(phone = value) }
        savedStateHandle[KEY_PHONE] = value
    }

    fun continueFromWhen() {
        if (!current.canContinueWithWhen) return
        update { copy(step = BookingStep.DETAILS) }
        saveStep(BookingStep.DETAILS)
    }

    fun continueFromDetails() {
        update { copy(showValidation = true) }
        if (!current.contactValidation.allValid) return
        update { copy(step = BookingStep.REVIEW) }
        saveStep(BookingStep.REVIEW)
    }

    fun back() {
        when (current.step) {
            BookingStep.WHEN -> Unit
            BookingStep.DETAILS -> {
                update { copy(step = BookingStep.WHEN, showValidation = false) }
                saveStep(BookingStep.WHEN)
            }
            BookingStep.REVIEW -> {
                update { copy(step = BookingStep.DETAILS) }
                saveStep(BookingStep.DETAILS)
            }
            BookingStep.RESULT -> {
                update { copy(step = BookingStep.REVIEW, outcome = null) }
                saveStep(BookingStep.REVIEW)
            }
        }
    }

    fun submit() {
        if (current.isSubmitting || current.step != BookingStep.REVIEW) return
        val slot = current.selectedSlot ?: return
        val summary = summaryFor(slot)
        if (!schedule.isBookable(slot, ZonedDateTime.now(clock))) {
            update {
                copy(
                    step = BookingStep.WHEN,
                    showValidation = false,
                    slotError = "That time has passed. Choose another date or time."
                )
            }
            saveStep(BookingStep.WHEN)
            return
        }
        if (!current.contactValidation.allValid) {
            update { copy(showValidation = true, slotError = null) }
            return
        }

        update { copy(isSubmitting = true) }
        val booking = Booking(
            name = current.name.trim(),
            email = current.email.trim(),
            phone = current.phone.trim(),
            people = current.guests,
            date = slot.start.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE),
            time = slot.start.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))
        )

        viewModelScope.launch {
            val outcome = try {
                when (val result = repository.addBooking(booking)) {
                    BookingResult.Sent -> BookingOutcomeUi.Success(summary)
                    BookingResult.DemoNotSent -> BookingOutcomeUi.DemoMode(summary)
                    is BookingResult.Failed -> BookingOutcomeUi.Failure(result.reason, summary)
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                BookingOutcomeUi.Failure("network", summary)
            }
            update {
                copy(
                    isSubmitting = false,
                    step = BookingStep.RESULT,
                    outcome = outcome
                )
            }
        }
    }

    fun retry() {
        if (current.isSubmitting || current.outcome !is BookingOutcomeUi.Failure) return
        update { copy(step = BookingStep.REVIEW, outcome = null) }
        submit()
    }

    fun editRequest() {
        if (current.isSubmitting) return
        update { copy(step = BookingStep.DETAILS, outcome = null) }
        saveStep(BookingStep.DETAILS)
    }

    fun startAnother() {
        val first = days.firstOrNull()?.slots?.firstOrNull()
        update {
            copy(
                step = BookingStep.WHEN,
                guests = 2,
                selectedDate = first?.start?.toLocalDate(),
                selectedSlot = first,
                slotsForSelectedDate = days.firstOrNull()?.slots.orEmpty(),
                name = "",
                email = "",
                phone = "",
                showValidation = false,
                isSubmitting = false,
                outcome = null,
                slotError = null
            )
        }
        clearSavedDraft(first)
    }

    private fun summaryFor(slot: BookingSlot): BookingSummaryUi =
        BookingSummaryUi(
            guests = current.guests,
            date = slot.start.toLocalDate(),
            time = slot.start.toLocalTime().timeLabel(),
            name = current.name.trim(),
            email = current.email.trim(),
            phone = current.phone.trim()
        )

    private fun update(transform: BookingUiState.() -> BookingUiState) {
        current = current.transform()
        _uiState.value = current
    }

    private fun restoreState(): BookingUiState {
        val savedStep = savedStateHandle.get<String>(KEY_STEP)
            ?.let { runCatching { BookingStep.valueOf(it) }.getOrNull() }
            ?.takeUnless { it == BookingStep.RESULT }
            ?: BookingStep.WHEN
        val savedDate = savedStateHandle.get<String>(KEY_DATE)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        val savedTime = savedStateHandle.get<String>(KEY_TIME)?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        val savedSlot = days.firstOrNull { it.date == savedDate }
            ?.slots?.firstOrNull { it.start.toLocalTime() == savedTime }
        val initialSlot = savedSlot ?: days.firstOrNull()?.slots?.firstOrNull()
        val initialDate = initialSlot?.start?.toLocalDate()

        return BookingUiState(
            step = savedStep,
            guests = savedStateHandle.get<Int>(KEY_GUESTS)
                ?.coerceIn(BookingValidator.MIN_GUESTS, BookingValidator.MAX_GUESTS)
                ?: 2,
            today = ZonedDateTime.now(clock).toLocalDate(),
            days = days,
            selectedDate = initialDate,
            selectedSlot = initialSlot,
            slotsForSelectedDate = days.firstOrNull { it.date == initialDate }?.slots.orEmpty(),
            name = savedStateHandle.get<String>(KEY_NAME).orEmpty(),
            email = savedStateHandle.get<String>(KEY_EMAIL).orEmpty(),
            phone = savedStateHandle.get<String>(KEY_PHONE).orEmpty()
        )
    }

    private fun saveSlot(slot: BookingSlot) {
        savedStateHandle[KEY_DATE] = slot.start.toLocalDate().toString()
        savedStateHandle[KEY_TIME] = slot.start.toLocalTime().toString()
    }

    private fun saveStep(step: BookingStep) {
        if (step != BookingStep.RESULT) savedStateHandle[KEY_STEP] = step.name
    }

    private fun clearSavedDraft(slot: BookingSlot?) {
        savedStateHandle.remove<String>(KEY_DATE)
        savedStateHandle.remove<String>(KEY_TIME)
        savedStateHandle.remove<String>(KEY_NAME)
        savedStateHandle.remove<String>(KEY_EMAIL)
        savedStateHandle.remove<String>(KEY_PHONE)
        savedStateHandle.remove<String>(KEY_STEP)
        savedStateHandle[KEY_GUESTS] = 2
        if (slot != null) saveSlot(slot)
    }

    private companion object {
        const val KEY_STEP = "booking_step"
        const val KEY_GUESTS = "booking_guests"
        const val KEY_DATE = "booking_date"
        const val KEY_TIME = "booking_time"
        const val KEY_NAME = "booking_name"
        const val KEY_EMAIL = "booking_email"
        const val KEY_PHONE = "booking_phone"
    }
}
