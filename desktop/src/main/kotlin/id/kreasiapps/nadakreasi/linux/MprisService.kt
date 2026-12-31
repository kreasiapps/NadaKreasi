package id.kreasiapps.nadakreasi.linux

import com.auvalys.engine.model.pick
import com.auvalys.engine.model.sized
import id.kreasiapps.nadakreasi.AppController
import id.kreasiapps.nadakreasi.RepeatMode
import org.freedesktop.dbus.DBusPath
import org.freedesktop.dbus.TypeRef
import org.freedesktop.dbus.annotations.DBusInterfaceName
import org.freedesktop.dbus.annotations.DBusProperty
import org.freedesktop.dbus.annotations.DBusProperty.Access
import org.freedesktop.dbus.connections.impl.DBusConnection
import org.freedesktop.dbus.connections.impl.DBusConnectionBuilder
import org.freedesktop.dbus.exceptions.DBusExecutionException
import org.freedesktop.dbus.interfaces.DBusInterface
import org.freedesktop.dbus.interfaces.Properties
import org.freedesktop.dbus.types.Variant
import java.util.concurrent.Executors

private const val ROOT_INTERFACE = "org.mpris.MediaPlayer2"
private const val PLAYER_INTERFACE = "org.mpris.MediaPlayer2.Player"
private const val OBJECT_PATH = "/org/mpris/MediaPlayer2"
private const val BUS_NAME = "org.mpris.MediaPlayer2.nadakreasi"

interface MetadataType : TypeRef<Map<String, Variant<*>>>
interface StringListType : TypeRef<List<String>>

@DBusInterfaceName(ROOT_INTERFACE)
@DBusProperty(name = "CanQuit", type = Boolean::class, access = Access.READ)
@DBusProperty(name = "CanRaise", type = Boolean::class, access = Access.READ)
@DBusProperty(name = "HasTrackList", type = Boolean::class, access = Access.READ)
@DBusProperty(name = "Identity", type = String::class, access = Access.READ)
@DBusProperty(name = "DesktopEntry", type = String::class, access = Access.READ)
@DBusProperty(name = "SupportedUriSchemes", type = StringListType::class, access = Access.READ)
@DBusProperty(name = "SupportedMimeTypes", type = StringListType::class, access = Access.READ)
interface MprisRoot : DBusInterface {
    fun Raise()
    fun Quit()
}

@DBusInterfaceName(PLAYER_INTERFACE)
@DBusProperty(name = "Metadata", type = MetadataType::class, access = Access.READ)
@DBusProperty(name = "PlaybackStatus", type = String::class, access = Access.READ)
@DBusProperty(name = "LoopStatus", type = String::class, access = Access.READ_WRITE)
@DBusProperty(name = "Rate", type = Double::class, access = Access.READ_WRITE)
@DBusProperty(name = "Shuffle", type = Boolean::class, access = Access.READ_WRITE)
@DBusProperty(name = "Volume", type = Double::class, access = Access.READ_WRITE)
@DBusProperty(name = "Position", type = Long::class, access = Access.READ)
@DBusProperty(name = "MinimumRate", type = Double::class, access = Access.READ)
@DBusProperty(name = "MaximumRate", type = Double::class, access = Access.READ)
@DBusProperty(name = "CanGoNext", type = Boolean::class, access = Access.READ)
@DBusProperty(name = "CanGoPrevious", type = Boolean::class, access = Access.READ)
@DBusProperty(name = "CanPlay", type = Boolean::class, access = Access.READ)
@DBusProperty(name = "CanPause", type = Boolean::class, access = Access.READ)
@DBusProperty(name = "CanSeek", type = Boolean::class, access = Access.READ)
@DBusProperty(name = "CanControl", type = Boolean::class, access = Access.READ)
interface MprisPlayer : DBusInterface {
    fun Previous()
    fun Next()
    fun Stop()
    fun Play()
    fun Pause()
    fun PlayPause()
    fun Seek(offsetUs: Long)
    fun SetPosition(trackId: DBusPath, positionUs: Long)
    fun OpenUri(uri: String)
}

