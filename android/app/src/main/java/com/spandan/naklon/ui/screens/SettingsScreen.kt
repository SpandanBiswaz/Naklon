package com.spandan.naklon.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.spandan.naklon.AppContainer
import com.spandan.naklon.BuildConfig
import com.spandan.naklon.data.updater.GitHubUpdater
import com.spandan.naklon.ui.components.UpdateDialog
import com.spandan.naklon.ui.theme.NaklonBackground
import com.spandan.naklon.ui.theme.NaklonBorder
import com.spandan.naklon.ui.theme.NaklonSurface
import com.spandan.naklon.ui.theme.NaklonTextMuted
import com.spandan.naklon.ui.theme.NaklonTextPrimary
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs by container.preferences.prefs.collectAsState(initial = com.spandan.naklon.data.local.UserPrefs())

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var availableRelease by remember { mutableStateOf<GitHubUpdater.ReleaseInfo?>(null) }
    var downloadProgress by remember { mutableStateOf<Float?>(null) }
    var updateError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = NaklonBackground,
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = NaklonTextPrimary
                        )
                    }
                },
                title = {
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NaklonTextPrimary
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = NaklonBackground)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(NaklonBackground)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Account card
            Surface(
                color = NaklonSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, NaklonBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ACCOUNT", style = MaterialTheme.typography.labelMedium, color = NaklonTextMuted)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = prefs.userEmail ?: if (prefs.localOnlyMode) "Local-only mode" else "Not signed in",
                        style = MaterialTheme.typography.titleMedium,
                        color = NaklonTextPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Storage scope: Google Drive `drive.file` (only Naklon/ folder).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = NaklonTextMuted
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                container.authRepository.signOut()
                                onSignOut()
                            }
                        },
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, NaklonBorder)
                    ) {
                        Text(
                            text = if (prefs.userEmail != null) "Sign out" else "Sign in with Google",
                            color = NaklonTextPrimary
                        )
                    }
                }
            }

            // Updates card
            Surface(
                color = NaklonSurface,
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, NaklonBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("UPDATES", style = MaterialTheme.typography.labelMedium, color = NaklonTextMuted)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Version ${BuildConfig.VERSION_NAME}",
                        style = MaterialTheme.typography.titleMedium,
                        color = NaklonTextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                statusMessage = "Checking GitHub Releases…"
                                container.updater.checkForUpdate()
                                    .onSuccess { release ->
                                        if (release == null) {
                                            statusMessage = "You're on the latest version."
                                        } else {
                                            statusMessage = null
                                            availableRelease = release
                                        }
                                    }
                                    .onFailure {
                                        statusMessage = it.localizedMessage ?: "Failed to check for updates."
                                    }
                            }
                        },
                        shape = RoundedCornerShape(6.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NaklonTextPrimary,
                            contentColor = NaklonBackground
                        )
                    ) {
                        Text("Check for updates")
                    }
                    if (statusMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = statusMessage.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = NaklonTextMuted
                        )
                    }
                }
            }

            // Links card
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://naklon.pages.dev/privacy.html")))
                    },
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, NaklonBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Privacy", color = NaklonTextPrimary)
                }
                OutlinedButton(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/SpandanBiswaz/Naklon")))
                    },
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, NaklonBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("GitHub", color = NaklonTextPrimary)
                }
            }
        }
    }

    availableRelease?.let { release ->
        UpdateDialog(
            release = release,
            downloadProgress = downloadProgress,
            errorMessage = updateError,
            onDownloadAndInstall = {
                val apkUrl = release.apkDownloadUrl
                if (apkUrl == null) {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(release.htmlUrl)))
                    availableRelease = null
                    return@UpdateDialog
                }
                if (!container.updater.canRequestPackageInstalls()) {
                    container.updater.openInstallPermissionSettings()
                    updateError = "Allow installing unknown apps for Naklon, then tap Download & Install again."
                    return@UpdateDialog
                }
                scope.launch {
                    updateError = null
                    downloadProgress = 0f
                    container.updater.downloadApk(apkUrl, onProgress = { downloadProgress = it })
                        .onSuccess { apkFile ->
                            downloadProgress = null
                            availableRelease = null
                            container.updater.installApk(apkFile)
                        }
                        .onFailure {
                            downloadProgress = null
                            updateError = it.localizedMessage ?: "Download failed."
                        }
                }
            },
            onDismiss = {
                availableRelease = null
                updateError = null
                downloadProgress = null
            }
        )
    }
}
