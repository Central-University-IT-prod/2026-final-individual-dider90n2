package com.mvnh.feature.applications.data.repository
        
import com.mvnh.core.storage.local.entity.ApplicationStatus
import com.mvnh.core.storage.repository.LoanApplicationDraftRepository
import com.mvnh.feature.applications.data.mapper.toDomain
import com.mvnh.feature.applications.data.mapper.toEntity
import com.mvnh.feature.applications.data.query.ApplicationQueryBuilder
import com.mvnh.feature.applications.domain.model.LoanApplication
import com.mvnh.feature.applications.domain.model.LoanApplicationFilter
import com.mvnh.feature.applications.domain.repository.ApplicationsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
        
internal class ApplicationsRepositoryImpl @Inject constructor(
    private val draftRepo: LoanApplicationDraftRepository
) : ApplicationsRepository {

    override fun getSubmittedAndArchived(): Flow<List<LoanApplication>> =
        draftRepo.getSubmittedAndArchived().map { list -> list.map { it.toDomain() } }

    override fun getDrafts(): Flow<List<LoanApplication>> =
        draftRepo.getDraftApplications().map { list -> list.map { it.toDomain() } }

    override fun getFiltered(filter: LoanApplicationFilter): Flow<List<LoanApplication>> {
        val query = ApplicationQueryBuilder.build(filter)
        return draftRepo.getFilteredApplications(query).map { list -> list.map { it.toDomain() } }
    }

    override suspend fun getById(id: String): LoanApplication? =
        draftRepo.getApplicationByIdOnce(id)?.toDomain()

    override suspend fun delete(id: String) =
        draftRepo.deleteDraft(id)

    override suspend fun importApplications(applications: List<LoanApplication>) {
        applications.forEach { app ->
            draftRepo.importApplication(
                app.toEntity().copy(
                    status = ApplicationStatus.SUBMITTED,
                    isImported = true
                )
            )
        }
    }
}