class MprisService(
    private val controller: AppController,
    private val onQuit: () -> Unit,
) : AutoCloseable {
    private val lock = Any()
    private val worker = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "NadaKreasi-MPRIS").apply { isDaemon = true }
    }
    private var connection: DBusConnection? = null
    private var started = false
    private var lastPublished: Map<String, Any?> = emptyMap()

    fun start() {
        synchronized(lock) {
            if (started) return
            started = true
        }
        worker.execute {
            runCatching {
                val bus = DBusConnectionBuilder.forSessionBus().withShared(false).build()
                bus.requestBusName(BUS_NAME)
                bus.exportObject(OBJECT_PATH, ExportedPlayer())
                synchronized(lock) { connection = bus }
                publish(force = true)
            }.onFailure {
                synchronized(lock) {
                    runCatching { connection?.close() }
                    connection = null
                    started = false
                }
                System.err.println("NadaKreasi MPRIS tidak tersedia: ${it.message}")
            }
        }
    }

    fun publish(force: Boolean = false) {
        val bus: DBusConnection
        val changed = linkedMapOf<String, Variant<*>>()
        synchronized(lock) {
            bus = connection ?: return
            val current = linkedMapOf<String, Any?>(
                "Metadata" to metadata(),
                "PlaybackStatus" to playbackStatus(),
                "LoopStatus" to loopStatus(),
                "Rate" to 1.0,
                "Shuffle" to controller.state.value.shuffle,
                "Volume" to controller.playerState.value.volume.toDouble().coerceIn(0.0, 1.0),
                "CanGoNext" to (controller.state.value.currentTrack != null),
                "CanGoPrevious" to (controller.state.value.currentTrack != null),
                "CanPlay" to (controller.state.value.currentTrack != null),
                "CanPause" to (controller.state.value.currentTrack != null),
                "CanSeek" to (durationMs() > 0),
                "CanControl" to true,
            )
            current.forEach { (name, value) ->
                if (force || lastPublished[name] != value) {
                    changed[name] = when (name) {
                        "Metadata" -> Variant(value, "a{sv}")
                        else -> Variant(value)
                    }
                }
            }
            lastPublished = current
        }
        if (changed.isEmpty()) return
        runCatching {
            bus.sendMessage(
                Properties.PropertiesChanged(
                    OBJECT_PATH,
                    PLAYER_INTERFACE,
                    changed,
                    emptyList(),
                )
            )
        }
    }

    private fun property(interfaceName: String, propertyName: String): Variant<*> =
        allProperties(interfaceName)[propertyName]
            ?: throw DBusExecutionException("Unknown property $interfaceName.$propertyName")

    private fun allProperties(interfaceName: String): Map<String, Variant<*>> = when (interfaceName) {
        ROOT_INTERFACE -> linkedMapOf(
            "CanQuit" to Variant(true),
            "CanRaise" to Variant(false),
            "HasTrackList" to Variant(false),
            "Identity" to Variant("NadaKreasi"),
            "DesktopEntry" to Variant("nadakreasi"),
            "SupportedUriSchemes" to Variant(listOf("http", "https"), "as"),
            "SupportedMimeTypes" to Variant(
                listOf("audio/mpeg", "audio/mp4", "audio/aac", "audio/ogg", "audio/webm"),
                "as",
            ),
        )
        PLAYER_INTERFACE -> linkedMapOf(
            "Metadata" to Variant(metadata(), "a{sv}"),
            "PlaybackStatus" to Variant(playbackStatus()),
            "LoopStatus" to Variant(loopStatus()),
            "Rate" to Variant(1.0),
            "Shuffle" to Variant(controller.state.value.shuffle),
            "Volume" to Variant(controller.playerState.value.volume.toDouble().coerceIn(0.0, 1.0)),
            "Position" to Variant(controller.playerState.value.positionMs.coerceAtLeast(0) * 1_000L),
            "MinimumRate" to Variant(1.0),
            "MaximumRate" to Variant(1.0),
            "CanGoNext" to Variant(controller.state.value.currentTrack != null),
            "CanGoPrevious" to Variant(controller.state.value.currentTrack != null),
            "CanPlay" to Variant(controller.state.value.currentTrack != null),
            "CanPause" to Variant(controller.state.value.currentTrack != null),
            "CanSeek" to Variant(durationMs() > 0),
            "CanControl" to Variant(true),
        )
        else -> throw DBusExecutionException("Unknown interface $interfaceName")
    }

    private fun setProperty(interfaceName: String, propertyName: String, value: Any?) {
        if (interfaceName != PLAYER_INTERFACE) {
            throw DBusExecutionException("Unknown property $interfaceName.$propertyName")
        }
        val unwrapped = (value as? Variant<*>)?.value ?: value
        when (propertyName) {
            "Shuffle" -> (unwrapped as? Boolean)?.let(controller::setShuffle)
                ?: throw DBusExecutionException("Shuffle expects a boolean")
            "LoopStatus" -> when (unwrapped) {
                "None" -> controller.setRepeatMode(RepeatMode.OFF)
                "Playlist" -> controller.setRepeatMode(RepeatMode.ALL)
                "Track" -> controller.setRepeatMode(RepeatMode.ONE)
                else -> throw DBusExecutionException("LoopStatus expects None, Playlist, or Track")
            }
            "Rate" -> Unit
            "Volume" -> (unwrapped as? Number)?.toDouble()?.let {
                controller.setVolume(it.toFloat().coerceIn(0f, 1f))
            } ?: throw DBusExecutionException("Volume expects a number")
            else -> throw DBusExecutionException("Unknown property $interfaceName.$propertyName")
        }
        publish()
    }

    private fun metadata(): Map<String, Variant<*>> {
        val track = controller.state.value.currentTrack ?: return emptyMap()
        return LinkedHashMap<String, Variant<*>>().apply {
            put("mpris:trackid", Variant(DBusPath("$OBJECT_PATH/track/${track.videoId.hashCode().toUInt().toString(16)}")))
            put("xesam:title", Variant(track.title))
            if (track.artists.isNotEmpty()) {
                put("xesam:artist", Variant(track.artists.map { it.name }, "as"))
            }
            track.album?.title?.takeIf { it.isNotBlank() }?.let {
                put("xesam:album", Variant(it))
            }
            durationMs().takeIf { it > 0 }?.let {
                put("mpris:length", Variant(it * 1_000L))
            }
            track.thumbnails.pick(320)?.sized(640)?.let {
                put("mpris:artUrl", Variant(it))
            }
            put("xesam:url", Variant("https://music.youtube.com/watch?v=${track.videoId}"))
        }
    }

    private fun playbackStatus(): String = when {
        controller.playerState.value.playing -> "Playing"
        controller.state.value.currentTrack != null -> "Paused"
        else -> "Stopped"
    }

    private fun loopStatus(): String = when (controller.state.value.repeatMode) {
        RepeatMode.OFF -> "None"
        RepeatMode.ALL -> "Playlist"
        RepeatMode.ONE -> "Track"
    }

    private fun durationMs(): Long =
        controller.playerState.value.durationMs.takeIf { it > 0 }
            ?: controller.state.value.currentTrack?.durationSec?.times(1000L)
            ?: 0L

    override fun close() {
        val bus = synchronized(lock) {
            started = false
            val current = connection
            connection = null
            current
        }
        runCatching { bus?.close() }
        worker.shutdownNow()
    }

    private inner class ExportedPlayer : MprisRoot, MprisPlayer, Properties {
        override fun getObjectPath(): String = OBJECT_PATH
        override fun Raise() = Unit
        override fun Quit() = onQuit()
        override fun Previous() = controller.previous()
        override fun Next() = controller.next()
        override fun Stop() = controller.pause()
        override fun Play() = controller.play()
        override fun Pause() = controller.pause()
        override fun PlayPause() = controller.togglePlay()
        override fun Seek(offsetUs: Long) {
            val target = controller.playerState.value.positionMs + offsetUs / 1_000L
            controller.seekTo(target.coerceAtLeast(0))
        }
        override fun SetPosition(trackId: DBusPath, positionUs: Long) {
            controller.seekTo((positionUs / 1_000L).coerceAtLeast(0))
        }
        override fun OpenUri(uri: String) = Unit

        @Suppress("UNCHECKED_CAST")
        override fun <A> Get(interfaceName: String, propertyName: String): A =
            property(interfaceName, propertyName) as A

        override fun <A> Set(interfaceName: String, propertyName: String, value: A) {
            setProperty(interfaceName, propertyName, value)
        }

        override fun GetAll(interfaceName: String): Map<String, Variant<*>> =
            allProperties(interfaceName)
    }
}
