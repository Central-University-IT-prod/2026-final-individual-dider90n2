package com.mvnh.feature.loans.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mvnh.core.ui.component.ContentSection
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.DateVisualTransformation
import com.mvnh.core.ui.util.DepartmentCodeVisualTransformation
import com.mvnh.core.ui.util.InnVisualTransformation
import com.mvnh.core.ui.util.PassportVisualTransformation
import com.mvnh.core.ui.util.RussianPhoneNumberVisualTransformation
import com.mvnh.core.ui.util.SnilsVisualTransformation
import com.mvnh.core.ui.util.ThousandSeparatorTransformation
import com.mvnh.core.ui.util.UiText
import com.mvnh.core.ui.util.asString
import com.mvnh.feature.loans.R
import com.mvnh.feature.loans.api.model.LoanType
import com.mvnh.feature.loans.api.model.Currency
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.CalculatorState
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.EmploymentDataState
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.PassportDataState
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.PersonalDataState
import com.mvnh.core.common.util.calculateAnnuityPayment

@Immutable
private data class SummaryRow(
    val label: UiText,
    val value: String
)

@Composable
internal fun SummaryApplicationStep(
    calculatorState: CalculatorState,
    personalDataState: PersonalDataState,
    passportDataState: PassportDataState,
    employmentDataState: EmploymentDataState,
    loanType: LoanType,
    interestRate: Double?,
    isSummaryConfirmed: Boolean,
    onToggleConfirmation: () -> Unit,
    isViewOnly: Boolean = false,
    modifier: Modifier = Modifier
) {
    val rows = rememberSummaryRows(
        calculatorState = calculatorState,
        personalDataState = personalDataState,
        passportDataState = passportDataState,
        employmentDataState = employmentDataState,
        loanType = loanType,
        interestRate = interestRate
    )

    val approvalProbability =
        remember(calculatorState, employmentDataState, loanType, interestRate) {
            if (loanType == LoanType.CARD) null
            else calculateApprovalProbability(calculatorState, employmentDataState, interestRate)
        }

    ContentSection(
        title = UiText.Resource(R.string.check_if_everything_is_correct),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
        ) {
            SummaryTableHeader()
            HorizontalDivider(thickness = MaterialTheme.dimens.xs)

            rows.forEachIndexed { index, row ->
                SummaryTableRow(
                    label = row.label.asString(),
                    value = row.value,
                    isEven = index % 2 == 0
                )
                if (index < rows.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    )
                }
            }

            if (approvalProbability != null) {
                HorizontalDivider(thickness = MaterialTheme.dimens.xs)
                ApprovalProbabilityRow(probability = approvalProbability)
            }

            HorizontalDivider(thickness = 2.dp)

            if (!isViewOnly) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = MaterialTheme.dimens.s,
                            vertical = MaterialTheme.dimens.m
                        )
                ) {
                    Checkbox(
                        checked = isSummaryConfirmed,
                        onCheckedChange = { onToggleConfirmation() }
                    )
                    Text(
                        text = UiText.Resource(R.string.confirm_data_correctness).asString(),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(start = MaterialTheme.dimens.xs)
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
            .padding(
                horizontal = MaterialTheme.dimens.m,
                vertical = MaterialTheme.dimens.s
            )
    ) {
        HeaderCell(
            text = UiText.Resource(R.string.field).asString(),
            weight = 0.4f
        )
        HeaderCell(
            text = UiText.Resource(R.string.value).asString(),
            weight = 0.6f
        )
    }
}

@Composable
private fun SummaryTableRow(
    label: String,
    value: String,
    isEven: Boolean
) {
    val bgColor = if (isEven) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    } else {
        Color.Transparent
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.dimens.slimM),
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .padding(
                horizontal = MaterialTheme.dimens.m,
                vertical = MaterialTheme.dimens.s
            )
    ) {
        TableCell(
            text = label,
            weight = 0.4f,
            fontWeight = FontWeight.Medium
        )
        TableCell(
            text = value,
            weight = 0.6f
        )
    }
}

@Composable
private fun RowScope.HeaderCell(
    text: String,
    weight: Float
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.weight(weight)
    )
}

@Composable
private fun RowScope.TableCell(
    text: String,
    weight: Float,
    fontWeight: FontWeight = FontWeight.Normal
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = fontWeight,
        modifier = Modifier.weight(weight)
    )
}

private enum class ApprovalLevel {
    HIGH, MEDIUM, LOW
}

