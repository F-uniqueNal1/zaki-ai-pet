package app.zaki.pet.feature.ai

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val CONNECT_TIMEOUT_MILLIS = 5_000
private const val READ_TIMEOUT_MILLIS = 15_000
private const val MAX_RESPONSE_CHARS = 131_072
private const val READ_BUFFER_CHARS = 4_096
private const val HTTP_OK_MIN = 200
private const val HTTP_OK_MAX = 299

data class AiHttpResponse(val statusCode: Int, val body: String)

interface AiHttpTransport {
    suspend fun postJson(url: String, body: String): AiHttpResponse?
}

/**
 * Small HTTPS-only JSON POST client built on [HttpURLConnection]. No redirects, bounded
 * response size and silent null results on network failure.
 */
class HttpUrlConnectionTransport : AiHttpTransport {

    override suspend fun postJson(url: String, body: String): AiHttpResponse? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val opened = URL(url).openConnection()
            val http = opened as? HttpURLConnection ?: return@withContext null
            connection = http
            http.requestMethod = "POST"
            http.connectTimeout = CONNECT_TIMEOUT_MILLIS
            http.readTimeout = READ_TIMEOUT_MILLIS
            http.instanceFollowRedirects = false
            http.useCaches = false
            http.doOutput = true
            http.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            http.setRequestProperty("Accept", "application/json")
            val payload = body.toByteArray(Charsets.UTF_8)
            http.setFixedLengthStreamingMode(payload.size)
            http.outputStream.use { stream -> stream.write(payload) }
            val statusCode = http.responseCode
            val stream = if (statusCode in HTTP_OK_MIN..HTTP_OK_MAX) http.inputStream else http.errorStream
            val responseBody = stream?.bufferedReader(Charsets.UTF_8)?.use { reader -> readLimited(reader) }
            if (responseBody == null) null else AiHttpResponse(statusCode = statusCode, body = responseBody)
        } catch (_: IOException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun readLimited(reader: java.io.Reader): String? {
        val builder = StringBuilder()
        val buffer = CharArray(READ_BUFFER_CHARS)
        while (true) {
            val count = reader.read(buffer)
            if (count < 0) break
            if (builder.length + count > MAX_RESPONSE_CHARS) return null
            builder.append(buffer, 0, count)
        }
        return builder.toString()
    }
}
