package id.harmonicbars.android.catalog

import id.harmonicbars.core.catalog.HttpRequest
import id.harmonicbars.core.catalog.HttpResponse
import id.harmonicbars.core.catalog.HttpTransport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class AndroidHttpTransport : HttpTransport {
    override suspend fun execute(request: HttpRequest): HttpResponse = withContext(Dispatchers.IO) {
        if (request.preferIpv4) {
            System.setProperty("java.net.preferIPv4Stack", "true")
        }
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(request.url).openConnection() as HttpURLConnection).apply {
                requestMethod = request.method
                connectTimeout = request.timeoutMs.toInt()
                readTimeout = request.timeoutMs.toInt()
                doInput = true
                request.headers.forEach { (k, v) -> setRequestProperty(k, v) }
                if (request.body != null) {
                    doOutput = true
                    OutputStreamWriter(outputStream, Charsets.UTF_8).use { writer ->
                        writer.write(request.body)
                    }
                }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.let { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { it.readText() }
            } ?: ""
            HttpResponse(statusCode = code, body = body)
        } catch (ex: Exception) {
            HttpResponse(statusCode = -1, body = "", errorMessage = ex.message ?: "Network error")
        } finally {
            connection?.disconnect()
        }
    }
}
