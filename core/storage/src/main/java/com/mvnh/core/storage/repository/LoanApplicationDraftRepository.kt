package com.mvnh.core.storage.repository

import androidx.sqlite.db.SupportSQLiteQuery
import com.mvnh.core.storage.local.dao.LoanApplicationDraftDao
import com.mvnh.core.storage.local.entity.ApplicationStatus
import com.mvnh.core.storage.local.entity.LoanApplicationEntity
import com.mvnh.core.storage.repository.LoanApplicationDraftRepository.Companion.MAX_DRAFTS_PER_LOAN_OPTION
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Central repository for all loan-application persistence operations.
 *
 * Responsibilities:
 * - CRUD operations for draft, submitted, and archived applications.
 * - Dynamic filtering via Room [SupportSQLiteQuery].
 * - Non-destructive editing: [startEdit] creates a draft copy without archiving
 *   the original; [submit] archives the original only upon final submission.
 * - Automatic eviction of oldest drafts when the per-loan-option cap is exceeded.
 */
@Singleton
class LoanApplicationDraftRepository @Inject constructor(
    private val dao: LoanApplicationDraftDao
) {
    /** Observes all applications whose status is SUBMITTED or ARCHIVED. */
    fun getSubmittedAndArchived(): Flow<List<LoanApplicationEntity>> = dao.getSubmittedAndArchived()

    /** Observes all applications whose status is DRAFT. */
    fun getDraftApplications(): Flow<List<LoanApplicationEntity>> = dao.getAllDraftsByStatus()

    /** Returns a single application by [id], or `null` if it doesn't exist. Non-reactive. */
    suspend fun getApplicationByIdOnce(id: String): LoanApplicationEntity? = dao.getDraftByIdOnce(id)

    /** Observes drafts for a specific [loanType]. */
    fun getDraftsByLoanType(loanType: String): Flow<List<LoanApplicationEntity>> =
        dao.getDraftsByLoanType(loanType)

    /**
     * Executes a dynamic query built by `ApplicationQueryBuilder`.
     * Returns a reactive [Flow] that re-emits whenever the underlying table changes.
     */
    fun getFilteredApplications(query: SupportSQLiteQuery): Flow<List<LoanApplicationEntity>> =
        dao.getFilteredApplications(query)

    /**
     * Persists a draft, updating its [LoanApplicationEntity.lastModifiedAt] timestamp.
     * If the per-loan-option draft limit ([MAX_DRAFTS_PER_LOAN_OPTION]) is exceeded,
     * the oldest draft for that loan option is automatically deleted.
     */
    suspend fun saveDraft(entity: LoanApplicationEntity) {
        dao.upsert(entity.copy(lastModifiedAt = System.currentTimeMillis()))

        val list = dao.getDraftsByLoanOption(entity.loanOptionId).first()
        val draftCount = list.count { it.status == ApplicationStatus.DRAFT }
        if (draftCount > MAX_DRAFTS_PER_LOAN_OPTION) {
            val oldestDraft = list
                .filter { it.status == ApplicationStatus.DRAFT }
                .minByOrNull { it.lastModifiedAt } ?: return
            dao.deleteDraftById(oldestDraft.id)
        }
    }

    /**
     * Transitions a DRAFT application to SUBMITTED.
     *
     * If the draft was created via [startEdit] (i.e. it has a [LoanApplicationEntity.previousVersionId]),
     * the original application is archived **at this point** — not earlier.
     * This ensures that cancelling an edit leaves the original intact.
     *
     * @return the submitted entity, or `null` if [id] was not found.
     * @throws IllegalArgumentException if the application is not in DRAFT status.
     */
    suspend fun submit(id: String): LoanApplicationEntity? {
        val draft = dao.getDraftByIdOnce(id) ?: return null
        require(draft.status == ApplicationStatus.DRAFT) {
            "Only DRAFT applications can be submitted (current status: ${draft.status})"
        }

        draft.previousVersionId?.let { previousId ->
            val original = dao.getDraftByIdOnce(previousId)
            if (original != null && original.status == ApplicationStatus.SUBMITTED) {
                dao.upsert(
                    original.copy(
                        status = ApplicationStatus.ARCHIVED,
                        lastModifiedAt = System.currentTimeMillis()
                    )
                )
            }
        }

        val submitted = draft.copy(
            status = ApplicationStatus.SUBMITTED,
            lastModifiedAt = System.currentTimeMillis()
        )
        dao.upsert(submitted)
        return submitted
    }

    /**
     * Creates a non-destructive draft copy of a submitted application for editing.
     *
     * The original application is **not** archived here. Archival happens only
     * when the user calls [submit] on the new draft, guaranteeing that
     * abandoning an edit leaves the original untouched.
     *
     * If [submittedId] already points to a DRAFT, returns it as-is.
     *
     * @return the new draft entity, or `null` if [submittedId] was not found.
     * @throws IllegalArgumentException if the application is ARCHIVED.
     */
    suspend fun startEdit(submittedId: String): LoanApplicationEntity? {
        val submitted = dao.getDraftByIdOnce(submittedId) ?: return null
        require(submitted.status != ApplicationStatus.ARCHIVED) {
            "Cannot edit an ARCHIVED application (current status: ${submitted.status})"
        }

        val newDraft = submitted.copy(
            id = UUID.randomUUID().toString(),
            createdAt = System.currentTimeMillis(),
            lastModifiedAt = System.currentTimeMillis(),
            status = ApplicationStatus.DRAFT,
            previousVersionId = submittedId
        )

        if (submitted.status == ApplicationStatus.DRAFT) {
            return submitted
        } else {
            dao.upsert(newDraft)
        }

        return newDraft
    }

    /** Permanently deletes the application with the given [id]. */
    suspend fun deleteDraft(id: String) = dao.deleteDraftById(id)

    /**
     * Imports an externally created application.
     * Sets [LoanApplicationEntity.isImported] to `true` and status to SUBMITTED.
     */
    suspend fun importApplication(entity: LoanApplicationEntity) {
        dao.upsert(
            entity.copy(
                isImported = true,
                status = ApplicationStatus.SUBMITTED,
                lastModifiedAt = System.currentTimeMillis()
            )
        )
    }

    private companion object {
        private const val MAX_DRAFTS_PER_LOAN_OPTION = 3
    }
}
