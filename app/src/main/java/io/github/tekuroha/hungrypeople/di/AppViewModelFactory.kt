package io.github.tekuroha.hungrypeople.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import io.github.tekuroha.hungrypeople.core.model.RestaurantInfo
import io.github.tekuroha.hungrypeople.feature.booking.BookingViewModel
import io.github.tekuroha.hungrypeople.feature.home.HomeViewModel
import io.github.tekuroha.hungrypeople.feature.menu.MenuViewModel

class AppViewModelFactory(
    private val container: AppContainer
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        val savedStateHandle = extras.createSavedStateHandle()
        return when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) -> HomeViewModel(
                menuRepository = container.menuRepository,
                schedule = RestaurantInfo.schedule,
                clock = container.clock
            )

            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(
                repository = container.menuRepository,
                savedStateHandle = savedStateHandle
            )

            modelClass.isAssignableFrom(BookingViewModel::class.java) -> BookingViewModel(
                repository = container.bookingRepository,
                schedule = RestaurantInfo.schedule,
                clock = container.clock,
                savedStateHandle = savedStateHandle
            )

            else -> error("Unsupported ViewModel: ${modelClass.name}")
        } as T
    }
}
