package io.github.tekuroha.hungrypeople.feature.booking

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.tekuroha.hungrypeople.R
import io.github.tekuroha.hungrypeople.core.designsystem.component.PrimaryButton
import io.github.tekuroha.hungrypeople.core.designsystem.component.SecondaryButton
import io.github.tekuroha.hungrypeople.core.designsystem.component.TextAction
import io.github.tekuroha.hungrypeople.core.designsystem.theme.BrandColors
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing

@Composable
fun BookingResultContent(
    state: BookingUiState,
    onDone: () -> Unit,
    onRetry: () -> Unit,
    onEdit: () -> Unit,
    onAnother: () -> Unit
) {
    val outcome = state.outcome ?: return
    val success = outcome is BookingOutcomeUi.Success
    val demo = outcome is BookingOutcomeUi.DemoMode
    val summary = when (outcome) {
        is BookingOutcomeUi.Success -> outcome.summary
        is BookingOutcomeUi.DemoMode -> outcome.summary
        is BookingOutcomeUi.Failure -> outcome.summary
    }
    val icon = when {
        success -> R.drawable.ic_check
        demo -> R.drawable.ic_about
        else -> R.drawable.ic_warning
    }
    val iconColor = when {
        success -> BrandColors.SignatureGold
        demo -> BrandColors.SignatureGold
        else -> MaterialTheme.colorScheme.error
    }
    val eyebrow = when {
        success -> "REQUEST SENT"
        demo -> "DEMO MODE"
        else -> "REQUEST NOT SENT"
    }
    val title = when {
        success -> "The restaurant has your request."
        demo -> "This build is not connected to a restaurant."
        else -> "Something interrupted the request."
    }
    val message = when (outcome) {
        is BookingOutcomeUi.Success ->
            "Your table request is now stored. This app does not check live table availability; the restaurant can contact you using the details you provided."
        is BookingOutcomeUi.DemoMode ->
            "No Supabase project is configured, so your booking was NOT sent. You can review the request or return home."
        is BookingOutcomeUi.Failure -> when (outcome.reason) {
            "network" -> "We could not reach the server. Check your connection and try again. If the first attempt reached the server, retrying may create a duplicate request."
            else -> "We could not send the request. Try again. If the first attempt reached the server, retrying may create a duplicate request."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = Spacing.screen, vertical = Spacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            color = iconColor.copy(alpha = 0.12f),
            shape = CircleShape,
            modifier = Modifier.size(72.dp)
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.padding(20.dp)
            )
        }
        Spacer(Modifier.size(18.dp))
        Text(
            text = eyebrow,
            color = BrandColors.SignatureGold,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(10.dp))
        Text(
            text = message,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(22.dp))
        BookingSummaryCard(summary)
        Spacer(Modifier.size(24.dp))
        when {
            success -> {
                PrimaryButton(
                    text = "RETURN HOME",
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.size(10.dp))
                SecondaryButton(
                    text = "BOOK ANOTHER",
                    onClick = onAnother,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            demo -> {
                PrimaryButton(
                    text = "EDIT REQUEST",
                    onClick = onEdit,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.size(10.dp))
                SecondaryButton(
                    text = "RETURN HOME",
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            else -> {
                PrimaryButton(
                    text = "TRY AGAIN",
                    onClick = onRetry,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.size(10.dp))
                SecondaryButton(
                    text = "EDIT REQUEST",
                    onClick = onEdit,
                    modifier = Modifier.fillMaxWidth()
                )
                TextAction(
                    text = "RETURN HOME",
                    onClick = onDone,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        Spacer(Modifier.size(16.dp))
    }
}
