package com.music.bitchord.harmonic

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object HarmonicAboutInfo {
    const val APP_NAME = "Harmonic Bars"
    const val VERSION = "V1.1.4"
    const val CHANNEL = "STABLE"
    const val REPO = "vipercellid-arch/Harmonic-Bars"
    const val REPO_URL = "https://github.com/vipercellid-arch/Harmonic-Bars"
    const val ISSUES_URL = "https://github.com/vipercellid-arch/Harmonic-Bars/issues"
    const val LICENSE_URL = "https://github.com/vipercellid-arch/Harmonic-Bars/blob/main/LICENSE"
    const val RELEASES_API = "https://api.github.com/repos/vipercellid-arch/Harmonic-Bars/releases/latest"
    const val TELEGRAM_URL = "https://t.me/xelvny"
    const val INSTAGRAM_URL = "https://www.instagram.com/t3ves_?cnvx=MXJuZHQybmxjMTV4NA=="
    const val GITHUB_PROFILE_URL = "https://github.com/vipercellid-arch"
    const val QRIS_MERCHANT = "xelvyn dev, Software • Ambon"
    private const val PREFS_NAME = "harmonicbars_settings"
    private const val KEY_NOTIFY_UPDATE = "hb_notify_update"

    fun isNotifyUpdateEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_NOTIFY_UPDATE, true)

    fun setNotifyUpdateEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_NOTIFY_UPDATE, enabled)
            .apply()
    }
}

private enum class AboutSubPopup {
    NONE,
    ABOUT,
    VERSION,
    DONATE,
    CREATOR,
}

