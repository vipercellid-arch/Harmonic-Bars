package id.harmonicbars.core

/**
 * Pure, privacy-first local listening statistics engine for Harmonic Replay.
 * Counts a play as valid only when playedMs >= 30_000L or >= 50% of trackDurationMs.
 */
object ReplayEngine {
    const val MIN_VALID_PLAY_MS: Long = 30_000L
    private const val MILLIS_PER_DAY: Long = 86_400_000L

    fun isValidPlay(playedMs: Long, trackDurationMs: Long): Boolean {
        if (playedMs <= 0L) return false
        if (playedMs >= MIN_VALID_PLAY_MS) return true
        return trackDurationMs > 0L && playedMs * 2L >= trackDurationMs
    }

    fun summarize(
        events: List<PlayEvent>,
        period: ReplayPeriod,
        nowEpochMs: Long
    ): ReplaySummary {
        val cutoffEpochMs = when (period) {
            ReplayPeriod.LAST_7_DAYS -> nowEpochMs - (7L * MILLIS_PER_DAY)
            ReplayPeriod.THIS_MONTH -> nowEpochMs - (30L * MILLIS_PER_DAY)
            ReplayPeriod.THIS_YEAR -> nowEpochMs - (365L * MILLIS_PER_DAY)
            ReplayPeriod.ALL_TIME -> Long.MIN_VALUE
        }

        val valid = events.filter {
            it.timestampEpochMs >= cutoffEpochMs && isValidPlay(it.playedMs, it.trackDurationMs)
        }

        if (valid.isEmpty()) {
            return ReplaySummary(
                period = period,
                totalMinutes = 0,
                validPlayCount = 0,
                longestStreakDays = 0,
                peakHour = 20,
                topTracks = emptyList(),
                topArtists = emptyList(),
                topAlbums = emptyList()
            )
        }

        val totalMinutes = (valid.sumOf { it.playedMs } / 60_000L).toInt()
        val peakHour = valid
            .groupingBy { it.hourOfDay.coerceIn(0, 23) }
            .eachCount()
            .maxByOrNull { it.value }
            ?.key ?: 20

        val topTracks = valid
            .groupBy { it.trackId }
            .values
            .map { group ->
                val sample = group.first()
                RankedStat(
                    name = sample.title,
                    subtitle = sample.artist,
                    playCount = group.size,
                    totalMinutes = (group.sumOf { it.playedMs } / 60_000L).toInt()
                )
            }
            .sortedWith(compareByDescending<RankedStat> { it.playCount }.thenByDescending { it.totalMinutes })
            .take(10)

        val topArtists = valid
            .groupBy { it.artist }
            .values
            .map { group ->
                val sample = group.first()
                RankedStat(
                    name = sample.artist,
                    playCount = group.size,
                    totalMinutes = (group.sumOf { it.playedMs } / 60_000L).toInt()
                )
            }
            .sortedWith(compareByDescending<RankedStat> { it.totalMinutes }.thenByDescending { it.playCount })
            .take(5)

        val topAlbums = valid
            .filter { it.album.isNotBlank() }
            .groupBy { it.album }
            .values
            .map { group ->
                val sample = group.first()
                RankedStat(
                    name = sample.album,
                    subtitle = sample.artist,
                    playCount = group.size,
                    totalMinutes = (group.sumOf { it.playedMs } / 60_000L).toInt()
                )
            }
            .sortedWith(compareByDescending<RankedStat> { it.playCount }.thenByDescending { it.totalMinutes })
            .take(5)

        val streak = computeLongestDayStreak(valid.map { it.dayKey })

        return ReplaySummary(
            period = period,
            totalMinutes = totalMinutes,
            validPlayCount = valid.size,
            longestStreakDays = streak,
            peakHour = peakHour,
            topTracks = topTracks,
            topArtists = topArtists,
            topAlbums = topAlbums
        )
    }

    internal fun computeLongestDayStreak(dayKeys: List<Int>): Int {
        val sortedDays = dayKeys.distinct().sorted()
        if (sortedDays.isEmpty()) return 0
        var longest = 1
        var current = 1
        for (i in 1 until sortedDays.size) {
            if (isConsecutiveDayKey(sortedDays[i - 1], sortedDays[i])) {
                current += 1
                if (current > longest) longest = current
            } else {
                current = 1
            }
        }
        return longest
    }

    private fun isConsecutiveDayKey(prev: Int, next: Int): Boolean {
        if (next == prev + 1) return true
        val prevYear = prev / 10000
        val prevMonth = (prev / 100) % 100
        val prevDay = prev % 100
        val nextYear = next / 10000
        val nextMonth = (next / 100) % 100
        val nextDay = next % 100
        if (nextDay != 1) return false
        return if (prevMonth == 12) {
            nextYear == prevYear + 1 && nextMonth == 1 && prevDay == 31
        } else {
            nextYear == prevYear && nextMonth == prevMonth + 1 && prevDay >= 28
        }
    }
}
