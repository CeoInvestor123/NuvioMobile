package com.nuvio.app.features.player

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.mediarouter.app.MediaRouteButton
import com.google.android.gms.cast.CastMediaControlIntent
import com.google.android.gms.cast.MediaInfo
import com.google.android.gms.cast.MediaLoadRequestData
import com.google.android.gms.cast.MediaMetadata
import com.google.android.gms.cast.framework.CastButtonFactory
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastOptions
import com.google.android.gms.cast.framework.OptionsProvider
import com.google.android.gms.cast.framework.SessionProvider
import com.google.android.gms.cast.framework.media.RemoteMediaClient
import kotlinx.coroutines.delay

class NativeCastOptionsProvider : OptionsProvider {
    override fun getCastOptions(context: Context): CastOptions =
        CastOptions.Builder()
            .setReceiverApplicationId(CastMediaControlIntent.DEFAULT_MEDIA_RECEIVER_APPLICATION_ID)
            .build()

    override fun getAdditionalSessionProviders(context: Context): List<SessionProvider>? = null
}

@Composable
internal actual fun NativeCastEntry() {
    val binding = LocalNativeCast.current ?: return
    val latestBinding by rememberUpdatedState(binding)
    val context = LocalContext.current
    if (context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)) return
    var open by remember { mutableStateOf(false) }
    TextButton(onClick = { open = true }) { Text("Cast") }
    if (!open) return

    val cast = remember(context) { runCatching { CastContext.getSharedInstance(context) }.getOrNull() }
    var client by remember { mutableStateOf<RemoteMediaClient?>(null) }
    var status by remember { mutableStateOf("Select a Google Cast device, then send this video.") }
    var loading by remember { mutableStateOf(false) }
    LaunchedEffect(cast) {
        while (true) {
            val session = cast?.sessionManager?.currentCastSession
            client = if (session?.isConnected == true) session.remoteMediaClient else null
            delay(500)
        }
    }

    AlertDialog(
        onDismissRequest = { if (!loading) open = false },
        title = { Text("Cast beta — Google Cast") },
        text = {
            Column {
                Text(if (cast == null) "Google Cast is unavailable on this device." else status)
                if (cast != null) {
                    AndroidView(
                        modifier = Modifier.size(52.dp),
                        factory = { ctx ->
                            MediaRouteButton(ctx).also { CastButtonFactory.setUpMediaRouteButton(ctx, it) }
                        },
                    )
                    if (client != null) {
                        Row {
                            TextButton(onClick = { client?.play() }) { Text("Play TV") }
                            TextButton(onClick = { client?.pause() }) { Text("Pause TV") }
                        }
                        TextButton(onClick = {
                            cast.sessionManager.endCurrentSession(true)
                            status = "Disconnected."
                        }) { Text("Disconnect") }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = client != null && !loading,
                onClick = {
                    val target = client ?: return@TextButton
                    val request = latestBinding.request()
                    if (request == null) {
                        status = "This source cannot be cast directly in this beta. Try a direct MP4, WebM, HLS or DASH video without private headers."
                        return@TextButton
                    }
                    val metadata = MediaMetadata(MediaMetadata.MEDIA_TYPE_MOVIE).apply {
                        putString(MediaMetadata.KEY_TITLE, request.title)
                    }
                    val media = MediaInfo.Builder(request.url)
                        .setContentType(request.mimeType)
                        .setStreamType(MediaInfo.STREAM_TYPE_BUFFERED)
                        .setMetadata(metadata)
                        .build()
                    loading = true
                    runCatching {
                        target.load(
                            MediaLoadRequestData.Builder()
                                .setMediaInfo(media)
                                .setCurrentTime(request.positionMs.coerceAtLeast(0L))
                                .setAutoplay(true)
                                .build()
                        ).setResultCallback { result ->
                            loading = false
                            if (result.status.isSuccess) {
                                latestBinding.onLoaded(request.url)
                                status = "Receiver accepted the video. Control playback here."
                            } else {
                                status = "Receiver rejected the video. Local playback was not paused."
                            }
                        }
                    }.onFailure {
                        loading = false
                        status = "Could not send video. Local playback was not paused."
                    }
                },
            ) { Text(if (loading) "Sending…" else "Send video") }
        },
        dismissButton = { TextButton(onClick = { open = false }, enabled = !loading) { Text("Close") } },
    )
}
