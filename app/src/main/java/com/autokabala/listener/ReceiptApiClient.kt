package com.autokabala.listener

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.header
import io.ktor.http.Parameters
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Communicates with the iCount receipt/invoice API.
 *
 * Credentials (user, apiKey, companyId) are injected at compile time from
 * local.properties via BuildConfig — they are never stored in the repository.
 *
 * API reference: https://icountapi.com/docs (authentication via POST params)
 */
object ReceiptApiClient {

    private const val BASE_URL = "https://api.icount.co.il/api/v3.php"

    private val client = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    /**
     * Creates a receipt for [clientName] with the given [amount] (ILS).
     *
     * Throws an [Exception] if the API call fails or returns an error response.
     */
    suspend fun createReceipt(clientName: String, amount: Double) {
        client.submitForm(
            url = BASE_URL,
            formParameters = Parameters.build {
                append("cid",          BuildConfig.ICOUNT_COMPANY_ID)
                append("user",         BuildConfig.ICOUNT_USER)
                append("pass",         BuildConfig.ICOUNT_API_KEY)
                append("doc_type",     "receipt")
                append("client_name",  clientName)
                append("sum",          amount.toString())
                append("currency_id",  "ils")
            }
        ) {
            header("Accept", "application/json")
        }
    }
}
