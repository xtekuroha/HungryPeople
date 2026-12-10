package io.github.tekuroha.hungrypeople.feature.menu

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import io.github.tekuroha.hungrypeople.data.menu.MenuRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MenuViewModel(
    private val repository: MenuRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private var selectedCategoryId: String = savedStateHandle.get<String>(KEY_CATEGORY)
        ?.takeIf { repository.category(it) != null }
        ?: savedStateHandle.get<String>(NAV_CATEGORY)
            ?.takeIf { repository.category(it) != null }
        ?: repository.categories.first().id
    private var query: String = savedStateHandle.get<String>(KEY_QUERY).orEmpty()

    private val _uiState = MutableStateFlow(buildState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    fun onQueryChange(value: String) {
        query = value
        savedStateHandle[KEY_QUERY] = value
        _uiState.value = buildState()
    }

    fun onCategorySelected(categoryId: String) {
        if (repository.category(categoryId) == null) return
        selectedCategoryId = categoryId
        query = ""
        savedStateHandle[KEY_CATEGORY] = categoryId
        savedStateHandle[KEY_QUERY] = ""
        _uiState.value = buildState()
    }

    fun clearSearch() {
        query = ""
        savedStateHandle[KEY_QUERY] = ""
        _uiState.value = buildState()
    }

    private fun buildState(): MenuUiState {
        val isSearching = query.isNotBlank()
        val dishes = if (isSearching) repository.search(query) else repository.dishesFor(selectedCategoryId)
        return MenuUiState(
            categories = repository.categories,
            selectedCategoryId = selectedCategoryId,
            query = query,
            dishes = dishes,
            isSearching = isSearching
        )
    }

    private companion object {
        const val NAV_CATEGORY = "category"
        const val KEY_CATEGORY = "selected_category"
        const val KEY_QUERY = "query"
    }
}
