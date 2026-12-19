package com.music.bitchord.harmonic

import android.app.Activity
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.music.bitchord.data.backup.DriveAuth
import com.music.bitchord.data.backup.DriveBackup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Launches the native Google Play Services Account Picker ("Pilih akun")
 * via DriveAuth / DriveBackup instead of the YouTube Music WebView.
 *
 * Always surfaces clear Indonesian Toast messages on success, cancel, or error
 * so failures never happen silently.
 */
@Composable
fun rememberHarmonicGooglePicker(
    onConnected: () -> Unit = {},
): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val consentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        if (result.resultCode != Activity.RESULT_OK) {
            Toast.makeText(
                context,
                "Pilih akun dibatalkan atau gagal (kode ${result.resultCode}). Pastikan Google Drive API aktif & email sudah masuk Test users.",
                Toast.LENGTH_LONG,
            ).show()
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
                android.util.Log.e("HarmonicDrive", "finishSignIn gagal", e)
                Toast.makeText(
                    context,
                    "Gagal menghubungkan Google Drive: ${e.message ?: e.javaClass.simpleName}",
                    Toast.LENGTH_LONG,
                ).show()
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
                android.util.Log.e("HarmonicDrive", "beginSignIn gagal", e)
                Toast.makeText(
                    context,
                    "Gagal membuka Pilih Akun Google: ${e.message ?: e.javaClass.simpleName}",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }
}
