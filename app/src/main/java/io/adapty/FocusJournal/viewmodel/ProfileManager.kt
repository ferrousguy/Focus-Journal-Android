package io.adapty.FocusJournal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.adapty.FocusJournal.data.model.JournalEntry
import io.adapty.FocusJournal.data.repository.JournalRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
class ProfileManager(
    private val journalRepository: JournalRepository
) : ViewModel() {

    private val _isPremium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val entries: Flow<List<JournalEntry>> = journalRepository.getAllEntries()

    init {
        refreshProfile()
    }

    fun refreshProfile() {
        // No longer needed for mock implementation
    }

    fun mockPurchasePremium() {
        _isPremium.value = true
    }

    fun addEntry(entryText: String) {
        if (entryText.isNotBlank()) {
            viewModelScope.launch {
                val entry = JournalEntry(
                    entry = entryText,
                    date = Clock.System.now()
                )
                journalRepository.addEntry(entry)
            }
        }
    }

    fun deleteEntry(entry: JournalEntry) {
        viewModelScope.launch {
            journalRepository.deleteEntry(entry)
        }
    }
}