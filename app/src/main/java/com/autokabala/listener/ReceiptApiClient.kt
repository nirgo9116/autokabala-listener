package com.autokabala.listener

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

// ---------------------------------------------------------------------------
// iCount API – data models
// ---------------------------------------------------------------------------

/**
 * Credentials sent with every iCount API request.
 * Fill these from your iCount account settings page.
 */
data class ICountCredentials(
    val cid: String,   // Company ID
    val user: String,  // iCount username (e-mail)
    val pass: String   // iCount password
)

@Serializable
data class ClientSearchRequest(
    val cid: String,
    val user: String,
    val pass: String,
    val action: String = "client_get",
    @SerialName("client_name") val clientName: String
)

@Serializable
data class ClientCreateRequest(
    val cid: String,
    val user: String,
    val pass: String,
    val action: String = "client_create",
    @SerialName("client_name") val clientName: String,
    val email: String = "",
    val phone: String = ""
)

@Serializable
data class DocCreateRequest(
    val cid: String,
    val user: String,
    val pass: String,
    val action: String = "doc_create",
    val doctype: String = "receipt",
    @SerialName("client_id") val clientId: String,
    val currency: String = "ils",
    val items: List<ReceiptItem>
)

@Serializable
data class ReceiptItem(
    val description: String,
    val quantity: Int = 1,
    @SerialName("unit_price") val unitPrice: Double
)

@Serializable
data class ICountClientResponse(
    val status: Boolean = false,
    @SerialName("error_code") val errorCode: Int = 0,
    @SerialName("error_msg") val errorMsg: String = "",
    /** Populated on successful client_get */
    @SerialName("client_id") val clientId: String = "",
    @SerialName("client_name") val clientName: String = ""
)

@Serializable
data class ICountDocResponse(
    val status: Boolean = false,
    @SerialName("error_code") val errorCode: Int = 0,
    @SerialName("error_msg") val errorMsg: String = "",
    @SerialName("docnum") val docNumber: String = "",
    @SerialName("doc_url") val docUrl: String = ""
)

// ---------------------------------------------------------------------------
// API client
// ---------------------------------------------------------------------------

/**
 * Wraps iCount API v3 calls required for automated receipt generation.
 *
 * Usage:
 * ```kotlin
 * val client = ReceiptApiClient(ICountCredentials("my-cid", "user@co.il", "secret"))
 * val docResp = client.createReceiptForPayment(senderName = "דני לוי", amountStr = "150")
 * client.close()
 * ```
 */
class ReceiptApiClient(private val credentials: ICountCredentials) {

    companion object {
        private const val BASE_URL = "https://api.icount.co.il/api/v3.php"
    }

    private val http = HttpClient(Android) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
            })
        }
        install(Logging) { level = LogLevel.INFO }
    }

    /**
     * Finds an existing iCount client by name, or creates one if not found.
     * Returns the client_id string.
     */
    suspend fun findOrCreateClient(name: String): String {
        // 1. Try to find by name
        val searchResp: ICountClientResponse = http.post(BASE_URL) {
            contentType(ContentType.Application.Json)
            setBody(
                ClientSearchRequest(
                    cid = credentials.cid,
                    user = credentials.user,
                    pass = credentials.pass,
                    clientName = name
                )
            )
        }.body()

        if (searchResp.status && searchResp.clientId.isNotBlank()) {
            return searchResp.clientId
        }

        // 2. Client not found – create a new one
        val createResp: ICountClientResponse = http.post(BASE_URL) {
            contentType(ContentType.Application.Json)
            setBody(
                ClientCreateRequest(
                    cid = credentials.cid,
                    user = credentials.user,
                    pass = credentials.pass,
                    clientName = name
                )
            )
        }.body()

        if (!createResp.status) {
            error("iCount client_create failed: ${createResp.errorMsg} (${createResp.errorCode})")
        }
        return createResp.clientId
    }

    /**
     * Creates a receipt in iCount for the given sender and amount.
     *
     * @param senderName Hebrew or Latin name parsed from the payment screenshot.
     * @param amountStr  Numeric string (e.g. "150" or "150.50").
     * @return The created document's number (docnum) from iCount.
     */
    suspend fun createReceiptForPayment(senderName: String, amountStr: String): ICountDocResponse {
        val amount = amountStr.toDoubleOrNull()
            ?: error("Cannot parse amount: '$amountStr'")

        val clientId = findOrCreateClient(senderName)

        val resp: ICountDocResponse = http.post(BASE_URL) {
            contentType(ContentType.Application.Json)
            setBody(
                DocCreateRequest(
                    cid = credentials.cid,
                    user = credentials.user,
                    pass = credentials.pass,
                    clientId = clientId,
                    items = listOf(
                        ReceiptItem(
                            description = "תשלום מ-$senderName",
                            unitPrice = amount
                        )
                    )
                )
            )
        }.body()

        if (!resp.status) {
            error("iCount doc_create failed: ${resp.errorMsg} (${resp.errorCode})")
        }
        return resp
    }

    fun close() = http.close()
}
