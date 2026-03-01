package com.autokabala.listener

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.autokabala.listener.data.PaymentDatabase
import com.autokabala.listener.data.PaymentRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface UiState {
    data object Idle : UiState
    data object Loading : UiState
    data class Success(
        val senderName: String,
        val amount: String,
        /** Set after a receipt was created in iCount. */
        val iCountDocNumber: String = ""
    ) : UiState
    data class Error(val message: String) : UiState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<UiState>(UiState.Idle)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    private val ocrParser = PaymentOcrParser(application)
    private val db = PaymentDatabase.getDatabase(application)

    // iCount credentials – set these from your app settings / BuildConfig
    // before calling createReceipt().
    var iCountCredentials: ICountCredentials? = null

    // ---------------------------------------------------------------------------
    // OCR – called when an image is shared to the app
    // ---------------------------------------------------------------------------

    fun parseImageFromUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val parsed = ocrParser.parseImage(uri)
                // Persist locally right away (unconfirmed)
                db.paymentDao().insert(
                    PaymentRecord(
                        senderName = parsed.senderName,
                        amount = parsed.amount
                    )
                )
                _uiState.value = UiState.Success(
                    senderName = parsed.senderName,
                    amount = parsed.amount
                )
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "OCR failed")
            }
        }
    }

    // ---------------------------------------------------------------------------
    // iCount – create receipt from current parsed result
    // ---------------------------------------------------------------------------

    fun createReceipt() {
        val state = _uiState.value as? UiState.Success ?: return
        val creds = iCountCredentials ?: run {
            _uiState.value = UiState.Error("iCount credentials not configured")
            return
        }

        viewModelScope.launch {
            _uiState.value = UiState.Loading
            try {
                val apiClient = ReceiptApiClient(creds)
                val resp = apiClient.createReceiptForPayment(
                    senderName = state.senderName,
                    amountStr = state.amount
                )
                apiClient.close()

                _uiState.value = UiState.Success(
                    senderName = state.senderName,
                    amount = state.amount,
                    iCountDocNumber = resp.docNumber
                )
            } catch (e: Exception) {
                _uiState.value = UiState.Error(e.message ?: "Receipt creation failed")
            }
        }
    }

    fun reset() {
        _uiState.value = UiState.Idle
    }
}
