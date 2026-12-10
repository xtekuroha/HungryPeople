package io.github.tekuroha.hungrypeople.data.menu

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MenuRepositoryTest {

    private val repository = MenuRepository()

    @Test
    fun `catalogue has stable shape`() {
        assertEquals(7, repository.categories.size)
        assertTrue(repository.categories.all { it.dishes.size == 5 })
        assertEquals(35, repository.allDishes.size)
    }

    @Test
    fun `search covers names descriptions and categories`() {
        assertEquals(listOf("Tiramisu"), repository.search("mascarpone").map { it.name })
        assertTrue(repository.search("Pizza").isNotEmpty())
        assertTrue(repository.search("PIZZA").all { it.categoryId == "pizza" })
        assertTrue(repository.search("").isEmpty())
    }

    @Test
    fun `home highlights are real catalogue dishes`() {
        assertEquals(
            listOf("margherita", "carbonara", "tiramisu"),
            repository.homeHighlights().map { it.id }
        )
    }
}
