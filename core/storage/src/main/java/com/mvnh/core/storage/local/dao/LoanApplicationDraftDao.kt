package com.mvnh.core.storage.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Update
import androidx.sqlite.db.SupportSQLiteQuery
import com.mvnh.core.storage.local.entity.LoanApplicationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LoanApplicationDraftDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(draft: LoanApplicationEntity)

    @Update
    suspend fun update(draft: LoanApplicationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(draft: LoanApplicationEntity)

    @Query("SELECT * FROM loan_application_drafts ORDER BY lastModifiedAt DESC")
    fun getAllDrafts(): Flow<List<LoanApplicationEntity>>

    @Query("SELECT * FROM loan_application_drafts WHERE id = :id")
    fun getDraftById(id: String): Flow<LoanApplicationEntity?>

    @Query("SELECT * FROM loan_application_drafts WHERE id = :id")
    suspend fun getDraftByIdOnce(id: String): LoanApplicationEntity?

    @Query("SELECT * FROM loan_application_drafts WHERE status IN ('SUBMITTED', 'ARCHIVED') ORDER BY lastModifiedAt DESC")
    fun getSubmittedAndArchived(): Flow<List<LoanApplicationEntity>>

    @Query("SELECT * FROM loan_application_drafts WHERE status = 'DRAFT' ORDER BY lastModifiedAt DESC")
    fun getAllDraftsByStatus(): Flow<List<LoanApplicationEntity>>

    @Query("SELECT * FROM loan_application_drafts WHERE loanType = :loanType AND status = 'DRAFT' ORDER BY lastModifiedAt DESC")
    fun getDraftsByLoanType(loanType: String): Flow<List<LoanApplicationEntity>>

    @Query("SELECT * FROM loan_application_drafts WHERE loanOptionId = :loanOptionId ORDER BY lastModifiedAt DESC")
    fun getDraftsByLoanOption(loanOptionId: String): Flow<List<LoanApplicationEntity>>

    @RawQuery(observedEntities = [LoanApplicationEntity::class])
    fun getFilteredApplications(query: SupportSQLiteQuery): Flow<List<LoanApplicationEntity>>

    @Query("DELETE FROM loan_application_drafts WHERE id = :id")
    suspend fun deleteDraftById(id: String)

    @Query("DELETE FROM loan_application_drafts")
    suspend fun deleteAllDrafts()
}
