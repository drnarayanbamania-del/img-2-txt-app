package com.handwritingtotext.aitricker.core.subscription

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SubscriptionVerifierTest {

    private val keys = TestTokens.keyPair()
    private val verifier = SubscriptionVerifier(TestTokens.publicKeyBase64(keys))
    private val token = TestTokens.token(TestTokens.payload(), keys.private)

    @Test
    fun aSignedTokenForThisDeviceIsAccepted() {
        val signed = verifier.verify(token, TestTokens.DEVICE)

        assertEquals(TestTokens.DEVICE, signed?.deviceId)
        assertEquals("pro-monthly", signed?.plan)
        assertEquals(1_000L, signed?.startAt)
        assertEquals(2_000L, signed?.expiresAt)
        assertEquals(true, signed?.autoRenew)
    }

    @Test
    fun aTokenForAnotherDeviceIsRefused() {
        assertNull(verifier.verify(token, "someoneelse123"))
    }

    @Test
    fun anEditedExpiryFailsTheSignature() {
        val longer = TestTokens.replacePayload(token, TestTokens.payload(expiresAt = 999_999_999_999L))

        assertNull(verifier.verify(longer, TestTokens.DEVICE))
    }

    @Test
    fun aTokenSignedByAnotherKeyIsRefused() {
        val other = TestTokens.keyPair()
        val forged = TestTokens.token(TestTokens.payload(), other.private)

        assertNull(verifier.verify(forged, TestTokens.DEVICE))
    }

    @Test
    fun anotherPlanIsRefused() {
        val stolen = TestTokens.token(TestTokens.payload(plan = "pro-lifetime"), keys.private)

        assertNull(verifier.verify(stolen, TestTokens.DEVICE))
    }

    @Test
    fun anExpiryBeforeTheStartIsRefused() {
        val broken = TestTokens.token(TestTokens.payload(startAt = 5_000L, expiresAt = 4_000L), keys.private)

        assertNull(verifier.verify(broken, TestTokens.DEVICE))
    }

    @Test
    fun malformedTokensAreRefused() {
        assertNull(verifier.verify("", TestTokens.DEVICE))
        assertNull(verifier.verify("v1.only-two-parts", TestTokens.DEVICE))
        assertNull(verifier.verify("v2.${token.split('.')[1]}.${token.split('.')[2]}", TestTokens.DEVICE))
        assertNull(verifier.verify("v1.not-base64!!.also-bad!!", TestTokens.DEVICE))
    }

    @Test
    fun anEmptyPublicKeyVerifiesNothing() {
        val unconfigured = SubscriptionVerifier("")

        assertNull(unconfigured.verify(token, TestTokens.DEVICE))
        assertTrue(true)
    }
}