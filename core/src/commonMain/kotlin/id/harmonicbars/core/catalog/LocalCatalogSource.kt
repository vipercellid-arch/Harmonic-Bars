package id.harmonicbars.core.catalog

import id.harmonicbars.core.Track
import id.harmonicbars.core.TrackSource

/**
 * In-memory indexed local audio library (FLAC, MP3, M4A, OPUS, WAV).
 */
class LocalCatalogSource {
    private val localTracks = LinkedHashMap<String, Track>()
    private val localPaths = LinkedHashMap<String, String>()

    fun indexTrack(track: Track, filePath: String) {
        val normalized = track.copy(source = TrackSource.LOCAL_FILE)
        localTracks[normalized.id] = normalized
        localPaths[normalized.id] = filePath
    }

    fun search(query: String): List<Track> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return localTracks.values.toList()
        return localTracks.values.filter { track ->
            track.title.lowercase().contains(q) ||
                track.artist.lowercase().contains(q) ||
                track.album.lowercase().contains(q)
        }
    }

    fun allTracks(): List<Track> = localTracks.values.toList()

    fun resolveLocalPath(trackId: String): String? = localPaths[trackId]
}
