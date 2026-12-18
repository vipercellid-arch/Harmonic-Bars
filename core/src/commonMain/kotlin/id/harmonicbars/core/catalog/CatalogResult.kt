package id.harmonicbars.core.catalog

enum class CatalogErrorReason {
    NETWORK,
    RATE_LIMITED,
    GEO_BLOCKED,
    EXPIRED_STREAM,
    NO_ADDON_MATCH,
    PARSE_ERROR,
    UNKNOWN
}

sealed class CatalogResult<out T> {
    data class Success<T>(
        val data: T,
        val sourceLabel: String,
        val fromCache: Boolean = false
    ) : CatalogResult<T>()

    data class Failure(
        val reason: CatalogErrorReason,
        val message: String,
        val sourceLabel: String
    ) : CatalogResult<Nothing>()
}

data class CatalogLogEntry(
    val timestampMs: Long,
    val source: String,
    val event: String,
    val detail: String
)

class CatalogDiagnostics(private val maxEntries: Int = 60) {
    private val entries = ArrayDeque<CatalogLogEntry>()

    fun record(source: String, event: String, detail: String, nowMs: Long = System.currentTimeMillis()) {
        if (entries.size >= maxEntries) {
            entries.removeFirst()
        }
        entries.addLast(CatalogLogEntry(nowMs, source, event, detail))
    }

    fun snapshot(): List<CatalogLogEntry> = entries.toList().reversed()

    fun exportPlainText(): String {
        return entries.joinToString("\n") { entry ->
            "[${entry.timestampMs}] ${entry.source} | ${entry.event}: ${entry.detail}"
        }
    }
}
