package com.autokabala.listener

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PaymentDetails(
    val senderName: String = "",
    val amount: Double = 0.0,
    val rawText: String = ""
)

data class UiState(
    val isLoading: Boolean = false,
    val paymentDetails: PaymentDetails? = null,
    val errorMessage: String? = null,
    val receiptCreated: Boolean = false
)

class MainViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    /** Runs ML Kit OCR on [imageUri] and populates the UI with extracted details. */
    fun parsePaymentImage(context: Context, imageUri: Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                val details = PaymentOcrParser.parseImage(context, imageUri)
                _uiState.value = _uiState.value.copy(isLoading = false, paymentDetails = details)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "שגיאה בניתוח התמונה: ${e.localizedMessage}"
                )
            }
        }
    }

    /** Submits a receipt creation request to the iCount API. */
    fun createReceipt() {
        val details = _uiState.value.paymentDetails ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                ReceiptApiClient.createReceipt(
                    clientName = details.senderName,
                    amount = details.amount
                )
                _uiState.value = _uiState.value.copy(isLoading = false, receiptCreated = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "שגיאה ביצירת קבלה: ${e.localizedMessage}"
                )
            }
        }
    }

    fun clearState() {
        _uiState.value = UiState()
    }
}
