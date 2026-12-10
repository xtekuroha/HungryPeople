package io.github.tekuroha.hungrypeople.feature.booking

import androidx.compose.runtime.Immutable
import io.github.tekuroha.hungrypeople.core.common.BookingValidator
import io.github.tekuroha.hungrypeople.core.common.ContactValidation
import io.github.tekuroha.hungrypeople.core.model.BookingDay
import io.github.tekuroha.hungrypeople.core.model.BookingSlot
import java.time.LocalDate

enum class BookingStep { WHEN, DETAILS, REVIEW, RESULT }

@Immutable
data class BookingSummaryUi(
    val guests: Int,
    val date: LocalDate,
    val time: String,
    val name: String,
    val email: String,
    val phone: String
)

sealed interface BookingOutcomeUi {
    data class Success(val summary: BookingSummaryUi) : BookingOutcomeUi
    data class DemoMode(val summary: BookingSummaryUi) : BookingOutcomeUi
    data class Failure(val reason: String, val summary: BookingSummaryUi) : BookingOutcomeUi
}

@Immutable
data class BookingUiState(
    val step: BookingStep = BookingStep.WHEN,
    val guests: Int = 2,
    val today: LocalDate,
    val days: List<BookingDay> = emptyList(),
    val selectedDate: LocalDate? = null,
    val selectedSlot: BookingSlot? = null,
    val slotsForSelectedDate: List<BookingSlot> = emptyList(),
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val showValidation: Boolean = false,
    val isSubmitting: Boolean = false,
    val outcome: BookingOutcomeUi? = null,
    val slotError: String? = null
) {
    val contactValidation: ContactValidation
        get() = BookingValidator.validateContact(name, email, phone)

    val canContinueWithWhen: Boolean
        get() = selectedSlot != null
}
