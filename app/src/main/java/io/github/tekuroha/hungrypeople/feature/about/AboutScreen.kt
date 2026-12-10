package io.github.tekuroha.hungrypeople.feature.about

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import io.github.tekuroha.hungrypeople.core.common.openDialer
import io.github.tekuroha.hungrypeople.R
import io.github.tekuroha.hungrypeople.core.designsystem.component.RestaurantTopBar
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing
import io.github.tekuroha.hungrypeople.core.model.RestaurantInfo

@Composable
fun AboutScreen(onBook: () -> Unit) {
    val context = LocalContext.current
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(bottom = Spacing.xxl)
    ) {
        item {
            RestaurantTopBar(
                title = "ABOUT",
                eyebrow = "HUNGRY PEOPLE",
                actions = {
                    IconButton(
                        onClick = { context.openDialer(RestaurantInfo.phoneDial) }
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_phone),
                            contentDescription = "Call Hungry People"
                        )
                    }
                }
            )
        }
        item { AboutHero() }
        item { AboutIntro() }
        item { EditorialStorySection() }
        item { GallerySection() }
        item { PrivateEventsSection() }
        item { HoursAndContactSection(onBook = onBook) }
    }
}
