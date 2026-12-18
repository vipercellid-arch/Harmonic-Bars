package id.harmonicbars.core.catalog

import id.harmonicbars.core.AudioQualityTier

data class AddonSourceDefinition(
    val id: String,
    val name: String,
    val baseUrl: String,
    val supportsLossless: Boolean = true,
    val enabled: Boolean = true,
    val timeoutMs: Long = 6_000L
)

data class NetworkPolicy(
    val isMetered: Boolean = false,
    val wifiMaxQuality: AudioQualityTier = AudioQualityTier.HI_RES_LOSSLESS,
    val cellularMaxQuality: AudioQualityTier = AudioQualityTier.HIGH,
    val retryWithIpv4OnFailure: Boolean = true
) {
    fun effectiveQuality(requested: AudioQualityTier): AudioQualityTier {
        val cap = if (isMetered) cellularMaxQuality else wifiMaxQuality
        return if (requested.ordinal > cap.ordinal) cap else requested
    }
}

data class CatalogSourceConfig(
    val clientVersion: String = "1.20261201.01.00",
    val language: String = "id",
    val region: String = "ID",
    val streamTtlMs: Long = 4L * 60L * 60L * 1000L, // 4 hours default safe TTL
    val searchCacheMaxEntries: Int = 40,
    val requestTimeoutMs: Long = 8_000L,
    val networkPolicy: NetworkPolicy = NetworkPolicy()
)
