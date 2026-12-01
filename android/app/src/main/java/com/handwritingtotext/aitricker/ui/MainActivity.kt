package com.handwritingtotext.aitricker.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.handwritingtotext.aitricker.HandwritingApp
import com.handwritingtotext.aitricker.core.share.Sharing

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as HandwritingApp).container

        setContent {
            MaterialTheme {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            HomeViewModel(
                                scans = container.scanRepository,
                                folders = container.folderRepository,
                                batches = container.batchRepository,
                                backups = container.backupRepository,
                                translator = container.translateRepository,
                                pro = container.proRepository,
                            )
                        }
                    },
                )
                val state = homeViewModel.state.collectAsStateWithLifecycle()

                HomeScreen(
                    state = state.value,
                    onPickPages = homeViewModel::scanBatch,
                    onCapture = homeViewModel::recognize,
                    onManualDraft = homeViewModel::startManualDraft,
                    onDraftChange = homeViewModel::editDraft,
                    onSaveDraft = homeViewModel::saveDraft,
                    onTranslate = homeViewModel::translateTo,
                    onExportScan = homeViewModel::exportScanPdf,
                    onExportFolder = homeViewModel::exportFolderPdf,
                    onDeleteScan = homeViewModel::deleteScan,
                    onRestoreScan = homeViewModel::restoreScan,
                    onDeleteScanForever = homeViewModel::deleteScanForever,
                    onDeleteFolder = homeViewModel::deleteFolder,
                    onBackup = homeViewModel::backup,
                    onRestoreBackup = homeViewModel::restoreBackup,
                    onShareFile = { file ->
                        val mimeType = if (file.extension == "json") "application/json" else "application/pdf"
                        Sharing.file(this@MainActivity, file, mimeType)
                    },
                    onConsumeExported = homeViewModel::consumeExported,
                    onDismissError = homeViewModel::dismissError,
                    onOpenPro = homeViewModel::openProSheet,
                    onClosePro = homeViewModel::closeProSheet,
                    onReportPayment = homeViewModel::reportPayment,
                    onUnlock = homeViewModel::unlockWithPin,
                    onUpiUnavailable = homeViewModel::reportUpiUnavailable,
                    proUpiId = container.proRepository.upiId,
                    proUpiLink = container.proRepository.upiLink(),
                    proUpiConfigured = container.proRepository.upiConfigured,
                    proPriceInr = container.proRepository.priceInRupees,
                )
            }
        }
    }
}
