package io.github.tekuroha.hungrypeople.feature.booking

import androidx.lifecycle.SavedStateHandle
import io.github.tekuroha.hungrypeople.core.model.Booking
import io.github.tekuroha.hungrypeople.core.model.RestaurantInfo
import io.github.tekuroha.hungrypeople.data.booking.BookingRepository
import io.github.tekuroha.hungrypeople.data.booking.BookingResult
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class BookingViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val clock = Clock.fixed(Instant.parse("2026-12-09T13:00:00Z"), RestaurantInfo.zoneId)

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state selects the next valid restaurant slot`() {
        val viewModel = createViewModel()
        val state = viewModel.uiState.value
        assertEquals(LocalDate.of(2026, 12, 9), state.selectedDate)
        assertEquals(LocalTime.of(20, 0), state.selectedSlot?.start?.toLocalTime())
        assertEquals(2, state.guests)
    }

    @Test
    fun `guests are constrained to the restaurant range`() {
        val viewModel = createViewModel()
        viewModel.setGuests(99)
        assertEquals(7, viewModel.uiState.value.guests)
        viewModel.setGuests(0)
        assertEquals(1, viewModel.uiState.value.guests)
    }

    @Test
    fun `invalid contact does not advance to review`() {
        val viewModel = createViewModel()
        viewModel.continueFromWhen()
        viewModel.continueFromDetails()
        assertEquals(BookingStep.DETAILS, viewModel.uiState.value.step)
        assertTrue(viewModel.uiState.value.showValidation)
    }

    @Test
    fun `valid contact reaches review and demo result is explicit`() = runTest(dispatcher) {
        val repository = FakeBookingRepository(BookingResult.DemoNotSent)
        val viewModel = createViewModel(repository)
        fillValidContact(viewModel)
        viewModel.continueFromWhen()
        viewModel.continueFromDetails()
        assertEquals(BookingStep.REVIEW, viewModel.uiState.value.step)

        viewModel.submit()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(BookingStep.RESULT, state.step)
        assertTrue(state.outcome is BookingOutcomeUi.DemoMode)
        assertEquals(1, repository.attempts)
    }

    @Test
    fun `failed request can be retried and success is represented honestly`() = runTest(dispatcher) {
        val repository = FakeBookingRepository(BookingResult.Failed("network"))
        val viewModel = createViewModel(repository)
        fillValidContact(viewModel)
        viewModel.continueFromWhen()
        viewModel.continueFromDetails()
        viewModel.submit()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.outcome is BookingOutcomeUi.Failure)

        repository.result = BookingResult.Sent
        viewModel.retry()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.outcome is BookingOutcomeUi.Success)
        assertEquals(2, repository.attempts)
    }

    private fun createViewModel(repository: BookingRepository = FakeBookingRepository(BookingResult.DemoNotSent)) =
        BookingViewModel(
            repository = repository,
            schedule = RestaurantInfo.schedule,
            clock = clock,
            savedStateHandle = SavedStateHandle()
        )

    private fun fillValidContact(viewModel: BookingViewModel) {
        viewModel.updateName("Alex")
        viewModel.updateEmail("alex@example.com")
        viewModel.updatePhone("+40 729 131 637")
    }
}

private class FakeBookingRepository(var result: BookingResult) : BookingRepository {
    var attempts = 0
    override suspend fun addBooking(booking: Booking): BookingResult {
        attempts++
        return result
    }
}
