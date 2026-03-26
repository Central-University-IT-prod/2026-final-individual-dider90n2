package com.mvnh.feature.applications.domain.repository

import com.mvnh.feature.applications.domain.model.LoanApplication
import com.mvnh.feature.applications.domain.model.LoanApplicationFilter
import kotlinx.coroutines.flow.Flow

/**
 * Domain-level contract for accessing loan applications.
 *
 * Implementations bridge the data layer (Room, network) to the presentation
 * layer, returning domain models rather than entities.
 */
internal interface ApplicationsRepository {
    /** Observes all applications with SUBMITTED or ARCHIVED status. */
    fun getSubmittedAndArchived(): Flow<List<LoanApplication>>

    /** Observes all applications with DRAFT status. */
    fun getDrafts(): Flow<List<LoanApplication>>

    /**
     * Observes applications matching the given [filter].
     * Filtering is performed at the database level via dynamic RawQuery.
     */
    fun getFiltered(filter: LoanApplicationFilter): Flow<List<LoanApplication>>

    /** Returns a single application by [id], or `null`. */
    suspend fun getById(id: String): LoanApplication?

    /** Permanently deletes the application with the given [id]. */
    suspend fun delete(id: String)

    /** Imports a list of externally created applications, marking them as imported. */
    suspend fun importApplications(applications: List<LoanApplication>)
}