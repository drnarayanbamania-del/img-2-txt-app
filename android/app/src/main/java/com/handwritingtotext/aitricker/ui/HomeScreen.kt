package com.handwritingtotext.aitricker.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.handwritingtotext.aitricker.R
import com.handwritingtotext.aitricker.core.entitlement.Plan
import com.handwritingtotext.aitricker.core.entitlement.ProPolicy
import com.handwritingtotext.aitricker.core.subscription.SubscriptionStatus
import com.handwritingtotext.aitricker.core.image.CameraCapture
import com.handwritingtotext.aitricker.core.share.Sharing
import com.handwritingtotext.aitricker.core.translate.TranslationLanguages
import com.handwritingtotext.aitricker.data.db.FolderSummary
import com.handwritingtotext.aitricker.data.db.ScanEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    state: HomeUiState,
    onPickPages: (List<Uri>) -> Unit,
    onCapture: (Uri) -> Unit,
    onManualDraft: (String) -> Unit,
    onDraftChange: (String) -> Unit,
    onSaveDraft: () -> Unit,
    onTranslate: (String) -> Unit,
    onExportScan: (Long) -> Unit,
    onExportFolder: (Long) -> Unit,
    onDeleteScan: (Long) -> Unit,
    onRestoreScan: (Long) -> Unit,
    onDeleteScanForever: (Long) -> Unit,
    onDeleteFolder: (Long) -> Unit,
    onBackup: () -> Unit,
    onRestoreBackup: (Uri) -> Unit,
    onShareFile: (File) -> Unit,
    onConsumeExported: () -> Unit,
    onDismissError: () -> Unit,
    onOpenPro: () -> Unit,
    onClosePro: () -> Unit,
    onReportPayment: (String) -> Unit,
    onCancelRenewal: () -> Unit,
    onRefreshSubscription: () -> Unit,
    onUpiUnavailable: () -> Unit,
    proUpiId: String,
    proUpiLink: String,
    proUpiConfigured: Boolean,
    proPriceInr: String,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var pendingCapture by remember { mutableStateOf<Uri?>(null) }

    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val uri = pendingCapture
        pendingCapture = null
        if (saved && uri != null) onCapture(uri)
    }
    // The picker's page cap is fixed when its contract is created, so unlocking Pro has to
    // build a new launcher — otherwise a fresh Pro install would stay capped at 5 pages.
    val pickLimit = ProPolicy.batchLimit(if (state.isPro) Plan.PRO else Plan.FREE)
    val picker = key(pickLimit) {
        rememberLauncherForActivityResult(
            ActivityResultContracts.PickMultipleVisualMedia(pickLimit),
        ) { picked -> if (picked.isNotEmpty()) onPickPages(picked) }
    }
    val backupPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) onRestoreBackup(uri)
    }

    LaunchedEffect(state.exported) {
        state.exported?.let { file ->
            onShareFile(file)
            onConsumeExported()
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                )
            }

            item {
                Text(
                    text = stringResource(R.string.note_on_device_ocr),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            val uri = CameraCapture.newCaptureUri(context)
                            pendingCapture = uri
                            camera.launch(uri)
                        },
                        enabled = !state.isBusy,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.action_camera))
                    }
                    OutlinedButton(
                        onClick = {
                            picker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        enabled = !state.isBusy,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.action_pick_pages))
                    }
                    OutlinedButton(
                        onClick = { onManualDraft(clipboard.getText()?.text.orEmpty()) },
                        enabled = !state.isBusy,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.action_paste_text))
                    }
                }
            }

            item {
                PlanCard(
                    state = state,
                    enabled = !state.isBusy,
                    onOpenPro = onOpenPro,
                )
            }

            item {
                Text(
                    text = stringResource(
                        R.string.hint_batch,
                        ProPolicy.batchLimit(if (state.isPro) Plan.PRO else Plan.FREE),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            if (state.isProSheetOpen) {
                item {
                    ProCard(
                        state = state,
                        upiId = proUpiId,
                        upiLink = proUpiLink,
                        upiConfigured = proUpiConfigured,
                        priceInRupees = proPriceInr,
                        onClose = onClosePro,
                        onReportPayment = onReportPayment,
                        onCancelRenewal = onCancelRenewal,
                        onRefreshSubscription = onRefreshSubscription,
                        onCopyUpi = { clipboard.setText(AnnotatedString(proUpiId)) },
                        onOpenUpi = {
                            val opened = runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(proUpiLink)))
                            }.isSuccess
                            if (!opened) {
                                // No UPI app: the ID still has to reach the buyer somehow.
                                clipboard.setText(AnnotatedString(proUpiId))
                                onUpiUnavailable()
                            }
                        },
                    )
                }
            }

            if (state.isBusy) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = state.busyLabel.orEmpty(),
                            modifier = Modifier.padding(start = 12.dp),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            state.error?.let { message ->
                item {
                    NoticeRow(
                        message = message,
                        color = MaterialTheme.colorScheme.error,
                        onDismiss = onDismissError,
                    )
                }
            }

            state.message?.let { message ->
                item {
                    NoticeRow(
                        message = message,
                        color = MaterialTheme.colorScheme.primary,
                        onDismiss = null,
                    )
                }
            }

            if (state.isDraftOpen || state.draft.isNotBlank()) {
                item {
                    DraftCard(
                        state = state,
                        onDraftChange = onDraftChange,
                        onSaveDraft = onSaveDraft,
                        onExportScan = onExportScan,
                        onTranslate = onTranslate,
                        onCopyText = { text -> clipboard.setText(AnnotatedString(text)) },
                        onShareText = { text -> Sharing.text(context, text) },
                    )
                }
            }

            item {
                Text(
                    text = stringResource(R.string.label_folders),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (state.folders.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.empty_folders),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            } else {
                items(state.folders, key = { "folder-${it.folderId}" }) { folder ->
                    FolderRow(
                        folder = folder,
                        enabled = !state.isBusy,
                        onExport = { onExportFolder(folder.folderId) },
                        onDelete = { onDeleteFolder(folder.folderId) },
                    )
                }
            }

            item { HorizontalDivider() }

            item {
                Text(
                    text = stringResource(R.string.label_scans),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (state.scans.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.empty_scans),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                items(state.scans, key = { "scan-${it.id}" }) { scan ->
                    ScanRow(
                        scan = scan,
                        enabled = !state.isBusy,
                        onExport = { onExportScan(scan.id) },
                        onDelete = { onDeleteScan(scan.id) },
                    )
                }
            }

            item { HorizontalDivider() }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.label_trash),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "${state.trash.size}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
            item {
                Text(
                    text = stringResource(R.string.note_trash_retention),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (state.trash.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.empty_trash),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            } else {
                items(state.trash, key = { "trash-${it.id}" }) { scan ->
                    TrashRow(
                        scan = scan,
                        enabled = !state.isBusy,
                        onRestore = { onRestoreScan(scan.id) },
                        onDeleteForever = { onDeleteScanForever(scan.id) },
                    )
                }
            }

            item { HorizontalDivider() }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = onBackup,
                        enabled = !state.isBusy,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.action_backup))
                    }
                    OutlinedButton(
                        onClick = {
                            backupPicker.launch(
                                arrayOf("application/json", "text/plain", "application/octet-stream"),
                            )
                        },
                        enabled = !state.isBusy,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(stringResource(R.string.action_restore_backup))
                    }
                }
            }

        }
    }
}

