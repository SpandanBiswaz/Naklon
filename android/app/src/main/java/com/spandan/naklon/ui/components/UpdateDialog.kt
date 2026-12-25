package com.spandan.naklon.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.spandan.naklon.data.updater.GitHubUpdater
import com.spandan.naklon.ui.theme.NaklonBackground
import com.spandan.naklon.ui.theme.NaklonBorder
import com.spandan.naklon.ui.theme.NaklonSurface
import com.spandan.naklon.ui.theme.NaklonTextMuted
import com.spandan.naklon.ui.theme.NaklonTextPrimary

@Composable
fun UpdateDialog(
    release: GitHubUpdater.ReleaseInfo,
    downloadProgress: Float?,
    errorMessage: String?,
    onDownloadAndInstall: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (downloadProgress == null) onDismiss() },
        containerColor = NaklonSurface,
        shape = RoundedCornerShape(8.dp),
        title = {
            Text(
                text = "Update available — ${release.tagName}",
                style = MaterialTheme.typography.titleMedium,
                color = NaklonTextPrimary
            )
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Surface(
                    color = NaklonBackground,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, NaklonBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = release.releaseNotes.take(400),
                        style = MaterialTheme.typography.bodyMedium,
                        color = NaklonTextMuted,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (downloadProgress != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = { downloadProgress },
                        color = NaklonTextPrimary,
                        trackColor = NaklonBorder,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Downloading APK… ${(downloadProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = NaklonTextMuted
                    )
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDownloadAndInstall,
                enabled = downloadProgress == null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = NaklonTextPrimary,
                    contentColor = NaklonBackground
                ),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(if (release.apkDownloadUrl != null) "Download & Install" else "Open Release")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = downloadProgress == null
            ) {
                Text("Later", color = NaklonTextMuted)
            }
        }
    )
}
