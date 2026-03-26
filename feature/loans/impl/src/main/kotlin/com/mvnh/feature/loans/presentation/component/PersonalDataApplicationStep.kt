package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.mvnh.core.ui.component.AutoCompleteTextField
import com.mvnh.core.ui.component.ContentSection
import com.mvnh.core.ui.component.LoanHubTextField
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.RussianPhoneNumberVisualTransformation
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.presentation.model.EmailSuggestionUiModel
import com.mvnh.feature.loans.presentation.model.FioSuggestionUiModel
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun PersonalDataApplicationStep(
    fullName: String,
    firstName: String,
    lastName: String,
    middleName: String,
    phoneNumber: String,
    email: String,
    snils: String,
    onFullNameChanged: (String) -> Unit,
    onFullNameSyncOnly: (String) -> Unit,
    onFirstNameChanged: (String) -> Unit,
    onLastNameChanged: (String) -> Unit,
    onMiddleNameChanged: (String) -> Unit,
    onPhoneNumberChanged: (String) -> Unit,
    onEmailChanged: (String) -> Unit,
    onSnilsChanged: (String) -> Unit,
    isAutoLoan: Boolean,
    fioSuggestions: ImmutableList<FioSuggestionUiModel>,
    emailSuggestions: ImmutableList<EmailSuggestionUiModel>,
    isLoadingFioSuggestions: Boolean,
    isLoadingLastNameSuggestions: Boolean,
    isLoadingFirstNameSuggestions: Boolean,
    isLoadingMiddleNameSuggestions: Boolean,
    isLoadingEmailSuggestions: Boolean,
    modifier: Modifier = Modifier,
    phoneError: UiText? = null,
    snilsError: UiText? = null,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.l),
        modifier = modifier
    ) {
        IdentityNameSection(
            fullName = fullName,
            firstName = firstName,
            lastName = lastName,
            middleName = middleName,
            onFullNameChanged = onFullNameChanged,
            onFullNameSyncOnly = onFullNameSyncOnly,
            onFirstNameChanged = onFirstNameChanged,
            onLastNameChanged = onLastNameChanged,
            onMiddleNameChanged = onMiddleNameChanged,
            modifier = Modifier.fillMaxWidth(),
            isSplitMode = isAutoLoan,
            fioSuggestions = fioSuggestions,
            isLoadingSuggestions = isLoadingFioSuggestions,
            isLoadingLastNameSuggestions = isLoadingLastNameSuggestions,
            isLoadingFirstNameSuggestions = isLoadingFirstNameSuggestions,
            isLoadingMiddleNameSuggestions = isLoadingMiddleNameSuggestions
        )

        ContentSection(
            title = UiText.Resource(R.string.your_phone_number),
            modifier = Modifier.fillMaxWidth()
        ) {
            LoanHubTextField(
                value = phoneNumber,
                onValueChange = onPhoneNumberChanged,
                label = UiText.Resource(R.string.phone_number_label),
                placeholder = {
                    Text(text = UiText.Resource(R.string.phone_number_placeholder).asString())
                },
                visualTransformation = RussianPhoneNumberVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.settings_phone_24px),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                errorText = phoneError,
                modifier = Modifier.fillMaxWidth()
            )
        }

        ContentSection(
            title = UiText.Resource(R.string.your_email),
            modifier = Modifier.fillMaxWidth()
        ) {
            AutoCompleteTextField(
                value = email,
                onValueChange = { newValue -> onEmailChanged(newValue) },
                suggestions = emailSuggestions,
                onSuggestionClick = { suggestion -> onEmailChanged(suggestion.value) },
                suggestionTitle = { it.value },
                keySelector = { it.value + it.hashCode() },
                label = UiText.Resource(R.string.email_label),
                placeholder = { Text(UiText.Resource(R.string.email_placeholder).asString()) },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.mail_24px),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                isLoading = isLoadingEmailSuggestions,
                modifier = Modifier.fillMaxWidth()
            )
        }

        SnilsSection(
            snils = snils,
            onSnilsChanged = onSnilsChanged,
            snilsError = snilsError,
            modifier = Modifier.fillMaxWidth()
        )
    }
}