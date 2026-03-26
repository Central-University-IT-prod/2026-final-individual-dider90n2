package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import com.mvnh.core.common.util.formatWithSpaces
import com.mvnh.core.ui.component.AutoCompleteTextField
import com.mvnh.core.ui.component.ContentSection
import com.mvnh.core.ui.component.DashedDivider
import com.mvnh.core.ui.component.LoanHubTextField
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.ThousandSeparatorTransformation
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.api.model.LoanType
import com.mvnh.feature.loans.presentation.model.AddressUiModel
import com.mvnh.feature.loans.presentation.model.LoanUiModel
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList
import kotlin.math.roundToInt

@Composable
internal fun LoanCalculator(
    loanOption: LoanUiModel,
    amount: String,
    onAmountChanged: (String) -> Unit,
    termInMonths: Int,
    onTermChanged: (Int) -> Unit,
    monthlyPayment: Double,
    currencySymbol: String,
    loanType: LoanType,
    propertyAddress: String = "",
    onPropertyAddressChanged: (String) -> Unit = {},
    propertyAddressSuggestions: ImmutableList<AddressUiModel> = kotlinx.collections.immutable.persistentListOf(),
    isLoadingPropertyAddressSuggestions: Boolean = false,
    onPropertyAddressSuggestionSelected: (AddressUiModel) -> Unit = {},
    selectedCarBrand: String = "",
    onCarBrandChanged: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.l),
        modifier = modifier
    ) {
        MonthlyPaymentSection(
            monthlyPayment = monthlyPayment,
            currencySymbol = currencySymbol,
            modifier = Modifier.fillMaxWidth()
        )

        DashedDivider(thickness = MaterialTheme.dimens.xs)

        AmountSection(
            amount = amount,
            minAmount = loanOption.minAmount,
            maxAmount = loanOption.maxAmount,
            onAmountChange = onAmountChanged,
            modifier = Modifier.fillMaxWidth()
        )

        if (loanOption.type != LoanType.CARD) {
            LoanTermSection(
                termInMonths = termInMonths,
                onTermChange = onTermChanged,
                minTermMonths = loanOption.minLoanTermMonths!!,
                maxTermMonths = loanOption.maxLoanTermMonths!!,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (loanType == LoanType.MORTGAGE) {
            PropertyAddressSection(
                address = propertyAddress,
                onAddressChanged = onPropertyAddressChanged,
                suggestions = propertyAddressSuggestions,
                isLoading = isLoadingPropertyAddressSuggestions,
                onSuggestionSelected = onPropertyAddressSuggestionSelected,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (loanType == LoanType.CAR) {
            CarBrandSection(
                selectedBrand = selectedCarBrand,
                onBrandChanged = onCarBrandChanged,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MonthlyPaymentSection(
    monthlyPayment: Double,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    ContentSection(
        title = UiText.Resource(R.string.monthly_payment),
        modifier = modifier
    ) {
        LoanMonthlyPaymentCard(
            monthlyPayment = monthlyPayment,
            currencySymbol = currencySymbol,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AmountSection(
    amount: String,
    minAmount: Int,
    maxAmount: Int,
    onAmountChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val amountInt by remember(amount) {
        derivedStateOf { amount.replace(" ", "").toIntOrNull() ?: 0 }
    }
    val isError = amountInt < minAmount

    ContentSection(
        title = UiText.Resource(R.string.how_much_do_you_want_to_borrow),
        modifier = modifier
    ) {
        LoanHubTextField(
            value = TextFieldValue(
                text = amount,
                selection = TextRange(amount.length)
            ),
            onValueChange = onAmountChange,
            label = UiText.Resource(R.string.amount),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            isError = isError,
            errorText = if (isError) {
                UiText.Resource(
                    resId = R.string.amount_must_be_at_least,
                    args = listOf(minAmount.formatWithSpaces())
                )
            } else null,
            visualTransformation = ThousandSeparatorTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
        QuickAmountChips(
            currentAmount = amount,
            maxAmount = maxAmount,
            onAmountChange = onAmountChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = MaterialTheme.dimens.s)
        )
    }
}

@Composable
private fun LoanTermSection(
    termInMonths: Int,
    onTermChange: (Int) -> Unit,
    minTermMonths: Int,
    maxTermMonths: Int,
    modifier: Modifier = Modifier
) {
    ContentSection(
        title = {
            LoanTermTitle(termInMonths = termInMonths)
        },
        modifier = modifier
    ) {
        LoanTermSlider(
            termInMonths = termInMonths,
            onTermChange = onTermChange,
            minTermMonths = minTermMonths,
            maxTermMonths = maxTermMonths,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun LoanTermTitle(
    termInMonths: Int,
    modifier: Modifier = Modifier
) {
    val termValueBackgroundColor = MaterialTheme.colorScheme.surfaceContainer
    val termValueBackgroundCornerRadius =
        with(LocalDensity.current) { MaterialTheme.dimens.xl.toPx() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.s),
        modifier = modifier
    ) {
        Text(
            text = UiText.Resource(R.string.term).asString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.alignByBaseline()
        )
        Text(
            text = formatTermDisplay(termInMonths),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .drawBehind {
                    drawRoundRect(
                        color = termValueBackgroundColor,
                        cornerRadius = CornerRadius(termValueBackgroundCornerRadius),
                        size = size
                    )
                }
                .padding(
                    horizontal = MaterialTheme.dimens.slimM,
                    vertical = MaterialTheme.dimens.xs
                )
        )
    }
}

@Composable
private fun LoanTermSlider(
    termInMonths: Int,
    onTermChange: (Int) -> Unit,
    minTermMonths: Int,
    maxTermMonths: Int,
    modifier: Modifier = Modifier
) {
    val sliderConfig = remember(minTermMonths, maxTermMonths) {
        createSliderConfig(minTermMonths, maxTermMonths)
    }

    val sliderValue by remember(termInMonths, sliderConfig) {
        derivedStateOf { monthsToSliderValue(termInMonths, sliderConfig) }
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.s),
        modifier = modifier
    ) {
        Slider(
            value = sliderValue,
            onValueChange = { value ->
                val newTermInMonths = sliderValueToMonths(value.roundToInt(), sliderConfig)
                onTermChange(newTermInMonths)
            },
            valueRange = 0f..sliderConfig.steps.lastIndex.toFloat(),
            steps = sliderConfig.steps.size - 2,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MaterialTheme.dimens.slimXl)
        )
        LoanTermLabels(
            minTermMonths = minTermMonths,
            maxTermMonths = maxTermMonths
        )
    }
}

@Composable
private fun LoanTermLabels(
    minTermMonths: Int,
    maxTermMonths: Int,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier) {
        Text(
            text = formatTermDisplay(minTermMonths),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = formatTermDisplay(maxTermMonths),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
fun formatTermDisplay(termInMonths: Int): String {
    return if (termInMonths <= 12) {
        UiText.Plural(
            resId = R.plurals.months,
            count = termInMonths,
            args = listOf(termInMonths)
        ).asString()
    } else {
        val years = termInMonths / 12
        UiText.Plural(
            resId = R.plurals.years,
            count = years,
            args = listOf(years)
        ).asString()
    }
}

@Composable
private fun PropertyAddressSection(
    address: String,
    onAddressChanged: (String) -> Unit,
    suggestions: ImmutableList<AddressUiModel>,
    isLoading: Boolean,
    onSuggestionSelected: (AddressUiModel) -> Unit,
    modifier: Modifier = Modifier
) {
    ContentSection(
        title = UiText.Resource(R.string.property_address),
        modifier = modifier
    ) {
        AutoCompleteTextField(
            value = address,
            onValueChange = onAddressChanged,
            suggestions = suggestions,
            onSuggestionClick = { suggestion ->
                onSuggestionSelected(suggestion)
            },
            suggestionTitle = { it.value },
            suggestionSubtitle = { it.postalCode },
            keySelector = { it.value + it.postalCode.hashCode() },
            label = UiText.Resource(R.string.property_address_label),
            placeholder = {
                Text(
                    text = UiText.Resource(R.string.property_address_placeholder).asString()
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
            isLoading = isLoading,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CarBrandSection(
    selectedBrand: String,
    onBrandChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ContentSection(
        title = UiText.Resource(R.string.car_brand),
        modifier = modifier
    ) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            LoanHubTextField(
                value = selectedBrand,
                onValueChange = {},
                readOnly = true,
                label = UiText.Resource(R.string.car_brand_label),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.directions_car_24px),
                        contentDescription = null
                    )
                },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                CarBrands.ALL.forEach { brand ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = brand,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        onClick = {
                            onBrandChanged(brand)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

private object CarBrands {
    val CLASSIC = listOf(
        "BMW", "Mercedes-Benz", "Audi", "Volkswagen", "Toyota",
        "Honda", "Nissan", "Mazda", "Lexus", "Porsche",
        "Volvo", "Land Rover", "Jaguar", "Ford", "Chevrolet"
    )

    val POPULAR_RUSSIAN = listOf(
        "LADA (ВАЗ)", "UAZ", "GAZ"
    )

    val CHINESE = listOf(
        "Chery", "Haval", "Geely", "Changan", "Exeed",
        "Omoda", "Jetour", "Tank", "Zeekr", "Li Auto",
        "BYD", "Dongfeng", "JAC", "FAW", "Great Wall"
    )

    val ALL = CLASSIC + POPULAR_RUSSIAN + CHINESE
}

private data class SliderConfig(
    val steps: ImmutableList<Int>
)

private fun createSliderConfig(minTermMonths: Int, maxTermMonths: Int): SliderConfig {
    val steps = mutableListOf<Int>()

    for (month in minTermMonths..minOf(12, maxTermMonths)) {
        steps.add(month)
    }

    if (maxTermMonths > 12) {
        val startYear = if (12 in steps) 2 else 1
        val endYear = maxTermMonths / 12

        for (year in startYear..endYear) {
            val monthValue = year * 12
            if (monthValue <= maxTermMonths && monthValue !in steps) {
                steps.add(monthValue)
            }
        }
    }

    return SliderConfig(steps.sorted().distinct().toImmutableList())
}

private fun monthsToSliderValue(months: Int, config: SliderConfig): Float {
    val index = config.steps.indexOfFirst { it >= months }
    return if (index == -1) config.steps.lastIndex.toFloat() else index.toFloat()
}

private fun sliderValueToMonths(sliderIndex: Int, config: SliderConfig): Int {
    return config.steps.getOrElse(sliderIndex) { config.steps.last() }
}