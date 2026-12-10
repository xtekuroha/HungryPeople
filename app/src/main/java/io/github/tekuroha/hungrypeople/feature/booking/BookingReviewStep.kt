package io.github.tekuroha.hungrypeople.feature.booking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.tekuroha.hungrypeople.core.common.fullDateLabel
import io.github.tekuroha.hungrypeople.core.common.timeLabel
import io.github.tekuroha.hungrypeople.core.designsystem.component.PrimaryButton
import io.github.tekuroha.hungrypeople.core.designsystem.component.SecondaryButton
import io.github.tekuroha.hungrypeople.core.designsystem.theme.BrandColors
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing
import io.github.tekuroha.hungrypeople.core.model.RestaurantInfo

@Composable
fun BookingReviewStep(
    state: BookingUiState,
    onBack: () -> Unit,
    onSubmit: () -> Unit
) {
    val summary = state.selectedSlot?.let { slot ->
        BookingSummaryUi(
            guests = state.guests,
            date = slot.start.toLocalDate(),
            time = slot.start.toLocalTime().timeLabel(),
            name = state.name.trim(),
            email = state.email.trim(),
            phone = state.phone.trim()
        )
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.screen, vertical = Spacing.md)
    ) {
        Text("CHECK YOUR REQUEST", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(7.dp))
        Text(
            "You are sending a table request, not a confirmed reservation.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(20.dp))
        if (summary != null) {
            BookingSummaryCard(summary)
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "By sending this request you agree that the restaurant may use these details to respond. The app does not check table availability.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(26.dp))
        PrimaryButton(
            text = "SEND REQUEST",
            onClick = onSubmit,
            loading = state.isSubmitting,
            loadingText = "SENDING…",
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(
            text = "EDIT DETAILS",
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun BookingSummaryCard(summary: BookingSummaryUi) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text("YOUR TABLE REQUEST", color = BrandColors.SignatureGold, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(10.dp))
            Text(
                text = summary.date.fullDateLabel(),
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${summary.time} · ${summary.guests} guests",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(Modifier.height(14.dp))
            SummaryRow("Name", summary.name)
            SummaryRow("Email", summary.email)
            SummaryRow("Phone", summary.phone)
            Spacer(Modifier.height(10.dp))
            Text(
                "Restaurant-local time · ${RestaurantInfo.zoneId.id}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            label,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(58.dp)
        )
        Text(
            value,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
    }
}
