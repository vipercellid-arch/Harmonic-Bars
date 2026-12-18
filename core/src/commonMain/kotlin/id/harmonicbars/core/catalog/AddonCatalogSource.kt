package id.harmonicbars.core.catalog

import id.harmonicbars.core.AudioQualityTier

/**
 * Pluggable external Hi-Res / FLAC / ALAC addon registry with health-check support.
 */
class AddonCatalogSource(
    private val transport: HttpTransport,
    private val diagnostics: CatalogDiagnostics
) {
    private val addons = LinkedHashMap<String, AddonSourceDefinition>()
    private val urlRegex = Regex("\"streamUrl\"\\s*:\\s*\"(https://[^\"]+)\"")

    fun register(addon: AddonSourceDefinition) {
        addons[addon.id] = addon
        diagnostics.record("Addon", "REGISTER", "${addon.name} (${addon.baseUrl})")
    }

    fun remove(addonId: String) {
        addons.remove(addonId)
        diagnostics.record("Addon", "REMOVE", addonId)
    }

    fun listAddons(): List<AddonSourceDefinition> = addons.values.toList()

    suspend fun healthCheck(addonId: String): Boolean {
        val addon = addons[addonId] ?: return false
        val response = transport.execute(
            HttpRequest(
                url = "${addon.baseUrl.trimEnd('/')}/health",
                method = "GET",
                timeoutMs = addon.timeoutMs
            )
        )
        diagnostics.record("Addon", "HEALTH", "${addon.name} -> HTTP ${response.statusCode}")
        return response.isSuccessful
    }

    suspend fun resolveLosslessStream(
        trackId: String,
        tier: AudioQualityTier
    ): CatalogResult<String> {
        if (tier != AudioQualityTier.LOSSLESS && tier != AudioQualityTier.HI_RES_LOSSLESS) {
            return CatalogResult.Failure(
                CatalogErrorReason.NO_ADDON_MATCH,
                "Tier $tier tidak membutuhkan addon lossless",
                "Addon"
            )
        }

        val activeAddons = addons.values.filter { it.enabled && it.supportsLossless }
        if (activeAddons.isEmpty()) {
            return CatalogResult.Failure(
                CatalogErrorReason.NO_ADDON_MATCH,
                "Belum ada addon lossless aktif",
                "Addon"
            )
        }

        for (addon in activeAddons) {
            val endpoint = "${addon.baseUrl.trimEnd('/')}/stream/$trackId?tier=${tier.name}"
            val response = transport.execute(
                HttpRequest(url = endpoint, method = "GET", timeoutMs = addon.timeoutMs)
            )
            if (response.isSuccessful) {
                val url = urlRegex.find(response.body)?.groupValues?.getOrNull(1)
                if (!url.isNullOrBlank()) {
                    diagnostics.record("Addon", "STREAM_OK", "${addon.name} id=$trackId")
                    return CatalogResult.Success(url, sourceLabel = addon.name)
                }
            } else {
                diagnostics.record("Addon", "STREAM_SKIP", "${addon.name} HTTP ${response.statusCode}")
            }
        }

        return CatalogResult.Failure(
            CatalogErrorReason.NO_ADDON_MATCH,
            "Track tidak ditemukan di addon lossless aktif",
            "Addon"
        )
    }
}
