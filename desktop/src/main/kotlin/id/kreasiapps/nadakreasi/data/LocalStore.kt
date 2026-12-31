package id.kreasiapps.nadakreasi.data

import com.auvalys.engine.model.Track
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.sql.Connection
import java.sql.DriverManager

object AppPaths {
    private fun xdg(env: String, fallback: String): File {
        val base = System.getenv(env)?.takeIf { it.isNotBlank() }
            ?: File(System.getProperty("user.home"), fallback).absolutePath
        return File(base, "nadakreasi").apply { mkdirs() }
    }

    val dataDir: File get() = xdg("XDG_DATA_HOME", ".local/share")
    val configDir: File get() = xdg("XDG_CONFIG_HOME", ".config")
    val cacheDir: File get() = xdg("XDG_CACHE_HOME", ".cache")
    val musicDir: File
        get() {
            val base = System.getenv("XDG_MUSIC_DIR")?.takeIf { it.isNotBlank() }
                ?: File(System.getProperty("user.home"), "Music").absolutePath
            return File(base, "NadaKreasi").apply { mkdirs() }
        }
    val runtimeDir: File
        get() {
            val base = System.getenv("XDG_RUNTIME_DIR")?.takeIf { it.isNotBlank() }
                ?: System.getProperty("java.io.tmpdir")
            return File(base, "nadakreasi").apply { mkdirs() }
        }
}

@Serializable
data class LocalPlaylist(
    val id: Long,
    val name: String,
    val tracks: List<Track> = emptyList(),
)

data class DownloadedTrack(
    val track: Track,
    val path: String,
    val sizeBytes: Long,
    val downloadedAt: Long,
)

@Serializable
data class SavedQueue(
    val tracks: List<Track> = emptyList(),
    val index: Int = -1,
    val positionMs: Long = 0,
    val shuffle: Boolean = false,
    val repeatMode: Int = 0,
    val volume: Float = 0.8f,
)

