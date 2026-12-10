package io.github.tekuroha.hungrypeople.core.model

import java.util.Locale

data class Dish(
    val id: String,
    val categoryId: String,
    val name: String,
    val description: String,
    val priceCents: Int
) {
    val priceLabel: String
        get() = String.format(Locale.US, "$%.2f", priceCents / 100.0)
}

data class MenuCategory(
    val id: String,
    val title: String,
    val tagline: String,
    val dishes: List<Dish>
)
