package com.handwritingtotext.aitricker.core.entitlement

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SharedPreferencesProStoreTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Before
    fun clearTheStoredEntitlement() {
        context.getSharedPreferences("pro_entitlement", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun aNewInstallIsFree() {
        val store = SharedPreferencesProStore(context)

        assertEquals(Plan.FREE, store.plan())
        assertNull(store.paymentReportedAt())
    }

    @Test
    fun thePlanAndTheReportedPaymentSurviveANewInstance() {
        SharedPreferencesProStore(context).apply {
            setPlan(Plan.PRO)
            setPaymentReportedAt(42L)
        }

        val reopened = SharedPreferencesProStore(context)

        assertEquals(Plan.PRO, reopened.plan())
        assertEquals(42L, reopened.paymentReportedAt())
    }

    @Test
    fun clearingThePaymentRemovesIt() {
        val store = SharedPreferencesProStore(context)
        store.setPaymentReportedAt(7L)

        store.setPaymentReportedAt(null)

        assertNull(SharedPreferencesProStore(context).paymentReportedAt())
    }

    @Test
    fun freeIsWrittenBackOverPro() {
        val store = SharedPreferencesProStore(context)
        store.setPlan(Plan.PRO)

        store.setPlan(Plan.FREE)

        assertEquals(Plan.FREE, SharedPreferencesProStore(context).plan())
    }
}
