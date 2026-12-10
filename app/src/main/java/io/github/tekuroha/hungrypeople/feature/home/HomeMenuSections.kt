package io.github.tekuroha.hungrypeople.feature.home

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.tekuroha.hungrypeople.core.designsystem.component.SelectableChip
import io.github.tekuroha.hungrypeople.core.designsystem.component.TextAction
import io.github.tekuroha.hungrypeople.core.designsystem.theme.BrandColors
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing
import io.github.tekuroha.hungrypeople.core.model.Dish
import io.github.tekuroha.hungrypeople.core.model.MenuCategory
import java.util.Locale

@Composable
fun HighlightsSection(
    highlights: List<Dish>,
    onOpenMenu: (categoryId: String?) -> Unit
) {
    Column(modifier = Modifier.padding(top = Spacing.xl)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screen),
            verticalAlignment = Alignment.Bottom
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("FROM THE MENU", color = BrandColors.SignatureGold, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(6.dp))
                Text("A taste of the evening.", style = MaterialTheme.typography.headlineMedium)
            }
            TextAction(
                text = "VIEW ALL",
                onClick = { onOpenMenu(null) }
            )
        }
        Spacer(Modifier.height(16.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = Spacing.screen),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(highlights, key = { it.id }) { dish ->
                HighlightCard(dish = dish, onClick = { onOpenMenu(dish.categoryId) })
            }
        }
    }
}

@Composable
private fun HighlightCard(dish: Dish, onClick: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .width(255.dp)
            .height(174.dp)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = dish.categoryId.uppercase(Locale.ENGLISH),
                color = BrandColors.SignatureGold,
                style = MaterialTheme.typography.labelSmall
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = dish.name,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.headlineSmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = dish.description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = dish.priceLabel,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun CategoryRail(categories: List<MenuCategory>, onOpenCategory: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = Spacing.screen),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = Spacing.md, bottom = Spacing.xl)
    ) {
        items(categories, key = { it.id }) { category ->
            SelectableChip(
                label = category.title,
                selected = false,
                onClick = { onOpenCategory(category.id) }
            )
        }
    }
}
