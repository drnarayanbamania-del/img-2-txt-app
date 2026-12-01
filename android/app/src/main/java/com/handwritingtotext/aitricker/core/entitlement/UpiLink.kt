package com.handwritingtotext.aitricker.core.entitlement

/**
 * Builds a `upi://pay` link, so any UPI app on the phone can take the payment without Play
 * Billing. Plain string work (no `android.net.Uri`), so the encoding is unit-testable.
 */
object UpiLink {

    /**
     * [amountInRupees] comes from the build (`-PproPriceInr=` via `BuildConfig.PRO_PRICE_INR`);
     * null leaves the amount out, so the UPI app asks the payer for it.
     */
    fun build(
        upiId: String,
        payeeName: String,
        amountInRupees: String? = null,
        note: String? = "BAMANIA'S WRITING TO TEXT Pro",
    ): String {
        require(upiId.isNotBlank()) { "A UPI ID is needed to build a payment link." }

        val params = buildList {
            add("pa" to upiId.trim())
            if (payeeName.isNotBlank()) add("pn" to payeeName)
            add("cu" to "INR")
            amountInRupees?.takeIf { it.isNotBlank() }?.let { add("am" to it) }
            note?.takeIf { it.isNotBlank() }?.let { add("tn" to it) }
        }
        return params.joinToString(separator = "&", prefix = "upi://pay?") { (key, value) ->
            "$key=${encode(value)}"
        }
    }

    /** Percent-encodes every UTF-8 byte outside the RFC 3986 unreserved set. */
    fun encode(value: String): String = buildString {
        for (raw in value.toByteArray(Charsets.UTF_8)) {
            val byte = raw.toInt() and 0xFF
            val char = byte.toChar()
            if (byte < 0x80 && (char.isLetterOrDigit() || char in UNRESERVED)) {
                append(char)
            } else {
                append('%')
                append(HEX[byte shr 4])
                append(HEX[byte and 0x0F])
            }
        }
    }

    private const val UNRESERVED = "-._~"
    private const val HEX = "0123456789ABCDEF"
}
