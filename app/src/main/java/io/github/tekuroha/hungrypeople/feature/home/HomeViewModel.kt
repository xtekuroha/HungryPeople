package io.github.tekuroha.hungrypeople.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.tekuroha.hungrypeople.core.model.RestaurantSchedule
import io.github.tekuroha.hungrypeople.data.menu.MenuRepository
import java.time.Clock
import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private val menuRepository: MenuRepository,
    private val schedule: RestaurantSchedule,
    private val clock: Clock
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = flow {
        while (true) {
            emit(buildState())
            // One-minute precision is sufficient for the opening status.
            delay(60_000)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildState()
    )

    private fun buildState() = HomeUiState(
        status = schedule.statusAt(ZonedDateTime.now(clock)),
        highlights = menuRepository.homeHighlights(),
        categories = menuRepository.categories
    )
}