@Composable
private fun DraftCard(
    state: HomeUiState,
    onDraftChange: (String) -> Unit,
    onSaveDraft: () -> Unit,
    onExportScan: (Long) -> Unit,
    onTranslate: (String) -> Unit,
    onCopyText: (String) -> Unit,
    onShareText: (String) -> Unit,
) {
    var pickerOpen by remember { mutableStateOf(false) }
    val target = state.translateTarget ?: TranslationLanguages.defaultTargetFor(state.draftLanguage)

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = stringResource(R.string.label_result),
                style = MaterialTheme.typography.titleMedium,
            )
            OutlinedTextField(
                value = state.draft,
                onValueChange = onDraftChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                textStyle = MaterialTheme.typography.bodySmall,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (state.draftScanId != null) {
                    TextButton(onClick = onSaveDraft, enabled = !state.isBusy) {
                        Text(stringResource(R.string.action_save))
                    }
                }
                TextButton(onClick = { onCopyText(state.draft) }) {
                    Text(stringResource(R.string.action_copy))
                }
                TextButton(onClick = { onShareText(state.draft) }) {
                    Text(stringResource(R.string.action_share))
                }
                if (state.draftScanId != null) {
                    TextButton(
                        onClick = { state.draftScanId?.let(onExportScan) },
                        enabled = !state.isBusy,
                    ) {
                        Text(stringResource(R.string.action_export_pdf))
                    }
                }
            }
            if (state.draftScanId == null) {
                Text(
                    text = stringResource(R.string.note_manual_draft),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.label_detected) + ": " +
                    (state.detectedLanguage?.let(TranslationLanguages::labelOf)
                        ?: stringResource(R.string.value_not_detected)),
                style = MaterialTheme.typography.bodySmall,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.label_translate_to),
                    style = MaterialTheme.typography.bodySmall,
                )
                Box {
                    OutlinedButton(
                        onClick = { pickerOpen = true },
                        enabled = !state.isTranslating && !state.isBusy,
                    ) {
                        Text(TranslationLanguages.labelOf(target))
                    }
                    DropdownMenu(
                        expanded = pickerOpen,
                        onDismissRequest = { pickerOpen = false },
                    ) {
                        TranslationLanguages.SUPPORTED.forEach { language ->
                            DropdownMenuItem(
                                text = { Text(language.label) },
                                onClick = {
                                    pickerOpen = false
                                    onTranslate(language.code)
                                },
                            )
                        }
                    }
                }
                if (state.isTranslating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                    )
                }
            }
            Text(
                text = stringResource(R.string.note_translation_download),
                style = MaterialTheme.typography.bodySmall,
            )

            state.translatedText?.let { translated ->
                HorizontalDivider()
                Text(
                    text = stringResource(R.string.label_translation) + " - " +
                        TranslationLanguages.labelOf(state.translateTarget.orEmpty()),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(text = translated, style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { onCopyText(translated) }) {
                        Text(stringResource(R.string.action_copy))
                    }
                    TextButton(onClick = { onShareText(translated) }) {
                        Text(stringResource(R.string.action_share))
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderRow(
    folder: FolderSummary,
    enabled: Boolean,
    onExport: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = folder.name, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "${folder.pageCount} page(s) - ${folder.wordCount} words",
                style = MaterialTheme.typography.bodySmall,
            )
            languageSummary(folder.languageCodes)?.let { languages ->
                Text(
                    text = languages,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onExport, enabled = enabled) {
                    Text(stringResource(R.string.action_export_pdf))
                }
                TextButton(onClick = onDelete, enabled = enabled) {
                    Text(stringResource(R.string.action_delete))
                }
            }
        }
    }
}

