package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.mvnh.core.ui.util.DateVisualTransformation
import com.mvnh.core.ui.util.DepartmentCodeVisualTransformation
import com.mvnh.core.ui.util.PassportVisualTransformation
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.presentation.model.AddressUiModel
import com.mvnh.feature.loans.presentation.model.FmsUnitUiModel
import kotlinx.collections.immutable.ImmutableList

@Composable
internal fun PassportDataApplicationStep(
    passportSeriesNumber: String,
    issuedBy: String,
    issueDate: String,
    departmentCode: String,
    registrationAddress: String,
    onPassportSeriesNumberChanged: (String) -> Unit,
    onIssuedByChanged: (String) -> Unit,
    onIssueDateChanged: (String) -> Unit,
    onDepartmentCodeChanged: (String) -> Unit,
    onRegistrationAddressChanged: (String) -> Unit,
    fmsUnitSuggestions: ImmutableList<FmsUnitUiModel>,
    addressSuggestions: ImmutableList<AddressUiModel>,
    isLoadingFmsUnitSuggestions: Boolean,
    isLoadingAddressSuggestions: Boolean,
    onFmsUnitSuggestionSelected: (FmsUnitUiModel) -> Unit,
    onAddressSuggestionSelected: (AddressUiModel) -> Unit,
    modifier: Modifier = Modifier,
    passportSeriesNumberError: UiText? = null,
    departmentCodeError: UiText? = null,
    issueDateError: UiText? = null
) {
    ContentSection(
        title = UiText.Resource(R.string.passport_data),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m),
            modifier = Modifier.fillMaxWidth()
        ) {
            PassportSeriesNumberField(
                value = passportSeriesNumber,
                onValueChange = onPassportSeriesNumberChanged,
                errorText = passportSeriesNumberError
            )

            DepartmentCodeAndIssueDateRow(
                departmentCode = departmentCode,
                onDepartmentCodeChanged = onDepartmentCodeChanged,
                departmentCodeError = departmentCodeError,
                issueDate = issueDate,
                onIssueDateChanged = onIssueDateChanged,
                issueDateError = issueDateError
            )

            IssuedByField(
                issuedBy = issuedBy,
                onIssuedByChanged = onIssuedByChanged,
                fmsUnitSuggestions = fmsUnitSuggestions,
                isLoadingSuggestions = isLoadingFmsUnitSuggestions,
                onFmsUnitSuggestionSelected = onFmsUnitSuggestionSelected
            )

            RegistrationAddressField(
                registrationAddress = registrationAddress,
                onRegistrationAddressChanged = onRegistrationAddressChanged,
                addressSuggestions = addressSuggestions,
                isLoadingSuggestions = isLoadingAddressSuggestions,
                onAddressSuggestionSelected = onAddressSuggestionSelected
            )
        }
    }
}

@Composable
private fun PassportSeriesNumberField(
    value: String,
    onValueChange: (String) -> Unit,
    errorText: UiText?
) {
    LoanHubTextField(
        value = value,
        onValueChange = { input ->
            val clean = input.filter { it.isDigit() }.take(10)
            onValueChange(clean)
        },
        label = UiText.Resource(R.string.passport_series_number_label),
        placeholder = {
            Text(
                text = UiText.Resource(R.string.passport_series_number_placeholder).asString()
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.id_card_24px),
                contentDescription = null
            )
        },
        visualTransformation = PassportVisualTransformation(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Next
        ),
        errorText = errorText,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun DepartmentCodeAndIssueDateRow(
    departmentCode: String,
    onDepartmentCodeChanged: (String) -> Unit,
    departmentCodeError: UiText?,
    issueDate: String,
    onIssueDateChanged: (String) -> Unit,
    issueDateError: UiText?
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m),
        modifier = Modifier
            .height(IntrinsicSize.Max)
            .fillMaxWidth()
    ) {
        LoanHubTextField(
            value = departmentCode,
            onValueChange = { input ->
                val clean = input.filter { it.isDigit() }.take(6)
                onDepartmentCodeChanged(clean)
            },
            label = UiText.Resource(R.string.passport_department_code_label),
            placeholder = {
                Text(
                    text = UiText.Resource(R.string.passport_department_code_placeholder).asString()
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.database_search_24px),
                    contentDescription = null
                )
            },
            visualTransformation = DepartmentCodeVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            errorText = departmentCodeError,
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
        )

        LoanHubTextField(
            value = issueDate,
            onValueChange = { input ->
                val clean = input.filter { it.isDigit() }.take(8)
                onIssueDateChanged(clean)
            },
            label = UiText.Resource(R.string.passport_issue_date_label),
            placeholder = {
                Text(
                    text = UiText.Resource(R.string.passport_issue_date_placeholder).asString()
                )
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.date_range_24px),
                    contentDescription = null
                )
            },
            errorText = issueDateError,
            visualTransformation = DateVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
        )
    }
}

@Composable
private fun IssuedByField(
    issuedBy: String,
    onIssuedByChanged: (String) -> Unit,
    fmsUnitSuggestions: ImmutableList<FmsUnitUiModel>,
    isLoadingSuggestions: Boolean,
    onFmsUnitSuggestionSelected: (FmsUnitUiModel) -> Unit
) {
    AutoCompleteTextField(
        value = issuedBy,
        onValueChange = { newValue ->
            onIssuedByChanged(newValue.uppercase())
        },
        suggestions = fmsUnitSuggestions,
        onSuggestionClick = { suggestion ->
            onFmsUnitSuggestionSelected(suggestion)
        },
        suggestionTitle = { it.value },
        suggestionSubtitle = { it.code },
        keySelector = { it.value + it.code.hashCode() },
        label = UiText.Resource(R.string.passport_issued_by_label),
        placeholder = {
            Text(text = UiText.Resource(R.string.passport_issued_by_placeholder).asString())
        },
        leadingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.local_police_24px),
                contentDescription = null
            )
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next
        ),
        isLoading = isLoadingSuggestions,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun RegistrationAddressField(
    registrationAddress: String,
    onRegistrationAddressChanged: (String) -> Unit,
    addressSuggestions: ImmutableList<AddressUiModel>,
    isLoadingSuggestions: Boolean,
    onAddressSuggestionSelected: (AddressUiModel) -> Unit
) {
    AutoCompleteTextField(
        value = registrationAddress,
        onValueChange = onRegistrationAddressChanged,
        suggestions = addressSuggestions,
        onSuggestionClick = { suggestion ->
            onAddressSuggestionSelected(suggestion)
        },
        suggestionTitle = { it.value },
        suggestionSubtitle = { it.postalCode },
        keySelector = { it.value + it.postalCode.hashCode() },
        label = UiText.Resource(R.string.registration_address_label),
        placeholder = {
            Text(
                text = UiText.Resource(R.string.registration_address_placeholder).asString()
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(id = R.drawable.home_24px),
                contentDescription = null
            )
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Done
        ),
        isLoading = isLoadingSuggestions,
        modifier = Modifier.fillMaxWidth()
    )
}
