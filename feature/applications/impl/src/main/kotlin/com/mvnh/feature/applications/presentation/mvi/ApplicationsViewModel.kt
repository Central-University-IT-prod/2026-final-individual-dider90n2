package com.mvnh.feature.applications.presentation.mvi

import android.app.Application
import android.content.ContentResolver
import androidx.compose.runtime.Stable
import androidx.lifecycle.viewModelScope
import com.mvnh.core.ui.mvi.PatternViewModel
import com.mvnh.core.ui.util.UiText
import com.mvnh.feature.applications.R
import com.mvnh.feature.applications.domain.model.LoanApplication
import com.mvnh.feature.applications.domain.model.LoanApplicationStatus
import com.mvnh.feature.applications.domain.repository.ApplicationsRepository
import com.mvnh.feature.applications.presentation.mapper.toDomainFilter
import com.mvnh.feature.applications.presentation.model.ApplicationFilterUiModel
import com.mvnh.feature.applications.presentation.model.toItemUiModel
import com.mvnh.feature.applications.presentation.mvi.ApplicationsContract.Effect
import com.mvnh.feature.applications.presentation.mvi.ApplicationsContract.Intent
import com.mvnh.feature.applications.presentation.mvi.ApplicationsContract.State
import com.mvnh.feature.loans.api.model.LoanType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.collections.immutable.toPersistentList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import javax.inject.Inject

/**
 * MVI ViewModel for the Applications list screen.
 *
 * Manages submitted/archived application listing, database-level filtering via
 * `LoanApplicationFilter`, JSON/CSV import/export through the Storage Access
 * Framework, and navigation to detail/edit screens.
 */
