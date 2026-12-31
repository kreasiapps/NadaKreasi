package id.kreasiapps.nadakreasi

import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.auvalys.engine.YouTubeMusic
import com.auvalys.engine.model.SearchFilter
import com.auvalys.engine.net.InnerTube
import id.kreasiapps.nadakreasi.linux.MprisService
import id.kreasiapps.nadakreasi.linux.SingleInstance
import id.kreasiapps.nadakreasi.ui.NadaKreasiApp
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import java.util.concurrent.atomic.AtomicBoolean

fun main(args: Array<String>) {
    when {
        args.contains("--version") -> {
            println("NadaKreasi 0.2.1")
            return
        }
        args.firstOrNull() == "--smoke-search" -> {
            val query = args.drop(1).joinToString(" ").ifBlank { "Sheila On 7" }
            runBlocking {
                val http = okhttp3.OkHttpClient.Builder()
                    .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                    .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                    .protocols(listOf(okhttp3.Protocol.HTTP_1_1))
                    .build()
                val youtube = YouTubeMusic(InnerTube(http = http))
                val result = youtube.search(query, SearchFilter.SONGS, withLogin = false)
                val tracks = result.shelves.flatMap { it.items }
                    .filterIsInstance<com.auvalys.engine.model.Track>()
                println("SMOKE_SEARCH query=$query tracks=${tracks.size}")
                tracks.take(5).forEach { track ->
                    println("${track.videoId}\t${track.title}\t${track.artistNames}")
                }
                val first = tracks.firstOrNull() ?: error("Pencarian tidak mengembalikan lagu")
                val stream = youtube.stream(first.videoId)
                println(
                    "SMOKE_STREAM videoId=${first.videoId} formats=${stream.formats.size} " +
                        "bestBitrate=${stream.formats.maxOfOrNull { it.bitrate } ?: 0} client=${stream.clientName}"
                )
            }
            return
        }
    }

    val raiseRequested = AtomicBoolean(false)
    val singleInstance = SingleInstance { raiseRequested.set(true) }
    if (!singleInstance.acquire()) return

    application {
        val controller = remember { AppController() }
        val windowState = rememberWindowState(width = 1280.dp, height = 820.dp)
        var awtWindow by remember { mutableStateOf<java.awt.Window?>(null) }
        LaunchedEffect(Unit) {
            while (true) {
                if (raiseRequested.getAndSet(false)) {
                    windowState.isMinimized = false
                    awtWindow?.toFront()
                    awtWindow?.requestFocus()
                }
                delay(250)
            }
        }
        val mpris = remember(controller) {
            MprisService(controller, onQuit = ::exitApplication).also { service ->
                controller.onPlaybackChanged = { service.publish() }
                service.start()
            }
        }
        DisposableEffect(controller, mpris) {
            onDispose {
                mpris.close()
                controller.close()
                singleInstance.close()
            }
        }
        Window(
            onCloseRequest = ::exitApplication,
            title = "NadaKreasi",
            icon = painterResource("nadakreasi.png"),
            state = windowState,
        ) {
            awtWindow = window
            NadaKreasiApp(controller)
        }
    }
}
