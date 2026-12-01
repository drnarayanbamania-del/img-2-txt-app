package com.handwritingtotext.aitricker.core.subscription

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import java.security.KeyFactory
import java.security.PublicKey
import java.security.Signature
import java.security.spec.X509EncodedKeySpec

/** The payload of a token that passed signature verification. */
data class SignedSubscription(
    @SerializedName("device") val deviceId: String,
    val plan: String,
    val status: String,
    val startAt: Long,
    val expiresAt: Long,
    val autoRenew: Boolean,
    val cancelledAt: Long?,
    val issuedAt: Long,
)

/**
 * Verifies the `v1.<payload>.<signature>` token the Pro verifier issues.
 *
 * The signing key lives only on the server, so a token edited on the phone (a longer expiry,
 * say) fails here and the app stays on Free. This is the only place a subscription is trusted.
 */
class SubscriptionVerifier(
    /** SPKI, base64: the verifier service's public key. */
    private val publicKeyBase64: String = PUBLIC_KEY_SPKI_BASE64,
) {

    private val gson = Gson()
    private val key: PublicKey? by lazy {
        runCatching {
            val der = Base64Url.decode(publicKeyBase64)
            KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(der))
        }.getOrNull()
    }

    /** Returns the payload only when the signature is valid and it belongs to this phone. */
    fun verify(token: String, expectedDeviceId: String): SignedSubscription? {
        val parts = token.trim().split('.')
        if (parts.size != 3 || parts[0] != VERSION) return null

        val payload = parts[1]
        val signature = runCatching { Base64Url.decode(parts[2]) }.getOrNull() ?: return null
        if (payload.isEmpty() || signature.isEmpty()) return null

        val verified = runCatching {
            val verifier = Signature.getInstance("SHA256withECDSA")
            verifier.initVerify(key ?: return null)
            verifier.update(payload.toByteArray(Charsets.UTF_8))
            verifier.verify(signature)
        }.getOrDefault(false)
        if (!verified) return null

        val signed = runCatching {
            gson.fromJson(
                String(Base64Url.decode(payload), Charsets.UTF_8),
                SignedSubscription::class.java,
            )
        }.getOrNull() ?: return null

        return signed.takeIf {
            it.deviceId == expectedDeviceId &&
                it.plan == PLAN &&
                it.expiresAt > it.startAt &&
                it.startAt > 0
        }
    }

    companion object {
        const val VERSION = "v1"
        const val PLAN = "pro-monthly"

        /**
         * The verifier service's ECDSA P-256 public key (SPKI). Safe to ship: it can only
         * check tokens, not mint them.
         */
        const val PUBLIC_KEY_SPKI_BASE64 =
            "MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAE3eo9LEXwL8HmuyH/92x7FrJOBeA4AVmFnVIafTDofbI" +
                "MHy1JyqrTBEFSCRQZXlDqfZu3XbiPzyeq9rtw4KB7iw=="
    }
}

/**
 * Base64 without padding, hand-rolled so minSdk 24 and plain JVM tests both work. Accepts the
 * URL-safe alphabet (- and _) as well as the standard one (+ and /): the token body and
 * signature are URL-safe, the public key is standard base64.
 */
internal object Base64Url {

    fun decode(value: String): ByteArray {
        val cleaned = value.trim().trimEnd('=')
        val out = ByteArray(cleaned.length * 3 / 4)
        var buffer = 0
        var bits = 0
        var index = 0
        for (char in cleaned) {
            val digit = digitOf(char)
            require(digit >= 0) { "Not base64: $char" }
            buffer = (buffer shl 6) or digit
            bits += 6
            if (bits >= 8) {
                bits -= 8
                out[index++] = ((buffer shr bits) and 0xFF).toByte()
            }
        }
        return out.copyOf(index)
    }

    private fun digitOf(char: Char): Int = when {
        char in 'A'..'Z' -> char - 'A'
        char in 'a'..'z' -> 26 + (char - 'a')
        char in '0'..'9' -> 52 + (char - '0')
        char == '-' || char == '+' -> 62
        char == '_' || char == '/' -> 63
        else -> -1
    }
}