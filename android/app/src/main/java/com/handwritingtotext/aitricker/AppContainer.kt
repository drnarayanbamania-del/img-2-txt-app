package com.handwritingtotext.aitricker

import android.content.Context
import com.handwritingtotext.aitricker.core.device.DeviceIdStore
import com.handwritingtotext.aitricker.core.network.ApiClient
import com.handwritingtotext.aitricker.data.db.AppDatabase
import com.handwritingtotext.aitricker.data.repository.FolderRepository
import com.handwritingtotext.aitricker.data.repository.ScanRepository

/**
 * Hand-rolled dependency graph: one database, one API client, two repositories. The
 * app is small enough that a DI framework would only add code generation.
 */
class AppContainer(context: Context) {

    private val database = AppDatabase.build(context)
    private val api = ApiClient.create()
    private val deviceIds = DeviceIdStore(context)

    val scanRepository = ScanRepository(
        context = context.applicationContext,
        scanDao = database.scanDao(),
        api = api,
        deviceIds = deviceIds,
    )

    val folderRepository = FolderRepository(database.folderDao())
}
