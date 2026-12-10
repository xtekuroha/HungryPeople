package io.github.tekuroha.hungrypeople.data.menu

import io.github.tekuroha.hungrypeople.core.model.Dish
import io.github.tekuroha.hungrypeople.core.model.MenuCategory

internal object MenuCatalog {

    val categories: List<MenuCategory> = listOf(
        category(
            id = "soup",
            title = "SOUP",
            tagline = "Slow-simmered bowls",
            dishes = listOf(
                dish("french-onion", "soup", "French Onion Soup", 1099, "Caramelised onions, rich broth and melted cheese."),
                dish("tomato-bisque", "soup", "Tomato Bisque", 899, "Creamy tomato bisque with a basil garnish."),
                dish("lobster-bisque", "soup", "Lobster Bisque", 1299, "Rich bisque with chunks of lobster meat."),
                dish("minestrone", "soup", "Minestrone", 999, "Hearty Italian vegetable soup with pasta."),
                dish("clam-chowder", "soup", "Clam Chowder", 1199, "New England style chowder with fresh clams.")
            )
        ),
        category(
            id = "pizza",
            title = "PIZZA",
            tagline = "From the oven",
            dishes = listOf(
                dish("margherita", "pizza", "Margherita Pizza", 1399, "Fresh mozzarella, tomato and basil."),
                dish("pepperoni", "pizza", "Pepperoni Pizza", 1299, "Tomato sauce, mozzarella and pepperoni."),
                dish("vegetarian", "pizza", "Vegetarian Pizza", 1199, "Assorted vegetables and melted cheese."),
                dish("bbq-chicken", "pizza", "BBQ Chicken Pizza", 1499, "Tangy barbecue sauce and grilled chicken."),
                dish("hawaiian", "pizza", "Hawaiian Pizza", 1299, "Pineapple, ham and mozzarella.")
            )
        ),
        category(
            id = "pasta",
            title = "PASTA",
            tagline = "Rolled and finished to order",
            dishes = listOf(
                dish("spaghetti-bolognese", "pasta", "Spaghetti Bolognese", 1599, "Spaghetti with a traditional Italian meat sauce."),
                dish("fettuccine-alfredo", "pasta", "Fettuccine Alfredo", 1499, "Fettuccine in a creamy parmesan sauce."),
                dish("penne-arrabbiata", "pasta", "Penne Arrabbiata", 1299, "Penne, tomatoes and a gentle chilli heat."),
                dish("lasagna", "pasta", "Lasagna", 1699, "Layers of pasta, meat sauce and cheese."),
                dish("carbonara", "pasta", "Carbonara", 1399, "Spaghetti, bacon, egg and parmesan.")
            )
        ),
        category(
            id = "dessert",
            title = "DESSERT",
            tagline = "A sweet finish",
            dishes = listOf(
                dish("tiramisu", "dessert", "Tiramisu", 899, "Coffee-soaked ladyfingers and mascarpone cream."),
                dish("cheesecake", "dessert", "Cheesecake", 799, "New York style cheesecake with strawberries."),
                dish("chocolate-cake", "dessert", "Chocolate Cake", 999, "Chocolate cake with a rich ganache frosting."),
                dish("apple-pie", "dessert", "Apple Pie", 899, "Homemade apple pie with a flaky crust."),
                dish("panna-cotta", "dessert", "Panna Cotta", 899, "Vanilla panna cotta with raspberry coulis.")
            )
        ),
        category(
            id = "wine",
            title = "WINE",
            tagline = "Bottles for the table",
            dishes = listOf(
                dish("cabernet", "wine", "Cabernet Sauvignon", 2999, "Full-bodied with rich dark fruit."),
                dish("chardonnay", "wine", "Chardonnay", 2499, "Buttery, with hints of vanilla and oak."),
                dish("merlot", "wine", "Merlot", 2799, "Smooth plum and berry flavours."),
                dish("pinot-noir", "wine", "Pinot Noir", 2699, "Cherry and spice notes."),
                dish("sauvignon-blanc", "wine", "Sauvignon Blanc", 2299, "Crisp citrus and tropical fruit.")
            )
        ),
        category(
            id = "beer",
            title = "BEER",
            tagline = "Cold and easy",
            dishes = listOf(
                dish("ipa", "beer", "IPA", 799, "Hoppy, with bright citrus notes."),
                dish("stout", "beer", "Stout", 699, "Dark and rich with chocolate and coffee."),
                dish("pilsner", "beer", "Pilsner", 599, "Crisp and refreshing with balanced malt."),
                dish("wheat-beer", "beer", "Wheat Beer", 699, "Light and wheaty with citrus spice."),
                dish("pale-ale", "beer", "Pale Ale", 699, "Balanced malt and hop character.")
            )
        ),
        category(
            id = "drinks",
            title = "DRINKS",
            tagline = "Cocktails and classics",
            dishes = listOf(
                dish("mojito", "drinks", "Mojito", 999, "Fresh mint, lime and rum."),
                dish("old-fashioned", "drinks", "Old Fashioned", 1099, "Bourbon, sugar and bitters."),
                dish("moscow-mule", "drinks", "Moscow Mule", 899, "Vodka, ginger beer and lime."),
                dish("gin-tonic", "drinks", "Gin and Tonic", 899, "Gin, tonic water and lime."),
                dish("pina-colada", "drinks", "Pina Colada", 999, "Coconut cream and pineapple.")
            )
        )
    )

    private fun category(
        id: String,
        title: String,
        tagline: String,
        dishes: List<Dish>
    ) = MenuCategory(id = id, title = title, tagline = tagline, dishes = dishes)

    private fun dish(
        id: String,
        category: String,
        name: String,
        priceCents: Int,
        description: String
    ) = Dish(
        id = id,
        categoryId = category,
        name = name,
        description = description,
        priceCents = priceCents
    )
}
