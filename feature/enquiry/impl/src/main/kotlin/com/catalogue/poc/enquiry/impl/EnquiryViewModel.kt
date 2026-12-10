package com.catalogue.poc.enquiry.impl

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.catalogue.poc.enquiry.api.EnquiryRepository
import com.catalogue.poc.enquiry.api.THANK_YOU
import com.catalogue.poc.enquiry.api.validateEnquiry
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch

@HiltViewModel
class EnquiryViewModel @Inject constructor(
    private val repository: EnquiryRepository,
    savedState: SavedStateHandle,
) : ViewModel() {
    private val productId: Int = savedState.get<Int>("productId")
        ?: savedState.get<String>("productId")?.toIntOrNull()
        ?: -1

    var name by mutableStateOf("")
        private set
    var email by mutableStateOf("")
        private set
    var message by mutableStateOf("")
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var submitting by mutableStateOf(false)
        private set
    var thankYou by mutableStateOf<String?>(null)
        private set

    fun onName(value: String) { name = value }
    fun onEmail(value: String) { email = value }
    fun onMessage(value: String) { message = value }

    fun submit() {
        if (submitting || thankYou != null) return
        val validation = validateEnquiry(name, email, message)
        if (validation != null) {
            error = validation
            return
        }
        submitting = true
        error = null
        viewModelScope.launch {
            try {
                repository.submit(productId, name, email, message)
                thankYou = THANK_YOU
            } catch (_: Exception) {
                error = "We couldn't send your enquiry. Check your connection and try again."
            } finally {
                submitting = false
            }
        }
    }
}
