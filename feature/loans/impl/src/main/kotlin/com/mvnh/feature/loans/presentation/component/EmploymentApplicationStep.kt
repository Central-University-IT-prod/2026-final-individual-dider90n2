package com.mvnh.feature.loans.presentation.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.mvnh.core.common.util.formatWithSpaces
import com.mvnh.core.ui.component.ContentSection
import com.mvnh.core.ui.component.LoanHubTextField
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.InnVisualTransformation
import com.mvnh.core.ui.util.ThousandSeparatorTransformation
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.api.model.Currency
import com.mvnh.feature.loans.presentation.model.PartyUiModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EmploymentApplicationStep(
    employerName: String,
    employerInn: String,
    personalInn: String,
    monthlyIncome: String,
    selectedCurrency: String,
    incomeInRub: Double?,
    foundParty: PartyUiModel?,
    isLoadingParty: Boolean,
    isConvertingCurrency: Boolean,
    onEmployerNameChanged: (String) -> Unit,
    onEmployerInnChanged: (String) -> Unit,
    onPersonalInnChanged: (String) -> Unit,
    onMonthlyIncomeChanged: (String) -> Unit,
    onCurrencyChanged: (String) -> Unit,
    employerInnError: UiText? = null,
    personalInnError: UiText? = null,
    modifier: Modifier = Modifier
) {
    ContentSection(
        title = UiText.Resource(R.string.employment_data),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m),
            modifier = Modifier.fillMaxWidth()
        ) {
            LoanHubTextField(
                value = employerInn,
                onValueChange = { input ->
                    val clean = input.filter { it.isDigit() }.take(12)
                    onEmployerInnChanged(clean)
                },
                label = UiText.Resource(R.string.employer_inn_label),
                placeholder = {
                    Text(text = UiText.Resource(R.string.employer_inn_placeholder).asString())
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.database_search_24px),
                        contentDescription = null
                    )
                },
                suffix = if (isLoadingParty) {
                    {
                        CircularProgressIndicator(
                            modifier = Modifier.size(MaterialTheme.dimens.l),
                            strokeWidth = MaterialTheme.dimens.xs,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                } else null,
                visualTransformation = InnVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                errorText = employerInnError,
                modifier = Modifier.fillMaxWidth()
            )

            AnimatedVisibility(visible = foundParty != null) {
                foundParty?.let { party ->
                    CompanyInfoCard(
                        party = party,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            LoanHubTextField(
                value = employerName,
                onValueChange = onEmployerNameChanged,
                label = UiText.Resource(R.string.employer_name_label),
                placeholder = {
                    Text(text = UiText.Resource(R.string.employer_name_placeholder).asString())
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.home_24px),
                        contentDescription = null
                    )
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            LoanHubTextField(
                value = personalInn,
                onValueChange = { input ->
                    val clean = input.filter { it.isDigit() }.take(12)
                    onPersonalInnChanged(clean)
                },
                label = UiText.Resource(R.string.personal_inn_label),
                placeholder = {
                    Text(text = UiText.Resource(R.string.personal_inn_placeholder).asString())
                },
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.credit_card_24px),
                        contentDescription = null
                    )
                },
                visualTransformation = InnVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                errorText = personalInnError,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m),
                modifier = Modifier.fillMaxWidth()
            ) {
                LoanHubTextField(
                    value = monthlyIncome,
                    onValueChange = { input ->
                        val clean = input.filter { it.isDigit() }
                        if (clean.length <= 9 && (clean.isEmpty() || clean.first() != '0')) {
                            onMonthlyIncomeChanged(clean)
                        }
                    },
                    label = UiText.Resource(R.string.monthly_income_label),
                    placeholder = {
                        Text(text = UiText.Resource(R.string.monthly_income_placeholder).asString())
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.payments_24px),
                            contentDescription = null
                        )
                    },
                    suffix = if (isConvertingCurrency) {
                        {
                            CircularProgressIndicator(
                                modifier = Modifier.size(MaterialTheme.dimens.l),
                                strokeWidth = MaterialTheme.dimens.xs,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    } else null,
                    visualTransformation = ThousandSeparatorTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    modifier = Modifier.weight(1f)
                )

                CurrencyDropdown(
                    selectedCurrency = selectedCurrency,
                    onCurrencySelected = onCurrencyChanged,
                    modifier = Modifier.weight(0.5f)
                )
            }

            AnimatedVisibility(visible = selectedCurrency != "RUB" && incomeInRub != null) {
                incomeInRub?.let { rubAmount ->
                    Text(
                        text = UiText.Resource(
                            R.string.income_in_rub,
                            listOf(rubAmount.toLong().formatWithSpaces(), Currency.RUB.symbol)
                        ).asString(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = MaterialTheme.dimens.s)
                    )
                }
            }
        }
    }
}

@Composable
private fun CompanyInfoCard(
    party: PartyUiModel,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.xs),
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.dimens.m)
        ) {
            Text(
                text = party.fullName ?: party.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            party.address?.let { address ->
                Text(
                    text = address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.m),
                verticalAlignment = Alignment.CenterVertically
            ) {
                party.status?.let { status ->
                    val statusText = when (status) {
                        "ACTIVE" -> UiText.Resource(R.string.company_status_active)
                        "LIQUIDATING" -> UiText.Resource(R.string.company_status_liquidating)
                        "LIQUIDATED" -> UiText.Resource(R.string.company_status_liquidated)
                        else -> UiText.Raw(status)
                    }
                    val statusColor = when (status) {
                        "ACTIVE" -> MaterialTheme.colorScheme.primary
                        "LIQUIDATING" -> MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                        "LIQUIDATED" -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Text(
                        text = statusText.asString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = statusColor
                    )
                }

                party.employeeCount?.let { count ->
                    Text(
                        text = UiText.Resource(R.string.employees_count, listOf(count)).asString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CurrencyDropdown(
    selectedCurrency: String,
    onCurrencySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val currencies = Currency.entries

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        LoanHubTextField(
            value = currencies.find { it.code == selectedCurrency }
                ?.let { "${it.symbol} ${it.code}" }
                ?: selectedCurrency,
            onValueChange = {},
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            currencies.forEach { currency ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = "${currency.symbol} ${currency.code}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    onClick = {
                        onCurrencySelected(currency.code)
                        expanded = false
                    }
                )
            }
        }
    }
}
