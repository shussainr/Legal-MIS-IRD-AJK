package com.ajklaw.casemanager.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ajklaw.casemanager.data.LegalCase
import com.ajklaw.casemanager.model.CourtTier
import com.ajklaw.casemanager.repository.CaseRepository
import com.ajklaw.casemanager.sync.SyncManager
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class CaseListViewModel(
    private val repository: CaseRepository,
    private val userId: String,
    private val syncManager: SyncManager
) : ViewModel() {
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedTier = MutableStateFlow<CourtTier?>(null)
    val selectedTier = _selectedTier.asStateFlow()

    val unsyncedCount: StateFlow<Int> = repository.unsyncedCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val cases: StateFlow<List<LegalCase>> = combine(
        repository.getAllCases(userId),
        _searchQuery,
        _selectedTier
    ) { allCases, query, tier ->
        allCases.filter { case ->
            val matchesQuery = case.title.contains(query, ignoreCase = true) || 
                               case.caseNumber.contains(query, ignoreCase = true)
            val matchesTier = tier == null || case.forumTier == tier
            matchesQuery && matchesTier
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectTier(tier: CourtTier?) {
        _selectedTier.value = tier
    }

    fun triggerSync() {
        syncManager.triggerOneTimeSync()
    }
}
