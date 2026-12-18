package id.harmonicbars.core

enum class ReplayPeriod(val labelId: String) {
    LAST_7_DAYS("7 Hari"),
    THIS_MONTH("Bulan Ini"),
    THIS_YEAR("Tahun Ini"),
    ALL_TIME("Semua")
}

data class PlayEvent(
    val trackId: String,
    val title: String,
    val artist: String,
    val album: String,
    val playedMs: Long,
    val trackDurationMs: Long,
    val timestampEpochMs: Long,
    val dayKey: Int, // YYYYMMDD integer for timezone-stable local streak calculation
    val hourOfDay: Int // 0..23
)

data class RankedStat(
    val name: String,
    val subtitle: String = "",
    val playCount: Int,
    val totalMinutes: Int
)

data class ReplaySummary(
    val period: ReplayPeriod,
    val totalMinutes: Int,
    val validPlayCount: Int,
    val longestStreakDays: Int,
    val peakHour: Int,
    val topTracks: List<RankedStat>,
    val topArtists: List<RankedStat>,
    val topAlbums: List<RankedStat>
)
