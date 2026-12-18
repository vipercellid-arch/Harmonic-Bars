package id.harmonicbars.core

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val durationMs: Long = 0L,
    val artworkUrl: String? = null,
    val source: TrackSource = TrackSource.YOUTUBE_MUSIC,
    val codec: String? = null,
    val sampleRateHz: Int? = null,
    val bitDepth: Int? = null
)

enum class TrackSource {
    YOUTUBE_MUSIC,
    LOCAL_FILE,
    ADDON_LOSSLESS,
    PODCAST
}

enum class AudioQualityTier {
    DATA_SAVER,
    STANDARD,
    HIGH,
    LOSSLESS,
    HI_RES_LOSSLESS
}

data class PlaybackState(
    val currentTrack: Track? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val volume: Float = 1f,
    val playbackSpeed: Float = 1f,
    val crossfadeSeconds: Int = 0,
    val bitPerfectActive: Boolean = false,
    val errorMessage: String? = null
)

data class LyricLine(
    val timestampMs: Long,
    val text: String,
    val isBackgroundVocal: Boolean = false
)

data class SyncedLyrics(
    val provider: String,
    val lines: List<LyricLine>,
    val isWordSynced: Boolean = false
)

data class Playlist(
    val id: String,
    val title: String,
    val trackCount: Int,
    val coverUrl: String? = null,
    val isLocal: Boolean = true
)
