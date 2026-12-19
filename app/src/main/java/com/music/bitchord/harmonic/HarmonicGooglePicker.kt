package com.music.bitchord.harmonic

import android.accounts.Account
import android.accounts.AccountManager
import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.auth.GoogleAuthUtil
import com.google.android.gms.auth.UserRecoverableAuthException
import com.music.bitchord.data.backup.DriveAuth
import com.music.bitchord.data.backup.DriveBackup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val HARMONIC_DRIVE_SCOPE = "oauth2:https://www.googleapis.com/auth/drive.appdata"

private fun formatDriveAuthError(raw: String?): String {
    val msg = raw?.trim().orEmpty()
    return when {
        msg.contains("16:") || msg.contains("Cancelled", ignoreCase = true) ->
            "Otorisasi dibatalkan Google (16: Cancelled). Cek Clients di Google Cloud Console: pastikan package id.harmonicbars.app & SHA-1 cocok."
        msg.contains("10:") || msg.contains("DEVELOPER_ERROR", ignoreCase = true) ->
            "Konfigurasi OAuth tidak cocok (10: DEVELOPER_ERROR). Cek SHA-1 & package id.harmonicbars.app di Clients."
        msg.isNotBlank() ->
            "Gagal menghubungkan Google Drive: $msg"
        else ->
            "Gagal menghubungkan Google Drive. Pastikan Google Drive API aktif & email sudah masuk Test users."
    }
}

/**
 * Launches the native Google Play Services Account Picker ("Pilih akun")
 * via DriveAuth / DriveBackup, with automatic fallback to classic
 * AccountManager + GoogleAuthUtil.getToken when Identity.getAuthorizationClient
 * fails with 16: Cancelled (common on Huawei/HarmonyOS/microG or GMS mismatch).
 */
@Composable
fun rememberHarmonicGooglePicker(
    onConnected: () -> Unit = {},
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var pendingEmail by remember { mutableStateOf<String?>(null) }

    var recoverableLauncherRef by remember { mutableStateOf<((Intent) -> Unit)?>(null) }

    fun fetchTokenWithGoogleAuthUtil(email: String) {
        scope.launch {
            try {
                val token = withContext(Dispatchers.IO) {
                    GoogleAuthUtil.getToken(
                        context,
                        Account(email, "com.google"),
                        HARMONIC_DRIVE_SCOPE,
                    )
                }
                DriveBackup.signedIn(context, token)
                Toast.makeText(
                    context,
                    "Akun Google terhubung ($email).",
                    Toast.LENGTH_SHORT,
                ).show()
                onConnected()
            } catch (e: UserRecoverableAuthException) {
                val recoverIntent = e.intent
                if (recoverIntent != null && recoverableLauncherRef != null) {
                    pendingEmail = email
                    recoverableLauncherRef?.invoke(recoverIntent)
                } else {
                    Toast.makeText(
                        context,
                        "Izin Google Drive diperlukan untuk $email.",
                        Toast.LENGTH_LONG,
                    ).show()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("HarmonicDrive", "GoogleAuthUtil fallback gagal", e)
                Toast.makeText(
                    context,
                    formatDriveAuthError("${e.javaClass.simpleName}: ${e.message}"),
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    val recoverableLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        val email = pendingEmail
        pendingEmail = null
        if (result.resultCode == Activity.RESULT_OK && !email.isNullOrBlank()) {
            fetchTokenWithGoogleAuthUtil(email)
        } else {
            Toast.makeText(
                context,
                "Izin Google Drive dibatalkan.",
                Toast.LENGTH_SHORT,
            ).show()
        }
    }
    recoverableLauncherRef = { intent -> recoverableLauncher.launch(intent) }

    val fallbackAccountLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            Toast.makeText(
                context,
                "Pilih akun Google dibatalkan.",
                Toast.LENGTH_SHORT,
            ).show()
            return@rememberLauncherForActivityResult
        }
        val email = result.data?.getStringExtra(AccountManager.KEY_ACCOUNT_NAME)
        if (email.isNullOrBlank()) {
            Toast.makeText(
                context,
                "Email akun Google tidak terbaca dari sistem.",
                Toast.LENGTH_LONG,
            ).show()
            return@rememberLauncherForActivityResult
        }
        fetchTokenWithGoogleAuthUtil(email)
    }

    fun launchFallbackPicker() {
        runCatching {
            val pickIntent = AccountManager.newChooseAccountIntent(
                null,
                null,
                arrayOf("com.google"),
                null,
                null,
                null,
                null,
            )
            fallbackAccountLauncher.launch(pickIntent)
        }.onFailure { err ->
            Toast.makeText(
                context,
                "Tidak dapat membuka daftar akun Google: ${err.message ?: err.javaClass.simpleName}",
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    val consentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            Toast.makeText(
                context,
                "Mencoba metode cadangan Pilih Akun Google...",
                Toast.LENGTH_SHORT,
            ).show()
            launchFallbackPicker()
            return@rememberLauncherForActivityResult
        }
        scope.launch {
            try {
                DriveBackup.finishSignIn(context, result.data)
                Toast.makeText(
                    context,
                    "Akun Google terhubung untuk Cadangan & Sinkronisasi.",
                    Toast.LENGTH_SHORT,
                ).show()
                onConnected()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.message.orEmpty()
                android.util.Log.e("HarmonicDrive", "finishSignIn gagal: $msg", e)
                if (msg.contains("16:") || msg.contains("Cancelled", ignoreCase = true)) {
                    Toast.makeText(
                        context,
                        "Metode utama dibatalkan (16). Membuka metode cadangan GoogleAuth...",
                        Toast.LENGTH_SHORT,
                    ).show()
                    launchFallbackPicker()
                } else {
                    Toast.makeText(
                        context,
                        formatDriveAuthError(msg.ifBlank { e.javaClass.simpleName }),
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }

    return {
        scope.launch {
            try {
                when (val outcome = DriveBackup.beginSignIn(context)) {
                    is DriveAuth.Outcome.Granted -> {
                        DriveBackup.signedIn(context, outcome.accessToken)
                        Toast.makeText(
                            context,
                            "Akun Google terhubung untuk Cadangan & Sinkronisasi.",
                            Toast.LENGTH_SHORT,
                        ).show()
                        onConnected()
                    }
                    is DriveAuth.Outcome.NeedsConsent -> {
                        consentLauncher.launch(
                            IntentSenderRequest.Builder(outcome.intent.intentSender).build()
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("HarmonicDrive", "beginSignIn gagal, pakai fallback", e)
                launchFallbackPicker()
            }
        }
    }
}
