package com.spandan.naklon.data.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.spandan.naklon.BuildConfig
import com.spandan.naklon.data.local.AppPreferences
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.IDToken
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Handles Google Sign-In via Android Credential Manager paired with Supabase Kotlin SDK 3.x.
 * Supports full offline "Local-only" usage when credentials are not configured or the user skips sign-in.
 */
class AuthRepository(
    private val context: Context,
    private val preferences: AppPreferences
) {
    val isConfigured: Boolean
        get() = BuildConfig.SUPABASE_URL.isNotBlank() &&
            BuildConfig.SUPABASE_ANON_KEY.isNotBlank() &&
            BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()

    private val supabaseClient: SupabaseClient? by lazy {
        if (!isConfigured) return@lazy null
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            install(Auth)
            install(Postgrest)
        }
    }

    suspend fun signInWithGoogle(activityContext: Context): Result<String> = withContext(Dispatchers.Main) {
        if (!isConfigured) {
            return@withContext Result.failure(
                IllegalStateException(
                    "Supabase / Google credentials are missing. Add SUPABASE_URL, SUPABASE_ANON_KEY, " +
                        "and GOOGLE_WEB_CLIENT_ID to android/local.properties or use Local-only mode."
                )
            )
        }

        runCatching {
            val credentialManager = CredentialManager.create(activityContext)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
                .setAutoSelectEnabled(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val response = credentialManager.getCredential(
                request = request,
                context = activityContext
            )

            val credential = response.credential
            require(
                credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) { "Unexpected credential type returned by Credential Manager." }

            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val idToken = googleIdTokenCredential.idToken
            val email = googleIdTokenCredential.id
            val displayName = googleIdTokenCredential.displayName

            val client = supabaseClient ?: error("Supabase client unavailable")
            withContext(Dispatchers.IO) {
                client.auth.signInWith(IDToken) {
                    provider = Google
                    this.idToken = idToken
                }
            }

            preferences.setSignedInUser(email = email, fullName = displayName)
            email
        }
    }

    suspend fun skipForLocalOnly() {
        preferences.setLocalOnly(true)
    }

    suspend fun signOut() {
        runCatching {
            withContext(Dispatchers.IO) {
                supabaseClient?.auth?.signOut()
            }
        }
        preferences.clearUser()
    }
}
