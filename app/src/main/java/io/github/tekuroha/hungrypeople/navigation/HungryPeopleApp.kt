package io.github.tekuroha.hungrypeople.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import io.github.tekuroha.hungrypeople.HungryPeopleApplication
import io.github.tekuroha.hungrypeople.core.designsystem.component.BottomBarItem
import io.github.tekuroha.hungrypeople.core.designsystem.component.RestaurantBottomBar
import io.github.tekuroha.hungrypeople.core.designsystem.theme.BrandColors
import io.github.tekuroha.hungrypeople.di.AppViewModelFactory
import io.github.tekuroha.hungrypeople.feature.about.AboutScreen
import io.github.tekuroha.hungrypeople.feature.booking.BookingScreen
import io.github.tekuroha.hungrypeople.feature.booking.BookingViewModel
import io.github.tekuroha.hungrypeople.feature.home.HomeScreen
import io.github.tekuroha.hungrypeople.feature.home.HomeViewModel
import io.github.tekuroha.hungrypeople.feature.menu.MenuScreen
import io.github.tekuroha.hungrypeople.feature.menu.MenuViewModel

@Composable
fun HungryPeopleApp() {
    val context = LocalContext.current
    val container = (context.applicationContext as HungryPeopleApplication).container
    val factory = remember(container) { AppViewModelFactory(container) }
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route?.substringBefore("?")
    val selected = AppDestination.entries.firstOrNull { it.route == currentRoute }
        ?: AppDestination.Home

    fun navigateToTab(destination: AppDestination) {
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                RestaurantBottomBar(
                    items = AppDestination.entries.map {
                        BottomBarItem(route = it.route, label = it.label, iconRes = it.iconRes)
                    },
                    selectedRoute = selected.route,
                    onSelect = { item ->
                        AppDestination.entries.firstOrNull { it.route == item.route }
                            ?.let(::navigateToTab)
                    }
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = AppDestination.Home.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                enterTransition = {
                    fadeIn(tween(200)) + scaleIn(initialScale = 0.985f, animationSpec = tween(220))
                },
                exitTransition = { fadeOut(tween(120)) },
                popEnterTransition = { fadeIn(tween(200)) },
                popExitTransition = { fadeOut(tween(120)) }
            ) {
                composable(AppDestination.Home.route) {
                    val homeViewModel: HomeViewModel = viewModel(factory = factory)
                    HomeScreen(
                        viewModel = homeViewModel,
                        onBook = { navigateToTab(AppDestination.Book) },
                        onOpenMenu = { category -> navController.navigate(menuRoute(category)) },
                        onOpenAbout = { navigateToTab(AppDestination.About) }
                    )
                }
                composable(
                    route = MENU_ROUTE,
                    arguments = listOf(
                        navArgument("category") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        }
                    )
                ) {
                    val menuViewModel: MenuViewModel = viewModel(factory = factory)
                    MenuScreen(viewModel = menuViewModel)
                }
                composable(AppDestination.Book.route) {
                    val bookingViewModel: BookingViewModel = viewModel(factory = factory)
                    BookingScreen(
                        viewModel = bookingViewModel,
                        onDone = { navigateToTab(AppDestination.Home) }
                    )
                }
                composable(AppDestination.About.route) {
                    AboutScreen(onBook = { navigateToTab(AppDestination.Book) })
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(BrandColors.Obsidian)
        )
    }
}
