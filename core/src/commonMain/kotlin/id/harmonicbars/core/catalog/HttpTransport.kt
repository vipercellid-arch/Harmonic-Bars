package id.harmonicbars.core.catalog

data class HttpRequest(
    val url: String,
    val method: String = "GET",
    val headers: Map<String, String> = emptyMap(),
    val body: String? = null,
    val timeoutMs: Long = 8_000L,
    val preferIpv4: Boolean = false
)

data class HttpResponse(
    val statusCode: Int,
    val body: String,
    val errorMessage: String? = null
) {
    val isSuccessful: Boolean get() = statusCode in 200..299
}

/**
 * Seam for platform HTTP networking (HttpURLConnection on Android/JVM, URLSession on iOS).
 */
interface HttpTransport {
    suspend fun execute(request: HttpRequest): HttpResponse
}
