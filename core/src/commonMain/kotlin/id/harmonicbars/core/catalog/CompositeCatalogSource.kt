package id.harmonicbars.core.catalog

import id.harmonicbars.core.AudioQualityTier
import id.harmonicbars.core.CatalogSource
import id.harmonicbars.core.Track

private data class CachedStream(
    val url: String,
    val expiresAtMs: Long,
    val sourceLabel: String
)

/**
 * Deep module orchestrating Addon Lossless + InnerTube + Local offline index
 * behind a single CatalogSource interface.
 *
 * Guarantees:
 * - Never returns expired stream URLs (checks streamTtlMs).
 * - Automatically retries InnerTube over IPv4 when configured.
 * - Deduplicates search results by normalized (title + artist).
 * - Falls back gracefully to local library when offline.
 */
class CompositeCatalogSource(
    private val innerTube: InnerTubeCatalogSource,
    private val addons: AddonCatalogSource,
    val local: LocalCatalogSource = LocalCatalogSource(),
    private val config: CatalogSourceConfig = CatalogSourceConfig(),
    val diagnostics: CatalogDiagnostics = CatalogDiagnostics(),
    private val clockMs: () -> Long = { System.currentTimeMillis() }
) : CatalogSource {

    private val searchCache = object : LinkedHashMap<String, List<Track>>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, List<Track>>?): Boolean {
            return size > config.searchCacheMaxEntries
        }
    }

    private val streamCache = LinkedHashMap<String, CachedStream>()
    private var preferIpv4Sticky = false

    override suspend fun search(query: String): List<Track> {
        val key = query.trim().lowercase()
        if (key.isEmpty()) return emptyList()

        val localHits = local.search(key)
        searchCache[key]?.let { cached ->
            diagnostics.record("Composite", "CACHE_HIT", "search='$key' count=${cached.size}")
            return deduplicate(localHits + cached)
        }

        val remoteResult = innerTube.search(query, preferIpv4 = preferIpv4Sticky)
        val remoteTracks = when (remoteResult) {
            is CatalogResult.Success -> remoteResult.data
            is CatalogResult.Failure -> {
                if (config.networkPolicy.retryWithIpv4OnFailure && !preferIpv4Sticky) {
                    diagnostics.record("Composite", "IPV4_RETRY", "search='$key'")
                    val retry = innerTube.search(query, preferIpv4 = true)
                    if (retry is CatalogResult.Success) {
                        preferIpv4Sticky = true
                        retry.data
                    } else {
                        emptyList()
                    }
                } else {
                    emptyList()
                }
            }
        }

        if (remoteTracks.isNotEmpty()) {
            searchCache[key] = remoteTracks
        }
        return deduplicate(localHits + remoteTracks)
    }

    override suspend fun browseHome(): List<Track> {
        val localRecent = local.allTracks().take(10)
        val remote = when (val res = innerTube.browseHome(preferIpv4 = preferIpv4Sticky)) {
            is CatalogResult.Success -> res.data
            is CatalogResult.Failure -> {
                if (config.networkPolicy.retryWithIpv4OnFailure && !preferIpv4Sticky) {
                    val retry = innerTube.browseHome(preferIpv4 = true)
                    if (retry is CatalogResult.Success) {
                        preferIpv4Sticky = true
                        retry.data
                    } else {
                        emptyList()
                    }
                } else {
                    emptyList()
                }
            }
        }
        return deduplicate(localRecent + remote)
    }

    override suspend fun resolveStream(trackId: String, tier: AudioQualityTier): String? {
        // 1. Offline local file always wins for speed & zero data usage
        local.resolveLocalPath(trackId)?.let { localPath ->
            diagnostics.record("Composite", "LOCAL_STREAM", "id=$trackId")
            return localPath
        }

        val effectiveTier = config.networkPolicy.effectiveQuality(tier)
        val cacheKey = "${trackId}_${effectiveTier.name}"
        val now = clockMs()

        // 2. Check stream cache respecting TTL
        streamCache[cacheKey]?.let { entry ->
            if (now < entry.expiresAtMs) {
                diagnostics.record("Composite", "STREAM_CACHE_HIT", "id=$trackId src=${entry.sourceLabel}")
                return entry.url
            } else {
                streamCache.remove(cacheKey)
            }
        }

        // 3. Try pluggable lossless addon first when applicable
        val addonRes = addons.resolveLosslessStream(trackId, effectiveTier)
        if (addonRes is CatalogResult.Success) {
            streamCache[cacheKey] = CachedStream(addonRes.data, now + config.streamTtlMs, addonRes.sourceLabel)
            return addonRes.data
        }

        // 4. Fallback to InnerTube (with sticky IPv4 retry on failure)
        val primary = innerTube.resolveStream(trackId, effectiveTier, preferIpv4 = preferIpv4Sticky)
        if (primary is CatalogResult.Success) {
            streamCache[cacheKey] = CachedStream(primary.data, now + config.streamTtlMs, primary.sourceLabel)
            return primary.data
        }

        if (config.networkPolicy.retryWithIpv4OnFailure && !preferIpv4Sticky) {
            diagnostics.record("Composite", "IPV4_RETRY", "stream=$trackId")
            val retry = innerTube.resolveStream(trackId, effectiveTier, preferIpv4 = true)
            if (retry is CatalogResult.Success) {
                preferIpv4Sticky = true
                streamCache[cacheKey] = CachedStream(retry.data, now + config.streamTtlMs, retry.sourceLabel)
                return retry.data
            }
        }

        diagnostics.record("Composite", "STREAM_MISS", "id=$trackId tier=$effectiveTier")
        return null
    }

    private fun deduplicate(tracks: List<Track>): List<Track> {
        val seenKeys = LinkedHashSet<String>()
        val result = ArrayList<Track>(tracks.size)
        for (track in tracks) {
            val normalizedKey = "${track.title.trim().lowercase()}|${track.artist.trim().lowercase()}"
            if (seenKeys.add(normalizedKey)) {
                result.add(track)
            }
        }
        return result
    }
}
