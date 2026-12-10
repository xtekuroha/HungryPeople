package io.github.tekuroha.hungrypeople.feature.home

import io.github.tekuroha.hungrypeople.core.model.RestaurantInfo
import io.github.tekuroha.hungrypeople.data.menu.MenuRepository
import java.time.Clock
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeViewModelTest {

    @Test
    fun `initial state exposes real menu data and restaurant status`() {
        val clock = Clock.fixed(Instant.parse("2026-12-09T19:30:00Z"), RestaurantInfo.zoneId)
        val viewModel = HomeViewModel(MenuRepository(), RestaurantInfo.schedule, clock)
        val state = viewModel.uiState.value
        assertEquals(3, state.highlights.size)
        assertEquals(7, state.categories.size)
        assertTrue(state.status is io.github.tekuroha.hungrypeople.core.model.RestaurantStatus.Open)
    }
}
