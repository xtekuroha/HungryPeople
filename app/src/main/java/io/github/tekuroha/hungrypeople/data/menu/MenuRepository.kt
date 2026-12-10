package io.github.tekuroha.hungrypeople.data.menu

import io.github.tekuroha.hungrypeople.core.model.Dish
import io.github.tekuroha.hungrypeople.core.model.MenuCategory

class MenuRepository {

    val categories: List<MenuCategory> = MenuCatalog.categories
    val allDishes: List<Dish> = categories.flatMap { it.dishes }

    private val categoryById = categories.associateBy { it.id }
    private val dishById = allDishes.associateBy { it.id }

    fun category(id: String): MenuCategory? = categoryById[id]

    fun dishesFor(categoryId: String): List<Dish> = categoryById[categoryId]?.dishes.orEmpty()

    fun dish(id: String): Dish? = dishById[id]

    fun search(query: String): List<Dish> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return emptyList()
        return allDishes.filter { dish ->
            dish.name.contains(normalized, ignoreCase = true) ||
                dish.description.contains(normalized, ignoreCase = true) ||
                categoryById[dish.categoryId]?.title?.contains(normalized, ignoreCase = true) == true
        }
    }

    fun homeHighlights(): List<Dish> = listOfNotNull(
        dish("margherita"),
        dish("carbonara"),
        dish("tiramisu")
    )
}
