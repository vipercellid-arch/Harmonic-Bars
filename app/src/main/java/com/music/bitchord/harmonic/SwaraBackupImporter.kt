package com.music.bitchord.harmonic

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

data class SwaraSongRecord(
    val id: String,
    val title: String,
    val artists: List<String>,
    val albumName: String?,
    val durationSec: Long,
    val thumbnailUrl: String?,
    val liked: Boolean,
    val totalPlayTime: Long,
)

data class SwaraPlaylistRecord(
    val id: String,
    val name: String,
    val songIds: List<String>,
)

data class SwaraImportSummary(
    val appVersion: String,
    val username: String?,
    val songs: List<SwaraSongRecord>,
    val playlists: List<SwaraPlaylistRecord>,
    val playEventCount: Int,
)

/**
 * Zero-dependency importer for Swara backup archives (format: "mochy-transfer" v1).
 * Verified against swara-export-2026-12-18.zip (Room SQLite database/library.db).
 */
object SwaraBackupImporter {

    fun isSwaraExport(context: Context, uri: Uri): Boolean = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            ZipInputStream(stream).use { zis ->
                var entry = zis.nextEntry
                while (entry != null) {
                    if (entry.name == "manifest.json") {
                        val text = zis.bufferedReader().readText()
                        val json = JSONObject(text)
                        return@runCatching json.optString("format") == "mochy-transfer"
                    }
                    entry = zis.nextEntry
                }
            }
        }
        false
    }.getOrDefault(false)

    fun parseSwaraExport(context: Context, uri: Uri): SwaraImportSummary {
        val tempDir = File(context.cacheDir, "swara_import_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            var manifestJson: JSONObject? = null
            var settingsJson: JSONObject? = null
            val dbFile = File(tempDir, "library.db")

            context.contentResolver.openInputStream(uri)?.use { stream ->
                ZipInputStream(stream).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        when (entry.name) {
                            "manifest.json" -> {
                                manifestJson = JSONObject(zis.bufferedReader().readText())
                            }
                            "settings/settings.json" -> {
                                settingsJson = JSONObject(zis.bufferedReader().readText())
                            }
                            "database/library.db" -> {
                                FileOutputStream(dbFile).use { fos -> zis.copyTo(fos) }
                            }
                        }
                        entry = zis.nextEntry
                    }
                }
            } ?: error("Tidak dapat membaca file backup Swara.")

            val manifest = manifestJson ?: error("manifest.json tidak ditemukan di dalam ZIP.")
            if (manifest.optString("format") != "mochy-transfer") {
                error("Format backup tidak didukung: ${manifest.optString("format")}")
            }
            if (!dbFile.exists()) {
                error("database/library.db tidak ditemukan di dalam backup Swara.")
            }

            val username = settingsJson
                ?.optJSONObject("username")
                ?.optString("v")
                ?.takeIf { it.isNotBlank() }

            val db = SQLiteDatabase.openDatabase(dbFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
            val artists = mutableMapOf<String, String>()
            val songArtists = mutableMapOf<String, MutableList<String>>()
            val songs = mutableListOf<SwaraSongRecord>()
            val playlists = mutableListOf<SwaraPlaylistRecord>()
            var playEventCount = 0

            db.use { sqlite ->
                sqlite.rawQuery("SELECT id, name FROM artist", null).use { c ->
                    while (c.moveToNext()) {
                        artists[c.getString(0)] = c.getString(1) ?: continue
                    }
                }

                sqlite.rawQuery(
                    "SELECT songId, artistId FROM song_artist_map ORDER BY position ASC",
                    null,
                ).use { c ->
                    while (c.moveToNext()) {
                        val sId = c.getString(0) ?: continue
                        val aName = artists[c.getString(1)] ?: continue
                        songArtists.getOrPut(sId) { mutableListOf() }.add(aName)
                    }
                }

                sqlite.rawQuery(
                    "SELECT id, title, duration, thumbnailUrl, albumName, liked, totalPlayTime FROM song",
                    null,
                ).use { c ->
                    while (c.moveToNext()) {
                        val id = c.getString(0) ?: continue
                        songs.add(
                            SwaraSongRecord(
                                id = id,
                                title = c.getString(1) ?: "",
                                durationSec = c.getLong(2),
                                thumbnailUrl = c.getString(3),
                                albumName = c.getString(4),
                                liked = c.getInt(5) != 0,
                                totalPlayTime = c.getLong(6),
                                artists = songArtists[id].orEmpty(),
                            ),
                        )
                    }
                }

                sqlite.rawQuery("SELECT id, name FROM playlist", null).use { c ->
                    while (c.moveToNext()) {
                        val pId = c.getString(0) ?: continue
                        val pName = c.getString(1) ?: "Playlist"
                        val ids = mutableListOf<String>()
                        sqlite.rawQuery(
                            "SELECT songId FROM playlist_song_map WHERE playlistId = ? ORDER BY position ASC",
                            arrayOf(pId),
                        ).use { pc ->
                            while (pc.moveToNext()) {
                                pc.getString(0)?.let(ids::add)
                            }
                        }
                        playlists.add(SwaraPlaylistRecord(id = pId, name = pName, songIds = ids))
                    }
                }

                sqlite.rawQuery("SELECT COUNT(*) FROM event", null).use { c ->
                    if (c.moveToFirst()) playEventCount = c.getInt(0)
                }
            }

            return SwaraImportSummary(
                appVersion = manifest.optString("appVersion", "unknown"),
                username = username,
                songs = songs,
                playlists = playlists,
                playEventCount = playEventCount,
            )
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
