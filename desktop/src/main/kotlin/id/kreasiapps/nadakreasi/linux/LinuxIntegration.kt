package id.kreasiapps.nadakreasi.linux

import id.kreasiapps.nadakreasi.data.AppPaths
import java.io.File
import java.net.StandardProtocolFamily
import java.net.UnixDomainSocketAddress
import java.nio.ByteBuffer
import java.nio.channels.ServerSocketChannel
import java.nio.channels.SocketChannel
import kotlin.concurrent.thread

object LinuxAutostart {
    private val file: File
        get() {
            val configHome = System.getenv("XDG_CONFIG_HOME")?.takeIf { it.isNotBlank() }
                ?: File(System.getProperty("user.home"), ".config").absolutePath
            return File(configHome, "autostart/nadakreasi.desktop")
        }

    fun isEnabled(): Boolean = file.isFile

    fun setEnabled(enabled: Boolean) {
        if (!enabled) {
            file.delete()
            return
        }
        file.parentFile?.mkdirs()
        file.writeText(
            """
            [Desktop Entry]
            Type=Application
            Name=NadaKreasi
            Comment=Pemutar musik Linux dari Kreasi Apps
            Exec=sh -c "command -v nadakreasi >/dev/null 2>&1 && exec nadakreasi || exec /opt/nadakreasi/bin/nadakreasi"
            Icon=nadakreasi
            Terminal=false
            Categories=AudioVideo;Audio;Player;
            X-GNOME-Autostart-enabled=true
            """.trimIndent() + "\n"
        )
    }
}

class SingleInstance(
    private val onRaise: () -> Unit,
) : AutoCloseable {
    private val socketFile = File(AppPaths.runtimeDir, "instance.sock")
    private var server: ServerSocketChannel? = null
    @Volatile private var closed = false

    fun acquire(): Boolean {
        return try {
            socketFile.delete()
            val channel = ServerSocketChannel.open(StandardProtocolFamily.UNIX)
            channel.bind(UnixDomainSocketAddress.of(socketFile.toPath()))
            server = channel
            thread(name = "NadaKreasi-single-instance", isDaemon = true) {
                while (!closed) {
                    val client = runCatching { channel.accept() }.getOrNull() ?: break
                    runCatching {
                        val buffer = ByteBuffer.allocate(32)
                        client.read(buffer)
                        onRaise()
                    }
                    runCatching { client.close() }
                }
            }
            true
        } catch (_: Exception) {
            runCatching {
                SocketChannel.open(StandardProtocolFamily.UNIX).use { client ->
                    client.connect(UnixDomainSocketAddress.of(socketFile.toPath()))
                    client.write(ByteBuffer.wrap("raise\n".toByteArray()))
                }
            }
            false
        }
    }

    override fun close() {
        closed = true
        runCatching { server?.close() }
        socketFile.delete()
    }
}
