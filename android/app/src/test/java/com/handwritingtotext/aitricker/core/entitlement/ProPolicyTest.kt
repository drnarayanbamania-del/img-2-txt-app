package com.handwritingtotext.aitricker.core.entitlement

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProPolicyTest {

    @Test
    fun freeStopsAtFivePagesAndProAtTwenty() {
        assertEquals(5, ProPolicy.batchLimit(Plan.FREE))
        assertEquals(20, ProPolicy.batchLimit(Plan.PRO))
    }

    @Test
    fun theBatchLimitsAreInclusive() {
        assertTrue(ProPolicy.canScanBatch(Plan.FREE, 5))
        assertTrue(ProPolicy.canScanBatch(Plan.PRO, 20))
        assertFalse(ProPolicy.canScanBatch(Plan.FREE, 6))
        assertFalse(ProPolicy.canScanBatch(Plan.PRO, 21))
    }

    @Test
    fun anEmptyBatchIsNeverAllowed() {
        assertFalse(ProPolicy.canScanBatch(Plan.FREE, 0))
        assertFalse(ProPolicy.canScanBatch(Plan.PRO, 0))
    }

    @Test
    fun folderPdfNeedsPro() {
        assertFalse(ProPolicy.canExportFolderPdf(Plan.FREE))
        assertTrue(ProPolicy.canExportFolderPdf(Plan.PRO))
    }

    @Test
    fun theTooManyPagesMessageNamesTheLimitAndTheUpgrade() {
        assertEquals(
            "6 pages do not fit a free batch of 5. Pro raises it to 20.",
            ProPolicy.batchLimitMessage(Plan.FREE, 6),
        )
        assertEquals(
            "21 pages do not fit a Pro batch of 20.",
            ProPolicy.batchLimitMessage(Plan.PRO, 21),
        )
    }

    @Test
    fun theFolderMessageSaysWhatStillWorks() {
        assertEquals(
            "Folder PDF is a Pro feature. A single scan still exports for free.",
            ProPolicy.folderPdfMessage(),
        )
    }
}
