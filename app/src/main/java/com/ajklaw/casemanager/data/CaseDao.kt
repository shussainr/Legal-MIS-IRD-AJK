package com.ajklaw.casemanager.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseDao {
    @Query("SELECT * FROM cases WHERE userId = :userId AND isDeleted = 0 ORDER BY filingDate DESC")
    fun getAllCases(userId: String): Flow<List<LegalCase>>

    @Query("SELECT * FROM cases WHERE userId = :userId AND forumTier = :tier AND isDeleted = 0 ORDER BY filingDate DESC")
    fun getCasesByTier(userId: String, tier: String): Flow<List<LegalCase>>

    @Query("SELECT * FROM cases WHERE id = :caseId")
    suspend fun getCaseById(caseId: Long): LegalCase?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCase(legalCase: LegalCase): Long

    @Update
    suspend fun updateCase(legalCase: LegalCase)

    @Query("UPDATE cases SET isDeleted = 1, isSynced = 0, lastUpdated = :timestamp WHERE id = :caseId")
    suspend fun markCaseDeleted(caseId: Long, timestamp: Long = System.currentTimeMillis())

    @Delete
    suspend fun deleteCase(legalCase: LegalCase)

    @Query("SELECT COUNT(*) FROM cases WHERE isSynced = 0")
    fun getUnsyncedCasesCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM attachments WHERE isSynced = 0")
    fun getUnsyncedAttachmentsCount(): Flow<Int>

    // Sync helpers
    @Query("SELECT * FROM cases WHERE isSynced = 0")
    suspend fun getUnsyncedCases(): List<LegalCase>

    @Query("SELECT * FROM attachments WHERE isSynced = 0")
    suspend fun getUnsyncedAttachments(): List<Attachment>

    @Query("UPDATE cases SET isSynced = 1 WHERE id = :caseId")
    suspend fun markCaseSynced(caseId: Long)

    @Query("UPDATE attachments SET isSynced = 1 WHERE id = :attachmentId")
    suspend fun markAttachmentSynced(attachmentId: Long)

    @Query("DELETE FROM cases WHERE id = :caseId AND isDeleted = 1")
    suspend fun permanentlyDeleteCase(caseId: Long)

    @Query("DELETE FROM attachments WHERE id = :attachmentId AND isDeleted = 1")
    suspend fun permanentlyDeleteAttachment(attachmentId: Long)

    // Attachments
    @Query("SELECT * FROM attachments WHERE caseId = :caseId AND isDeleted = 0")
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
