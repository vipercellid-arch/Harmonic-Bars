package com.music.bitchord.harmonic

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object HarmonicAboutInfo {
    const val APP_NAME = "Harmonic Bars"
    const val VERSION = "V1.1.3"
    const val REPO = "vipercellid-arch/Harmonic-Bars"
    const val REPO_URL = "https://github.com/vipercellid-arch/Harmonic-Bars"
    const val RELEASES_API = "https://api.github.com/repos/vipercellid-arch/Harmonic-Bars/releases/latest"
    const val TELEGRAM_URL = "https://t.me/xelvny"
    const val INSTAGRAM_URL = "https://www.instagram.com/t3ves_?cnvx=MXJuZHQybmxjMTV4NA=="
    const val QRIS_MERCHANT = "xelvyn dev, Software • Ambon"
}

@Composable
fun HarmonicAboutDialog(
    onDismiss: () -> Unit,
    isIndonesian: Boolean = true,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var updateMessage by remember { mutableStateOf<String?>(null) }
    var updateUrl by remember { mutableStateOf<String?>(null) }
    var showQris by remember { mutableStateOf(false) }
    var showAmbient by remember { mutableStateOf(false) }

    if (showAmbient) {
        HarmonicAmbientModeDialog(onDismiss = { showAmbient = false })
    }

    val amber = Color(0xFFD4A359)
    val ivory = Color(0xFFF2EFE9)
    val surfaceDark = Color(0xFF1E1C1A)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF151413),
        titleContentColor = ivory,
        textContentColor = ivory.copy(alpha = 0.88f),
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HarmonicAnimatedBars(
                    height = 38.dp,
                    barWidth = 6.dp,
                    spacing = 5.dp,
                )
                Text(
                    text = HarmonicAboutInfo.APP_NAME,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = ivory,
                )
                Text(
                    text = "${HarmonicAboutInfo.VERSION} • ${HarmonicAboutInfo.REPO}",
                    fontSize = 11.sp,
                    color = amber,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = if (isIndonesian) {
                        "Pemutar musik lintas perangkat berbasis sumber terbuka (GPL-3.0) oleh Xelvyn."
                    } else {
                        "Cross-device open-source music player (GPL-3.0) by Xelvyn."
                    },
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    color = ivory.copy(alpha = 0.78f),
                )

                // Social links
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = { openExternalUrl(context, HarmonicAboutInfo.TELEGRAM_URL) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Telegram", fontSize = 12.sp, color = ivory)
                    }
                    OutlinedButton(
                        onClick = { openExternalUrl(context, HarmonicAboutInfo.INSTAGRAM_URL) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Instagram", fontSize = 12.sp, color = ivory)
                    }
                }

                // Ambient Mode quick launcher
                OutlinedButton(
                    onClick = { showAmbient = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = if (isIndonesian) "Buka Mode Ambient" else "Open Ambient Mode",
                        fontSize = 12.sp,
                        color = amber,
                    )
                }

                // QRIS toggle + display
                Surface(
                    color = surfaceDark,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (isIndonesian) "Donasi QRIS" else "QRIS Donation",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = amber,
                        )
                        Text(
                            text = HarmonicAboutInfo.QRIS_MERCHANT,
                            fontSize = 11.sp,
                            color = ivory.copy(alpha = 0.7f),
                        )
                        if (showQris) {
                            val qrisRes = remember(context) {
                                context.resources.getIdentifier("qris_donation", "drawable", context.packageName)
                            }
                            if (qrisRes != 0) {
                                Image(
                                    painter = painterResource(id = qrisRes),
                                    contentDescription = "QRIS Donation",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(210.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                        .padding(6.dp),
                                )
                            } else {
                                Text(
                                    text = if (isIndonesian) "Gambar QRIS tidak ditemukan di build ini." else "QRIS image not bundled in this build.",
                                    fontSize = 11.sp,
                                    color = ivory.copy(alpha = 0.6f),
                                )
                            }
                        }
                        TextButton(onClick = { showQris = !showQris }) {
                            Text(
                                text = if (showQris) {
                                    if (isIndonesian) "Sembunyikan QRIS" else "Hide QRIS"
                                } else {
                                    if (isIndonesian) "Tampilkan QRIS" else "Show QRIS"
                                },
                                color = amber,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }

                // Auto-Update Checker
                Button(
                    onClick = {
                        if (checking) return@Button
                        checking = true
                        updateMessage = null
                        updateUrl = null
                        scope.launch {
                            val result = checkLatestRelease()
                            checking = false
                            updateMessage = result.first
                            updateUrl = result.second
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = amber,
                        contentColor = Color(0xFF151413),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    if (checking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF151413),
                        )
                    } else {
                        Text(
                            text = if (isIndonesian) "Cek Pembaruan" else "Check for Updates",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                if (updateMessage != null) {
                    Text(
                        text = updateMessage ?: "",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = ivory.copy(alpha = 0.85f),
                    )
                    if (!updateUrl.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { openExternalUrl(context, updateUrl!!) },
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                text = if (isIndonesian) "Unduh Pembaruan" else "Download Update",
                                color = amber,
                                fontSize = 12.sp,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))
                TextButton(onClick = { openExternalUrl(context, HarmonicAboutInfo.REPO_URL) }) {
                    Text("GitHub • ${HarmonicAboutInfo.REPO}", fontSize = 11.sp, color = ivory.copy(alpha = 0.6f))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isIndonesian) "Tutup" else "Close", color = amber)
            }
        },
    )
}

private suspend fun checkLatestRelease(): Pair<String, String?> = withContext(Dispatchers.IO) {
    runCatching {
        val conn = (URL(HarmonicAboutInfo.RELEASES_API).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "HarmonicBars-Updater")
        }
        val body = conn.inputStream.bufferedReader().use { it.readText() }
        conn.disconnect()
        val json = JSONObject(body)
        val latestTag = json.optString("tag_name", "")
        val htmlUrl = json.optString("html_url", HarmonicAboutInfo.REPO_URL)
        val assets = json.optJSONArray("assets")
        var apkUrl = htmlUrl
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val a = assets.getJSONObject(i)
                val name = a.optString("name", "")
                if (name.equals("HarmonicBars-Android.apk", ignoreCase = true)) {
                    apkUrl = a.optString("browser_download_url", htmlUrl)
                    break
                }
            }
        }
        if (latestTag.isNotBlank() && !latestTag.equals(HarmonicAboutInfo.VERSION, ignoreCase = true)) {
            "Pembaruan tersedia: $latestTag (saat ini ${HarmonicAboutInfo.VERSION})" to apkUrl
        } else {
            "Aplikasi sudah versi terbaru (${HarmonicAboutInfo.VERSION})." to null
        }
    }.getOrElse {
        "Gagal memeriksa pembaruan: ${it.localizedMessage ?: "cek koneksi internet"}" to null
    }
}

private fun openExternalUrl(context: Context, url: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }.onFailure {
        Toast.makeText(context, "Tidak dapat membuka tautan", Toast.LENGTH_SHORT).show()
    }
}