private fun calculateApprovalProbability(
    calculatorState: CalculatorState,
    employmentDataState: EmploymentDataState,
    interestRate: Double?
): ApprovalLevel {
    val amount = calculatorState.amountAsInt.toDouble()
    val months = calculatorState.termInMonths ?: return ApprovalLevel.LOW
    val rate = interestRate ?: 10.0

    val monthlyPayment = calculateAnnuityPayment(amount, rate, months)

    val income = employmentDataState.incomeInRub
        ?: employmentDataState.monthlyIncome.replace(" ", "").toDoubleOrNull()
        ?: return ApprovalLevel.LOW

    if (income <= 0) return ApprovalLevel.LOW

    val paymentToIncomePercent = (monthlyPayment / income) * 100.0

    return when {
        paymentToIncomePercent <= 40.0 -> ApprovalLevel.HIGH
        paymentToIncomePercent < 50.0 -> ApprovalLevel.MEDIUM
        else -> ApprovalLevel.LOW
    }
}

@Composable
private fun ApprovalProbabilityRow(probability: ApprovalLevel) {
    val (text, bgColor, textColor) = when (probability) {
        ApprovalLevel.HIGH -> Triple(
            UiText.Resource(R.string.approval_high),
            colorResource(R.color.approval_high_bg).copy(alpha = 0.15f),
            colorResource(R.color.approval_high_text)
        )

        ApprovalLevel.MEDIUM -> Triple(
            UiText.Resource(R.string.approval_medium),
            colorResource(R.color.approval_medium_bg).copy(alpha = 0.15f),
            colorResource(R.color.approval_medium_text)
        )

        ApprovalLevel.LOW -> Triple(
            UiText.Resource(R.string.approval_low),
            colorResource(R.color.approval_low_bg).copy(alpha = 0.15f),
            colorResource(R.color.approval_low_text)
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = MaterialTheme.dimens.m,
                vertical = MaterialTheme.dimens.s
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = UiText.Resource(R.string.summary_approval_probability).asString(),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(0.4f)
        )
        Text(
            text = text.asString(),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier
                .weight(0.6f)
                .clip(RoundedCornerShape(MaterialTheme.dimens.s))
                .background(bgColor)
                .padding(
                    horizontal = MaterialTheme.dimens.m,
                    vertical = MaterialTheme.dimens.xs
                )
        )
    }
}

@Composable
private fun rememberSummaryRows(
    calculatorState: CalculatorState,
    personalDataState: PersonalDataState,
    passportDataState: PassportDataState,
    employmentDataState: EmploymentDataState,
    loanType: LoanType,
    interestRate: Double?
): List<SummaryRow> {
    val passportTransformation = remember { PassportVisualTransformation() }
    val departmentCodeTransformation = remember { DepartmentCodeVisualTransformation() }
    val innTransformation = remember { InnVisualTransformation() }
    val phoneTransformation = remember { RussianPhoneNumberVisualTransformation() }
    val snilsTransformation = remember { SnilsVisualTransformation() }
    val thousandTransformation = remember { ThousandSeparatorTransformation() }
    val dateTransformation = remember { DateVisualTransformation() }

    val calculatorRows = buildCalculatorRows(
        calculatorState, loanType, interestRate, thousandTransformation
    )
    val personalDataRows = buildPersonalDataRows(
        personalDataState, phoneTransformation, snilsTransformation
    )
    val passportDataRows = buildPassportDataRows(
        passportDataState, passportTransformation, dateTransformation, departmentCodeTransformation
    )
    val employmentDataRows = buildEmploymentDataRows(
        employmentDataState, innTransformation, thousandTransformation
    )

    return remember(
        calculatorState, personalDataState, passportDataState, employmentDataState, loanType
    ) {
        buildList {
            addAll(calculatorRows)
            addAll(personalDataRows)
            addAll(passportDataRows)
            addAll(employmentDataRows)
        }
    }
}

