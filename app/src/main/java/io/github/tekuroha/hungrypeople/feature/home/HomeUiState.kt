package io.github.tekuroha.hungrypeople.feature.home

import androidx.compose.runtime.Immutable
import io.github.tekuroha.hungrypeople.core.model.Dish
import io.github.tekuroha.hungrypeople.core.model.MenuCategory
import io.github.tekuroha.hungrypeople.core.model.RestaurantStatus

@Immutable
data class HomeUiState(
    val status: RestaurantStatus,
    val highlights: List<Dish>,
    val categories: List<MenuCategory>
)
