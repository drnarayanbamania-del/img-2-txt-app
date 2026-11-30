package com.handwritingtotext.aitricker

import android.content.Context
import com.handwritingtotext.aitricker.core.device.DeviceIdStore
import com.handwritingtotext.aitricker.core.network.ApiClient
import com.handwritingtotext.aitricker.core.translate.MlKitLanguageIdentifier
import com.handwritingtotext.aitricker.core.translate.MlKitTranslationEngine
import com.handwritingtotext.aitricker.data.db.AppDatabase
import com.handwritingtotext.aitricker.data.repository.BackupRepository
import com.handwritingtotext.aitricker.data.repository.BatchRepository
import com.handwritingtotext.aitricker.data.repository.FolderRepository
import com.handwritingtotext.aitricker.data.repository.ScanRepository
import com.handwritingtotext.aitricker.data.repository.TranslateRepository

/**
 * Hand-rolled dependency graph: one database, one API client, a few repositories. The
 * app is small enough that a DI framework would only add code generation.
 */
class AppContainer(context: Context) {

    private val database = AppDatabase.build(context)
    private val api = ApiClient.create()
    private val deviceIds = DeviceIdStore(context)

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
        api = api,
        deviceIds = deviceIds,
        detector = translateRepository,
    )

    val folderRepository = FolderRepository(database.folderDao())

    val batchRepository = BatchRepository(
        context = context.applicationContext,
        folderDao = database.folderDao(),
        scanDao = database.scanDao(),
        api = api,
        deviceIds = deviceIds,
        folderRepository = folderRepository,
        detector = translateRepository,
    )

    val backupRepository = BackupRepository(
        context = context.applicationContext,
        scanDao = database.scanDao(),
        folderDao = database.folderDao(),
    )

}
