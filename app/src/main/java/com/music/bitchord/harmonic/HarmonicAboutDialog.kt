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
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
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
    const val VERSION = "V1.2.2"
    const val CHANNEL = "STABLE"
    const val REPO = "vipercellid-arch/Harmonic-Bars"
    const val REPO_URL = "https://github.com/vipercellid-arch/Harmonic-Bars"
    const val ISSUES_URL = "https://github.com/vipercellid-arch/Harmonic-Bars/issues"
    const val RELEASES_API = "https://api.github.com/repos/vipercellid-arch/Harmonic-Bars/releases/latest"
    const val TELEGRAM_URL = "https://t.me/xelvny"
    const val INSTAGRAM_URL = "https://www.instagram.com/t3ves_?cnvx=MXJuZHQybmxjMTV4NA=="
    const val QRIS_MERCHANT = "xelvyn dev, Software"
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

    val cs = MaterialTheme.colorScheme
    val bgBlack = cs.background
    val cardDark = cs.surfaceContainerLow
    val cardElevated = cs.surfaceContainerHigh
    val hairline = cs.outlineVariant.copy(alpha = 0.55f)
    val textPrimary = cs.onSurface
    val textSecondary = cs.onSurfaceVariant

    val avatarRes = remember(context) {
        context.resources.getIdentifier("creator_avatar", "drawable", context.packageName)
    }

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
                        MonolineBackIcon(color = textPrimary)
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
                                color = cardElevated.copy(alpha = 0.65f),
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
                                "Pemutar musik lintas perangkat • Bebas iklan"
                            } else {
                                "Cross-device music player • Ad-free"
                            },
                            color = textSecondary,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Menu Section
                Surface(
                    color = cardDark,
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, hairline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AboutVectorRow(
                            title = if (isIndonesian) "Tentang Aplikasi" else "About App",
                            subtitle = if (isIndonesian) "Informasi umum & fitur Harmonic Bars" else "General info & features",
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            badgeBg = cardElevated,
                            icon = { MonolineInfoIcon(color = textPrimary) },
                            onClick = { activePopup = AboutSubPopup.ABOUT },
                        )
                        HairlineDivider(hairline)
                        AboutVectorRow(
                            title = if (isIndonesian) "Versi & Pembaruan" else "Version & Updates",
                            subtitle = if (hasNewUpdate) {
                                if (isIndonesian) "Pembaruan baru tersedia" else "New update available"
                            } else {
                                "${HarmonicAboutInfo.VERSION} • " + if (isIndonesian) "Cek pembaruan aplikasi" else "Check for updates"
                            },
                            textPrimary = textPrimary,
                            textSecondary = if (hasNewUpdate) textPrimary else textSecondary,
                            badgeBg = cardElevated,
                            icon = { MonolineUpdateIcon(color = textPrimary) },
                            onClick = { activePopup = AboutSubPopup.VERSION },
                        )
                        HairlineDivider(hairline)
                        AboutVectorRow(
                            title = if (isIndonesian) "Dukung Harmonic Bars" else "Support Harmonic Bars",
                            subtitle = if (isIndonesian) "Donasi QRIS • ${HarmonicAboutInfo.QRIS_MERCHANT}" else "QRIS Donation • ${HarmonicAboutInfo.QRIS_MERCHANT}",
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            badgeBg = cardElevated,
                            icon = { MonolineHeartIcon(color = textPrimary) },
                            onClick = { activePopup = AboutSubPopup.DONATE },
                        )
                        HairlineDivider(hairline)
                        AboutVectorRow(
                            title = if (isIndonesian) "Pembuat Aplikasi" else "Creator",
                            subtitle = "Xelvyn • Telegram & Instagram",
                            textPrimary = textPrimary,
                            textSecondary = textSecondary,
                            badgeBg = cardElevated,
                            icon = {
                                if (avatarRes != 0) {
                                    Image(
                                        painter = painterResource(id = avatarRes),
                                        contentDescription = "Xelvyn",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape),
                                    )
                                } else {
                                    Text("X", color = textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                }
                            },
                            onClick = { activePopup = AboutSubPopup.CREATOR },
                        )
                    }
                }

                // Inline Notification Toggle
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
                                text = if (isIndonesian) "Periksa rilis baru secara otomatis" else "Check new releases automatically",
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
                                checkedThumbColor = cs.onPrimary,
                                checkedTrackColor = cs.primary,
                                uncheckedThumbColor = textSecondary,
                                uncheckedTrackColor = cardElevated,
                            ),
                        )
                    }
                }
            }
        }
    }

    when (activePopup) {
        AboutSubPopup.ABOUT -> {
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
                        Text("Tentang Harmonic Bars", fontWeight = FontWeight.Bold, color = textPrimary)
                        Text("Versi ${HarmonicAboutInfo.VERSION} • Oleh Xelvyn", fontSize = 12.sp, color = textSecondary)
                    }
                },
                text = {
                    Text(
                        text = "Harmonic Bars adalah pemutar musik modern lintas perangkat (Android, Tablet, Android TV, Wear OS, dan Windows) yang bebas iklan, mendukung Dengar Bersama, lirik sinkron, serta cadangan lintas perangkat.",
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        textAlign = TextAlign.Center,
                        color = textPrimary.copy(alpha = 0.88f),
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { activePopup = AboutSubPopup.NONE },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cs.primary,
                            contentColor = cs.onPrimary,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text("Selesai", fontWeight = FontWeight.SemiBold)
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
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(HarmonicAboutInfo.VERSION, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = textPrimary)
                            Surface(color = cardElevated, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = HarmonicAboutInfo.CHANNEL,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                        Text(
                            text = if (hasNewUpdate) "Pembaruan baru tersedia" else "Sudah terbaru",
                            fontSize = 13.sp,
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
                                    textAlign = TextAlign.Center,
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
                                containerColor = cs.primary,
                                contentColor = cs.onPrimary,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            if (checking) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = cs.onPrimary,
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
                                Text("Unduh Pembaruan APK", color = textPrimary, fontSize = 13.sp)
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
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            color = cardElevated,
                            shape = CircleShape,
                            modifier = Modifier.size(44.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                MonolineHeartIcon(color = textPrimary)
                            }
                        }
                        Text("Dukung Harmonic Bars", fontWeight = FontWeight.Bold, color = textPrimary)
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
                                    .size(216.dp)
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
                        Text(
                            text = HarmonicAboutInfo.QRIS_MERCHANT,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = textPrimary,
                        )
                        Text(
                            text = "Pindai dengan e-wallet atau m-banking. Nominal bebas.\nSukarela, semua fitur tetap gratis.",
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            textAlign = TextAlign.Center,
                            color = textSecondary,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { saveQrisToGallery(context, qrisRes) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = cs.primary,
                                    contentColor = cs.onPrimary,
                                ),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("Simpan QRIS", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = {
                                    shareText(
                                        context,
                                        "Dukung pengembangan Harmonic Bars (QRIS ${HarmonicAboutInfo.QRIS_MERCHANT}).",
                                    )
                                },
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
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (avatarRes != 0) {
                            Image(
                                painter = painterResource(id = avatarRes),
                                contentDescription = "Xelvyn",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(84.dp)
                                    .clip(CircleShape),
                            )
                        }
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
private fun AboutVectorRow(
    title: String,
    subtitle: String,
    textPrimary: Color,
    textSecondary: Color,
    badgeBg: Color,
    icon: @Composable () -> Unit,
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
            modifier = Modifier.size(34.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                icon()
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
            .padding(start = 64.dp, end = 16.dp)
            .height(0.7.dp)
            .background(color),
    )
}

@Composable
private fun MonolineBackIcon(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val path = Path().apply {
            moveTo(size.width * 0.65f, size.height * 0.2f)
            lineTo(size.width * 0.32f, size.height * 0.5f)
            lineTo(size.width * 0.65f, size.height * 0.8f)
        }
        drawPath(path, color = color, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun MonolineInfoIcon(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round)
        drawCircle(color = color, radius = size.minDimension * 0.44f, style = stroke)
        drawCircle(color = color, radius = 1.2.dp.toPx(), center = Offset(size.width / 2f, size.height * 0.31f))
        drawLine(
            color = color,
            start = Offset(size.width / 2f, size.height * 0.47f),
            end = Offset(size.width / 2f, size.height * 0.72f),
            strokeWidth = 1.7.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun MonolineUpdateIcon(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawCircle(color = color, radius = size.minDimension * 0.44f, style = stroke)
        val path = Path().apply {
            moveTo(size.width * 0.5f, size.height * 0.70f)
            lineTo(size.width * 0.5f, size.height * 0.30f)
            moveTo(size.width * 0.34f, size.height * 0.46f)
            lineTo(size.width * 0.5f, size.height * 0.30f)
            lineTo(size.width * 0.66f, size.height * 0.46f)
        }
        drawPath(path, color = color, style = stroke)
    }
}

@Composable
private fun MonolineHeartIcon(color: Color) {
    Canvas(modifier = Modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.80f)
            cubicTo(w * 0.16f, h * 0.56f, w * 0.10f, h * 0.25f, w * 0.33f, h * 0.21f)
            cubicTo(w * 0.43f, h * 0.19f, w * 0.48f, h * 0.27f, w * 0.50f, h * 0.32f)
            cubicTo(w * 0.52f, h * 0.27f, w * 0.57f, h * 0.19f, w * 0.67f, h * 0.21f)
            cubicTo(w * 0.90f, h * 0.25f, w * 0.84f, h * 0.56f, w * 0.50f, h * 0.80f)
            close()
        }
        drawPath(
            path,
            color = color,
            style = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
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
