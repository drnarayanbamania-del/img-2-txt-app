package com.handwritingtotext.aitricker.ui

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.handwritingtotext.aitricker.core.document.PdfExporter
import com.handwritingtotext.aitricker.core.entitlement.Plan
import com.handwritingtotext.aitricker.core.entitlement.ProPolicy
import com.handwritingtotext.aitricker.core.subscription.SubscriptionRepository
import com.handwritingtotext.aitricker.core.subscription.SubscriptionState
import com.handwritingtotext.aitricker.core.subscription.SubscriptionStatus
import com.handwritingtotext.aitricker.core.translate.TranslationLanguages
import com.handwritingtotext.aitricker.data.db.FolderSummary
import com.handwritingtotext.aitricker.data.db.ScanEntity
import com.handwritingtotext.aitricker.data.repository.BackupRepository
import com.handwritingtotext.aitricker.data.repository.BatchRepository
import com.handwritingtotext.aitricker.data.repository.FolderRepository
import com.handwritingtotext.aitricker.data.repository.OcrException
import com.handwritingtotext.aitricker.data.repository.ScanRepository
import com.handwritingtotext.aitricker.data.repository.TranslateRepository
import com.handwritingtotext.aitricker.data.repository.TranslationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class HomeUiState(
    val scans: List<ScanEntity> = emptyList(),
    val folders: List<FolderSummary> = emptyList(),
    val trash: List<ScanEntity> = emptyList(),
    val isBusy: Boolean = false,
    val busyLabel: String? = null,
    /** Text shown in the editor; also the text "Copy" and "Share" act on. */
    val draft: String = "",
    val draftScanId: Long? = null,
    /** True while the editor is open, including a pasted draft that has no scan yet. */
    val isDraftOpen: Boolean = false,
    /** Language the on-device reader reported for the draft; the fallback translation source. */
    val draftLanguage: String = "en",
    /** What ML Kit identified from the draft itself; preferred over [draftLanguage]. */
    val detectedLanguage: String? = null,
    val translateTarget: String? = null,
    val translatedText: String? = null,
    val isTranslating: Boolean = false,
    /** Set once a PDF or backup is ready; the screen shares it and clears it again. */
    val exported: File? = null,
    /** True only while a server-signed subscription is unexpired; every Pro gate asks it. */
    val isPro: Boolean = false,
    val subscriptionStatus: SubscriptionStatus = SubscriptionStatus.NONE,
    val subscriptionStartAt: Long? = null,
    val subscriptionExpiresAt: Long? = null,
    val subscriptionAutoRenew: Boolean = false,
    /** UPI reference already reported and waiting for the owner's check. */
    val pendingUtr: String? = null,
    val isProSheetOpen: Boolean = false,
    val claimError: String? = null,
    val message: String? = null,
    val error: String? = null,
)

