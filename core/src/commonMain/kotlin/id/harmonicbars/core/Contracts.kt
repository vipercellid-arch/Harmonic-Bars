package id.harmonicbars.core

import kotlinx.coroutines.flow.StateFlow

/**
 * Seam for platform audio playback (Media3, AVAudioEngine, libmpv/VLC).
 */
interface AudioEngine {
    val state: StateFlow<PlaybackState>
    suspend fun play(track: Track, streamUrl: String)
    suspend fun pause()
    suspend fun resume()
    suspend fun seekTo(positionMs: Long)
    suspend fun setQuality(tier: AudioQualityTier)
    suspend fun setCrossfade(seconds: Int)
    suspend fun setPlaybackSpeed(speed: Float)
    suspend fun stop()
}

/**
 * Seam for streaming and local music discovery (InnerTube, addon modules, device scanner).
 */
interface CatalogSource {
    suspend fun search(query: String): List<Track>
    suspend fun browseHome(): List<Track>
    suspend fun resolveStream(trackId: String, tier: AudioQualityTier): String?
}

/**
 * Seam for multi-provider lyrics retrieval (LRCLIB, LyricsPlus, BetterLyrics, KuGou, local LRC).
 */
interface LyricsEngine {
    suspend fun fetchSyncedLyrics(track: Track): SyncedLyrics?
}

/**
 * Seam for playlists, favorites, offline downloads, and local metadata editing.
 */
interface LibraryStore {
    suspend fun getPlaylists(): List<Playlist>
    suspend fun saveTrack(track: Track, localPath: String? = null)
    suspend fun updateMetadata(trackId: String, title: String, artist: String, album: String)
}

/**
 * Seam for Listen Together rooms, scrobbling (Last.fm / ListenBrainz), and device handoff.
 */
interface SessionSync {
    suspend fun scrobble(track: Track)
    suspend fun createListenTogetherRoom(hostName: String): String
    suspend fun handoffToDevice(targetDeviceId: String, track: Track, positionMs: Long)
}