class LocalStore(
    databaseFile: File = File(AppPaths.dataDir, "nadakreasi.db"),
) : AutoCloseable {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val connection: Connection

    init {
        databaseFile.parentFile?.mkdirs()
        Class.forName("org.sqlite.JDBC")
        connection = DriverManager.getConnection("jdbc:sqlite:${databaseFile.absolutePath}")
        synchronized(connection) {
            connection.autoCommit = true
            connection.createStatement().use { st ->
                st.execute("PRAGMA journal_mode=WAL")
                st.execute("PRAGMA foreign_keys=ON")
                st.execute(
                    """
                    CREATE TABLE IF NOT EXISTS tracks(
                        video_id TEXT PRIMARY KEY,
                        track_json TEXT NOT NULL,
                        updated_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                st.execute(
                    """
                    CREATE TABLE IF NOT EXISTS favorites(
                        video_id TEXT PRIMARY KEY REFERENCES tracks(video_id) ON DELETE CASCADE,
                        added_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                st.execute(
                    """
                    CREATE TABLE IF NOT EXISTS history(
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        video_id TEXT NOT NULL REFERENCES tracks(video_id) ON DELETE CASCADE,
                        played_at INTEGER NOT NULL,
                        position_ms INTEGER NOT NULL DEFAULT 0
                    )
                    """.trimIndent()
                )
                st.execute(
                    """
                    CREATE TABLE IF NOT EXISTS playlists(
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        name TEXT NOT NULL,
                        created_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                st.execute(
                    """
                    CREATE TABLE IF NOT EXISTS playlist_tracks(
                        playlist_id INTEGER NOT NULL REFERENCES playlists(id) ON DELETE CASCADE,
                        video_id TEXT NOT NULL REFERENCES tracks(video_id) ON DELETE CASCADE,
                        position INTEGER NOT NULL,
                        PRIMARY KEY(playlist_id, video_id)
                    )
                    """.trimIndent()
                )
                st.execute("CREATE TABLE IF NOT EXISTS settings(key TEXT PRIMARY KEY, value TEXT NOT NULL)")
                st.execute(
                    """
                    CREATE TABLE IF NOT EXISTS downloads(
                        video_id TEXT PRIMARY KEY REFERENCES tracks(video_id) ON DELETE CASCADE,
                        path TEXT NOT NULL,
                        size_bytes INTEGER NOT NULL,
                        downloaded_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                st.execute(
                    """
                    CREATE TABLE IF NOT EXISTS lyrics(
                        video_id TEXT PRIMARY KEY,
                        source TEXT,
                        doc_text TEXT NOT NULL,
                        updated_at INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }
    }

    fun remember(track: Track) = synchronized(connection) {
        connection.prepareStatement(
            """
            INSERT INTO tracks(video_id, track_json, updated_at) VALUES(?, ?, ?)
            ON CONFLICT(video_id) DO UPDATE SET track_json=excluded.track_json, updated_at=excluded.updated_at
            """.trimIndent()
        ).use { ps ->
            ps.setString(1, track.videoId)
            ps.setString(2, json.encodeToString(track))
            ps.setLong(3, System.currentTimeMillis())
            ps.executeUpdate()
        }
    }

    fun rememberAll(tracks: Iterable<Track>) = tracks.forEach(::remember)

    fun isFavorite(videoId: String): Boolean = synchronized(connection) {
        connection.prepareStatement("SELECT 1 FROM favorites WHERE video_id=?").use { ps ->
            ps.setString(1, videoId)
            ps.executeQuery().use { it.next() }
        }
    }

    fun setFavorite(track: Track, favorite: Boolean) {
        remember(track)
        synchronized(connection) {
            if (favorite) {
                connection.prepareStatement(
                    "INSERT OR IGNORE INTO favorites(video_id, added_at) VALUES(?, ?)"
                ).use { ps ->
                    ps.setString(1, track.videoId)
                    ps.setLong(2, System.currentTimeMillis())
                    ps.executeUpdate()
                }
            } else {
                connection.prepareStatement("DELETE FROM favorites WHERE video_id=?").use { ps ->
                    ps.setString(1, track.videoId)
                    ps.executeUpdate()
                }
            }
        }
    }

    fun favorites(): List<Track> = synchronized(connection) {
        val out = mutableListOf<Track>()
        connection.createStatement().use { st ->
            st.executeQuery(
                """
                SELECT t.track_json FROM favorites f
                JOIN tracks t ON t.video_id=f.video_id
                ORDER BY f.added_at DESC
                """.trimIndent()
            ).use { rs ->
                while (rs.next()) out += json.decodeFromString<Track>(rs.getString(1))
            }
        }
        out
    }

    fun addHistory(track: Track, positionMs: Long = 0) {
        remember(track)
        synchronized(connection) {
            connection.prepareStatement(
                "INSERT INTO history(video_id, played_at, position_ms) VALUES(?, ?, ?)"
            ).use { ps ->
                ps.setString(1, track.videoId)
                ps.setLong(2, System.currentTimeMillis())
                ps.setLong(3, positionMs)
                ps.executeUpdate()
            }
            connection.createStatement().use { st ->
                st.executeUpdate(
                    "DELETE FROM history WHERE id NOT IN (SELECT id FROM history ORDER BY played_at DESC LIMIT 500)"
                )
            }
        }
    }

    fun history(limit: Int = 100): List<Track> = synchronized(connection) {
        val out = mutableListOf<Track>()
        val seen = mutableSetOf<String>()
        connection.prepareStatement(
            """
            SELECT t.track_json, h.video_id FROM history h
            JOIN tracks t ON t.video_id=h.video_id
            ORDER BY h.played_at DESC LIMIT ?
            """.trimIndent()
        ).use { ps ->
            ps.setInt(1, limit * 3)
            ps.executeQuery().use { rs ->
                while (rs.next() && out.size < limit) {
                    if (seen.add(rs.getString(2))) {
                        out += json.decodeFromString<Track>(rs.getString(1))
                    }
                }
            }
        }
        out
    }

    fun playlists(): List<LocalPlaylist> = synchronized(connection) {
        val playlists = mutableListOf<Pair<Long, String>>()
        connection.createStatement().use { st ->
            st.executeQuery("SELECT id, name FROM playlists ORDER BY created_at ASC").use { rs ->
                while (rs.next()) playlists += rs.getLong(1) to rs.getString(2)
            }
        }
        playlists.map { (id, name) ->
            val tracks = mutableListOf<Track>()
            connection.prepareStatement(
                """
                SELECT t.track_json FROM playlist_tracks pt
                JOIN tracks t ON t.video_id=pt.video_id
                WHERE pt.playlist_id=? ORDER BY pt.position ASC
                """.trimIndent()
            ).use { ps ->
                ps.setLong(1, id)
                ps.executeQuery().use { rs ->
                    while (rs.next()) tracks += json.decodeFromString<Track>(rs.getString(1))
                }
            }
            LocalPlaylist(id, name, tracks)
        }
    }

    fun createPlaylist(name: String): Long = synchronized(connection) {
        connection.prepareStatement(
            "INSERT INTO playlists(name, created_at) VALUES(?, ?)"
        ).use { ps ->
            ps.setString(1, name.trim().ifBlank { "Playlist baru" })
            ps.setLong(2, System.currentTimeMillis())
            ps.executeUpdate()
            ps.generatedKeys.use { rs -> if (rs.next()) rs.getLong(1) else -1L }
        }
    }

    fun deletePlaylist(id: Long) = synchronized(connection) {
        connection.prepareStatement("DELETE FROM playlists WHERE id=?").use { ps ->
            ps.setLong(1, id)
            ps.executeUpdate()
        }
    }

    fun addToPlaylist(playlistId: Long, track: Track) {
        remember(track)
        synchronized(connection) {
            val next = connection.prepareStatement(
                "SELECT COALESCE(MAX(position), -1) + 1 FROM playlist_tracks WHERE playlist_id=?"
            ).use { ps ->
                ps.setLong(1, playlistId)
                ps.executeQuery().use { rs -> if (rs.next()) rs.getInt(1) else 0 }
            }
            connection.prepareStatement(
                "INSERT OR IGNORE INTO playlist_tracks(playlist_id, video_id, position) VALUES(?, ?, ?)"
            ).use { ps ->
                ps.setLong(1, playlistId)
                ps.setString(2, track.videoId)
                ps.setInt(3, next)
                ps.executeUpdate()
            }
        }
    }

    fun removeFromPlaylist(playlistId: Long, videoId: String) = synchronized(connection) {
        connection.prepareStatement(
            "DELETE FROM playlist_tracks WHERE playlist_id=? AND video_id=?"
        ).use { ps ->
            ps.setLong(1, playlistId)
            ps.setString(2, videoId)
            ps.executeUpdate()
        }
    }

    fun downloads(): List<DownloadedTrack> = synchronized(connection) {
        val out = mutableListOf<DownloadedTrack>()
        connection.createStatement().use { st ->
            st.executeQuery(
                """
                SELECT t.track_json, d.path, d.size_bytes, d.downloaded_at
                FROM downloads d JOIN tracks t ON t.video_id=d.video_id
                ORDER BY d.downloaded_at DESC
                """.trimIndent()
            ).use { rs ->
                while (rs.next()) {
                    out += DownloadedTrack(
                        track = json.decodeFromString<Track>(rs.getString(1)),
                        path = rs.getString(2),
                        sizeBytes = rs.getLong(3),
                        downloadedAt = rs.getLong(4),
                    )
                }
            }
        }
        out
    }

    fun download(videoId: String): DownloadedTrack? = downloads().firstOrNull { it.track.videoId == videoId }

    fun saveDownload(track: Track, file: File) {
        remember(track)
        synchronized(connection) {
            connection.prepareStatement(
                """
                INSERT INTO downloads(video_id, path, size_bytes, downloaded_at) VALUES(?, ?, ?, ?)
                ON CONFLICT(video_id) DO UPDATE SET path=excluded.path, size_bytes=excluded.size_bytes,
                    downloaded_at=excluded.downloaded_at
                """.trimIndent()
            ).use { ps ->
                ps.setString(1, track.videoId)
                ps.setString(2, file.absolutePath)
                ps.setLong(3, file.length())
                ps.setLong(4, System.currentTimeMillis())
                ps.executeUpdate()
            }
        }
    }

    fun deleteDownload(videoId: String) = synchronized(connection) {
        connection.prepareStatement("DELETE FROM downloads WHERE video_id=?").use { ps ->
            ps.setString(1, videoId)
            ps.executeUpdate()
        }
    }

    fun setting(key: String): String? = synchronized(connection) {
        connection.prepareStatement("SELECT value FROM settings WHERE key=?").use { ps ->
            ps.setString(1, key)
            ps.executeQuery().use { rs -> if (rs.next()) rs.getString(1) else null }
        }
    }

    fun putSetting(key: String, value: String) = synchronized(connection) {
        connection.prepareStatement(
            """
            INSERT INTO settings(key, value) VALUES(?, ?)
            ON CONFLICT(key) DO UPDATE SET value=excluded.value
            """.trimIndent()
        ).use { ps ->
            ps.setString(1, key)
            ps.setString(2, value)
            ps.executeUpdate()
        }
    }

    fun saveQueue(queue: SavedQueue) {
        rememberAll(queue.tracks)
        putSetting("saved_queue", json.encodeToString(queue))
    }

    fun loadQueue(): SavedQueue =
        setting("saved_queue")?.let {
            runCatching { json.decodeFromString<SavedQueue>(it) }.getOrNull()
        } ?: SavedQueue()

    fun saveLyrics(videoId: String, source: String?, docText: String) = synchronized(connection) {
        connection.prepareStatement(
            """
            INSERT INTO lyrics(video_id, source, doc_text, updated_at) VALUES(?, ?, ?, ?)
            ON CONFLICT(video_id) DO UPDATE SET
                source=excluded.source,
                doc_text=excluded.doc_text,
                updated_at=excluded.updated_at
            """.trimIndent()
        ).use { ps ->
            ps.setString(1, videoId)
            ps.setString(2, source)
            ps.setString(3, docText)
            ps.setLong(4, System.currentTimeMillis())
            ps.executeUpdate()
        }
    }

    fun loadLyrics(videoId: String): Pair<String?, String>? = synchronized(connection) {
        connection.prepareStatement(
            "SELECT source, doc_text FROM lyrics WHERE video_id=?"
        ).use { ps ->
            ps.setString(1, videoId)
            ps.executeQuery().use { rs ->
                if (rs.next()) rs.getString(1) to rs.getString(2) else null
            }
        }
    }

    override fun close() {
        synchronized(connection) {
            if (!connection.isClosed) connection.close()
        }
    }
}