class HomeViewModel(
    private val scans: ScanRepository,
    private val folders: FolderRepository,
    private val batches: BatchRepository,
    private val backups: BackupRepository,
    private val translator: TranslateRepository,
    private val subscriptions: SubscriptionRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    /** Debounced identification of whatever is in the editor. */
    private var detectJob: Job? = null

    /** Recomputes the plan when the signed expiry passes while the app is open. */
    private var expiryJob: Job? = null

    init {
        viewModelScope.launch {
            // A StateFlow emits its current value first, so the stored (verified) token lands
            // immediately and an expired one is already closed.
            subscriptions.state.collect { subscription -> applySubscription(subscription) }
        }
        refreshSubscription()
        viewModelScope.launch {
            scans.observeScans().collect { list -> _state.update { it.copy(scans = list) } }
        }
        viewModelScope.launch {
            scans.observeTrash().collect { list -> _state.update { it.copy(trash = list) } }
        }
        viewModelScope.launch {
            folders.observeSummaries().collect { list -> _state.update { it.copy(folders = list) } }
        }
        viewModelScope.launch {
            // The 30-day trash window is enforced on launch, not on a timer.
            runCatching { scans.purgeExpiredTrash() }
            runCatching { folders.purgeExpiredTrash() }
        }
    }

    fun recognize(uri: Uri) = busy("Reading the page") {
        val scan = scans.recognize(uri)
        _state.update {
            it.copy(
                draft = scan.extractedText,
                draftScanId = scan.id,
                isDraftOpen = true,
                draftLanguage = scan.language,
                // Detection ran in the repository, so the stored value is what the editor shows.
                detectedLanguage = scan.detectedLanguage,
                translateTarget = scan.detectedLanguage?.let(TranslationLanguages::defaultTargetFor),
                translatedText = null,
            )
        }
    }

    fun scanBatch(pages: List<Uri>) {
        val plan = currentPlan()
        if (!ProPolicy.canScanBatch(plan, pages.size)) {
            _state.update { it.copy(error = ProPolicy.batchLimitMessage(plan, pages.size)) }
            return
        }
        busy("Reading ${pages.size} pages") {
            val result = batches.scanBatch(pages)
            val note = buildString {
                append("${result.savedPages} page(s) saved to ${result.folderName}")
                if (result.failedPages > 0) append(", ${result.failedPages} page(s) unreadable")
            }
            _state.update { it.copy(message = note) }
        }
    }

    /**
     * Opens the editor on typed or pasted text, so detection and translation can be tried
     * without taking a photo.
     */
    fun startManualDraft(text: String = "") {
        _state.update {
            it.copy(
                isDraftOpen = true,
                draft = text,
                draftScanId = null,
                draftLanguage = "en",
                detectedLanguage = null,
                translateTarget = null,
                translatedText = null,
            )
        }
        scheduleDetection(text)
    }

    fun editDraft(text: String) {
        _state.update { it.copy(draft = text, translatedText = null) }
        scheduleDetection(text)
    }

    /** Identification waits for a pause in typing, then updates the detected language. */
    private fun scheduleDetection(text: String) {
        detectJob?.cancel()
        if (text.isBlank()) {
            _state.update { it.copy(detectedLanguage = null, translateTarget = null) }
            return
        }
        detectJob = viewModelScope.launch {
            delay(DETECTION_DEBOUNCE_MILLIS)
            val detected = translator.detect(text)
            _state.update {
                it.copy(
                    detectedLanguage = detected,
                    translateTarget = detected?.let(TranslationLanguages::defaultTargetFor),
                )
            }
        }
    }

    /**
     * Translates the text in the editor. The first run for a language pair downloads its
     * model (needs internet); after that the same pair translates offline.
     */
    fun translateTo(targetCode: String) {
        val text = _state.value.draft
        viewModelScope.launch {
            _state.update {
                it.copy(isTranslating = true, translateTarget = targetCode, translatedText = null)
            }
            val source = _state.value.detectedLanguage ?: _state.value.draftLanguage
            runCatching { translator.translate(text, source, targetCode) }
                .onSuccess { translation ->
                    _state.update {
                        if (translation.unchanged) {
                            it.copy(
                                isTranslating = false,
                                message = "The text is already in that language.",
                            )
                        } else {
                            it.copy(isTranslating = false, translatedText = translation.text)
                        }
                    }
                }
                .onFailure { error ->
                    _state.update { it.copy(isTranslating = false, error = error.friendlyMessage()) }
                }
        }
    }

    override fun onCleared() {
        translator.release()
        super.onCleared()
    }

    fun saveDraft() = busy("Saving the edit") {
        val id = _state.value.draftScanId
        if (id == null) {
            _state.update { it.copy(message = "That text is not saved as a scan yet.") }
            return@busy
        }
        val updated = scans.updateText(id, _state.value.draft)
            ?: throw OcrException("That scan was deleted.")
        // An edit can change the language (a pasted Hindi line, say), so the repository
        // identifies it again while saving and the state follows the stored value.
        _state.update {
            it.copy(
                draft = updated.extractedText,
                detectedLanguage = updated.detectedLanguage,
                translateTarget = updated.detectedLanguage
                    ?.let(TranslationLanguages::defaultTargetFor)
                    ?: it.translateTarget,
                message = "Saved.",
            )
        }
    }

    fun exportScanPdf(id: Long) = busy("Building the PDF") {
        val scan = scans.findById(id) ?: throw OcrException("That scan was deleted.")
        val file = PdfExporter.export(
            context = context(),
            pages = listOf(PdfExporter.Page(title = scan.title, body = scan.extractedText)),
            fileName = "scan-$id.pdf",
        )
        _state.update { it.copy(exported = file) }
    }

    fun exportFolderPdf(folderId: Long) {
        if (!ProPolicy.canExportFolderPdf(currentPlan())) {
            _state.update { it.copy(error = ProPolicy.folderPdfMessage(), isProSheetOpen = true) }
            return
        }
        busy("Building the PDF") {
            val folder = folders.findById(folderId) ?: throw OcrException("That folder was deleted.")
            val pages = scans.scansInFolder(folderId)
            if (pages.isEmpty()) throw OcrException("That folder has no pages.")
            val file = PdfExporter.export(
                context = context(),
                pages = pages.map { PdfExporter.Page(title = it.title, body = it.extractedText) },
                fileName = "folder-$folderId.pdf",
            )
            _state.update { it.copy(exported = file, message = "${folder.name}: ${pages.size} page(s).") }
        }
    }

    fun deleteScan(id: Long) = busy("Moving to trash") { scans.softDelete(id) }

    fun restoreScan(id: Long) = busy("Restoring") { scans.restore(id) }

    fun deleteScanForever(id: Long) = busy("Deleting") {
        if (_state.value.draftScanId == id) {
            _state.update { it.copy(draft = "", draftScanId = null) }
        }
        scans.deleteHard(id)
    }

    fun deleteFolder(id: Long) = busy("Deleting folder") { folders.softDelete(id) }

    fun backup() = busy("Writing the backup") {
        val file = backups.exportJson()
        _state.update { it.copy(exported = file, message = "Backup ready.") }
    }

    fun restoreBackup(uri: Uri) = busy("Restoring the backup") {
        val result = backups.importJson(uri)
        _state.update {
            it.copy(
                message = "Restored ${result.scans} scan(s) and ${result.folders} folder(s)" +
                    if (result.skipped > 0) ", skipped ${result.skipped} already present" else "",
            )
        }
    }

    fun openProSheet() {
        _state.update { it.copy(isProSheetOpen = true, claimError = null) }
        // The card should show what the server says now, not what was cached last week.
        refreshSubscription()
    }

    fun closeProSheet() = _state.update { it.copy(isProSheetOpen = false, claimError = null) }

    /** Asks the verifier for this device's subscription; also detects an expired renewal. */
    fun refreshSubscription() {
        viewModelScope.launch {
            val subscription = subscriptions.refresh()
            applySubscription(subscription, subscription.note)
        }
    }

    /** Reports the UPI reference of a Rs 350 payment. Approval happens on the server. */
    fun reportPayment(utr: String) {
        viewModelScope.launch {
            _state.update { it.copy(claimError = null) }
            runCatching { subscriptions.reportPayment(utr) }
                .onSuccess { subscription ->
                    applySubscription(
                        subscription,
                        "Payment reported. Pro unlocks after the UPI reference is checked.",
                    )
                }
                .onFailure { error ->
                    _state.update { it.copy(claimError = error.message ?: "Could not report that payment.") }
                }
        }
    }

    /** Turns monthly renewals off; the signed expiry date still works until it passes. */
    fun cancelRenewal() {
        viewModelScope.launch {
            _state.update { it.copy(claimError = null) }
            runCatching { subscriptions.cancelRenewal() }
                .onSuccess { subscription ->
                    applySubscription(
                        subscription,
                        "Renewal turned off. Pro stays on until the expiry date.",
                    )
                }
                .onFailure { error ->
                    _state.update { it.copy(claimError = error.message ?: "Could not cancel the renewal.") }
                }
        }
    }

    /** No UPI app could be opened, so the ID was copied for another phone or app. */
    fun reportUpiUnavailable() = _state.update {
        it.copy(message = "No UPI app was found - the UPI ID was copied instead.")
    }

    private fun applySubscription(subscription: SubscriptionState, note: String? = null) {
        _state.update {
            it.copy(
                subscriptionStatus = subscription.status,
                subscriptionStartAt = subscription.startAt,
                subscriptionExpiresAt = subscription.expiresAt,
                subscriptionAutoRenew = subscription.autoRenew,
                isPro = subscription.isProAt(System.currentTimeMillis()),
                pendingUtr = subscription.pendingUtr,
                claimError = null,
                message = note ?: it.message,
            )
        }
        scheduleExpiryCheck(subscription.expiresAt)
    }

    /** Flips the gates the moment the signed expiry passes, without waiting for a refresh. */
    private fun scheduleExpiryCheck(expiresAt: Long?) {
        expiryJob?.cancel()
        if (expiresAt == null) return
        val wait = expiresAt - System.currentTimeMillis()
        if (wait <= 0) return
        expiryJob = viewModelScope.launch {
            delay(minOf(wait, EXPIRY_RECHECK_MILLIS))
            applySubscription(subscriptions.restore())
        }
    }

    private fun currentPlan(): Plan = if (_state.value.isPro) Plan.PRO else Plan.FREE

    fun consumeExported() = _state.update { it.copy(exported = null) }

    fun dismissError() = _state.update { it.copy(error = null) }

    fun dismissMessage() = _state.update { it.copy(message = null) }

    private fun busy(label: String, block: suspend () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true, busyLabel = label, error = null, message = null) }
            runCatching { block() }
                .onFailure { error -> _state.update { it.copy(error = error.friendlyMessage()) } }
            _state.update { it.copy(isBusy = false, busyLabel = null) }
        }
    }

    private fun context() = scans.appContext

    private companion object {
        const val DETECTION_DEBOUNCE_MILLIS = 400L
        const val EXPIRY_RECHECK_MILLIS = 60L * 60 * 1000
    }

    private fun Throwable.friendlyMessage(): String =
        if (this is TranslationException) {
            message?.takeIf { it.isNotBlank() } ?: "That text could not be translated."
        } else {
            message?.takeIf { it.isNotBlank() } ?: "Something went wrong."
        }
}
