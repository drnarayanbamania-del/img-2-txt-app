package com.handwritingtotext.aitricker.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.handwritingtotext.aitricker.BuildConfig
import com.handwritingtotext.aitricker.R
import com.handwritingtotext.aitricker.data.db.ScanEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    state: HomeUiState,
    onPickImage: (Uri) -> Unit,
    onRefreshStatus: () -> Unit,
    onDismissError: () -> Unit,
) {
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) onPickImage(uri) }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
            )

            StatusCard(state = state, onRefreshStatus = onRefreshStatus)

            Button(
                onClick = {
                    imagePicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                    )
                },
                enabled = !state.isBusy,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_pick_image))
            }

            if (state.isBusy) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            state.error?.let { message ->
                ErrorRow(message = message, onDismissError = onDismissError)
            }

            state.lastText?.let { text ->
                Text(
                    text = stringResource(R.string.label_result),
                    style = MaterialTheme.typography.titleMedium,
                )
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = text,
                        modifier = Modifier.padding(12.dp),
                        maxLines = 8,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.label_scans),
                style = MaterialTheme.typography.titleMedium,
            )

            if (state.scans.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_scans),
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.scans, key = { it.id }) { scan -> ScanRow(scan) }
                }
            }

            if (BuildConfig.API_BASE_URL.contains("example.com")) {
                Text(
                    text = stringResource(R.string.error_missing_api),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun StatusCard(state: HomeUiState, onRefreshStatus: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.label_status),
                style = MaterialTheme.typography.titleSmall,
            )
            val status = state.status
            if (status == null) {
                Text(text = "Not loaded yet.", style = MaterialTheme.typography.bodySmall)
            } else {
                Text(
                    text = "Tier: ${status.tier} - scans used ${status.scanCount} of ${status.scanLimit}",
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = "Left today: ${status.scansRemaining} scans, " +
                        "${status.pdfRemaining} of ${status.pdfLimit} PDF exports",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            TextButton(onClick = onRefreshStatus) {
                Text(stringResource(R.string.action_retry))
            }
        }
    }
}

@Composable
private fun ScanRow(scan: ScanEntity) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = scan.title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = "${scan.wordCount} words - ${formatDate(scan.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = scan.extractedText,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ErrorRow(message: String, onDismissError: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onDismissError) { Text("Dismiss") }
    }
}

private fun formatDate(epochMillis: Long): String =
    SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(epochMillis))
