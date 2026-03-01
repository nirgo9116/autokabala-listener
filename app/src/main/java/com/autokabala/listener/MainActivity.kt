package com.autokabala.listener

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.autokabala.listener.ui.theme.AutoKabalaListenerTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Handle an image shared to the app on cold start.
        handleSharedIntent(intent)

        setContent {
            AutoKabalaListenerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }

    /**
     * Called when the activity is already running (singleTop) and the user
     * shares another image without restarting the app.
     */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleSharedIntent(intent)
    }

    // -------------------------------------------------------------------------

    /**
     * Extracts the image URI from an ACTION_SEND intent and triggers OCR.
     *
     * The system grants temporary read permission for the shared content://
     * URI automatically (FLAG_GRANT_READ_URI_PERMISSION), so no extra
     * manifest permission is required.
     */
    private fun handleSharedIntent(intent: Intent) {
        if (intent.action != Intent.ACTION_SEND) return
        if (intent.type?.startsWith("image/") != true) return

        val imageUri: Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }

        imageUri?.let { viewModel.parseImageFromUri(it) }
    }
}
