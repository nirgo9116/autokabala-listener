package com.autokabala.listener

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.autokabala.listener.ui.CreateReceiptScreen
import com.autokabala.listener.ui.theme.AutoKabalaListenerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Handle a share intent that launched this activity from scratch.
        handleIncomingShareIntent(intent)

        setContent {
            AutoKabalaListenerTheme {
                val uiState by viewModel.uiState.collectAsState()
                CreateReceiptScreen(
                    uiState = uiState,
                    onCreateReceipt = { viewModel.createReceipt() },
                    onClearState = { viewModel.clearState() }
                )
            }
        }
    }

    /**
     * Called when the activity is already running (launchMode="singleTop") and
     * receives a new share intent — e.g. the user shares a second screenshot
     * without having left the app.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingShareIntent(intent)
    }

    /**
     * Checks whether [intent] is an ACTION_SEND image share and, if so, extracts
     * the image URI and hands it to the ViewModel for OCR processing.
     *
     * URI retrieval uses the type-safe overload on API 33+ and falls back to the
     * legacy overload on older devices to avoid deprecation warnings while
     * preserving backwards compatibility down to minSdk 26.
     */
    private fun handleIncomingShareIntent(intent: Intent) {
        if (intent.action != Intent.ACTION_SEND) return
        if (intent.type?.startsWith("image/") != true) return

        val imageUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }

        if (imageUri != null) {
            viewModel.parsePaymentImage(applicationContext, imageUri)
        }
    }
}
