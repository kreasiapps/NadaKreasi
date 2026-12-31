package id.kreasiapps.nadakreasi.linux

import com.auvalys.engine.model.Track
import java.io.File

object LinuxNotifier {
    fun nowPlaying(track: Track) {
        val executable = listOf("/usr/bin/notify-send", "/usr/local/bin/notify-send")
            .firstOrNull { File(it).canExecute() }
            ?: return
        runCatching {
            ProcessBuilder(
                executable,
                "--app-name=NadaKreasi",
                "--icon=nadakreasi",
                "--urgency=low",
                "--expire-time=4500",
                track.title,
                track.artistNames.ifBlank { "NadaKreasi" },
            ).redirectErrorStream(true).start()
        }
    }
}
