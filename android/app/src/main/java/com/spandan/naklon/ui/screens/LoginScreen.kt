package com.spandan.naklon.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.spandan.naklon.R
import com.spandan.naklon.data.auth.AuthRepository
import com.spandan.naklon.ui.theme.NaklonBackground
import com.spandan.naklon.ui.theme.NaklonBorder
import com.spandan.naklon.ui.theme.NaklonTextMuted
import com.spandan.naklon.ui.theme.NaklonTextPrimary
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    authRepository: AuthRepository,
    onAuthenticated: () -> Unit,
    onSkipLocalOnly: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NaklonBackground)
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_naklon_logo),
            contentDescription = "Naklon logo",
            modifier = Modifier.size(116.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Naklon",
            style = MaterialTheme.typography.displaySmall,
            color = NaklonTextPrimary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Free, open-source, ad-free student notepad.\nLocal-first with optional Google Drive sync.",
            style = MaterialTheme.typography.bodyMedium,
            color = NaklonTextMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(36.dp))

        Button(
            onClick = {
                scope.launch {
                    isLoading = true
                    errorMessage = null
                    val result = authRepository.signInWithGoogle(context)
                    isLoading = false
                    result.onSuccess { onAuthenticated() }
                        .onFailure { errorMessage = it.localizedMessage ?: "Sign-in failed." }
                }
            },
            enabled = !isLoading,
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NaklonTextPrimary,
                contentColor = NaklonBackground
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = NaklonBackground,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(20.dp)
                )
            } else {
                Text("Continue with Google")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                scope.launch {
                    authRepository.skipForLocalOnly()
                    onSkipLocalOnly()
                }
            },
            enabled = !isLoading,
            shape = RoundedCornerShape(6.dp),
            border = BorderStroke(1.dp, NaklonBorder),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Text(
                text = "Skip for now / Local-only",
                color = NaklonTextPrimary
            )
        }

        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = errorMessage.orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Only uses non-sensitive drive.file scope.\nYour notes never touch our servers.",
            style = MaterialTheme.typography.labelMedium,
            color = NaklonTextMuted,
            textAlign = TextAlign.Center
        )
    }
}
