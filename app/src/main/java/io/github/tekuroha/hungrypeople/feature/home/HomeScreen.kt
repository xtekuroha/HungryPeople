package io.github.tekuroha.hungrypeople.feature.home

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import io.github.tekuroha.hungrypeople.core.common.openDialer
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tekuroha.hungrypeople.core.designsystem.component.SectionHeader
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing
import io.github.tekuroha.hungrypeople.core.model.RestaurantInfo

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onBook: () -> Unit,
    onOpenMenu: (categoryId: String?) -> Unit,
    onOpenAbout: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = Spacing.xxl)
    ) {
        item {
            HomeHero(
                status = state.status,
                onBook = onBook,
                onMenu = { onOpenMenu(null) }
            )
        }
        item {
            OpeningStatusStrip(
                status = state.status,
                onCall = { context.openDialer(RestaurantInfo.phoneDial) }
            )
        }
        item {
            HighlightsSection(
                highlights = state.highlights,
                onOpenMenu = onOpenMenu
            )
        }
        item {
            SectionHeader(
                eyebrow = "THE MENU",
                title = "Seven ways to start.",
                supportingText = "Browse by the kind of evening you have in mind.",
                modifier = Modifier.padding(horizontal = Spacing.screen)
            )
        }
        item {
            CategoryRail(
                categories = state.categories,
                onOpenCategory = onOpenMenu
            )
        }
        item {
            StorySection(onOpenAbout = onOpenAbout)
        }
        item {
            HomeFooterCta(onBook = onBook)
        }
    }
}
