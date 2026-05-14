package com.ajklaw.casemanager.repository

import com.ajklaw.casemanager.data.Attachment
import com.ajklaw.casemanager.data.CaseDao
import com.ajklaw.casemanager.data.LegalCase
import com.ajklaw.casemanager.model.CourtTier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class CaseRepository(private val caseDao: CaseDao) {
    fun getAllCases(userId: String): Flow<List<LegalCase>> = caseDao.getAllCases(userId)

    val unsyncedCount: Flow<Int> = combine(
        caseDao.getUnsyncedCasesCount(),
        caseDao.getUnsyncedAttachmentsCount()
    ) { cases, attachments -> cases + attachments }

    fun getCasesByTier(userId: String, tier: CourtTier): Flow<List<LegalCase>> {
        return caseDao.getCasesByTier(userId, tier.name)
    }

    suspend fun getCaseById(id: Long): LegalCase? {
        return caseDao.getCaseById(id)
    }

    suspend fun insertCase(legalCase: LegalCase): Long {
        return caseDao.insertCase(legalCase.copy(isSynced = false, lastUpdated = System.currentTimeMillis()))
    }

    suspend fun softDeleteCase(caseId: Long) {
        caseDao.markCaseDeleted(caseId)
    }

    suspend fun deleteCase(legalCase: LegalCase) {
        caseDao.deleteCase(legalCase)
    }

    suspend fun updateCase(legalCase: LegalCase) {
        caseDao.updateCase(legalCase.copy(isSynced = false, lastUpdated = System.currentTimeMillis()))
    }

    fun getAttachmentsForCase(caseId: Long): Flow<List<Attachment>> {
        return caseDao.getAttachmentsForCase(caseId)
    }

    suspend fun insertAttachment(attachment: Attachment) {
        caseDao.insertAttachment(attachment.copy(isSynced = false, lastUpdated = System.currentTimeMillis()))
    }

    suspend fun deleteAttachment(attachment: Attachment) {
        caseDao.deleteAttachment(attachment)
    }
}
