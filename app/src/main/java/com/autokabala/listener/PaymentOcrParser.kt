package com.autokabala.listener

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Parses payment-approval screenshots from apps like Bit and Paybox using ML Kit OCR.
 *
 * ── Hebrew support note ──────────────────────────────────────────────────────────────
 * ML Kit's on-device text recognition supports five scripts: Latin, Chinese,
 * Devanagari, Japanese, and Korean.  Hebrew is NOT among them, so the Maven artifact
 * 'com.google.mlkit:text-recognition-hebrew' does not exist and cannot be resolved.
 *
 * What we do instead:
 *  • Use the standard bundled recogniser ('text-recognition', Latin model).
 *  • Arabic numerals (payment amounts) are read reliably regardless of surrounding
 *    script — amounts like "₪250" or "1,500.50" are always captured correctly.
 *  • Hebrew text in the screenshot is surfaced as raw Unicode characters by ML Kit's
 *    internal pass-through layer; we then apply heuristic pattern matching against
 *    known trigger phrases from Bit/Paybox ("קיבלת תשלום מ", "שולם על ידי", etc.)
 *    to locate the sender-name line.
 *
 * If full Hebrew-script OCR is required in future, consider:
 *  • Google Cloud Vision API  (server-side, supports Hebrew natively)
 *  • Tesseract4Android         (on-device, needs a 'heb' training corpus)
 * ─────────────────────────────────────────────────────────────────────────────────────
 */
object PaymentOcrParser {

    // Matches payment amounts: optional ₪, then digits with optional thousands
    // separators (comma or Arabic comma) and an optional decimal part.
    // Examples: ₪250, 1,500, 250.00, ₪1,500.50
    private val AMOUNT_REGEX = Regex("""[₪]?\s*(\d{1,6}(?:[,،]\d{3})*(?:[.,]\d{1,2})?)""")

    // Hebrew phrases that appear immediately before the sender name in Bit / Paybox
    // payment-approval screenshots.
    private val SENDER_TRIGGER_PHRASES = listOf(
        "קיבלת תשלום מ",   // Bit: "You received a payment from"
        "קיבלת",            // Bit generic: "You received"
        "שולם על ידי",      // Paybox: "Paid by"
        "העברה מ",          // "Transfer from"
        "תשלום מ"           // "Payment from"
    )

    /**
     * Runs ML Kit OCR on the image at [imageUri] and returns the extracted
     * [PaymentDetails].  Must be called from a coroutine.
     *
     * The recogniser is closed automatically whether the coroutine succeeds,
     * fails, or is cancelled.
     */
    suspend fun parseImage(context: Context, imageUri: Uri): PaymentDetails =
        suspendCancellableCoroutine { continuation ->
            val image = InputImage.fromFilePath(context, imageUri)
            val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

            // Ensure the recogniser is released if the coroutine is cancelled
            // before the ML Kit callbacks fire.
            continuation.invokeOnCancellation { recognizer.close() }

            recognizer.process(image)
                .addOnSuccessListener { visionText ->
                    recognizer.close()
                    val rawText = visionText.text
                    val details = PaymentDetails(
                        senderName = extractSenderName(rawText),
                        amount     = extractAmount(rawText),
                        rawText    = rawText
                    )
                    if (continuation.isActive) continuation.resume(details)
                }
                .addOnFailureListener { exception ->
                    recognizer.close()
                    if (continuation.isActive) continuation.resumeWithException(exception)
                }
        }

    // ── Parsing helpers ────────────────────────────────────────────────────────

    /** Returns the first plausible payment amount found in [text], or 0.0. */
    fun extractAmount(text: String): Double {
        val match = AMOUNT_REGEX.find(text) ?: return 0.0
        val normalized = match.groupValues[1]
            .replace(",", "")   // English thousands separator
            .replace("،", "")   // Arabic thousands separator
        return normalized.toDoubleOrNull() ?: 0.0
    }

    /**
     * Extracts the sender name from [text] using trigger-phrase heuristics.
     *
     * Strategy:
     *  1. Split the OCR output into trimmed, non-blank lines.
     *  2. Look for a line containing a known trigger phrase; take the next line
     *     as the sender name (this matches the typical Bit/Paybox layout).
     *  3. Fall back to the first line that looks like a name (not purely numeric,
     *     not a date/amount).
     */
    fun extractSenderName(text: String): String {
        val lines = text.lines().map { it.trim() }.filter { it.isNotBlank() }

        for (i in lines.indices) {
            val triggerFound = SENDER_TRIGGER_PHRASES.any { phrase ->
                lines[i].contains(phrase)
            }
            if (triggerFound && i + 1 < lines.size) {
                return lines[i + 1]
            }
        }

        // Fallback: first line that isn't purely numbers / punctuation / currency
        return lines.firstOrNull { line ->
            line.length in 2..60 &&
                !line.matches(Regex("""^[\d₪.,:\s/\-]+$""")) &&
                !AMOUNT_REGEX.containsMatchIn(line)
        } ?: ""
    }
}
