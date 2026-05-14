package com.ajklaw.casemanager.repository

import com.ajklaw.casemanager.data.Attachment
import com.ajklaw.casemanager.data.CaseDao
import com.ajklaw.casemanager.data.LegalCase
import com.ajklaw.casemanager.model.CourtTier
import kotlinx.coroutines.flow.Flow

class CaseRepository(private val caseDao: CaseDao) {
    fun getAllCases(userId: String): Flow<List<LegalCase>> = caseDao.getAllCases(userId)

    fun getCasesByTier(userId: String, tier: CourtTier): Flow<List<LegalCase>> {
        return caseDao.getCasesByTier(userId, tier.name)
    }

    suspend fun getCaseById(id: Long): LegalCase? {
        return caseDao.getCaseById(id)
    }

    suspend fun insertCase(legalCase: LegalCase): Long {
        return caseDao.insertCase(legalCase)
    }

    suspend fun deleteCase(legalCase: LegalCase) {
        caseDao.deleteCase(legalCase)
    }

    suspend fun updateCase(legalCase: LegalCase) {
        caseDao.updateCase(legalCase)
    }

    fun getAttachmentsForCase(caseId: Long): Flow<List<Attachment>> {
        return caseDao.getAttachmentsForCase(caseId)
    }

    suspend fun insertAttachment(attachment: Attachment) {
        caseDao.insertAttachment(attachment)
    }

    suspend fun deleteAttachment(attachment: Attachment) {
        caseDao.deleteAttachment(attachment)
    }
}
