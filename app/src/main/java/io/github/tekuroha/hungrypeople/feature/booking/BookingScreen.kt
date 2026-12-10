package io.github.tekuroha.hungrypeople.feature.booking

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.tekuroha.hungrypeople.core.designsystem.component.RestaurantTopBar
import io.github.tekuroha.hungrypeople.core.designsystem.theme.BrandColors
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing

@Composable
fun BookingScreen(viewModel: BookingViewModel, onDone: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = state.step != BookingStep.WHEN || state.outcome != null) {
        when {
            state.outcome is BookingOutcomeUi.Success -> onDone()
            state.step == BookingStep.RESULT -> viewModel.editRequest()
            else -> viewModel.back()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        RestaurantTopBar(
            title = "RESERVE",
            eyebrow = "HUNGRY PEOPLE",
            onBack = when {
                state.outcome is BookingOutcomeUi.Success -> onDone
                state.step != BookingStep.WHEN -> viewModel::back
                else -> null
            }
        )
        if (state.step != BookingStep.RESULT) {
            BookingProgress(step = state.step)
        }
        AnimatedContent(
            targetState = state.step,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) },
            label = "bookingStep",
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { step ->
            when (step) {
                BookingStep.WHEN -> BookingWhenStep(
                    state = state,
                    onGuestsChange = viewModel::setGuests,
                    onDateSelected = viewModel::selectDate,
                    onSlotSelected = viewModel::selectSlot,
                    onContinue = viewModel::continueFromWhen
                )
                BookingStep.DETAILS -> BookingDetailsStep(
                    state = state,
                    onNameChange = viewModel::updateName,
                    onEmailChange = viewModel::updateEmail,
                    onPhoneChange = viewModel::updatePhone,
                    onBack = viewModel::back,
                    onContinue = viewModel::continueFromDetails
                )
                BookingStep.REVIEW -> BookingReviewStep(
                    state = state,
                    onBack = viewModel::back,
                    onSubmit = viewModel::submit
                )
                BookingStep.RESULT -> BookingResultContent(
                    state = state,
                    onDone = onDone,
                    onRetry = viewModel::retry,
                    onEdit = viewModel::editRequest,
                    onAnother = viewModel::startAnother
                )
            }
        }
    }
}

@Composable
private fun BookingProgress(step: BookingStep) {
    val current = when (step) {
        BookingStep.WHEN -> 0
        BookingStep.DETAILS -> 1
        BookingStep.REVIEW -> 2
        BookingStep.RESULT -> 2
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = Spacing.screen, vertical = Spacing.sm)
    ) {
        listOf("WHEN", "DETAILS", "REVIEW").forEachIndexed { index, label ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(
                            if (index <= current) BrandColors.SignatureGold
                            else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(50)
                        )
                )
                Text(
                    text = label,
                    color = if (index == current) MaterialTheme.colorScheme.onSurface
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 7.dp)
                )
            }
            if (index < 2) Box(modifier = Modifier.size(8.dp))
        }
    }
}
