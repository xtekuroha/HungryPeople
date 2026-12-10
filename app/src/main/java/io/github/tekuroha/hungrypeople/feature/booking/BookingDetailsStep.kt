package io.github.tekuroha.hungrypeople.feature.booking

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import io.github.tekuroha.hungrypeople.core.common.fullDateLabel
import io.github.tekuroha.hungrypeople.core.common.timeLabel
import io.github.tekuroha.hungrypeople.core.designsystem.component.PrimaryButton
import io.github.tekuroha.hungrypeople.core.designsystem.component.SecondaryButton
import io.github.tekuroha.hungrypeople.core.designsystem.theme.Spacing

@Composable
fun BookingDetailsStep(
    state: BookingUiState,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPhoneChange: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val validation = state.contactValidation
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = Spacing.screen, vertical = Spacing.md)
    ) {
        Text("YOUR DETAILS", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(7.dp))
        Text(
            "A name, an e-mail and a phone number the restaurant can use to reply.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(18.dp))
        SelectionLine(state)
        Spacer(Modifier.height(22.dp))
        ContactField(
            value = state.name,
            onValueChange = onNameChange,
            label = "Name",
            placeholder = "How should we call you?",
            error = if (state.showValidation && !validation.nameValid) "Please enter your name." else null,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) })
        )
        Spacer(Modifier.height(12.dp))
        ContactField(
            value = state.email,
            onValueChange = onEmailChange,
            label = "Email",
            placeholder = "name@example.com",
            error = if (state.showValidation && !validation.emailValid) "Enter a valid e-mail address." else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) })
        )
        Spacer(Modifier.height(12.dp))
        ContactField(
            value = state.phone,
            onValueChange = onPhoneChange,
            label = "Phone",
            placeholder = "+40 729 131 637",
            error = if (state.showValidation && !validation.phoneValid) "Enter a phone number with 8–15 digits and a country code." else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
        )
        Spacer(Modifier.height(26.dp))
        PrimaryButton(
            text = "REVIEW REQUEST",
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(10.dp))
        SecondaryButton(
            text = "BACK",
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun SelectionLine(state: BookingUiState) {
    val slot = state.selectedSlot ?: return
    Text(
        text = "${slot.start.toLocalDate().fullDateLabel()} · ${slot.start.toLocalTime().timeLabel()} · ${state.guests} guests",
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium
    )
}

@Composable
private fun ContactField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    error: String?,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        isError = error != null,
        supportingText = if (error != null) {
            { Text(error, style = MaterialTheme.typography.bodySmall) }
        } else null,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
}