@Composable
private fun ScanRow(scan: ScanEntity, enabled: Boolean, onExport: () -> Unit, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = scan.title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = listOfNotNull(
                    "${scan.wordCount} words",
                    scan.detectedLanguage?.let(TranslationLanguages::labelOf),
                    formatDate(scan.createdAt),
                ).joinToString(" - "),
                style = MaterialTheme.typography.bodySmall,
            )
            Text(
                text = scan.extractedText,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onExport, enabled = enabled) {
                    Text(stringResource(R.string.action_export_pdf))
                }
                TextButton(onClick = onDelete, enabled = enabled) {
                    Text(stringResource(R.string.action_delete))
                }
            }
        }
    }
}

@Composable
private fun TrashRow(
    scan: ScanEntity,
    enabled: Boolean,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = scan.title, style = MaterialTheme.typography.titleSmall)
            Text(text = scan.extractedText, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onRestore, enabled = enabled) {
                    Text(stringResource(R.string.action_restore))
                }
                TextButton(onClick = onDeleteForever, enabled = enabled) {
                    Text(stringResource(R.string.action_delete_forever))
                }
            }
        }
    }
}

@Composable
private fun PlanCard(
    state: HomeUiState,
    enabled: Boolean,
    onOpenPro: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.label_plan) + ": " + stringResource(
                        if (state.isPro) R.string.plan_pro else R.string.plan_free,
                    ),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(text = planSummary(state), style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = onOpenPro, enabled = enabled) {
                Text(
                    stringResource(
                        when {
                            state.isPro -> R.string.action_manage_pro
                            state.subscriptionStatus == SubscriptionStatus.EXPIRED -> R.string.action_renew_pro
                            else -> R.string.action_get_pro
                        },
                    ),
                )
            }
        }
    }
}

