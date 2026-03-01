package com.autokabala.listener

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.Text
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.tasks.await

/**
 * Parsed output of a single payment screenshot.
 */
data class ParsedPayment(
    val senderName: String,
    val amount: String
)

/**
 * Extracts payment metadata (sender name + amount) from a screenshot shared
 * from Bit, Paybox, or similar Israeli payment apps.
 *
 * ## OCR engine choice
 * ML Kit v2 on-device text recognition supports five script families:
 *   Latin, Chinese, Devanagari, Japanese, Korean.
 *
 * **There is no `com.google.mlkit:text-recognition-hebrew` artifact** – that
 * package does not exist and the class `HebrewTextRecognizerOptions` is not
 * part of any official ML Kit release.
 *
 * The standard `TextRecognizerOptions.DEFAULT_OPTIONS` (Latin) is sufficient
 * for payment screenshots because:
 *  • Amounts (numbers + ₪ / "ש\"ח") are recognised perfectly.
 *  • Many Bit / Paybox notifications mix Latin characters with Hebrew.
 *  • Pure Hebrew glyphs (U+05D0–U+05EA) that _are_ recognised in mixed
 *    contexts are then extracted by regex post-processing.
 *
 * For a production app that requires high-accuracy standalone Hebrew OCR,
 * consider Google Cloud Vision API (requires internet) or Tesseract 4 with
 * the `heb.traineddata` model.
 */
class PaymentOcrParser(private val context: Context) {

    private val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    /**
     * Run OCR on the image at [uri] and return the extracted [ParsedPayment].
     * Must be called from a coroutine (suspend function).
     *
     * The [uri] is typically a content:// URI received from
     * [android.content.Intent.EXTRA_STREAM] – the system grants temporary
     * read permission automatically, so no extra manifest permission is needed.
     */
    suspend fun parseImage(uri: Uri): ParsedPayment {
        val image = InputImage.fromFilePath(context, uri)
        val result = recognizer.process(image).await()
        return extractPaymentData(result)
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private fun extractPaymentData(result: Text): ParsedPayment {
        val fullText = result.text
        val amount = extractAmount(fullText)
        val senderName = extractSenderName(fullText, result.textBlocks)
        return ParsedPayment(senderName = senderName, amount = amount)
    }

    /**
     * Looks for currency amount patterns in order of specificity.
     * Examples matched: ₪150, 150₪, 150 ₪, 150 ש"ח, 150.50, 1,500
     */
    private fun extractAmount(text: String): String {
        val patterns = listOf(
            // ₪ prefix: ₪150, ₪ 150.00
            Regex("""₪\s*(\d[\d,]*(?:\.\d{1,2})?)"""),
            // ₪ suffix: 150₪, 150 ₪
            Regex("""(\d[\d,]*(?:\.\d{1,2})?)\s*₪"""),
            // Hebrew "shekel" suffix: 150 ש"ח  or  150 שח
            Regex("""(\d[\d,]*(?:\.\d{1,2})?)\s*ש(?:")?ח"""),
            // Plain number fallback (2–5 digits, optional cents)
            Regex("""(?<!\d)(\d{2,5}(?:\.\d{2})?)(?!\d)""")
        )
        for (pattern in patterns) {
            val match = pattern.find(text) ?: continue
            // group(1) holds the digits; fall back to the whole match
            return (match.groups[1]?.value ?: match.value)
                .replace(",", "")
                .trim()
        }
        return ""
    }

    /**
     * Looks for the sender's name in the OCR text blocks.
     *
     * Strategy:
     * 1. Scan each TextBlock for sequences of Hebrew letters (U+05D0–U+05EA).
     * 2. Skip known UI labels (action verbs, app names, etc.).
     * 3. Accept candidates of 1–3 words as a likely personal name.
     * 4. Fall back to the first Hebrew sequence found anywhere in the text.
     */
    private fun extractSenderName(text: String, blocks: List<Text.TextBlock>): String {
        // Matches one or more consecutive Hebrew words (e.g. "דני לוי")
        val hebrewPhrase = Regex("""[\u05D0-\u05EA]{2,}(?:\s+[\u05D0-\u05EA]{2,})*""")

        // Common UI labels from Bit / Paybox that are NOT sender names
        val uiLabels = setOf(
            "שולם", "שלמת", "קיבלת", "קיבל", "העביר", "הועבר",
            "ביט", "פייבוקס", "תשלום", "סכום", "מזומן", "אשראי",
            "העברה", "אישור", "לתשלום", "שקל", "שקלים"
        )

        for (block in blocks) {
            for (match in hebrewPhrase.findAll(block.text)) {
                val candidate = match.value.trim()
                val words = candidate.split(Regex("""\s+"""))
                if (words.size in 1..3 && words.none { it in uiLabels }) {
                    return candidate
                }
            }
        }

        // Fallback: first Hebrew phrase anywhere
        return hebrewPhrase.find(text)?.value?.trim() ?: ""
    }
}
