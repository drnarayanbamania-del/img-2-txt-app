package com.handwritingtotext.aitricker

import android.content.Context
import com.handwritingtotext.aitricker.BuildConfig
import com.handwritingtotext.aitricker.core.subscription.HttpSubscriptionApi
import com.handwritingtotext.aitricker.core.subscription.SharedPreferencesSubscriptionStore
import com.handwritingtotext.aitricker.core.subscription.SubscriptionRepository
import com.handwritingtotext.aitricker.core.ocr.MlKitOcrEngine
import com.handwritingtotext.aitricker.core.translate.MlKitLanguageIdentifier
import com.handwritingtotext.aitricker.core.translate.MlKitTranslationEngine
import com.handwritingtotext.aitricker.data.db.AppDatabase
import com.handwritingtotext.aitricker.data.repository.BackupRepository
import com.handwritingtotext.aitricker.data.repository.BatchRepository
import com.handwritingtotext.aitricker.data.repository.FolderRepository
import com.handwritingtotext.aitricker.data.repository.ScanRepository
import com.handwritingtotext.aitricker.data.repository.TranslateRepository

/**
 * Hand-rolled dependency graph: one database, one on-device OCR engine, a few repositories.
 * The app is small enough that a DI framework would only add code generation. Nothing here
 * talks to a server.
 */
class AppContainer(context: Context) {

    private val database = AppDatabase.build(context)
    private val ocr = MlKitOcrEngine()

    /**
     * On-device translation plus language identification. The translation client is created
     * on first use; the identification model is bundled and ready immediately.
     */
    val translateRepository = TranslateRepository(
        engine = MlKitTranslationEngine(),
        identifier = MlKitLanguageIdentifier(),
    )

    val scanRepository = ScanRepository(
        context = context.applicationContext,
        scanDao = database.scanDao(),
        engine = ocr,
        detector = translateRepository,
    )

    val folderRepository = FolderRepository(database.folderDao())

    val batchRepository = BatchRepository(
        context = context.applicationContext,
        folderDao = database.folderDao(),
        scanDao = database.scanDao(),
        folderRepository = folderRepository,
        engine = ocr,
        detector = translateRepository,
    )

    val backupRepository = BackupRepository(
        context = context.applicationContext,
        scanDao = database.scanDao(),
        folderDao = database.folderDao(),
    )

    /**
     * Pro subscription. Nothing local can unlock it: the verifier signs a token after the UPI
     * payment is checked, and the app only trusts a token whose signature verifies and whose
     * signed expiry date has not passed.
     */
    val subscriptionRepository = SubscriptionRepository(
        api = HttpSubscriptionApi(BuildConfig.PRO_API_BASE_URL),
        store = SharedPreferencesSubscriptionStore(context),
    )

}
