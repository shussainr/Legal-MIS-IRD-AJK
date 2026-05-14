package com.ajklaw.casemanager.sync

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ajklaw.casemanager.CaseApp
import kotlinx.coroutines.delay

class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as CaseApp
        val dao = app.database.caseDao()
        
        Log.d("SyncWorker", "Starting sync cycle...")

        try {
            // 1. Fetch unsynced cases
            val unsyncedCases = dao.getUnsyncedCases()
            for (case in unsyncedCases) {
                // SIMULATION: Push case to backend
                val success = simulatePushCase(case)
                if (success) {
                    if (case.isDeleted) {
                        dao.permanentlyDeleteCase(case.id)
                        Log.d("SyncWorker", "Permanently deleted case ${case.id} from local after sync")
                    } else {
                        dao.markCaseSynced(case.id)
                        Log.d("SyncWorker", "Synced case ${case.id}")
                    }
                }
            }

            // 2. Fetch unsynced attachments
            val unsyncedAttachments = dao.getUnsyncedAttachments()
            for (attachment in unsyncedAttachments) {
                // SIMULATION: Push attachment to backend
                val success = simulatePushAttachment(attachment)
                if (success) {
                    if (attachment.isDeleted) {
                        dao.permanentlyDeleteAttachment(attachment.id)
                    } else {
                        dao.markAttachmentSynced(attachment.id)
                        Log.d("SyncWorker", "Synced attachment ${attachment.id}")
                    }
                }
            }

            return Result.success()
        } catch (e: Exception) {
            Log.e("SyncWorker", "Sync failed", e)
            return Result.retry()
        }
    }

    private suspend fun simulatePushCase(case: Any): Boolean {
        delay(500) // Simulate network delay
        return true // Simulate success
    }

    private suspend fun simulatePushAttachment(attachment: Any): Boolean {
        delay(500) // Simulate network delay
        return true // Simulate success
    }
}
