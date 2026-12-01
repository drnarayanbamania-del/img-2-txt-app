package com.handwritingtotext.aitricker.core.entitlement

/**
 * What each plan may do. Pure rules, so the limits are testable without a phone or a store.
 *
 * A sideloaded APK cannot use Play Billing — it needs a Play install — so the paid tier is a
 * local unlock (see [ProPurchaseRepository]) and the limits here are what it buys.
 */
object ProPolicy {

    /** Pages a free install may put in one batch. */
    const val FREE_BATCH_PAGES = 5

    /** Pages a Pro install may put in one batch; the Play listing advertises 20. */
    const val PRO_BATCH_PAGES = 20

    fun batchLimit(plan: Plan): Int = if (plan == Plan.PRO) PRO_BATCH_PAGES else FREE_BATCH_PAGES

    fun canScanBatch(plan: Plan, pages: Int): Boolean = pages in 1..batchLimit(plan)

    /** One scan exports to PDF for free; a whole folder is the Pro feature. */
    fun canExportFolderPdf(plan: Plan): Boolean = plan == Plan.PRO

    fun batchLimitMessage(plan: Plan, pages: Int): String {
        val name = if (plan == Plan.PRO) "Pro" else "free"
        val tail = if (plan == Plan.FREE) ". Pro raises it to $PRO_BATCH_PAGES." else "."
        return "$pages pages do not fit a $name batch of ${batchLimit(plan)}" + tail
    }

    fun folderPdfMessage(): String =
        "Folder PDF is a Pro feature. A single scan still exports for free."
}
