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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import com.mvnh.core.common.util.capitalizeWord
import com.mvnh.core.ui.component.AutoCompleteTextField
import com.mvnh.core.ui.component.ContentSection
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.presentation.model.FioSuggestionUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

@Composable
internal fun IdentityNameSection(
    fullName: String,
    firstName: String,
    lastName: String,
    middleName: String,
    onFullNameChanged: (String) -> Unit,
    onFullNameSyncOnly: (String) -> Unit,
    onFirstNameChanged: (String) -> Unit,
    onLastNameChanged: (String) -> Unit,
    onMiddleNameChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    isSplitMode: Boolean = false,
    fioSuggestions: ImmutableList<FioSuggestionUiModel> = persistentListOf(),
    isLoadingSuggestions: Boolean = false,
    isLoadingLastNameSuggestions: Boolean = false,
    isLoadingFirstNameSuggestions: Boolean = false,
    isLoadingMiddleNameSuggestions: Boolean = false
) {
    ContentSection(
        title = UiText.Resource(R.string.what_is_your_full_name),
        modifier = modifier
    ) {
        if (isSplitMode) {
            SplitNameFields(
                firstName = firstName,
                lastName = lastName,
                middleName = middleName,
                suggestions = fioSuggestions,
                isLoadingLastName = isLoadingLastNameSuggestions,
                isLoadingFirstName = isLoadingFirstNameSuggestions,
                isLoadingMiddleName = isLoadingMiddleNameSuggestions,
                onFirstNameChanged = onFirstNameChanged,
                onLastNameChanged = onLastNameChanged,
                onMiddleNameChanged = onMiddleNameChanged,
                onFullNameSync = { first, last, middle ->
                    val combined = listOf(last, first, middle)
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                    onFullNameSyncOnly(combined)
                },
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            AutoCompleteTextField(
                value = fullName,
                onValueChange = { newValue ->
                    if (newValue.all { it.isLetter() || it.isWhitespace() }) {
                        val capitalized = newValue.split(" ").joinToString(" ") { word ->
                            word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                        }
                        onFullNameChanged(capitalized)
                    }
                },
                suggestions = fioSuggestions,
                onSuggestionClick = { suggestion ->
                    val parts = suggestion.value.split(" ").filter { it.isNotBlank() }
                    val wordsInField = fullName.trim().split("\\s+".toRegex()).size

                    val valueWithSpace = when (wordsInField) {
                        1 -> suggestion.value + " "
                        2 -> if (parts.size > 2) suggestion.value + " " else suggestion.value
                        else -> suggestion.value
                    }

                    onFullNameChanged(valueWithSpace)
                    suggestion.firstName?.let { onFirstNameChanged(it) }
                    suggestion.lastName?.let { onLastNameChanged(it) }
                    suggestion.middleName?.let { onMiddleNameChanged(it) }
                },
                suggestionTitle = { it.value },
                keySelector = { it.value + it.hashCode() },
                label = UiText.Resource(R.string.fio_label),
                placeholder = { Text(UiText.Resource(R.string.fio_placeholder).asString()) },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                    keyboardType = KeyboardType.Text
                ),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.person_24px),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                isLoading = isLoadingSuggestions,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SplitNameFields(
    firstName: String,
    lastName: String,
    middleName: String,
    suggestions: ImmutableList<FioSuggestionUiModel>,
    isLoadingLastName: Boolean,
    isLoadingFirstName: Boolean,
    isLoadingMiddleName: Boolean,
    onFirstNameChanged: (String) -> Unit,
    onLastNameChanged: (String) -> Unit,
    onMiddleNameChanged: (String) -> Unit,
    onFullNameSync: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m),
        modifier = modifier.fillMaxWidth()
    ) {
        AutoCompleteTextField(
            value = lastName,
            onValueChange = { newValue ->
                val cap = capitalizeWord(newValue)
                onLastNameChanged(cap)
                onFullNameSync(firstName, cap, middleName)
            },
            suggestions = suggestions,
            onSuggestionClick = { suggestion ->
                val newLast = suggestion.lastName ?: suggestion.value.split(" ").getOrNull(0) ?: ""
                onLastNameChanged(newLast)

                if (!suggestion.firstName.isNullOrBlank()) {
                    onFirstNameChanged(suggestion.firstName)
                }
                onFullNameSync(
                    suggestion.firstName ?: firstName,
                    newLast,
                    suggestion.middleName ?: middleName
                )
            },
            suggestionTitle = {
                it.lastName ?: it.value
            },
            suggestionSubtitle = {
                if (it.lastName != it.value) it.value else null
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Text
            ),
            keySelector = { "last_${it.value}" },
            label = UiText.Resource(R.string.last_name_label),
            isLoading = isLoadingLastName
        )

        AutoCompleteTextField(
            value = firstName,
            onValueChange = {
                val cap = capitalizeWord(it)
                onFirstNameChanged(cap)
                onFullNameSync(cap, lastName, middleName)
            },
            suggestions = suggestions,
            onSuggestionClick = { suggestion ->
                val newFirst =
                    suggestion.firstName ?: suggestion.value.split(" ").getOrNull(1) ?: ""
                onFirstNameChanged(newFirst)
                onFullNameSync(newFirst, lastName, middleName)
            },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Text
            ),
            suggestionTitle = { it.firstName ?: it.value },
            suggestionSubtitle = { if (it.firstName != it.value) it.value else null },
            keySelector = { "first_${it.value}" },
            label = UiText.Resource(R.string.first_name_label),
            isLoading = isLoadingFirstName
        )

        AutoCompleteTextField(
            value = middleName,
            onValueChange = {
                val cap = capitalizeWord(it)
                onMiddleNameChanged(cap)
                onFullNameSync(firstName, lastName, cap)
            },
            suggestions = suggestions,
            onSuggestionClick = { suggestion ->
                val newMiddle =
                    suggestion.middleName ?: suggestion.value.split(" ").getOrNull(2) ?: ""
                onMiddleNameChanged(newMiddle)
                onFullNameSync(firstName, lastName, newMiddle)
            },

            suggestionTitle = { it.middleName ?: it.value },
            keySelector = { "middle_${it.value}" },
            label = UiText.Resource(R.string.middle_name_label),
            isLoading = isLoadingMiddleName,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next,
                keyboardType = KeyboardType.Text
            ),
        )
    }
}
