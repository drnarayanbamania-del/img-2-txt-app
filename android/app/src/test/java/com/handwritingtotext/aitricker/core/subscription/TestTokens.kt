package com.handwritingtotext.aitricker.core.subscription

import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.Signature
import java.security.spec.ECGenParameterSpec
import java.util.Base64

/**
 * Mints subscription tokens the way the verifier service does (ECDSA P-256, DER signature,
 * URL-safe base64), so the app's checks can be tested without the network.
 */
object TestTokens {

    fun keyPair(): KeyPair =
        KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1")) }.generateKeyPair()

    fun publicKeyBase64(pair: KeyPair): String =
        Base64.getEncoder().encodeToString(pair.public.encoded)

    fun token(
        payload: Map<String, Any?>,
        privateKey: PrivateKey,
    ): String {
        val body = base64Url(payload.toJson().toByteArray(Charsets.UTF_8))
        val signature = Signature.getInstance("SHA256withECDSA").run {
            initSign(privateKey)
            update(body.toByteArray(Charsets.UTF_8))
            sign()
        }
        return "v1.$body.${base64Url(signature)}"
    }

    fun payload(
        deviceId: String = DEVICE,
        expiresAt: Long = 2_000L,
        startAt: Long = 1_000L,
        plan: String = "pro-monthly",
        autoRenew: Boolean = true,
        cancelledAt: Long? = null,
    ): Map<String, Any?> = linkedMapOf(
        "v" to 1,
        "device" to deviceId,
        "plan" to plan,
        "status" to "active",
        "startAt" to startAt,
        "expiresAt" to expiresAt,
        "autoRenew" to autoRenew,
        "cancelledAt" to cancelledAt,
        "issuedAt" to startAt,
    )

    fun base64Url(bytes: ByteArray): String =
        Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)

    fun replacePayload(token: String, payload: Map<String, Any?>): String {
        val signature = token.split('.')[2]
        return "v1.${base64Url(payload.toJson().toByteArray(Charsets.UTF_8))}.$signature"
    }

    fun payloadOf(token: String): Map<*, *> = TestJson.parse(
        String(Base64.getUrlDecoder().decode(token.split('.')[1]), Charsets.UTF_8),
    )

    const val DEVICE = "device123456"

    private fun Map<String, Any?>.toJson(): String = TestJson.write(this)
}

/** Tiny JSON writer/reader so the tests do not depend on the app's Gson setup. */
internal object TestJson {

    fun write(map: Map<String, Any?>): String = map.entries.joinToString(",", "{", "}") { (key, value) ->
        "\"$key\":${writeValue(value)}"
    }

    private fun writeValue(value: Any?): String = when (value) {
        null -> "null"
        is Number, is Boolean -> value.toString()
        else -> "\"$value\""
    }

    fun parse(json: String): Map<String, Any?> {
        val body = json.trim().removePrefix("{").removeSuffix("}")
        if (body.isBlank()) return emptyMap()
        return body.split(",").associate { pair ->
            val index = pair.indexOf(':')
            val key = pair.substring(0, index).trim().trim('"')
            val raw = pair.substring(index + 1).trim()
            key to parseValue(raw)
        }
    }

    private fun parseValue(raw: String): Any? = when {
        raw == "null" -> null
        raw == "true" -> true
        raw == "false" -> false
        raw.startsWith("\"") -> raw.trim('"')
        raw.contains('.') -> raw.toDouble()
        else -> raw.toLongOrNull()
    }
}