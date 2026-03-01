package com.autokabala.listener.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.autokabala.listener.UiState

@Composable
fun CreateReceiptScreen(
    uiState: UiState,
    onCreateReceipt: () -> Unit,
    onClearState: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when {
            uiState.isLoading -> {
                CircularProgressIndicator()
                Spacer(Modifier.height(12.dp))
                Text("מעבד תמונה…")
            }

            uiState.receiptCreated -> {
                Text(
                    text = "✓ קבלה נוצרה בהצלחה!",
                    style = MaterialTheme.typography.headlineSmall
                )
                Spacer(Modifier.height(20.dp))
                Button(onClick = onClearState) { Text("המשך") }
            }

            uiState.paymentDetails != null -> {
                val details = uiState.paymentDetails
                Text("פרטי תשלום שזוהו", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))

                OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("שם שולח: ${details.senderName.ifBlank { "לא זוהה" }}")
                        Text("סכום:     ₪${details.amount}")
                    }
                }

                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onCreateReceipt,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("צור קבלה ב-iCount")
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onClearState,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("ביטול")
                }
            }

            else -> {
                Text(
                    text = "שתף תמונת אישור תשלום מ-Bit או Paybox\nכדי ליצור קבלה אוטומטית.",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        }

        uiState.errorMessage?.let { error ->
            Spacer(Modifier.height(16.dp))
            Text(error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
        }
    }
}
