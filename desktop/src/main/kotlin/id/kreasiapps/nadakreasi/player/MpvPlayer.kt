package id.kreasiapps.nadakreasi.player

import id.kreasiapps.nadakreasi.data.AppPaths
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.StandardProtocolFamily
import java.net.UnixDomainSocketAddress
import java.nio.channels.Channels
import java.nio.channels.SocketChannel
import java.util.concurrent.atomic.AtomicLong

data class PlayerState(
    val playing: Boolean = false,
    val loading: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val volume: Float = 0.8f,
    val error: String? = null,
)

interface PlayerEngine : AutoCloseable {
    val state: StateFlow<PlayerState>
    var onEnded: (() -> Unit)?
    var onLoaded: (() -> Unit)?
    var onPlaybackError: (() -> Boolean)?
    suspend fun load(url: String, userAgent: String, startPositionMs: Long = 0)
    suspend fun play()
    suspend fun pause()
    suspend fun seekTo(positionMs: Long)
    suspend fun setVolume(volume: Float)
    suspend fun setEqualizer(filter: String)
    suspend fun stop()
}

class MpvPlayer(
    private val scope: CoroutineScope,
    private val executable: String = findMpv() ?: "mpv",
) : PlayerEngine {
    private val _state = MutableStateFlow(PlayerState())
    override val state: StateFlow<PlayerState> = _state.asStateFlow()
    override var onEnded: (() -> Unit)? = null
    override var onLoaded: (() -> Unit)? = null
    override var onPlaybackError: (() -> Boolean)? = null

    private val json = Json { ignoreUnknownKeys = true }
    private val requestIds = AtomicLong(1)
    private val socketFile = File(AppPaths.runtimeDir, "mpv-${ProcessHandle.current().pid()}.sock")
    private var process: Process? = null
    private var channel: SocketChannel? = null
    private var reader: BufferedReader? = null
    private var writer: BufferedWriter? = null
    private var readerJob: Job? = null
    private val writeLock = Any()
    private var equalizerFilter: String = ""

    suspend fun start() {
        if (process?.isAlive == true && channel?.isOpen == true) return
        withContext(Dispatchers.IO) {
            socketFile.delete()
            val command = listOf(
                executable,
                "--idle=yes",
                "--no-video",
                "--force-window=no",
                "--terminal=no",
                "--ytdl=no",
                "--cache=yes",
                "--demuxer-max-bytes=64MiB",
                "--demuxer-max-back-bytes=16MiB",
                "--audio-display=no",
                "--input-ipc-server=${socketFile.absolutePath}",
                "--msg-level=all=warn",
            )
            process = try {
                ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .start()
            } catch (e: Exception) {
                _state.update { it.copy(error = "mpv tidak ditemukan. Pasang paket mpv lalu buka lagi NadaKreasi.") }
                throw IllegalStateException("mpv tidak ditemukan", e)
            }

            val deadline = System.currentTimeMillis() + 8_000
            var lastError: Exception? = null
            while (System.currentTimeMillis() < deadline) {
                if (process?.isAlive != true) break
                try {
                    val ch = SocketChannel.open(StandardProtocolFamily.UNIX)
                    ch.connect(UnixDomainSocketAddress.of(socketFile.toPath()))
                    channel = ch
                    reader = BufferedReader(InputStreamReader(Channels.newInputStream(ch), Charsets.UTF_8))
                    writer = BufferedWriter(OutputStreamWriter(Channels.newOutputStream(ch), Charsets.UTF_8))
                    break
                } catch (e: Exception) {
                    lastError = e
                    Thread.sleep(80)
                }
            }
            if (channel == null) {
                val output = runCatching {
                    process?.inputStream?.bufferedReader()?.readText()?.take(1000)
                }.getOrNull()
                throw IllegalStateException(
                    "mpv gagal dimulai${output?.let { ": $it" } ?: ""}",
                    lastError,
                )
            }
            readerJob = scope.launch(Dispatchers.IO) { readEvents() }
            if (equalizerFilter.isNotBlank()) command("set_property", "af", equalizerFilter)
            observe(1, "time-pos")
            observe(2, "duration")
            observe(3, "pause")
            observe(4, "volume")
            observe(5, "core-idle")
        }
    }

    override suspend fun load(url: String, userAgent: String, startPositionMs: Long) {
        start()
        _state.update {
            it.copy(
                loading = true,
                playing = false,
                positionMs = startPositionMs,
                error = null,
            )
        }
        command("set_property", "user-agent", userAgent)
        command("set_property", "af", equalizerFilter)
        command("set_property", "pause", false)
        if (startPositionMs > 0) {
            command(
                "loadfile",
                url,
                "replace",
                -1,
                buildJsonObject {
                    put("start", (startPositionMs / 1000.0).toString())
                },
            )
        } else {
            command("loadfile", url, "replace")
        }
    }

    override suspend fun play() {
        start()
        command("set_property", "pause", false)
    }

    override suspend fun pause() {
        if (process?.isAlive == true) command("set_property", "pause", true)
    }

    override suspend fun seekTo(positionMs: Long) {
        if (process?.isAlive == true) {
            command("seek", positionMs / 1000.0, "absolute+exact")
            _state.update { it.copy(positionMs = positionMs) }
        }
    }

    override suspend fun setVolume(volume: Float) {
        val value = volume.coerceIn(0f, 1.5f)
        _state.update { it.copy(volume = value) }
        if (process?.isAlive == true) command("set_property", "volume", value * 100.0)
    }

    override suspend fun setEqualizer(filter: String) {
        equalizerFilter = filter
        if (process?.isAlive == true) command("set_property", "af", filter)
    }

    override suspend fun stop() {
        if (process?.isAlive == true) command("stop")
        _state.update { it.copy(playing = false, loading = false, positionMs = 0) }
    }

    private fun observe(id: Int, property: String) {
        command("observe_property", id, property)
    }

    private fun command(vararg args: Any?) {
        val w = writer ?: return
        val payload = buildJsonObject {
            put("command", buildJsonArray {
                args.forEach { add(it.toJsonElement()) }
            })
            put("request_id", requestIds.getAndIncrement())
        }
        synchronized(writeLock) {
            w.write(payload.toString())
            w.newLine()
            w.flush()
        }
    }

    private fun Any?.toJsonElement(): JsonElement = when (this) {
        null -> JsonPrimitive(null as String?)
        is JsonElement -> this
        is String -> JsonPrimitive(this)
        is Boolean -> JsonPrimitive(this)
        is Int -> JsonPrimitive(this)
        is Long -> JsonPrimitive(this)
        is Float -> JsonPrimitive(this)
        is Double -> JsonPrimitive(this)
        else -> JsonPrimitive(toString())
    }

    private fun readEvents() {
        val r = reader ?: return
        try {
            while (true) {
                val line = r.readLine() ?: break
                if (line.isBlank()) continue
                val obj = runCatching { json.parseToJsonElement(line).jsonObject }.getOrNull() ?: continue
                handleEvent(obj)
            }
        } catch (_: Exception) {
            // The process is closing or was replaced; state is reset below.
        } finally {
            if (process?.isAlive != true) {
                _state.update { it.copy(playing = false, loading = false) }
            }
        }
    }

    private fun handleEvent(obj: JsonObject) {
        when (obj["event"]?.jsonPrimitive?.contentOrNull) {
            "property-change" -> {
                val name = obj["name"]?.jsonPrimitive?.contentOrNull
                val data = obj["data"]
                when (name) {
                    "time-pos" -> data?.jsonPrimitive?.doubleOrNull?.let { seconds ->
                        _state.update { it.copy(positionMs = (seconds * 1000).toLong()) }
                    }
                    "duration" -> data?.jsonPrimitive?.doubleOrNull?.let { seconds ->
                        _state.update { it.copy(durationMs = (seconds * 1000).toLong()) }
                    }
                    "pause" -> data?.jsonPrimitive?.booleanOrNull?.let { paused ->
                        _state.update { it.copy(playing = !paused, loading = false) }
                    }
                    "volume" -> data?.jsonPrimitive?.doubleOrNull?.let { volume ->
                        _state.update { it.copy(volume = (volume / 100.0).toFloat()) }
                    }
                    "core-idle" -> data?.jsonPrimitive?.booleanOrNull?.let { idle ->
                        if (!idle) _state.update { it.copy(loading = false) }
                    }
                }
            }
            "file-loaded" -> {
                _state.update { it.copy(loading = false, playing = true, error = null) }
                onLoaded?.invoke()
            }
            "end-file" -> {
                val reason = obj["reason"]?.jsonPrimitive?.contentOrNull
                _state.update { it.copy(playing = false, loading = false) }
                if (reason == "eof") onEnded?.invoke()
                if (reason == "error") {
                    val handled = onPlaybackError?.invoke() == true
                    if (!handled) {
                        _state.update { it.copy(error = "mpv gagal memutar stream lagu ini.") }
                    }
                }
            }
            "shutdown" -> _state.update { it.copy(playing = false, loading = false) }
        }
    }

    override fun close() {
        runCatching { command("quit") }
        readerJob?.cancel()
        runCatching { writer?.close() }
        runCatching { reader?.close() }
        runCatching { channel?.close() }
        process?.let { p ->
            if (p.isAlive) {
                p.destroy()
                if (!p.waitFor(700, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                    p.destroyForcibly()
                }
            }
        }
        socketFile.delete()
        process = null
        channel = null
        reader = null
        writer = null
    }

    companion object {
        fun findMpv(): String? =
            listOf("/usr/bin/mpv", "/usr/local/bin/mpv", "/snap/bin/mpv")
                .firstOrNull { File(it).canExecute() }
                ?: System.getenv("PATH")
                    ?.split(':')
                    ?.map { File(it, "mpv") }
                    ?.firstOrNull { it.canExecute() }
                    ?.absolutePath
    }
}
