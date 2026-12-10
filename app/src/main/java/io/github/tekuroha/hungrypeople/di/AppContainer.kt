package io.github.tekuroha.hungrypeople.di

import io.github.tekuroha.hungrypeople.core.model.RestaurantInfo
import io.github.tekuroha.hungrypeople.data.booking.BookingRepository
import io.github.tekuroha.hungrypeople.data.booking.BookingRepositoryProvider
import io.github.tekuroha.hungrypeople.data.menu.MenuRepository
import java.time.Clock

class AppContainer {
    val menuRepository = MenuRepository()
    val bookingRepository: BookingRepository = BookingRepositoryProvider.create()
    val clock: Clock = Clock.system(RestaurantInfo.zoneId)
}