@Stable
@HiltViewModel
internal class ApplicationsViewModel @Inject constructor(
    private val repository: ApplicationsRepository,
    private val json: Json,
    application: Application
) : PatternViewModel<State, Intent, Effect>(
    initialState = State()
) {
    private val contentResolver: ContentResolver = application.contentResolver
    private val filterFlow = MutableStateFlow(ApplicationFilterUiModel())

    init {
        observeApplications()
    }

    override suspend fun onIntent(intent: Intent) {
        when (intent) {
            is Intent.LoadApplications -> Unit

            is Intent.OpenDetail -> sendEffect(Effect.NavigateToDetail(intent.id))
            is Intent.EditApplication -> reduce {
                copy(showEditDialog = true, editDialogApplicationId = intent.id)
            }

            is Intent.ConfirmEdit -> {
                reduce { copy(showEditDialog = false, editDialogApplicationId = null) }
                sendEffect(Effect.NavigateToEdit(intent.id))
            }

            is Intent.DismissEditDialog -> reduce {
                copy(showEditDialog = false, editDialogApplicationId = null)
            }

            is Intent.RequestDelete -> reduce {
                copy(showDeleteDialog = true, deleteDialogApplicationId = intent.id)
            }

            is Intent.ConfirmDelete -> onDelete(intent.id)
            is Intent.DismissDeleteDialog -> reduce {
                copy(showDeleteDialog = false, deleteDialogApplicationId = null)
            }

            is Intent.OpenDrafts -> sendEffect(Effect.NavigateToDrafts)
            is Intent.ToggleFilterSheet -> reduce { copy(showFilterSheet = !showFilterSheet) }
            is Intent.ApplyFilter -> {
                filterFlow.value = intent.filter
                reduce { copy(filter = intent.filter, showFilterSheet = false) }
            }

            is Intent.ResetFilter -> {
                val defaultFilter = ApplicationFilterUiModel()
                filterFlow.value = defaultFilter
                reduce { copy(filter = defaultFilter, showFilterSheet = false) }
            }

            is Intent.ExportJson -> onExportJson(intent.id)
            is Intent.ExportCsv -> onExportCsv(intent.id)
            is Intent.SaveToFile -> onSaveToFile(intent.uri)
            is Intent.ImportJson -> onImportJson(intent.json)
            is Intent.ImportCsv -> onImportCsv(intent.csv)
            is Intent.ClearExport -> reduce { copy(exportJson = null, exportCsv = null) }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeApplications() {
        combine(
            filterFlow.flatMapLatest { uiFilter ->
                val domainFilter = uiFilter.toDomainFilter(
                    baseStatuses = listOf(
                        LoanApplicationStatus.SUBMITTED,
                        LoanApplicationStatus.ARCHIVED
                    )
                )
                repository.getFiltered(domainFilter)
            },
            repository.getDrafts()
        ) { submitted, drafts ->
            submitted to drafts
        }.onEach { (submitted, drafts) ->
            reduce {
                copy(
                    submittedApplications = submitted
                        .map { it.toItemUiModel() }
                        .toPersistentList(),
                    draftCount = drafts.size,
                    isLoading = false
                )
            }
        }.launchIn(viewModelScope)
    }


    private fun onDelete(id: String) {
        viewModelScope.launch {
            reduce { copy(showDeleteDialog = false, deleteDialogApplicationId = null) }
            runCatching { repository.delete(id) }
                .onSuccess { sendEffect(Effect.ShowSnackbar(UiText.Resource(R.string.application_deleted))) }
                .onFailure { sendEffect(Effect.ShowSnackbar(UiText.Resource(R.string.delete_error))) }
        }
    }

    private fun onExportJson(id: String) {
        viewModelScope.launch {
            reduce { copy(isProcessing = true) }
            val application = repository.getById(id)
            if (application == null) {
                reduce { copy(isProcessing = false) }
                sendEffect(Effect.ShowSnackbar(UiText.Resource(R.string.application_not_found)))
                return@launch
            }
            val exportable = application.toExportModel()
            val exportJson = Json { prettyPrint = true }
            val content = exportJson.encodeToString(ExportableApplication.serializer(), exportable)
            val fileName = "application_$id.json"
            reduce { copy(isProcessing = false, pendingExportContent = content) }
            sendEffect(Effect.ExportReady(fileName, "application/json"))
        }
    }

    private fun onExportCsv(id: String) {
        viewModelScope.launch {
            reduce { copy(isProcessing = true) }
            val application = repository.getById(id)
            if (application == null) {
                reduce { copy(isProcessing = false) }
                sendEffect(Effect.ShowSnackbar(UiText.Resource(R.string.application_not_found)))
                return@launch
            }
            val csv = buildCsv(application)
            val fileName = "application_$id.csv"
            reduce { copy(isProcessing = false, pendingExportContent = csv) }
            sendEffect(Effect.ExportReady(fileName, "text/csv"))
        }
    }

    private fun onSaveToFile(uri: android.net.Uri) {
        val content = state.value.pendingExportContent ?: return
        viewModelScope.launch {
            reduce { copy(isProcessing = true, pendingExportContent = null) }
            runCatching {
                contentResolver.openOutputStream(uri)?.use { outputStream ->
                    outputStream.write(content.toByteArray(Charsets.UTF_8))
                } ?: throw java.io.IOException("Failed to open output stream")
            }.onSuccess {
                reduce { copy(isProcessing = false) }
                sendEffect(Effect.ShowSnackbar(UiText.Resource(R.string.export_saved)))
            }.onFailure { e ->
                reduce { copy(isProcessing = false) }
                sendEffect(
                    Effect.ShowSnackbar(
                        UiText.Resource(
                            R.string.export_error,
                            args = listOf(e.localizedMessage ?: "")
                        )
                    )
                )
            }
        }
    }

    private fun onImportJson(jsonStr: String) {
        viewModelScope.launch {
            reduce { copy(isProcessing = true) }
            try {
                val model = json.decodeFromString<ExportableApplication>(jsonStr)
                validateImportedModel(model)
                repository.importApplications(listOf(model.toDomainModel()))
                reduce { copy(isProcessing = false) }
                sendEffect(Effect.ShowSnackbar(UiText.Resource(R.string.application_imported)))
            } catch (e: SerializationException) {
                reduce { copy(isProcessing = false) }
                val message = parseSerializationError(e)
                sendEffect(Effect.ShowSnackbar(message))
            } catch (e: ImportValidationException) {
                reduce { copy(isProcessing = false) }
                sendEffect(Effect.ShowSnackbar(e.uiMessage))
            } catch (e: Exception) {
                reduce { copy(isProcessing = false) }
                sendEffect(
                    Effect.ShowSnackbar(
                        UiText.Resource(
                            R.string.import_error,
                            args = listOf(e.localizedMessage ?: "")
                        )
                    )
                )
            }
        }
    }

    private fun onImportCsv(csv: String) {
        viewModelScope.launch {
            reduce { copy(isProcessing = true) }
            try {
                val applications = parseCsv(csv)
                repository.importApplications(applications)
                reduce { copy(isProcessing = false) }
                sendEffect(Effect.ShowSnackbar(UiText.Resource(R.string.applications_imported)))
            } catch (e: ImportValidationException) {
                reduce { copy(isProcessing = false) }
                sendEffect(Effect.ShowSnackbar(e.uiMessage))
            } catch (e: Exception) {
                reduce { copy(isProcessing = false) }
                sendEffect(
                    Effect.ShowSnackbar(
                        UiText.Resource(
                            R.string.import_error,
                            args = listOf(e.localizedMessage ?: "")
                        )
                    )
                )
            }
        }
    }

    private fun parseSerializationError(e: SerializationException): UiText {
        val message = e.message ?: ""
        return when {
            "missing" in message.lowercase() || "required" in message.lowercase() -> {
                val fieldName =
                    Regex("'(\\w+)'").find(message)?.groupValues?.getOrNull(1) ?: "unknown"
                UiText.Resource(R.string.import_error_missing_field, args = listOf(fieldName))
            }

            "unknown" in message.lowercase() || "encountered" in message.lowercase() -> {
                val fieldName =
                    Regex("'(\\w+)'").find(message)?.groupValues?.getOrNull(1) ?: "unknown"
                UiText.Resource(R.string.import_error_unknown_field, args = listOf(fieldName))
            }

            else -> UiText.Resource(R.string.import_error_invalid_format)
        }
    }

    private class ImportValidationException(val uiMessage: UiText) : Exception()

    private fun validateImportedModel(model: ExportableApplication) {
        if (model.loanType.isBlank()) {
            throw ImportValidationException(
                UiText.Resource(R.string.import_error_missing_field, args = listOf("loanType"))
            )
        }
        if (model.amount.isBlank()) {
            throw ImportValidationException(
                UiText.Resource(R.string.import_error_missing_field, args = listOf("amount"))
            )
        }
        runCatching { LoanType.valueOf(model.loanType) }.onFailure {
            throw ImportValidationException(
                UiText.Resource(
                    R.string.import_error,
                    args = listOf("Unknown loan type: ${model.loanType}")
                )
            )
        }
    }

    @Serializable
    data class ExportableApplication(
        val loanType: String = "",
        val amount: String = "",
        val termInMonths: Int? = null,
        val firstName: String = "",
        val lastName: String = "",
        val middleName: String = "",
        val phoneNumber: String = "",
        val email: String = "",
        val snils: String = "",
        val passportSeriesNumber: String = "",
        val passportIssuedBy: String = "",
        val passportIssueDate: String = "",
        val passportDepartmentCode: String = "",
        val registrationAddress: String = "",
        val employerName: String = "",
        val employerInn: String = "",
        val personalInn: String = "",
        val monthlyIncome: String = "",
        val selectedCurrency: String = "RUB",
        val propertyAddress: String = "",
        val selectedCarBrand: String = ""
    )

    private fun LoanApplication.toExportModel() = ExportableApplication(
        loanType = loanType, amount = amount, termInMonths = termInMonths,
        firstName = firstName, lastName = lastName, middleName = middleName,
        phoneNumber = phoneNumber, email = email, snils = snils,
        passportSeriesNumber = passportSeriesNumber, passportIssuedBy = passportIssuedBy,
        passportIssueDate = passportIssueDate, passportDepartmentCode = passportDepartmentCode,
        registrationAddress = registrationAddress, employerName = employerName,
        employerInn = employerInn, personalInn = personalInn, monthlyIncome = monthlyIncome,
        selectedCurrency = selectedCurrency, propertyAddress = propertyAddress,
        selectedCarBrand = selectedCarBrand
    )

    private fun ExportableApplication.toDomainModel() = LoanApplication(
        id = java.util.UUID.randomUUID().toString(),
        createdAt = System.currentTimeMillis(),
        lastModifiedAt = System.currentTimeMillis(),
        status = LoanApplicationStatus.SUBMITTED,
        previousVersionId = null,
        loanOptionId = "",
        loanType = loanType,
        amount = amount,
        termInMonths = termInMonths,
        firstName = firstName,
        lastName = lastName,
        middleName = middleName,
        phoneNumber = phoneNumber,
        email = email,
        snils = snils,
        passportSeriesNumber = passportSeriesNumber,
        passportIssuedBy = passportIssuedBy,
        passportIssueDate = passportIssueDate,
        passportDepartmentCode = passportDepartmentCode,
        registrationAddress = registrationAddress,
        employerName = employerName,
        employerInn = employerInn,
        personalInn = personalInn,
        monthlyIncome = monthlyIncome,
        selectedCurrency = selectedCurrency,
        propertyAddress = propertyAddress,
        selectedCarBrand = selectedCarBrand,
        isImported = true
    )

    private val csvHeaders = listOf(
        "loanType", "amount", "termInMonths", "firstName", "lastName", "middleName",
        "phoneNumber", "email", "snils", "passportSeriesNumber", "passportIssuedBy",
        "passportIssueDate", "passportDepartmentCode", "registrationAddress",
        "employerName", "employerInn", "personalInn", "monthlyIncome", "selectedCurrency",
        "propertyAddress", "selectedCarBrand"
    )

    private fun buildCsv(application: LoanApplication): String {
        val header = csvHeaders.joinToString(",")
        val row = listOf(
            application.loanType,
            application.amount,
            application.termInMonths?.toString() ?: "",
            application.firstName,
            application.lastName,
            application.middleName,
            application.phoneNumber,
            application.email,
            application.snils,
            application.passportSeriesNumber,
            application.passportIssuedBy,
            application.passportIssueDate,
            application.passportDepartmentCode,
            application.registrationAddress,
            application.employerName,
            application.employerInn,
            application.personalInn,
            application.monthlyIncome,
            application.selectedCurrency,
            application.propertyAddress,
            application.selectedCarBrand
        ).joinToString(",") { "\"${it.replace("\"", "\"\"")}\"" }
        return "$header\n$row"
    }

    private fun parseCsv(csv: String): List<LoanApplication> {
        val lines = csv.lines().filter { it.isNotBlank() }
        if (lines.size < 2) {
            throw ImportValidationException(UiText.Resource(R.string.import_error_invalid_format))
        }

        val headers = lines.first().split(",").map { it.trim().removeSurrounding("\"") }
        val requiredHeaders = listOf("loanType", "amount")
        requiredHeaders.forEach { required ->
            if (required !in headers) {
                throw ImportValidationException(
                    UiText.Resource(R.string.import_error_missing_field, args = listOf(required))
                )
            }
        }

        return lines.drop(1).map { line ->
            val vals = parseCsvLine(line)
            val mapped = headers.zip(vals).toMap()
            val exportModel = ExportableApplication(
                loanType = mapped["loanType"] ?: "",
                amount = mapped["amount"] ?: "",
                termInMonths = mapped["termInMonths"]?.toIntOrNull(),
                firstName = mapped["firstName"] ?: "",
                lastName = mapped["lastName"] ?: "",
                middleName = mapped["middleName"] ?: "",
                phoneNumber = mapped["phoneNumber"] ?: "",
                email = mapped["email"] ?: "",
                snils = mapped["snils"] ?: "",
                passportSeriesNumber = mapped["passportSeriesNumber"] ?: "",
                passportIssuedBy = mapped["passportIssuedBy"] ?: "",
                passportIssueDate = mapped["passportIssueDate"] ?: "",
                passportDepartmentCode = mapped["passportDepartmentCode"] ?: "",
                registrationAddress = mapped["registrationAddress"] ?: "",
                employerName = mapped["employerName"] ?: "",
                employerInn = mapped["employerInn"] ?: "",
                personalInn = mapped["personalInn"] ?: "",
                monthlyIncome = mapped["monthlyIncome"] ?: "",
                selectedCurrency = mapped["selectedCurrency"] ?: "RUB",
                propertyAddress = mapped["propertyAddress"] ?: "",
                selectedCarBrand = mapped["selectedCarBrand"] ?: ""
            )
            validateImportedModel(exportModel)
            exportModel.toDomainModel()
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var current = StringBuilder()
        var inQuotes = false

        for (char in line) {
            when (char) {
                '"' -> inQuotes = !inQuotes
                ',' if !inQuotes -> {
                    result.add(current.toString().trim())
                    current = StringBuilder()
                }

                else -> current.append(char)
            }
        }
        result.add(current.toString().trim())
        return result
    }
}