@Composable
private fun planSummary(state: HomeUiState): String = when (state.subscriptionStatus) {
    SubscriptionStatus.ACTIVE -> stringResource(
        R.string.plan_pro_summary,
        formatDate(state.subscriptionExpiresAt ?: 0L),
    )
    SubscriptionStatus.EXPIRED -> stringResource(
        R.string.plan_expired_summary,
        formatDate(state.subscriptionExpiresAt ?: 0L),
    )
    SubscriptionStatus.PENDING -> stringResource(R.string.plan_pending_summary)
    SubscriptionStatus.NONE -> stringResource(R.string.note_plan_free)
}

@Composable
private fun ProCard(
    state: HomeUiState,
    upiId: String,
    upiLink: String,
    upiConfigured: Boolean,
    priceInRupees: String,
    onClose: () -> Unit,
    onReportPayment: (String) -> Unit,
    onCancelRenewal: () -> Unit,
    onRefreshSubscription: () -> Unit,
    onCopyUpi: () -> Unit,
    onOpenUpi: () -> Unit,
) {
    var utr by remember { mutableStateOf("") }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.label_pro_monthly, priceInRupees),
                    style = MaterialTheme.typography.titleMedium,
                )
                TextButton(onClick = onClose) {
                    Text(stringResource(R.string.action_close))
                }
            }

            Text(text = stringResource(R.string.note_pro), style = MaterialTheme.typography.bodySmall)

            if (state.isPro) {
                Text(
                    text = stringResource(
                        R.string.plan_pro_summary,
                        formatDate(state.subscriptionExpiresAt ?: 0L),
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
                state.subscriptionStartAt?.let { started ->
                    Text(
                        text = stringResource(R.string.label_started, formatDate(started)),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Text(
                    text = stringResource(
                        if (state.subscriptionAutoRenew) {
                            R.string.note_auto_renew_on
                        } else {
                            R.string.note_auto_renew_off
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                )
                if (state.subscriptionAutoRenew) {
                    OutlinedButton(onClick = onCancelRenewal, enabled = !state.isBusy) {
                        Text(stringResource(R.string.action_cancel_renewal))
                    }
                }
            } else {
                if (state.subscriptionStatus == SubscriptionStatus.EXPIRED) {
                    Text(
                        text = stringResource(
                            R.string.plan_expired_summary,
                            formatDate(state.subscriptionExpiresAt ?: 0L),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                if (upiConfigured) {
                    Text(
                        text = stringResource(R.string.note_pro_price, priceInRupees),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.label_upi_id) + ": " + upiId,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = onCopyUpi) {
                            Text(stringResource(R.string.action_copy))
                        }
                    }
                    OutlinedButton(onClick = onOpenUpi, enabled = !state.isBusy) {
                        Text(stringResource(R.string.action_open_upi))
                    }
                } else {
                    Text(
                        text = stringResource(R.string.note_upi_not_set),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                OutlinedTextField(
                    value = utr,
                    onValueChange = { typed -> utr = typed.filter { it.isLetterOrDigit() }.take(30) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.label_utr)) },
                    singleLine = true,
                    isError = state.claimError != null,
                )
                Button(
                    onClick = { onReportPayment(utr) },
                    enabled = !state.isBusy && utr.length >= 8,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.action_i_have_paid))
                }

                state.pendingUtr?.let { pending ->
                    Text(
                        text = stringResource(R.string.note_payment_pending, pending),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            TextButton(onClick = onRefreshSubscription) {
                Text(stringResource(R.string.action_refresh_status))
            }

            state.claimError?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
@Composable
private fun NoticeRow(message: String, color: androidx.compose.ui.graphics.Color, onDismiss: (() -> Unit)?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = message,
            color = color,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )
        onDismiss?.let { dismiss ->
            TextButton(onClick = dismiss) { Text("Dismiss") }
        }
    }
}

private fun formatDate(epochMillis: Long): String =
    SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(epochMillis))

/** "hi,en" (from the folder projection) as "Hindi, English"; null when nothing is known. */
private fun languageSummary(codes: String?): String? = codes
    ?.split(",")
    ?.map { it.trim() }
    ?.filter { it.isNotEmpty() }
    ?.map(TranslationLanguages::labelOf)
    ?.distinct()
    ?.joinToString(", ")
    ?.takeIf { it.isNotEmpty() }
