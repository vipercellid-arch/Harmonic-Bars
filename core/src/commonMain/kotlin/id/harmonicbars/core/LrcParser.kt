package id.harmonicbars.core

/**
 * Pure, dependency-free LRC parser shared by Android, iOS, TV, and Windows.
 */
object LrcParser {
    private val linePattern = Regex("\\[(\\d{2}):(\\d{2})(?:\\.(\\d{1,3}))?](.*)")

    fun parse(rawLrc: String, provider: String = "LRCLIB"): SyncedLyrics {
        val parsed = rawLrc.lineSequence()
            .mapNotNull { rawLine ->
                val match = linePattern.matchEntire(rawLine.trim()) ?: return@mapNotNull null
                val minutes = match.groupValues[1].toLongOrNull() ?: return@mapNotNull null
                val seconds = match.groupValues[2].toLongOrNull() ?: return@mapNotNull null
                val fracRaw = match.groupValues[3]
                val millis = when (fracRaw.length) {
                    1 -> (fracRaw.toLongOrNull() ?: 0L) * 100L
                    2 -> (fracRaw.toLongOrNull() ?: 0L) * 10L
                    3 -> fracRaw.toLongOrNull() ?: 0L
                    else -> 0L
                }
                val text = match.groupValues[4].trim()
                if (text.isEmpty()) return@mapNotNull null
                val totalMs = (minutes * 60L + seconds) * 1000L + millis
                val isBg = text.startsWith("(") && text.endsWith(")")
                LyricLine(timestampMs = totalMs, text = text, isBackgroundVocal = isBg)
            }
            .sortedBy { it.timestampMs }
            .toList()
        return SyncedLyrics(provider = provider, lines = parsed, isWordSynced = false)
    }
}
