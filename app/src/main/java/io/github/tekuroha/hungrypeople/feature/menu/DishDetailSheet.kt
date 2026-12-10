package io.github.tekuroha.hungrypeople.feature.menu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.tekuroha.hungrypeople.core.designsystem.component.PrimaryButton
import io.github.tekuroha.hungrypeople.core.designsystem.theme.BrandColors
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing
import io.github.tekuroha.hungrypeople.core.model.Dish
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DishDetailSheet(dish: Dish, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = Spacing.screen, vertical = Spacing.md)
        ) {
            Text(
                text = dish.categoryId.uppercase(Locale.ENGLISH),
                color = BrandColors.SignatureGold,
                style = MaterialTheme.typography.labelMedium
            )
            Spacer(Modifier.size(8.dp))
            Row(verticalAlignment = Alignment.Top) {
                Text(
                    text = dish.name,
                    style = MaterialTheme.typography.headlineLarge,
                    modifier = Modifier.weight(1f),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.size(16.dp))
                Text(
                    text = dish.priceLabel,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.size(14.dp))
            Text(
                text = dish.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.size(20.dp))
            PrimaryButton(
                text = "BACK TO MENU",
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.size(12.dp))
        }
    }
}
