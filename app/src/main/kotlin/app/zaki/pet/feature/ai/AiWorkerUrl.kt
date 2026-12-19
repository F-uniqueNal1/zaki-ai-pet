package app.zaki.pet.feature.ai

import java.net.URI
import java.util.Locale

private const val HTTPS_SCHEME = "https"
private const val SCHEME_SEPARATOR = "://"
private const val HTTPS_DEFAULT_PORT = 443
private const val MAX_URL_LENGTH = 2_048
private const val MAX_HOST_LABEL_LENGTH = 63
private const val MIN_PORT = 1
private const val MAX_PORT = 65_535
private const val MIN_HOST_LABELS = 2

/**
 * Normalizes a user-supplied AI Worker origin. Accepts only HTTPS origins with a plain
 * host (and optional port), no credentials, path, query, or fragment. Returns `null` for
 * blank or invalid input.
 */
fun normalizeAiWorkerUrl(rawUrl: String?): String? {
    val trimmed = rawUrl?.trim().orEmpty()
    return trimmed
        .takeIf { url -> url.length in 1..MAX_URL_LENGTH }
        ?.let(::parseWorkerUri)
        ?.let(::normalizeWorkerUri)
}

private fun parseWorkerUri(trimmed: String): URI? {
    val candidate = if (trimmed.contains(SCHEME_SEPARATOR)) trimmed else "$HTTPS_SCHEME$SCHEME_SEPARATOR$trimmed"
    return runCatching { URI(candidate) }.getOrNull()
}

private fun normalizeWorkerUri(uri: URI): String? {
    if (!isAllowedWorkerUri(uri)) return null
    val host = uri.host?.lowercase(Locale.ROOT).orEmpty()
    val port = uri.port
    val portSuffix = if (port != -1 && port != HTTPS_DEFAULT_PORT) ":$port" else ""
    return "$HTTPS_SCHEME$SCHEME_SEPARATOR$host$portSuffix"
}

private fun isAllowedWorkerUri(uri: URI): Boolean = hasAllowedScheme(uri) &&
    hasNoCredentialsOrExtras(uri) &&
    hasAllowedPath(uri) &&
    hasValidPort(uri) &&
    isValidWorkerHost(uri.host?.lowercase(Locale.ROOT).orEmpty())

private fun hasAllowedScheme(uri: URI): Boolean = uri.scheme.equals(HTTPS_SCHEME, ignoreCase = true)

private fun hasNoCredentialsOrExtras(uri: URI): Boolean =
    uri.rawUserInfo == null && uri.rawQuery == null && uri.rawFragment == null

private fun hasAllowedPath(uri: URI): Boolean {
    val path = uri.path.orEmpty()
    return path.isEmpty() || path == "/"
}

private fun hasValidPort(uri: URI): Boolean = uri.port == -1 || uri.port in MIN_PORT..MAX_PORT

private fun isValidWorkerHost(host: String): Boolean {
    val labels = host.split('.')
    if (labels.size < MIN_HOST_LABELS) return false
    return labels.all { label ->
        label.isNotEmpty() &&
            label.length <= MAX_HOST_LABEL_LENGTH &&
            label.first() != '-' &&
            label.last() != '-' &&
            label.all { char -> char in 'a'..'z' || char in '0'..'9' || char == '-' }
    }
}
