package com.handwritingtotext.aitricker.core.subscription

import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Talks to the Pro verifier over HTTPS. Small enough that OkHttp would be another dependency;
 * [java.net.HttpURLConnection] is on every Android version the app supports.
 */
class HttpSubscriptionApi(
    private val baseUrl: String,
    private val timeoutMillis: Int = 15_000,
) : SubscriptionApi {

    private val gson = Gson()

    override suspend fun fetch(deviceId: String): SubscriptionSnapshot = withContext(Dispatchers.IO) {
        val url = "${baseUrl.trimEnd('/')}/api/subscription?deviceId=${encode(deviceId)}"
        parse(request("GET", url, null))
    }

    override suspend fun claim(deviceId: String, utr: String): SubscriptionSnapshot = withContext(Dispatchers.IO) {
        val body = gson.toJson(mapOf("deviceId" to deviceId, "utr" to utr))
        parse(request("POST", "${baseUrl.trimEnd('/')}/api/claim", body))
    }

    override suspend fun cancel(deviceId: String): SubscriptionSnapshot = withContext(Dispatchers.IO) {
        val body = gson.toJson(mapOf("deviceId" to deviceId))
        parse(request("POST", "${baseUrl.trimEnd('/')}/api/subscription/cancel", body))
    }

    private fun request(method: String, url: String, body: String?): JsonObject {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = timeoutMillis
            readTimeout = timeoutMillis
            setRequestProperty("Accept", "application/json")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }

        try {
            body?.let { payload ->
                connection.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val json = runCatching { gson.fromJson(text, JsonObject::class.java) }.getOrNull()
            if (code !in 200..299) {
                val message = json?.get("error")?.takeIf { !it.isJsonNull }?.asString
                throw SubscriptionException(message ?: "The subscription server answered $code.")
            }
            return json ?: throw SubscriptionException("The subscription server sent no answer.")
        } catch (error: IOException) {
            throw SubscriptionException("Could not reach the subscription server.")
        } finally {
            connection.disconnect()
        }
    }

    private fun parse(json: JsonObject): SubscriptionSnapshot {
        // The API intentionally returns pendingClaim: null when there is no pending payment.
        // Only read it as an object when the JSON value is actually an object.
        val pending = json.get("pendingClaim")
            ?.takeIf { it.isJsonObject }
            ?.asJsonObject
        return SubscriptionSnapshot(
            status = json.string("status") ?: "none",
            startAt = json.long("startAt"),
            expiresAt = json.long("expiresAt"),
            autoRenew = json.get("autoRenew")?.takeIf { !it.isJsonNull }?.asBoolean ?: false,
            cancelledAt = json.long("cancelledAt"),
            pendingClaimId = pending?.long("claimId"),
            pendingUtr = pending?.string("utr"),
            token = json.string("token"),
        )
    }

    private fun JsonObject.string(key: String): String? =
        get(key)?.takeIf { !it.isJsonNull }?.asString

    private fun JsonObject.long(key: String): Long? =
        get(key)?.takeIf { !it.isJsonNull }?.asLong

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")
}