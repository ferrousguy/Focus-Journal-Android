package io.adapty.focusjournal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.adapty.focusjournal.data.model.JournalEntry
import io.adapty.focusjournal.data.repository.JournalRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.datetime.*
class ProfileManager(
    private val journalRepository: JournalRepository
) : ViewModel() {

    private val _isPremium = MutableStateFlow(false)
    val isPremium: StateFlow<Boolean> = _isPremium.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val entries: Flow<List<JournalEntry>> = journalRepository.getAllEntries()

    fun mockPurchasePremium() {
        _isPremium.value = true
    }

    fun addEntry(entryText: String) {
        if (entryText.isNotBlank()) {
            viewModelScope.launch {
                val entry = JournalEntry(
                    entry = entryText,
                    date = Instant.fromEpochMilliseconds(System.currentTimeMillis())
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