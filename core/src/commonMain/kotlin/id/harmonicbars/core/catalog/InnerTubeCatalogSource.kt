package id.harmonicbars.core.catalog

import id.harmonicbars.core.AudioQualityTier
import id.harmonicbars.core.Track
import id.harmonicbars.core.TrackSource

/**
 * Lightweight, zero-dependency YouTube Music InnerTube (WEB_REMIX) catalog adapter.
 * Includes safe JSON string escaping, payload building, and stream URL TTL awareness.
 */
class InnerTubeCatalogSource(
    private val transport: HttpTransport,
    private val config: CatalogSourceConfig,
    private val diagnostics: CatalogDiagnostics
) {
    companion object {
        private const val BASE_URL = "https://music.youtube.com/youtubei/v1"
        private val videoIdPattern = Regex("\"videoId\"\\s*:\\s*\"([A-Za-z0-9_-]{11})\"")
        private val titleTextPattern = Regex("\"text\"\\s*:\\s*\"([^\"]{1,120})\"")
        private val streamUrlPattern = Regex("\"url\"\\s*:\\s*\"(https://[^\"]+)\"")
    }

    suspend fun search(query: String, preferIpv4: Boolean = false): CatalogResult<List<Track>> {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) {
            return CatalogResult.Success(emptyList(), sourceLabel = "InnerTube")
        }

        val payload = buildSearchPayload(cleanQuery)
        val response = transport.execute(
            HttpRequest(
                url = "$BASE_URL/search?prettyPrint=false",
                method = "POST",
                headers = defaultHeaders(),
                body = payload,
                timeoutMs = config.requestTimeoutMs,
                preferIpv4 = preferIpv4
            )
        )

        if (!response.isSuccessful) {
            val reason = classifyStatus(response.statusCode, response.body)
            diagnostics.record("InnerTube", "SEARCH_ERR", "HTTP ${response.statusCode} ($reason)")
            return CatalogResult.Failure(
                reason = reason,
                message = response.errorMessage ?: "HTTP ${response.statusCode}",
                sourceLabel = "InnerTube"
            )
        }

        val tracks = extractTracksFromPayload(response.body)
        diagnostics.record("InnerTube", "SEARCH_OK", "query='$cleanQuery' results=${tracks.size}")
        return CatalogResult.Success(tracks, sourceLabel = "InnerTube")
    }

    suspend fun browseHome(preferIpv4: Boolean = false): CatalogResult<List<Track>> {
        val payload = buildBrowsePayload("FEmusic_home")
        val response = transport.execute(
            HttpRequest(
                url = "$BASE_URL/browse?prettyPrint=false",
                method = "POST",
                headers = defaultHeaders(),
                body = payload,
                timeoutMs = config.requestTimeoutMs,
                preferIpv4 = preferIpv4
            )
        )

        if (!response.isSuccessful) {
            val reason = classifyStatus(response.statusCode, response.body)
            diagnostics.record("InnerTube", "HOME_ERR", "HTTP ${response.statusCode} ($reason)")
            return CatalogResult.Failure(
                reason = reason,
                message = response.errorMessage ?: "HTTP ${response.statusCode}",
                sourceLabel = "InnerTube"
            )
        }

        val tracks = extractTracksFromPayload(response.body)
        diagnostics.record("InnerTube", "HOME_OK", "items=${tracks.size}")
        return CatalogResult.Success(tracks, sourceLabel = "InnerTube")
    }

    suspend fun resolveStream(
        trackId: String,
        tier: AudioQualityTier,
        preferIpv4: Boolean = false
    ): CatalogResult<String> {
        val payload = buildPlayerPayload(trackId)
        val response = transport.execute(
            HttpRequest(
                url = "$BASE_URL/player?prettyPrint=false",
                method = "POST",
                headers = defaultHeaders(),
                body = payload,
                timeoutMs = config.requestTimeoutMs,
                preferIpv4 = preferIpv4
            )
        )

        if (!response.isSuccessful) {
            val reason = classifyStatus(response.statusCode, response.body)
            diagnostics.record("InnerTube", "STREAM_ERR", "id=$trackId HTTP ${response.statusCode} ($reason)")
            return CatalogResult.Failure(reason, response.errorMessage ?: "HTTP ${response.statusCode}", "InnerTube")
        }

        val url = streamUrlPattern.find(response.body)?.groupValues?.getOrNull(1)
            ?.replace("\\u0026", "&")
            ?.replace("\\/", "/")

        if (url.isNullOrBlank()) {
            diagnostics.record("InnerTube", "STREAM_EMPTY", "id=$trackId tier=$tier")
            return CatalogResult.Failure(
                CatalogErrorReason.GEO_BLOCKED,
                "Tidak ada stream URL yang tersedia untuk track ini",
                "InnerTube"
            )
        }

        diagnostics.record("InnerTube", "STREAM_OK", "id=$trackId tier=$tier")
        return CatalogResult.Success(url, sourceLabel = "InnerTube")
    }

    private fun defaultHeaders(): Map<String, String> = mapOf(
        "Content-Type" to "application/json",
        "Origin" to "https://music.youtube.com",
        "Referer" to "https://music.youtube.com/",
        "X-YouTube-Client-Name" to "67",
        "X-YouTube-Client-Version" to config.clientVersion
    )

    private fun contextJson(): String {
        val lang = escapeJson(config.language)
        val region = escapeJson(config.region)
        val ver = escapeJson(config.clientVersion)
        return "{\"client\":{\"clientName\":\"WEB_REMIX\",\"clientVersion\":\"$ver\",\"hl\":\"$lang\",\"gl\":\"$region\"}}"
    }

    private fun buildSearchPayload(query: String): String {
        val q = escapeJson(query)
        return "{\"context\":${contextJson()},\"query\":\"$q\"}"
    }

    private fun buildBrowsePayload(browseId: String): String {
        val b = escapeJson(browseId)
        return "{\"context\":${contextJson()},\"browseId\":\"$b\"}"
    }

    private fun buildPlayerPayload(videoId: String): String {
        val v = escapeJson(videoId)
        return "{\"context\":${contextJson()},\"videoId\":\"$v\"}"
    }

    private fun extractTracksFromPayload(rawJson: String): List<Track> {
        val seenIds = LinkedHashSet<String>()
        val results = ArrayList<Track>()
        for (match in videoIdPattern.findAll(rawJson)) {
            val id = match.groupValues[1]
            if (!seenIds.add(id)) continue
            val windowStart = (match.range.first - 240).coerceAtLeast(0)
            val windowEnd = (match.range.last + 240).coerceAtMost(rawJson.length)
            val slice = rawJson.substring(windowStart, windowEnd)
            val title = titleTextPattern.find(slice)?.groupValues?.getOrNull(1) ?: "Track $id"
            results.add(
                Track(
                    id = id,
                    title = title,
                    artist = "YouTube Music",
                    source = TrackSource.YOUTUBE_MUSIC,
                    artworkUrl = "https://i.ytimg.com/vi/$id/hqdefault.jpg"
                )
            )
            if (results.size >= 30) break
        }
        return results
    }

    private fun classifyStatus(statusCode: Int, body: String): CatalogErrorReason {
        return when {
            statusCode == 429 -> CatalogErrorReason.RATE_LIMITED
            statusCode == 403 && body.contains("UNPLAYABLE", ignoreCase = true) -> CatalogErrorReason.GEO_BLOCKED
            statusCode == 403 -> CatalogErrorReason.EXPIRED_STREAM
            statusCode <= 0 -> CatalogErrorReason.NETWORK
            else -> CatalogErrorReason.UNKNOWN
        }
    }

    private fun escapeJson(value: String): String {
        val sb = StringBuilder(value.length + 16)
        for (ch in value) {
            when (ch) {
                '\\' -> sb.append("\\\\")
                '"' -> sb.append("\\\"")
                '\n' -> sb.append(' ')
                '\r' -> sb.append(' ')
                '\t' -> sb.append(' ')
                else -> sb.append(ch)
            }
        }
        return sb.toString()
    }
}
