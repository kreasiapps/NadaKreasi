package id.kreasiapps.nadakreasi

import id.kreasiapps.nadakreasi.data.LocalStore
import id.kreasiapps.nadakreasi.linux.MprisService
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.freedesktop.dbus.connections.impl.DBusConnectionBuilder
import org.freedesktop.dbus.interfaces.Properties
import org.junit.Assume.assumeTrue
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

class MprisServiceTest {
    @Test
    fun publishesIdentityAndPlaybackStatus() = runBlocking {
        assumeTrue(!System.getenv("DBUS_SESSION_BUS_ADDRESS").isNullOrBlank())
        val db = File.createTempFile("nadakreasi-mpris", ".db")
        val controller = AppController(LocalStore(db))
        val service = MprisService(controller) {}
        try {
            service.start()
            delay(1_500)
            DBusConnectionBuilder.forSessionBus().withShared(false).build().use { bus ->
                val properties = bus.getRemoteObject(
                    "org.mpris.MediaPlayer2.nadakreasi",
                    "/org/mpris/MediaPlayer2",
                    Properties::class.java,
                )
                val identity = properties.Get<String>(
                    "org.mpris.MediaPlayer2",
                    "Identity",
                )
                val status = properties.Get<String>(
                    "org.mpris.MediaPlayer2.Player",
                    "PlaybackStatus",
                )
                assertEquals("NadaKreasi", identity)
                assertEquals("Stopped", status)
            }
        } finally {
            service.close()
            controller.close()
            db.delete()
        }
    }
}
