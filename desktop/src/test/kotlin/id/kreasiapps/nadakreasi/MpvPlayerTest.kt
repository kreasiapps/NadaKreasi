package id.kreasiapps.nadakreasi

import id.kreasiapps.nadakreasi.player.MpvPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MpvPlayerTest {
    @Test
    fun ipcLoadPauseSeekAndVolume() = runBlocking {
        val script = File.createTempFile("fake-mpv", ".py")
        script.writeText(
            """
            #!/usr/bin/env python3
            import json, socket, sys
            path = [a.split('=', 1)[1] for a in sys.argv if a.startswith('--input-ipc-server=')][0]
            server = socket.socket(socket.AF_UNIX, socket.SOCK_STREAM)
            server.bind(path)
            server.listen(1)
            conn, _ = server.accept()
            out = conn.makefile('w', buffering=1)
            inp = conn.makefile('r', buffering=1)
            def send(obj):
                out.write(json.dumps(obj) + '\n')
                out.flush()
            for line in inp:
                cmd = json.loads(line).get('command', [])
                if not cmd:
                    continue
                if cmd[0] == 'loadfile':
                    send({'event': 'file-loaded'})
                    send({'event': 'property-change', 'name': 'duration', 'data': 180.0})
                    send({'event': 'property-change', 'name': 'time-pos', 'data': 1.0})
                    send({'event': 'property-change', 'name': 'pause', 'data': False})
                elif cmd[0] == 'set_property' and cmd[1] == 'pause':
                    send({'event': 'property-change', 'name': 'pause', 'data': cmd[2]})
                elif cmd[0] == 'set_property' and cmd[1] == 'volume':
                    send({'event': 'property-change', 'name': 'volume', 'data': cmd[2]})
                elif cmd[0] == 'seek':
                    send({'event': 'property-change', 'name': 'time-pos', 'data': cmd[1]})
                elif cmd[0] == 'quit':
                    break
            """.trimIndent()
        )
        script.setExecutable(true)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        val player = MpvPlayer(scope, script.absolutePath)
        try {
            player.load("https://example.invalid/song.webm", "NadaKreasi Test")
            delay(250)
            assertTrue(player.state.value.playing, "state=${player.state.value}")
            assertEquals(180_000, player.state.value.durationMs)

            player.pause()
            delay(150)
            assertFalse(player.state.value.playing)

            player.seekTo(42_000)
            delay(150)
            assertEquals(42_000, player.state.value.positionMs)

            player.setVolume(0.35f)
            delay(150)
            assertEquals(0.35f, player.state.value.volume, 0.001f)
        } finally {
            player.close()
            scope.cancel()
            script.delete()
        }
    }
}
