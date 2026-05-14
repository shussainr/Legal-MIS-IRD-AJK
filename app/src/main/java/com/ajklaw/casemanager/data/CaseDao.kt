package com.ajklaw.casemanager.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseDao {
    @Query("SELECT * FROM cases WHERE userId = :userId ORDER BY filingDate DESC")
    fun getAllCases(userId: String): Flow<List<LegalCase>>

    @Query("SELECT * FROM cases WHERE userId = :userId AND forumTier = :tier ORDER BY filingDate DESC")
    fun getCasesByTier(userId: String, tier: String): Flow<List<LegalCase>>

    @Query("SELECT * FROM cases WHERE id = :caseId")
    suspend fun getCaseById(caseId: Long): LegalCase?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(legalCase: LegalCase): Long

    @Update
    suspend fun updateCase(legalCase: LegalCase)

    @Delete
    suspend fun deleteCase(legalCase: LegalCase)

    // Attachments
    @Query("SELECT * FROM attachments WHERE caseId = :caseId")
    fun getAttachmentsForCase(caseId: Long): Flow<List<Attachment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachment(attachment: Attachment)

    @Delete
    suspend fun deleteAttachment(attachment: Attachment)
    
    @Transaction
    @Query("SELECT * FROM cases WHERE userId = :userId")
    fun getCasesWithAttachments(userId: String): Flow<List<CaseWithAttachments>>
}

data class CaseWithAttachments(
    @Embedded val legalCase: LegalCase,
    @Relation(
        parentColumn = "id",
        entityColumn = "caseId"
    )
    val attachments: List<Attachment>
)
