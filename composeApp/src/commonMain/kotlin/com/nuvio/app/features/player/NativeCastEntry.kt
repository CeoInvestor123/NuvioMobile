package com.nuvio.app.features.player

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

internal data class NativeCastRequest(val url: String, val title: String, val positionMs: Long, val mimeType: String)

internal class NativeCastBinding(val request: () -> NativeCastRequest?, val onLoaded: (String) -> Unit)
internal val LocalNativeCast = staticCompositionLocalOf<NativeCastBinding?> { null }

// First beta deliberately supports only direct, receiver-readable HTTP(S) media.
// It does not forward authorization headers, DRM keys, torrent or device-local URLs.
internal fun nativeCastMime(url: String, hasHeaders: Boolean, hasSeparateAudio: Boolean, protectedSource: Boolean): String? {
    if (hasHeaders || hasSeparateAudio || protectedSource) return null
    val match = Regex("^https?://([^/?#]+)(/[^?#]*)?$", RegexOption.IGNORE_CASE).matchEntire(url) ?: return null
    val authority = match.groupValues[1].lowercase()
    if (authority.contains('@') || authority.startsWith("localhost") || authority.startsWith("127.") ||
        authority.startsWith("[::1]") || authority.startsWith("0.0.0.0")) return null
    return when (match.groupValues[2].substringAfterLast('.').lowercase()) {
        "mp4", "m4v" -> "video/mp4"
        "webm" -> "video/webm"
        "m3u8" -> "application/x-mpegURL"
        "mpd" -> "application/dash+xml"
        else -> null
    }
}

@Composable
internal expect fun NativeCastEntry()