@Composable
fun HarmonicAboutDialog(
    onDismiss: () -> Unit,
    isIndonesian: Boolean = true,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var activePopup by remember { mutableStateOf(AboutSubPopup.NONE) }
    var checking by remember { mutableStateOf(false) }
    var updateMessage by remember { mutableStateOf<String?>(null) }
    var updateUrl by remember { mutableStateOf<String?>(null) }
    var hasNewUpdate by remember { mutableStateOf(false) }
    var notifyEnabled by remember { mutableStateOf(HarmonicAboutInfo.isNotifyUpdateEnabled(context)) }

    // OLED palette strictly matched to Harmonic Bars UI
    val bgBlack = Color(0xFF000000)
    val cardDark = Color(0xFF121214)
    val cardElevated = Color(0xFF1A1A1E)
    val hairline = Color.White.copy(alpha = 0.08f)
    val textPrimary = Color(0xFFF5F5F7)
    val textSecondary = Color(0xFF9E9EA6)

    // Auto-check updates gently when notify preference is enabled
    LaunchedEffect(Unit) {
        if (notifyEnabled) {
            val res = checkLatestRelease()
            updateMessage = res.first
            updateUrl = res.second
            hasNewUpdate = res.second != null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBlack)
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            // Top bar matching Settings sub-pages (Bahasa, Wear OS)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    color = cardElevated,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "‹",
                            color = textPrimary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Normal,
                        )
                    }
                }
                Text(
                    text = if (isIndonesian) "Info Harmonic Bars" else "About Harmonic Bars",
                    color = textPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // Hero Card
                Surface(
                    color = cardDark,
                    shape = RoundedCornerShape(22.dp),
                    border = BorderStroke(1.dp, hairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 26.dp, horizontal = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        HarmonicAnimatedBars(
                            height = 46.dp,
                            barWidth = 7.dp,
                            spacing = 6.dp,
                        )
                        Text(
                            text = HarmonicAboutInfo.APP_NAME,
                            color = textPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                color = cardElevated,
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = HarmonicAboutInfo.VERSION,
                                    color = textPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.06f),
                                shape = RoundedCornerShape(50),
                            ) {
                                Text(
                                    text = HarmonicAboutInfo.CHANNEL,
                                    color = textSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                        Text(
                            text = if (isIndonesian) {
                                "Pemutar musik lintas perangkat • Bebas iklan • GPL-3.0"
                            } else {
                                "Cross-device music player • Ad-free • GPL-3.0"
                            },
                            color = textSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Sub-menu Section
                Text(
                    text = if (isIndonesian) "INFORMASI & DUKUNGAN" else "INFO & SUPPORT",
                    color = textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 6.dp, top = 6.dp),
                )

                Surface(
                    color = cardDark,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, hairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AboutMenuRow(
                            badge = "i",
                            title = if (isIndonesian) "Tentang Aplikasi" else "About App",
                            subtitle = if (isIndonesian) "Deskripsi, lisensi GPL-3.0 & kode sumber" else "Overview, GPL-3.0 license & source code",
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            badgeBg = cardElevated,
                            onClick = { activePopup = AboutSubPopup.ABOUT },
                        )
                        HairlineDivider(hairline)
                        AboutMenuRow(
                            badge = "↑",
                            title = if (isIndonesian) "Versi & Pembaruan" else "Version & Updates",
                            subtitle = if (hasNewUpdate) {
                                if (isIndonesian) "Pembaruan baru tersedia!" else "New update available!"
                            } else {
                                "${HarmonicAboutInfo.VERSION} • " + if (isIndonesian) "Cek & notifikasi pembaruan" else "Check & update notifications"
                            },
                            textPrimary = textPrimary,
                            textSecondary = if (hasNewUpdate) textPrimary else textSecondary,
                            badgeBg = cardElevated,
                            onClick = { activePopup = AboutSubPopup.VERSION },
                        )
                        HairlineDivider(hairline)
                        AboutMenuRow(
                            badge = "❤️",
                            title = if (isIndonesian) "Dukung Harmonic Bars" else "Support Harmonic Bars",
                            subtitle = if (isIndonesian) "Donasi QRIS • xelvyn dev, Software" else "QRIS Donation • xelvyn dev, Software",
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            badgeBg = cardElevated,
                            onClick = { activePopup = AboutSubPopup.DONATE },
                        )
                        HairlineDivider(hairline)
                        AboutMenuRow(
                            badge = "X",
                            title = if (isIndonesian) "Pembuat Aplikasi" else "Creator",
                            subtitle = "Xelvyn • Telegram, Instagram & GitHub",
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            badgeBg = cardElevated,
                            onClick = { activePopup = AboutSubPopup.CREATOR },
                        )
                    }
                }

                // Inline Update Notification Toggle
                Surface(
                    color = cardDark,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, hairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = if (isIndonesian) "Beri tahu saat ada pembaruan" else "Notify on new updates",
                                color = textPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            Text(
                                text = if (isIndonesian) "Cek rilis baru otomatis dari GitHub" else "Automatically check GitHub releases",
                                color = textSecondary,
                                fontSize = 12.sp,
                            )
                        }
                        Switch(
                            checked = notifyEnabled,
                            onCheckedChange = {
                                notifyEnabled = it
                                HarmonicAboutInfo.setNotifyUpdateEnabled(context, it)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.Black,
                                checkedTrackColor = Color.White,
                                uncheckedThumbColor = textSecondary,
                                uncheckedTrackColor = cardElevated,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${HarmonicAboutInfo.REPO} • GPL-3.0",
                    color = textSecondary.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    // Sub-Popups styled in matching OLED dark palette
    when (activePopup) {
        AboutSubPopup.ABOUT -> {
            AlertDialog(
                onDismissRequest = { activePopup = AboutSubPopup.NONE },
                containerColor = cardDark,
                titleContentColor = textPrimary,
                textContentColor = textSecondary,
                title = { Text("Tentang Harmonic Bars", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Harmonic Bars adalah pemutar musik modern lintas perangkat (Android, Tablet, Android TV, Wear OS, dan Windows) berbasis sumber terbuka GPL-3.0, bebas iklan, dengan dukungan Dengar Bersama dan cadangan multi-perangkat.",
                            fontSize = 13.sp,
                            color = textPrimary.copy(alpha = 0.88f),
                        )
                        OutlinedButton(
                            onClick = { openExternalUrl(context, HarmonicAboutInfo.REPO_URL) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, hairline),
                        ) {
                            Text("Buka Repository GitHub", color = textPrimary, fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = { openExternalUrl(context, HarmonicAboutInfo.LICENSE_URL) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, hairline),
                        ) {
                            Text("Lisensi GPL-3.0", color = textSecondary, fontSize = 13.sp)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activePopup = AboutSubPopup.NONE }) {
                        Text("Tutup", color = textPrimary)
                    }
                },
            )
        }

        AboutSubPopup.VERSION -> {
            AlertDialog(
                onDismissRequest = { activePopup = AboutSubPopup.NONE },
                containerColor = cardDark,
                titleContentColor = textPrimary,
                textContentColor = textSecondary,
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Versi ${HarmonicAboutInfo.VERSION}", fontWeight = FontWeight.Bold, color = textPrimary)
                        Text(
                            text = if (hasNewUpdate) "Pembaruan baru tersedia" else "Rilis stabil aktif",
                            fontSize = 12.sp,
                            color = textSecondary,
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (updateMessage != null) {
                            Surface(
                                color = cardElevated,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = updateMessage ?: "",
                                    color = textPrimary,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (checking) return@Button
                                checking = true
                                scope.launch {
                                    val r = checkLatestRelease()
                                    checking = false
                                    updateMessage = r.first
                                    updateUrl = r.second
                                    hasNewUpdate = r.second != null
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color.Black,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            if (checking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.Black,
                                )
                            } else {
                                Text("Periksa Pembaruan", fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (!updateUrl.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = { openExternalUrl(context, updateUrl!!) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, hairline),
                            ) {
                                Text("Unduh APK Terbaru", color = textPrimary, fontSize = 13.sp)
                            }
                        }
                        OutlinedButton(
                            onClick = { openExternalUrl(context, HarmonicAboutInfo.ISSUES_URL) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, hairline),
                        ) {
                            Text("Laporkan Masalah", color = textSecondary, fontSize = 13.sp)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activePopup = AboutSubPopup.NONE }) {
                        Text("Selesai", color = textPrimary)
                    }
                },
            )
        }

        AboutSubPopup.DONATE -> {
            AlertDialog(
                onDismissRequest = { activePopup = AboutSubPopup.NONE },
                containerColor = cardDark,
                titleContentColor = textPrimary,
                textContentColor = textSecondary,
                title = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("❤️ Dukung Harmonic Bars", fontWeight = FontWeight.Bold, color = textPrimary)
                        Text(HarmonicAboutInfo.QRIS_MERCHANT, fontSize = 12.sp, color = textSecondary)
                    }
                },
                text = {
                    val qrisRes = remember(context) {
                        context.resources.getIdentifier("qris_donation", "drawable", context.packageName)
                    }
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (qrisRes != 0) {
                            Image(
                                painter = painterResource(id = qrisRes),
                                contentDescription = "QRIS Donation",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .size(220.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White)
                                    .padding(8.dp),
                            )
                        } else {
                            Text(
                                text = "Gambar QRIS belum tersedia pada build ini.",
                                fontSize = 12.sp,
                                color = textSecondary,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { saveQrisToGallery(context, qrisRes) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = Color.Black,
                                ),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("Simpan QRIS", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = { shareText(context, "Dukung pengembangan Harmonic Bars (QRIS xelvyn dev, Software): ${HarmonicAboutInfo.REPO_URL}") },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, hairline),
                            ) {
                                Text("Bagikan", fontSize = 12.sp, color = textPrimary)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activePopup = AboutSubPopup.NONE }) {
                        Text("Tutup", color = textPrimary)
                    }
                },
            )
        }

        AboutSubPopup.CREATOR -> {
            AlertDialog(
                onDismissRequest = { activePopup = AboutSubPopup.NONE },
                containerColor = cardDark,
                titleContentColor = textPrimary,
                textContentColor = textSecondary,
                title = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("Xelvyn", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = textPrimary)
                        Text("Pembuat & Pengembang Harmonic Bars", fontSize = 12.sp, color = textSecondary)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { openExternalUrl(context, HarmonicAboutInfo.TELEGRAM_URL) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, hairline),
                        ) {
                            Text("Telegram • t.me/xelvny", color = textPrimary, fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = { openExternalUrl(context, HarmonicAboutInfo.INSTAGRAM_URL) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, hairline),
                        ) {
                            Text("Instagram • @t3ves_", color = textPrimary, fontSize = 13.sp)
                        }
                        OutlinedButton(
                            onClick = { openExternalUrl(context, HarmonicAboutInfo.GITHUB_PROFILE_URL) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, hairline),
                        ) {
                            Text("GitHub • vipercellid-arch", color = textSecondary, fontSize = 13.sp)
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activePopup = AboutSubPopup.NONE }) {
                        Text("Tutup", color = textPrimary)
                    }
                },
            )
        }

        AboutSubPopup.NONE -> Unit
    }
}

@Composable
private fun AboutMenuRow(
    badge: String,
    title: String,
    subtitle: String,
    textPrimary: Color,
    textSecondary: Color,
    badgeBg: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            color = badgeBg,
            shape = CircleShape,
            modifier = Modifier.size(36.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(text = badge, color = textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(text = title, color = textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(text = subtitle, color = textSecondary, fontSize = 12.sp)
        }
        Text(text = "›", color = textSecondary, fontSize = 20.sp)
    }
}

@Composable
private fun HairlineDivider(color: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 66.dp, end = 16.dp)
            .height(0.7.dp)
            .background(color),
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
            "Sudah terbaru (${HarmonicAboutInfo.VERSION})." to null
        }
    }.getOrElse {
        "Gagal memeriksa pembaruan: ${it.localizedMessage ?: "cek koneksi internet"}" to null
    }
}

private fun saveQrisToGallery(context: Context, resId: Int) {
    if (resId == 0) {
        Toast.makeText(context, "Gambar QRIS tidak ditemukan", Toast.LENGTH_SHORT).show()
        return
    }
    runCatching {
        val bitmap = BitmapFactory.decodeResource(context.resources, resId)
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "HarmonicBars-QRIS.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/HarmonicBars")
            }
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        if (uri != null) {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
            }
            Toast.makeText(context, "QRIS tersimpan di Galeri/Pictures/HarmonicBars", Toast.LENGTH_SHORT).show()
        }
    }.onFailure {
        Toast.makeText(context, "Gagal menyimpan QRIS", Toast.LENGTH_SHORT).show()
    }
}

private fun shareText(context: Context, text: String) {
    runCatching {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Bagikan"))
    }.onFailure {
        Toast.makeText(context, "Tidak dapat membagikan tautan", Toast.LENGTH_SHORT).show()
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
