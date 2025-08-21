package io.adapty.focusjournal.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adapty.Adapty
import com.adapty.models.AdaptyProfile
import com.adapty.utils.AdaptyResult
import io.adapty.focusjournal.data.model.JournalEntry
import io.adapty.focusjournal.data.repository.JournalRepository
import io.adapty.focusjournal.utils.AppConstants
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileManager @Inject constructor(
    private val journalRepository: JournalRepository
) : ViewModel() {

    private val _customerProfile = MutableStateFlow<AdaptyProfile?>(null)
    val customerProfile: StateFlow<AdaptyProfile?> = _customerProfile.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val entries: Flow<List<JournalEntry>> = journalRepository.getAllEntries()

    val isPremium: StateFlow<Boolean> = customerProfile.map { profile ->
        profile?.accessLevels?.get(AppConstants.Adapty.ACCESS_LEVEL_ID)?.let { accessLevel ->
            accessLevel.isActive || accessLevel.isInGracePeriod || accessLevel.isLifetime
        } ?: false
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    init {
        refreshProfile()
    }

    fun refreshProfile() {
        viewModelScope.launch {
            _isLoading.value = true
            Adapty.getProfile { result ->
                when (result) {
                    is AdaptyResult.Success -> {
                        val profile = result.value
                        _customerProfile.value = profile
                    }
                    is AdaptyResult.Error -> {
                        _customerProfile.value = null
                    }
                }
            }
            _isLoading.value = false
        }
    }

    fun subscriptionPurchased(profile: AdaptyProfile?) {
        _customerProfile.value = profile
    }

    fun addEntry(entryText: String) {
        if (entryText.isNotBlank()) {
            viewModelScope.launch {
                val entry = JournalEntry(
                    entry = entryText,
                    date = kotlin.time.Instant.fromEpochMilliseconds(System.currentTimeMillis())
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