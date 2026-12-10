package io.github.tekuroha.hungrypeople.navigation

import android.net.Uri
import androidx.annotation.DrawableRes
import io.github.tekuroha.hungrypeople.R

enum class AppDestination(
    val route: String,
    val label: String,
    @DrawableRes val iconRes: Int
) {
    Home("home", "HOME", R.drawable.ic_home),
    Menu("menu", "MENU", R.drawable.ic_menu),
    Book("book", "BOOK", R.drawable.ic_book),
    About("about", "ABOUT", R.drawable.ic_about)
}

const val MENU_ROUTE = "menu?category={category}"

fun menuRoute(categoryId: String?): String =
    if (categoryId.isNullOrBlank()) "menu" else "menu?category=${Uri.encode(categoryId)}"
