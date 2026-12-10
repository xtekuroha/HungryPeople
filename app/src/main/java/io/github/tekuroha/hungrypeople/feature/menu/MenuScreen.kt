package io.github.tekuroha.hungrypeople.feature.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tekuroha.hungrypeople.R
import io.github.tekuroha.hungrypeople.core.designsystem.component.EmptyState
import io.github.tekuroha.hungrypeople.core.designsystem.component.RestaurantTopBar
import io.github.tekuroha.hungrypeople.core.designsystem.component.SelectableChip
import io.github.tekuroha.hungrypeople.core.designsystem.theme.BrandColors
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing
import io.github.tekuroha.hungrypeople.core.model.Dish

@Composable
fun MenuScreen(viewModel: MenuViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    var selectedDishId by rememberSaveable { mutableStateOf<String?>(null) }

    var previousListKey by rememberSaveable {
        mutableStateOf("${state.selectedCategoryId}|${state.isSearching}")
    }
    LaunchedEffect(state.selectedCategoryId, state.isSearching) {
        val listKey = "${state.selectedCategoryId}|${state.isSearching}"
        if (previousListKey != listKey) {
            listState.scrollToItem(0)
            previousListKey = listKey
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        RestaurantTopBar(
            title = "MENU",
            eyebrow = "HUNGRY PEOPLE"
        )
        OutlinedTextField(
            value = state.query,
            onValueChange = viewModel::onQueryChange,
            placeholder = {
                Text("Search dishes, ingredients…", style = MaterialTheme.typography.bodyMedium)
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = if (state.query.isNotEmpty()) {
                {
                    IconButton(onClick = viewModel::clearSearch) {
                        Icon(
                            painter = painterResource(R.drawable.ic_close),
                            contentDescription = "Clear search",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            } else null,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screen, vertical = Spacing.sm)
        )
        LazyRowCategories(
            state = state,
            onCategorySelected = viewModel::onCategorySelected
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
        if (state.dishes.isEmpty()) {
            EmptyState(
                title = if (state.isSearching) "Nothing on the menu for that search." else "This menu is empty.",
                message = "Try a different dish, ingredient or category.",
                actionLabel = if (state.isSearching) "Clear search" else null,
                onAction = if (state.isSearching) viewModel::clearSearch else null,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .testTag("menu_list"),
                contentPadding = PaddingValues(bottom = Spacing.xxl)
            ) {
                item {
                    Column(
                        modifier = Modifier.padding(
                            start = Spacing.screen,
                            end = Spacing.screen,
                            top = Spacing.md,
                            bottom = Spacing.sm
                        )
                    ) {
                        Text(
                            text = if (state.isSearching) {
                                "SEARCH · ${state.dishes.size} ${if (state.dishes.size == 1) "RESULT" else "RESULTS"}"
                            } else {
                                state.selectedCategory?.tagline?.uppercase() ?: "MENU"
                            },
                            color = BrandColors.SignatureGold,
                            style = MaterialTheme.typography.labelMedium
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = state.resultTitle,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }
                }
                items(state.dishes, key = { it.id }) { dish ->
                    DishRow(dish = dish, onClick = { selectedDishId = dish.id })
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
                        modifier = Modifier.padding(horizontal = Spacing.screen)
                    )
                }
            }
        }
    }

    val selectedDish = selectedDishId?.let { id ->
        state.dishes.firstOrNull { dish -> dish.id == id }
    }
    selectedDish?.let { dish ->
        DishDetailSheet(dish = dish, onDismiss = { selectedDishId = null })
    }
}

@Composable
private fun LazyRowCategories(
    state: MenuUiState,
    onCategorySelected: (String) -> Unit
) {
    androidx.compose.foundation.lazy.LazyRow(
        contentPadding = PaddingValues(horizontal = Spacing.screen),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = Spacing.sm)
    ) {
        items(state.categories, key = { it.id }) { category ->
            SelectableChip(
                label = category.title,
                selected = !state.isSearching && category.id == state.selectedCategoryId,
                onClick = { onCategorySelected(category.id) }
            )
        }
    }
}

@Composable
private fun DishRow(dish: Dish, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = Spacing.screen, vertical = 16.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dish.name,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = dish.description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.size(16.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = dish.priceLabel,
                color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(Modifier.height(6.dp))
            Icon(
                painter = painterResource(R.drawable.ic_arrow_right),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
