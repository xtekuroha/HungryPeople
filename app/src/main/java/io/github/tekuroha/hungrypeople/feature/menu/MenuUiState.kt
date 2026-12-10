package io.github.tekuroha.hungrypeople.feature.menu

import androidx.compose.runtime.Immutable
import io.github.tekuroha.hungrypeople.core.model.Dish
import io.github.tekuroha.hungrypeople.core.model.MenuCategory

@Immutable
data class MenuUiState(
    val categories: List<MenuCategory>,
    val selectedCategoryId: String,
    val query: String,
    val dishes: List<Dish>,
    val isSearching: Boolean
) {
    val selectedCategory: MenuCategory?
        get() = categories.firstOrNull { it.id == selectedCategoryId }

    val resultTitle: String
        get() = if (isSearching) "Search results" else selectedCategory?.title.orEmpty()
}