@Composable
private fun buildCalculatorRows(
    state: CalculatorState,
    loanType: LoanType,
    interestRate: Double?,
    thousandTransformation: ThousandSeparatorTransformation
): List<SummaryRow> = buildList {
    val formattedAmount = thousandTransformation
        .filter(AnnotatedString(state.amount)).text.toString()

    add(
        SummaryRow(
            UiText.Resource(
                resId = if (loanType == LoanType.CARD) {
                    R.string.summary_credit_limit
                } else {
                    R.string.summary_loan_amount
                }
            ),
            "$formattedAmount ${state.currencySymbol}"
        )
    )

    if (state.termInMonths != null) {
        val termInMonths = state.termInMonths
        val termText = if (termInMonths >= 12) {
            val years = termInMonths / 12
            UiText.Plural(
                resId = R.plurals.years,
                count = years,
                args = listOf(years)
            ).asString()
        } else {
            UiText.Plural(
                resId = R.plurals.months,
                count = termInMonths,
                args = listOf(termInMonths)
            ).asString()
        }
        add(SummaryRow(UiText.Resource(R.string.summary_loan_term), termText))

        if (interestRate != null) {
            val payment = calculateAnnuityPayment(
                state.amountAsInt.toDouble(), interestRate, state.termInMonths
            )
            val formattedPayment = thousandTransformation
                .filter(AnnotatedString(payment.toLong().toString())).text.toString()
            add(
                SummaryRow(
                    UiText.Resource(R.string.summary_monthly_payment),
                    "$formattedPayment ${state.currencySymbol}"
                )
            )
        }
    }

    if (loanType == LoanType.MORTGAGE && state.propertyAddress.isNotBlank()) {
        add(SummaryRow(UiText.Resource(R.string.summary_property_address), state.propertyAddress))
    }
    if (loanType == LoanType.CAR && state.selectedCarBrand.isNotBlank()) {
        add(SummaryRow(UiText.Resource(R.string.summary_car_brand), state.selectedCarBrand))
    }
}

@Composable
private fun buildPersonalDataRows(
    state: PersonalDataState,
    phoneTransformation: RussianPhoneNumberVisualTransformation,
    snilsTransformation: SnilsVisualTransformation
): List<SummaryRow> = buildList {
    val fio = listOf(state.lastName, state.firstName, state.middleName)
        .filter { it.isNotBlank() }.joinToString(" ")
    add(SummaryRow(UiText.Resource(R.string.summary_full_name), fio))

    val phone = phoneTransformation.filter(AnnotatedString(state.phoneNumber)).text.toString()
    add(SummaryRow(UiText.Resource(R.string.summary_phone_number), phone))

    add(SummaryRow(UiText.Resource(R.string.summary_email), state.email))

    val snils = snilsTransformation.filter(AnnotatedString(state.snils)).text.toString()
    add(SummaryRow(UiText.Resource(R.string.summary_snils), snils))
}

@Composable
private fun buildPassportDataRows(
    state: PassportDataState,
    passportTransformation: PassportVisualTransformation,
    dateTransformation: DateVisualTransformation,
    departmentCodeTransformation: DepartmentCodeVisualTransformation
): List<SummaryRow> = buildList {
    val passport = passportTransformation
        .filter(AnnotatedString(state.passportSeriesNumber)).text.toString()
    add(SummaryRow(UiText.Resource(R.string.summary_passport), passport))

    add(SummaryRow(UiText.Resource(R.string.summary_issued_by), state.issuedBy))

    val date = dateTransformation
        .filter(AnnotatedString(state.issueDate)).text.toString()
    add(SummaryRow(UiText.Resource(R.string.summary_issue_date), date))

    val code = departmentCodeTransformation
        .filter(AnnotatedString(state.departmentCode)).text.toString()
    add(SummaryRow(UiText.Resource(R.string.summary_department_code), code))

    add(
        SummaryRow(
            UiText.Resource(R.string.summary_registration_address),
            state.registrationAddress
        )
    )
}

@Composable
private fun buildEmploymentDataRows(
    state: EmploymentDataState,
    innTransformation: InnVisualTransformation,
    thousandTransformation: ThousandSeparatorTransformation
): List<SummaryRow> = buildList {
    add(SummaryRow(UiText.Resource(R.string.summary_employer), state.employerName))

    val employerInn = innTransformation
        .filter(AnnotatedString(state.employerInn)).text.toString()
    add(SummaryRow(UiText.Resource(R.string.summary_employer_inn), employerInn))

    val personalInn = innTransformation
        .filter(AnnotatedString(state.personalInn)).text.toString()
    add(SummaryRow(UiText.Resource(R.string.summary_personal_inn), personalInn))

    val currencySymbol = Currency.entries
        .firstOrNull { it.code == state.selectedCurrency }?.symbol ?: state.selectedCurrency
    val rubSymbol = Currency.RUB.symbol

    val incomeDisplay = if (state.incomeInRub != null && state.selectedCurrency != "RUB") {
        val formatted = thousandTransformation
            .filter(AnnotatedString(state.incomeInRub.toLong().toString())).text.toString()
        "${state.monthlyIncome} $currencySymbol ($formatted $rubSymbol)"
    } else {
        val formatted = thousandTransformation
            .filter(AnnotatedString(state.monthlyIncome)).text.toString()
        "$formatted $currencySymbol"
    }
    add(SummaryRow(UiText.Resource(R.string.summary_monthly_income), incomeDisplay))
}
