package com.ajklaw.casemanager.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ajklaw.casemanager.data.Attachment
import com.ajklaw.casemanager.data.LegalCase
import com.ajklaw.casemanager.model.CaseStatus
import com.ajklaw.casemanager.model.CourtTier
import com.ajklaw.casemanager.repository.CaseRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

import com.ajklaw.casemanager.notifications.NotificationHelper

class CaseEntryViewModel(
    private val repository: CaseRepository,
    private val userId: String,
    private val notificationHelper: NotificationHelper
) : ViewModel() {
    private val _caseId = MutableStateFlow<Long?>(null)
    
    private val _caseNumber = MutableStateFlow("")
    val caseNumber = _caseNumber.asStateFlow()
    
    private val _caseYear = MutableStateFlow("")
    val caseYear = _caseYear.asStateFlow()
    
    private val _title = MutableStateFlow("")
    val title = _title.asStateFlow()
    
    private val _forumTier = MutableStateFlow(CourtTier.HIGH_COURT)
    val forumTier = _forumTier.asStateFlow()
    
    private val _judgeName = MutableStateFlow("")
    val judgeName = _judgeName.asStateFlow()
    
    private val _caseType = MutableStateFlow("")
    val caseType = _caseType.asStateFlow()
    
    private val _filingDate = MutableStateFlow(System.currentTimeMillis())
    val filingDate = _filingDate.asStateFlow()
    
    private val _nextHearingDate = MutableStateFlow<Long?>(null)
    val nextHearingDate = _nextHearingDate.asStateFlow()
    
    private val _status = MutableStateFlow(CaseStatus.PENDING)
    val status = _status.asStateFlow()
    
    private val _officeNotes = MutableStateFlow("")
    val officeNotes = _officeNotes.asStateFlow()
    
    private val _urgencyStatus = MutableStateFlow("")
    val urgencyStatus = _urgencyStatus.asStateFlow()

    private val _reminderSet = MutableStateFlow(false)
    val reminderSet = _reminderSet.asStateFlow()

    private val _reminderMinutes = MutableStateFlow(60)
    val reminderMinutes = _reminderMinutes.asStateFlow()

    private val _attachments = MutableStateFlow<List<Attachment>>(emptyList())
    val attachments = _attachments.asStateFlow()

    fun loadCase(id: Long) {
        viewModelScope.launch {
            repository.getCaseById(id)?.let { case ->
                _caseId.value = case.id
                _caseNumber.value = case.caseNumber
                _caseYear.value = case.caseYear
                _title.value = case.title
                _forumTier.value = case.forumTier
                _judgeName.value = case.judgeName
                _caseType.value = case.caseType
                _filingDate.value = case.filingDate
                _nextHearingDate.value = case.nextHearingDate
                _status.value = case.status
                _officeNotes.value = case.officeNotes
                _urgencyStatus.value = case.urgencyStatus
                _reminderSet.value = case.reminderSet
                _reminderMinutes.value = case.reminderMinutes
                
                repository.getAttachmentsForCase(id).collect {
                    _attachments.value = it
                }
            }
        }
    }

    fun updateCaseNumber(v: String) { _caseNumber.value = v }
    fun updateCaseYear(v: String) { _caseYear.value = v }
    fun updateTitle(v: String) { _title.value = v }
    fun updateForumTier(v: CourtTier) { _forumTier.value = v }
    fun updateJudge(v: String) { _judgeName.value = v }
    fun updateCaseType(v: String) { _caseType.value = v }
    fun updateFilingDate(v: Long) { _filingDate.value = v }
    fun updateNextHearing(v: Long?) { _nextHearingDate.value = v }
    fun updateStatus(v: CaseStatus) { _status.value = v }
    fun updateOfficeNotes(v: String) { _officeNotes.value = v }
    fun updateUrgency(v: String) { _urgencyStatus.value = v }
    fun updateReminderSet(v: Boolean) { _reminderSet.value = v }
    fun updateReminderMinutes(v: Int) { _reminderMinutes.value = v }

    fun saveCase(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val case = LegalCase(
                id = _caseId.value ?: 0,
                userId = userId,
                caseNumber = _caseNumber.value,
                caseYear = _caseYear.value,
                title = _title.value,
                forumTier = _forumTier.value,
                judgeName = _judgeName.value,
                caseType = _caseType.value,
                filingDate = _filingDate.value,
                nextHearingDate = _nextHearingDate.value,
                status = _status.value,
                officeNotes = _officeNotes.value,
                urgencyStatus = _urgencyStatus.value,
                reminderSet = _reminderSet.value,
                reminderMinutes = _reminderMinutes.value
            )
            val newId = if (case.id == 0L) {
                repository.insertCase(case)
            } else {
                repository.updateCase(case)
                case.id
            }
            _caseId.value = newId

            // Handle Notifications
            if (_reminderSet.value && _nextHearingDate.value != null) {
                notificationHelper.scheduleReminder(
                    newId,
                    _title.value,
                    _nextHearingDate.value!!,
                    _reminderMinutes.value
                )
            } else {
                notificationHelper.cancelReminder(newId)
            }

            onSuccess()
        }
    }

    fun addAttachment(title: String, path: String, type: String) {
        viewModelScope.launch {
            val currentCaseId = _caseId.value
            if (currentCaseId != null) {
                val attachment = Attachment(
                    caseId = currentCaseId,
                    title = title,
                    filePath = path,
                    uploadDate = System.currentTimeMillis(),
                    fileType = type
                )
                repository.insertAttachment(attachment)
            }
        }
    }

    fun deleteCase(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val case = LegalCase(
                id = _caseId.value ?: 0,
                userId = userId,
                caseNumber = _caseNumber.value,
                caseYear = _caseYear.value,
                title = _title.value,
                forumTier = _forumTier.value,
                judgeName = _judgeName.value,
                caseType = _caseType.value,
                filingDate = _filingDate.value,
                nextHearingDate = _nextHearingDate.value,
                status = _status.value,
                officeNotes = _officeNotes.value,
                urgencyStatus = _urgencyStatus.value,
                reminderSet = _reminderSet.value,
                reminderMinutes = _reminderMinutes.value
            )
            repository.deleteCase(case)
            notificationHelper.cancelReminder(case.id)
            onSuccess()
        }
    }
}
