package io.github.tekuroha.hungrypeople.core.designsystem.component

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.tekuroha.hungrypeople.core.designsystem.theme.BrandColors

data class BottomBarItem(
    val route: String,
    val label: String,
    @DrawableRes val iconRes: Int
)

@Composable
fun RestaurantBottomBar(
    items: List<BottomBarItem>,
    selectedRoute: String,
    onSelect: (BottomBarItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val compactHeight = LocalConfiguration.current.screenHeightDp < 500
    Surface(
        color = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline, thickness = 1.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(if (compactHeight) 56.dp else 66.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEach { item ->
                    BottomBarTab(
                        item = item,
                        selected = item.route == selectedRoute,
                        onClick = { onSelect(item) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomBarTab(
    item: BottomBarItem,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val color by animateColorAsState(
        targetValue = if (selected) BrandColors.SignatureGold else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(180),
        label = "bottomItemColor"
    )
    val iconAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0.72f,
        animationSpec = tween(180),
        label = "bottomItemAlpha"
    )
    Box(
        modifier = modifier
            .testTag("tab_${item.route}")
            .clickable(
                role = Role.Tab,
                onClick = onClick
            )
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .width(22.dp)
                    .height(2.dp)
                    .background(if (selected) BrandColors.SignatureGold else Color.Transparent)
            )
            Spacer(Modifier.height(7.dp))
            Icon(
                painter = painterResource(item.iconRes),
                contentDescription = null,
                tint = color,
                modifier = Modifier
                    .size(22.dp)
                    .alpha(iconAlpha)
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = item.label,
                color = color,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
