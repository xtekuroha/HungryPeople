package io.github.tekuroha.hungrypeople.feature.menu

import androidx.lifecycle.SavedStateHandle
import io.github.tekuroha.hungrypeople.data.menu.MenuRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuViewModelTest {

    private val repository = MenuRepository()

    @Test
    fun `initial state shows first category`() {
        val viewModel = MenuViewModel(repository, SavedStateHandle())
        val state = viewModel.uiState.value
        assertEquals("soup", state.selectedCategoryId)
        assertEquals(5, state.dishes.size)
        assertTrue(!state.isSearching)
    }

    @Test
    fun `search filters across menu and keeps query in saved state`() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = MenuViewModel(repository, savedStateHandle)
        viewModel.onQueryChange("tiramisu")
        val state = viewModel.uiState.value
        assertEquals("Tiramisu", state.dishes.single().name)
        assertTrue(state.isSearching)
        assertEquals("tiramisu", savedStateHandle.get<String>("query"))
    }

    @Test
    fun `navigation category selects the requested menu section`() {
        val savedStateHandle = SavedStateHandle(mapOf("category" to "pizza"))
        val viewModel = MenuViewModel(repository, savedStateHandle)
        val state = viewModel.uiState.value
        assertEquals("pizza", state.selectedCategoryId)
        assertEquals(5, state.dishes.size)
        assertTrue(state.dishes.all { it.categoryId == "pizza" })
    }

    @Test
    fun `selecting category clears search`() {
        val viewModel = MenuViewModel(repository, SavedStateHandle())
        viewModel.onQueryChange("soup")
        viewModel.onCategorySelected("pizza")
        val state = viewModel.uiState.value
        assertEquals("pizza", state.selectedCategoryId)
        assertEquals("", state.query)
        assertEquals(5, state.dishes.size)
    }

    @Test
    fun `category survives view model recreation`() {
        val savedStateHandle = SavedStateHandle()
        MenuViewModel(repository, savedStateHandle).onCategorySelected("dessert")
        val recreated = MenuViewModel(repository, savedStateHandle)
        assertEquals("dessert", recreated.uiState.value.selectedCategoryId)
    }
}
