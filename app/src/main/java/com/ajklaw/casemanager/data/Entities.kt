package com.ajklaw.casemanager.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ajklaw.casemanager.model.CaseStatus
import com.ajklaw.casemanager.model.CourtTier

import com.ajklaw.casemanager.model.UserRole

@Entity(tableName = "users")
data class User(
    @PrimaryKey val email: String,
    val passwordHash: String,
    val fullName: String,
    val role: UserRole = UserRole.LAWYER
)

@Entity(tableName = "cases")
data class LegalCase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String, // Associated user ID
    val caseNumber: String,
    val caseYear: String,
    val title: String,
    val forumTier: CourtTier,
    val judgeName: String,
    val caseType: String,
    val filingDate: Long,
    val nextHearingDate: Long?,
    val status: CaseStatus,
    val officeNotes: String,
    val urgencyStatus: String,
    val reminderSet: Boolean = false,
    val reminderMinutes: Int = 60, // Default 1 hour before
    val isSynced: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)

@Entity(
    tableName = "attachments",
    foreignKeys = [
        ForeignKey(
            entity = LegalCase::class,
            parentColumns = ["id"],
            childColumns = ["caseId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("caseId")]
)
data class Attachment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val caseId: Long,
    val title: String,
    val filePath: String,
    val uploadDate: Long,
    val fileType: String, // e.g., "PDF", "IMAGE"
    val isSynced: Boolean = false,
    val lastUpdated: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false
)
