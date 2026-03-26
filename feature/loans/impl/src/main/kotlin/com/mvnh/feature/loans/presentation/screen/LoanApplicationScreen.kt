package com.mvnh.feature.loans.presentation.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.mvnh.core.navigation.OnNavigateTo
import com.mvnh.core.navigation.PreviousScreen
import com.mvnh.core.ui.screen.BaseScreen
import com.mvnh.core.ui.theme.size.dimens
import com.mvnh.core.ui.util.asString
import com.mvnh.core.ui.util.rememberDebouncedClick
import com.mvnh.feature.loans.api.model.LoanType
import com.mvnh.feature.loans.api.navigation.LoansRoute
import com.mvnh.feature.loans.domain.model.LoanApplicationStep
import com.mvnh.feature.loans.presentation.component.DraftSelectionDialog
import com.mvnh.feature.loans.presentation.component.EmploymentApplicationStep
import com.mvnh.feature.loans.presentation.component.LoanApplicationBottomBar
import com.mvnh.feature.loans.presentation.component.LoanApplicationTopBar
import com.mvnh.feature.loans.presentation.component.LoanParamsApplicationStep
import com.mvnh.feature.loans.presentation.component.PassportDataApplicationStep
import com.mvnh.feature.loans.presentation.component.PersonalDataApplicationStep
import com.mvnh.feature.loans.presentation.component.ProductInfoApplicationStep
import com.mvnh.feature.loans.presentation.component.SaveDraftDialog
import com.mvnh.feature.loans.presentation.component.SummaryApplicationStep
import com.mvnh.feature.loans.presentation.model.LoanUiModel
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Effect
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Intent
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Intent.Field
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Intent.FieldChanged
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Intent.JumpingAnimationShown
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Intent.NextStep
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Intent.PreviousStep
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationContract.Mode
import com.mvnh.feature.loans.presentation.mvi.LoanApplicationViewModel
import com.mvnh.feature.loans.presentation.navigation.LoanSuccessRoute
import com.mvnh.feature.loans.presentation.util.AnimationConstants
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LoanApplicationScreen(
    onNavigateTo: OnNavigateTo,
    sharedTransitionScope: SharedTransitionScope,
    animatedVisibilityScope: AnimatedVisibilityScope,
    viewModel: LoanApplicationViewModel = hiltViewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }

    with(sharedTransitionScope) {
        BaseScreen(
            viewModel = viewModel,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = { state, onIntent ->
                val errorMessage = state.submitErrorMessage
                val errorText = errorMessage?.asString()
                LaunchedEffect(errorText) {
                    if (errorText != null) {
                        snackbarHostState.showSnackbar(errorText)
                    }
                }

                LoanApplicationTopBar(
                    loanOption = state.loanOption,
                    animatedVisibilityScope = animatedVisibilityScope,
                    onNavigateBack = { onIntent(Intent.CloseApplication) },
                    stepsCount = state.steps.size,
                    currentStepIndex = state.currentStepIndex
                )
            },
            bottomBar = { state, onIntent ->
                if (state.mode != Mode.VIEW && state.isStepsLoaded) {
                    LoanApplicationBottomBar(
                        isBackButtonEnabled = !state.isFirstStep,
                        isContinueButtonEnabled = !state.isContinueButtonDisabled && !state.isSubmitting,
                        shouldShowApplyText = state.shouldShowApplyButton,
                        onNext = rememberDebouncedClick { onIntent(NextStep) },
                        onPrevious = { onIntent(PreviousStep) }
                    )
                }
            },
            backHandler = { _, onIntent ->
                BackHandler(
                    onBack = { onIntent(PreviousStep) }
                )
            },
            onEffect = { effect, _ ->
                when (effect) {
                    is Effect.NavigateBack -> onNavigateTo(PreviousScreen) {}
                    is Effect.ApplicationSubmitted -> onNavigateTo(LoanSuccessRoute) {
                        popUpTo<LoansRoute> { inclusive = false }
                    }
                    is Effect.SubmitError -> { /* handled via state.submitErrorMessage */ }
                }
            }
        ) { state, onIntent ->
            if (state.showDraftDialog && state.drafts.isNotEmpty()) {
                DraftSelectionDialog(
                    drafts = state.drafts,
                    onDraftSelected = { onIntent(Intent.DraftSelected(it)) },
                    onStartFromScratch = { onIntent(Intent.StartFromScratch) },
                    onDismiss = { onIntent(Intent.DismissDraftDialog) }
                )
            }

            if (state.showSaveDraftDialog) {
                SaveDraftDialog(
                    onSave = { onIntent(Intent.SaveDraft) },
                    onDiscard = { onIntent(Intent.DiscardDraft) },
                    onDismiss = { onIntent(Intent.DismissSaveDraftDialog) }
                )
            }

            LoanApplicationContent(
                state = state,
                onIntent = { onIntent(it) },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun LoanApplicationContent(
    state: LoanApplicationContract.State,
    onIntent: (Intent) -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.loanOption == LoanUiModel.Empty || !state.isStepsLoaded) return

    val currentStep = state.currentStep ?: return

    AnimatedContent(
        targetState = currentStep,
        transitionSpec = {
            if (targetState.ordinal > initialState.ordinal) {
                slideInHorizontally { width -> width } togetherWith slideOutHorizontally { width -> -width }
            } else {
                slideInHorizontally { width -> -width } togetherWith slideOutHorizontally { width -> width }
            }
        },
        modifier = modifier
    ) { step ->
        val scrollState = rememberScrollState()
        val offsetY = remember { Animatable(0f) }

        LaunchedEffect(scrollState.maxValue, state.shouldShowJumpingAnimation) {
            delay(AnimationConstants.INITIAL_DELAY_MS)

            if (scrollState.maxValue > AnimationConstants.MIN_SCROLLABLE_CONTENT && state.shouldShowJumpingAnimation) {
                offsetY.animateTo(
                    targetValue = AnimationConstants.SCROLL_HINT_OFFSET,
                    animationSpec = tween(
                        durationMillis = AnimationConstants.INITIAL_DELAY_MS.toInt(),
                        easing = FastOutSlowInEasing
                    )
                )

                offsetY.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    )
                )

                onIntent(JumpingAnimationShown)
            }
        }

        when (step) {
            LoanApplicationStep.PRODUCT_INFO -> {
                with(state.loanOption) {
                    ProductInfoApplicationStep(
                        advantages = advantages,
                        attributes = attributes,
                        requirements = requirements,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MaterialTheme.dimens.slimL)
                            .clip(MaterialTheme.shapes.large)
                            .verticalScroll(scrollState)
                            .graphicsLayer {
                                translationY = offsetY.value
                            }
                    )
                }
            }

            LoanApplicationStep.LOAN_PARAMS -> {
                LoanParamsApplicationStep(
                    state = state,
                    onAmountChanged = { onIntent(FieldChanged(Field.Amount(it))) },
                    onLimitChanged = { onIntent(FieldChanged(Field.Amount(it))) },
                    onTermChanged = { onIntent(FieldChanged(Field.Term(it))) },
                    onPropertyAddressChanged = { onIntent(FieldChanged(Field.PropertyAddress(it))) },
                    onPropertyAddressSuggestionSelected = {
                        onIntent(
                            Intent.PropertyAddressSuggestionSelected(
                                it
                            )
                        )
                    },
                    onCarBrandChanged = { onIntent(FieldChanged(Field.CarBrand(it))) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MaterialTheme.dimens.slimL)
                        .clip(MaterialTheme.shapes.large)
                        .verticalScroll(scrollState)
                )
            }

            LoanApplicationStep.PERSONAL_DATA -> {
                with(state.personalDataState) {
                    PersonalDataApplicationStep(
                        fullName = fullName,
                        firstName = firstName,
                        lastName = lastName,
                        middleName = middleName,
                        phoneNumber = phoneNumber,
                        email = email,
                        snils = snils,
                        onFullNameChanged = { onIntent(FieldChanged(Field.FullName(it))) },
                        onFullNameSyncOnly = { onIntent(FieldChanged(Field.FullNameSyncOnly(it))) },
                        onFirstNameChanged = {
                            onIntent(FieldChanged(Field.FirstName(it)))
                        },
                        onLastNameChanged = { onIntent(FieldChanged(Field.LastName(it))) },
                        onMiddleNameChanged = {
                            onIntent(FieldChanged(Field.MiddleName(it)))
                        },
                        onPhoneNumberChanged = {
                            onIntent(FieldChanged(Field.PhoneNumber(it)))
                        },
                        onEmailChanged = { onIntent(FieldChanged(Field.Email(it))) },
                        onSnilsChanged = { onIntent(FieldChanged(Field.Snils(it))) },
                        isAutoLoan = state.loanOption.type == LoanType.CAR,
                        fioSuggestions = fioSuggestions,
                        emailSuggestions = emailSuggestions,
                        isLoadingFioSuggestions = isLoadingFioSuggestions,
                        isLoadingLastNameSuggestions = isLoadingLastNameSuggestions,
                        isLoadingFirstNameSuggestions = isLoadingFirstNameSuggestions,
                        isLoadingMiddleNameSuggestions = isLoadingMiddleNameSuggestions,
                        isLoadingEmailSuggestions = isLoadingEmailSuggestions,
                        phoneError = phoneError,
                        snilsError = snilsError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MaterialTheme.dimens.slimL)
                            .clip(MaterialTheme.shapes.large)
                            .verticalScroll(scrollState)
                    )
                }
            }

            LoanApplicationStep.PASSPORT -> {
                with(state.passportDataState) {
                    PassportDataApplicationStep(
                        passportSeriesNumber = passportSeriesNumber,
                        issuedBy = issuedBy,
                        issueDate = issueDate,
                        departmentCode = departmentCode,
                        registrationAddress = registrationAddress,
                        onPassportSeriesNumberChanged = {
                            onIntent(FieldChanged(Field.PassportSeriesNumber(it)))
                        },
                        onIssuedByChanged = {
                            onIntent(FieldChanged(Field.PassportIssuedBy(it)))
                        },
                        onIssueDateChanged = {
                            onIntent(FieldChanged(Field.PassportIssueDate(it)))
                        },
                        onDepartmentCodeChanged = {
                            onIntent(FieldChanged(Field.PassportDepartmentCode(it)))
                        },
                        onRegistrationAddressChanged = {
                            onIntent(FieldChanged(Field.RegistrationAddress(it)))
                        },
                        fmsUnitSuggestions = fmsUnitSuggestions,
                        addressSuggestions = addressSuggestions,
                        isLoadingFmsUnitSuggestions = isLoadingFmsUnitSuggestions,
                        isLoadingAddressSuggestions = isLoadingAddressSuggestions,
                        onFmsUnitSuggestionSelected = { onIntent(Intent.FmsUnitSuggestionSelected(it)) },
                        onAddressSuggestionSelected = { onIntent(Intent.AddressSuggestionSelected(it)) },
                        passportSeriesNumberError = passportSeriesNumberError,
                        departmentCodeError = departmentCodeError,
                        issueDateError = issueDateError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MaterialTheme.dimens.slimL)
                            .clip(MaterialTheme.shapes.large)
                            .verticalScroll(scrollState)
                    )
                }
            }

            LoanApplicationStep.EMPLOYMENT -> {
                with(state.employmentDataState) {
                    EmploymentApplicationStep(
                        employerName = employerName,
                        employerInn = employerInn,
                        personalInn = personalInn,
                        monthlyIncome = monthlyIncome,
                        selectedCurrency = selectedCurrency,
                        incomeInRub = incomeInRub,
                        foundParty = foundParty,
                        isLoadingParty = isLoadingParty,
                        isConvertingCurrency = isConvertingCurrency,
                        onEmployerNameChanged = {
                            onIntent(FieldChanged(Field.EmployerName(it)))
                        },
                        onEmployerInnChanged = {
                            onIntent(FieldChanged(Field.EmployerInn(it)))
                        },
                        onPersonalInnChanged = {
                            onIntent(FieldChanged(Field.PersonalInn(it)))
                        },
                        onMonthlyIncomeChanged = {
                            onIntent(FieldChanged(Field.MonthlyIncome(it)))
                        },
                        onCurrencyChanged = { onIntent(FieldChanged(Field.Currency(it))) },
                        employerInnError = employerInnError,
                        personalInnError = personalInnError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(MaterialTheme.dimens.slimL)
                            .clip(MaterialTheme.shapes.large)
                            .verticalScroll(scrollState)
                    )
                }
            }

            LoanApplicationStep.SUMMARY -> {
                SummaryApplicationStep(
                    calculatorState = state.calculatorState,
                    personalDataState = state.personalDataState,
                    passportDataState = state.passportDataState,
                    employmentDataState = state.employmentDataState,
                    loanType = state.loanOption.type,
                    interestRate = state.loanOption.interestRate,
                    isSummaryConfirmed = state.isSummaryConfirmed,
                    onToggleConfirmation = { onIntent(Intent.ToggleSummaryConfirmation) },
                    isViewOnly = state.mode == Mode.VIEW,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(MaterialTheme.dimens.slimL)
                        .clip(MaterialTheme.shapes.large)
                        .verticalScroll(scrollState)
                )
            }
        }
    }
}