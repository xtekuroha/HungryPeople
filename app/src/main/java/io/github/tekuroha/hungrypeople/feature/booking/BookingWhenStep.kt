package io.github.tekuroha.hungrypeople.feature.booking

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.tekuroha.hungrypeople.R
import io.github.tekuroha.hungrypeople.core.common.BookingValidator
import io.github.tekuroha.hungrypeople.core.common.dateSelectorEyebrow
import io.github.tekuroha.hungrypeople.core.common.monthShort
import io.github.tekuroha.hungrypeople.core.common.timeLabel
import io.github.tekuroha.hungrypeople.core.designsystem.component.PrimaryButton
import io.github.tekuroha.hungrypeople.core.designsystem.component.SelectableChip
import io.github.tekuroha.hungrypeople.core.designsystem.theme.BrandColors
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing
import io.github.tekuroha.hungrypeople.core.model.BookingSlot
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookingWhenStep(
    state: BookingUiState,
    onGuestsChange: (Int) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onSlotSelected: (BookingSlot) -> Unit,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = Spacing.screen, vertical = Spacing.md)
    ) {
        Text(
            "WHEN ARE YOU COMING?",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(Modifier.height(7.dp))
        Text(
            "Choose a time that suits the evening. We will pass the request to the restaurant.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(24.dp))
        GuestStepper(
            guests = state.guests,
            onGuestsChange = onGuestsChange
        )
        Spacer(Modifier.height(28.dp))
        FormLabel("DATE")
        Spacer(Modifier.height(10.dp))
        if (state.days.isEmpty()) {
            Text("No restaurant hours are available right now.", color = MaterialTheme.colorScheme.error)
        } else {
            DateStrip(
                days = state.days.map { it.date },
                today = state.today,
                selectedDate = state.selectedDate,
                onDateSelected = onDateSelected
            )
        }
        Spacer(Modifier.height(24.dp))
        FormLabel("TIME")
        Spacer(Modifier.height(10.dp))
        if (state.slotsForSelectedDate.isEmpty()) {
            Text("Choose an available date first.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.slotsForSelectedDate.forEach { slot ->
                    SelectableChip(
                        label = slot.start.toLocalTime().timeLabel(),
                        selected = slot == state.selectedSlot,
                        onClick = { onSlotSelected(slot) }
                    )
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        state.slotError?.let { error ->
            Text(
                text = error,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(6.dp))
        }
        Text(
            "Shown times follow restaurant-local opening hours. Availability is confirmed after your request is received.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(Modifier.height(28.dp))
        PrimaryButton(
            text = "CONTINUE",
            onClick = onContinue,
            enabled = state.canContinueWithWhen,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun GuestStepper(guests: Int, onGuestsChange: (Int) -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("GUESTS", color = BrandColors.SignatureGold, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (guests == 1) "1 guest" else "$guests guests",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            IconButton(
                onClick = { onGuestsChange(guests - 1) },
                enabled = guests > BookingValidator.MIN_GUESTS,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_minus),
                    contentDescription = "Remove guest",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Text(
                text = guests.toString(),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(38.dp)
            )
            IconButton(
                onClick = { onGuestsChange(guests + 1) },
                enabled = guests < BookingValidator.MAX_GUESTS,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_plus),
                    contentDescription = "Add guest",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DateStrip(
    days: List<LocalDate>,
    today: LocalDate,
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate) -> Unit
) {
    val fontScale = LocalDensity.current.fontScale
    val chipWidth = (72f * fontScale.coerceAtLeast(1f)).dp
    androidx.compose.foundation.lazy.LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(days.size) { index ->
            val date = days[index]
            DateChip(
                date = date,
                today = today,
                width = chipWidth,
                selected = date == selectedDate,
                onClick = { onDateSelected(date) }
            )
        }
    }
}

@Composable
private fun DateChip(
    date: LocalDate,
    today: LocalDate,
    width: androidx.compose.ui.unit.Dp,
    selected: Boolean,
    onClick: () -> Unit
) {
    val container = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
    val content = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Surface(
        color = container,
        contentColor = content,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (selected) container else MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .width(width)
            .semantics {
                this.selected = selected
            }
            .clickable(role = Role.Button, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = dateSelectorEyebrow(date, today),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
            Text(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Normal,
                maxLines = 1
            )
            Text(
                text = date.monthShort(),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FormLabel(text: String) {
    Text(
        text = text,
        color = BrandColors.SignatureGold,
        style = MaterialTheme.typography.labelMedium,
        letterSpacing = 1.7.sp
    )
}
