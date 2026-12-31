package id.kreasiapps.nadakreasi

import com.auvalys.engine.YouTubeMusic
import com.auvalys.engine.lyrics.FindResult
import com.auvalys.engine.lyrics.FinderSettings
import com.auvalys.engine.lyrics.LrcFormat
import com.auvalys.engine.lyrics.LyricsDoc
import com.auvalys.engine.lyrics.LyricsFinder
import com.auvalys.engine.lyrics.LyricsHttp
import com.auvalys.engine.lyrics.SongQuery
import com.auvalys.engine.lyrics.sources.LyricsSources
import com.auvalys.engine.model.Album
import com.auvalys.engine.model.AlbumPage
import com.auvalys.engine.model.Artist
import com.auvalys.engine.model.ArtistPage
import com.auvalys.engine.model.MusicItem
import com.auvalys.engine.model.Playlist
import com.auvalys.engine.model.PlaylistPage
import com.auvalys.engine.model.SearchFilter
import com.auvalys.engine.model.SearchPage
import com.auvalys.engine.model.Shelf
import com.auvalys.engine.model.Track
import com.auvalys.engine.net.InnerTube
import id.kreasiapps.nadakreasi.data.AppPaths
import id.kreasiapps.nadakreasi.data.DownloadedTrack
import id.kreasiapps.nadakreasi.data.LocalPlaylist
import id.kreasiapps.nadakreasi.filter.AiMusicFilter
import id.kreasiapps.nadakreasi.data.LocalStore
import id.kreasiapps.nadakreasi.data.SavedQueue
import id.kreasiapps.nadakreasi.linux.LinuxAutostart
import id.kreasiapps.nadakreasi.linux.LinuxNotifier
import id.kreasiapps.nadakreasi.player.Equalizer
import id.kreasiapps.nadakreasi.player.MpvPlayer
import id.kreasiapps.nadakreasi.player.PlayerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit
import kotlin.random.Random

enum class Page { HOME, EXPLORE, SEARCH, LIBRARY, DOWNLOADS, EQUALIZER, QUEUE, LYRICS }

enum class RepeatMode { OFF, ALL, ONE }

enum class UiScale(val label: String, val factor: Float) {
    SMALL("Kecil", 0.90f),
    NORMAL("Normal", 1.00f),
    LARGE("Besar", 1.12f),
}

sealed interface Detail {
    data class AlbumDetail(val page: AlbumPage) : Detail
    data class ArtistDetail(val page: ArtistPage) : Detail
    data class PlaylistDetail(val page: PlaylistPage) : Detail
    data class ShelfDetail(val title: String, val shelves: List<Shelf>) : Detail
}

data class AppState(
    val page: Page = Page.HOME,
    val darkTheme: Boolean = true,
    val autostart: Boolean = false,
    val uiScale: UiScale = UiScale.NORMAL,
    val filterAiMusic: Boolean = true,
    val loading: Boolean = false,
    val error: String? = null,
    val homeShelves: List<Shelf> = emptyList(),
    val exploreShelves: List<Shelf> = emptyList(),
    val searchQuery: String = "",
    val searchResult: SearchPage? = null,
    val detail: Detail? = null,
    val queue: List<Track> = emptyList(),
    val queueIndex: Int = -1,
    val shuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val favorites: List<Track> = emptyList(),
    val history: List<Track> = emptyList(),
    val playlists: List<LocalPlaylist> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val downloads: List<DownloadedTrack> = emptyList(),
    val downloadProgress: Map<String, Float> = emptyMap(),
    val equalizerEnabled: Boolean = true,
    val equalizerPreset: String = "Flat",
    val equalizerGains: List<Float> = Equalizer.presets.getValue("Flat"),
    val lyrics: LyricsDoc = LyricsDoc.EMPTY,
    val lyricsSource: String? = null,
    val lyricsLoading: Boolean = false,
    val lyricsError: String? = null,
) {
    val currentTrack: Track? get() = queue.getOrNull(queueIndex)
}

class AppController(
    private val store: LocalStore = LocalStore(),
) : AutoCloseable {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val http = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()
    private val youtube = YouTubeMusic(InnerTube(http = http))
    private val lyricsFinder = LyricsFinder(
        LyricsSources.all(
            LyricsHttp(http, "NadaKreasi (Linux)"),
            youtube,
        ),
        scope,
    )
    val player = MpvPlayer(scope)

    private val _state = MutableStateFlow(
        AppState(
            darkTheme = store.setting("dark_theme")?.toBooleanStrictOrNull() ?: true,
            autostart = LinuxAutostart.isEnabled(),
            uiScale = UiScale.entries.firstOrNull { it.name == store.setting("ui_scale") } ?: UiScale.NORMAL,
            filterAiMusic = store.setting("filter_ai_music")?.toBooleanStrictOrNull() ?: true,
            favorites = store.favorites(),
            history = store.history(),
            playlists = store.playlists(),
            favoriteIds = store.favorites().map { it.videoId }.toSet(),
            downloads = store.downloads().filter { File(it.path).isFile },
            equalizerEnabled = store.setting("equalizer_enabled")?.toBooleanStrictOrNull() ?: true,
            equalizerPreset = store.setting("equalizer_preset") ?: "Flat",
            equalizerGains = Equalizer.decode(store.setting("equalizer_gains")),
        )
    )
    val state: StateFlow<AppState> = _state.asStateFlow()
    val playerState: StateFlow<PlayerState> = player.state

    var onPlaybackChanged: (() -> Unit)? = null

    private var catalogJob: Job? = null
    private var lyricsJob: Job? = null
    private var saveJob: Job? = null
    private var lastHistoryVideoId: String? = null
    private var pendingTrack: Track? = null
    private var pendingCandidates: List<com.auvalys.engine.model.AudioFormat> = emptyList()
    private var pendingCandidateIndex: Int = 0
    private var pendingUserAgent: String = ""
    private var pendingStartPositionMs: Long = 0
    private var pendingRefreshed: Boolean = false
    private var pendingNotified: Boolean = false
    private val attemptedItags = mutableSetOf<Int>()

    init {
        val saved = store.loadQueue()
        if (saved.tracks.isNotEmpty()) {
            _state.update {
                it.copy(
                    queue = saved.tracks,
                    queueIndex = saved.index.coerceIn(0, saved.tracks.lastIndex),
                    shuffle = saved.shuffle,
                    repeatMode = RepeatMode.entries.getOrElse(saved.repeatMode) { RepeatMode.OFF },
                )
            }
            scope.launch { player.setVolume(saved.volume) }
            saved.tracks.getOrNull(saved.index)?.let { loadLyrics(it) }
        }
        player.onEnded = { next(auto = true) }
        player.onLoaded = { onPlaybackLoaded() }
        player.onPlaybackError = { retryPlayback() }
        scope.launch {
            player.setEqualizer(Equalizer.mpvFilter(_state.value.equalizerGains, _state.value.equalizerEnabled))
        }
        scope.launch {
            player.state.collect {
                onPlaybackChanged?.invoke()
                scheduleSave()
            }
        }
        loadHome()
    }

    fun setPage(page: Page) {
        _state.update { it.copy(page = page, detail = null, error = null) }
        when (page) {
            Page.HOME -> if (_state.value.homeShelves.isEmpty()) loadHome()
            Page.EXPLORE -> if (_state.value.exploreShelves.isEmpty()) loadExplore()
            Page.LIBRARY -> refreshLibrary()
            Page.DOWNLOADS -> refreshDownloads()
            else -> Unit
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }

    fun toggleTheme() {
        val dark = !_state.value.darkTheme
        store.putSetting("dark_theme", dark.toString())
        _state.update { it.copy(darkTheme = dark) }
    }

    fun cycleUiScale() {
        val next = UiScale.entries[( _state.value.uiScale.ordinal + 1) % UiScale.entries.size]
        store.putSetting("ui_scale", next.name)
        _state.update { it.copy(uiScale = next) }
    }

    fun toggleAiMusicFilter() {
        val enabled = !_state.value.filterAiMusic
        store.putSetting("filter_ai_music", enabled.toString())
        _state.update { state ->
            state.copy(
                filterAiMusic = enabled,
                homeShelves = if (enabled) AiMusicFilter.filterShelves(state.homeShelves) else state.homeShelves,
                exploreShelves = if (enabled) AiMusicFilter.filterShelves(state.exploreShelves) else state.exploreShelves,
                searchResult = if (enabled) state.searchResult?.let(::filteredSearch) else state.searchResult,
                detail = if (enabled) state.detail?.let(::filteredDetail) else state.detail,
            )
        }
        if (!enabled) {
            loadHome()
            if (_state.value.exploreShelves.isNotEmpty()) loadExplore()
            if (_state.value.searchQuery.isNotBlank()) search(_state.value.searchQuery)
        }
    }

    private fun filteredShelves(shelves: List<Shelf>): List<Shelf> =
        if (_state.value.filterAiMusic) AiMusicFilter.filterShelves(shelves) else shelves

    private fun filteredTracks(tracks: List<Track>): List<Track> =
        if (_state.value.filterAiMusic) AiMusicFilter.filterTracks(tracks) else tracks

    private fun filteredSearch(result: SearchPage): SearchPage =
        if (!_state.value.filterAiMusic) result else result.copy(
            top = result.top?.takeUnless { AiMusicFilter.isAiMusic(it) },
            shelves = AiMusicFilter.filterShelves(result.shelves),
        )

    private fun filteredDetail(detail: Detail): Detail =
        if (!_state.value.filterAiMusic) detail else when (detail) {
            is Detail.AlbumDetail -> detail.copy(
                page = detail.page.copy(
                    tracks = AiMusicFilter.filterTracks(detail.page.tracks),
                    shelves = AiMusicFilter.filterShelves(detail.page.shelves),
                    otherVersions = detail.page.otherVersions.filterNot { AiMusicFilter.isAiMusic(it) },
                ),
            )
            is Detail.ArtistDetail -> detail.copy(
                page = detail.page.copy(shelves = AiMusicFilter.filterShelves(detail.page.shelves)),
            )
            is Detail.PlaylistDetail -> detail.copy(
                page = detail.page.copy(tracks = AiMusicFilter.filterTracks(detail.page.tracks)),
            )
            is Detail.ShelfDetail -> detail.copy(shelves = AiMusicFilter.filterShelves(detail.shelves))
        }

    fun toggleAutostart() {
        val enabled = !_state.value.autostart
        runCatching { LinuxAutostart.setEnabled(enabled) }
            .onSuccess { _state.update { it.copy(autostart = enabled) } }
            .onFailure { showError("Autostart gagal diubah", it) }
    }

    fun refreshDownloads() {
        _state.update { it.copy(downloads = store.downloads().filter { d -> File(d.path).isFile }) }
    }

    fun downloadTrack(track: Track) {
        if (_state.value.downloads.any { it.track.videoId == track.videoId }) return
        if (track.videoId in _state.value.downloadProgress) return
        _state.update { it.copy(downloadProgress = it.downloadProgress + (track.videoId to 0f), error = null) }
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val stream = youtube.stream(track.videoId)
                    val candidates = stream.formats
                        .filter { it.url.isNotBlank() }
                        .sortedWith(
                            compareByDescending<com.auvalys.engine.model.AudioFormat> {
                                if (it.bitrate in 1..320_000) it.bitrate else 0
                            }.thenByDescending { it.isOpus }
                        )
                        .distinctBy { it.itag }
                    if (candidates.isEmpty()) error("Tidak ada format audio untuk diunduh")
                    var lastError: Throwable? = null
                    for (format in candidates) {
                        try {
                            val extension = when {
                                format.mimeType.contains("opus") -> "opus"
                                format.container == "mp4" -> "m4a"
                                format.container == "webm" -> "webm"
                                format.container == "ogg" -> "ogg"
                                else -> format.container.ifBlank { "audio" }
                            }
                            val baseName = safeFileName(
                                listOf(track.artistNames, track.title).filter { it.isNotBlank() }.joinToString(" - ")
                            )
                            val target = uniqueFile(File(AppPaths.musicDir, "$baseName.$extension"))
                            val part = File(target.parentFile, target.name + ".part")
                            downloadUrl(format.url, stream.userAgent, part) { progress ->
                                _state.update {
                                    it.copy(downloadProgress = it.downloadProgress + (track.videoId to progress))
                                }
                            }
                            if (!part.renameTo(target)) {
                                part.copyTo(target, overwrite = true)
                                part.delete()
                            }
                            store.saveDownload(track, target)
                            return@withContext target
                        } catch (e: Throwable) {
                            lastError = e
                        }
                    }
                    throw lastError ?: IllegalStateException("Unduhan gagal")
                }
            }.onSuccess {
                refreshDownloads()
            }.onFailure {
                showError("Unduhan gagal", it)
            }
            _state.update { it.copy(downloadProgress = it.downloadProgress - track.videoId) }
        }
    }

    private fun downloadUrl(url: String, userAgent: String, target: File, onProgress: (Float) -> Unit) {
        target.parentFile?.mkdirs()
        val request = Request.Builder().url(url).header("User-Agent", userAgent).get().build()
        http.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("HTTP ${response.code}")
            val body = response.body ?: error("Respons unduhan kosong")
            val total = body.contentLength()
            var copied = 0L
            body.byteStream().use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        copied += read
                        if (total > 0) onProgress((copied.toFloat() / total).coerceIn(0f, 1f))
                    }
                }
            }
            if (copied <= 0) error("File unduhan kosong")
            onProgress(1f)
        }
    }

    private fun safeFileName(value: String): String =
        value.replace(Regex("""[\\/:*?"<>|]"""), "_")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .take(150)
            .ifBlank { "Lagu NadaKreasi" }

    private fun uniqueFile(file: File): File {
        if (!file.exists()) return file
        val stem = file.nameWithoutExtension
        val extension = file.extension
        var index = 2
        while (true) {
            val candidate = File(file.parentFile, "$stem ($index).$extension")
            if (!candidate.exists()) return candidate
            index++
        }
    }

    fun deleteDownload(download: DownloadedTrack) {
        runCatching { File(download.path).delete() }
        store.deleteDownload(download.track.videoId)
        refreshDownloads()
    }

    fun openDownloadsFolder() {
        runCatching {
            ProcessBuilder("xdg-open", AppPaths.musicDir.absolutePath).start()
        }.onFailure { showError("Folder unduhan gagal dibuka", it) }
    }

    fun setEqualizerEnabled(enabled: Boolean) {
        store.putSetting("equalizer_enabled", enabled.toString())
        _state.update { it.copy(equalizerEnabled = enabled) }
        applyEqualizer()
    }

    fun setEqualizerPreset(name: String) {
        val gains = Equalizer.presets[name] ?: return
        store.putSetting("equalizer_preset", name)
        store.putSetting("equalizer_gains", Equalizer.encode(gains))
        _state.update { it.copy(equalizerPreset = name, equalizerGains = gains, equalizerEnabled = true) }
        store.putSetting("equalizer_enabled", "true")
        applyEqualizer()
    }

    fun setEqualizerGain(index: Int, gain: Float) {
        if (index !in Equalizer.bandsHz.indices) return
        val gains = Equalizer.normalize(_state.value.equalizerGains).toMutableList()
        gains[index] = gain.coerceIn(-12f, 12f)
        store.putSetting("equalizer_preset", "Custom")
        store.putSetting("equalizer_gains", Equalizer.encode(gains))
        _state.update { it.copy(equalizerPreset = "Custom", equalizerGains = gains) }
        applyEqualizer()
    }

    fun resetEqualizer() = setEqualizerPreset("Flat")

    private fun applyEqualizer() {
        val state = _state.value
        scope.launch {
            player.setEqualizer(Equalizer.mpvFilter(state.equalizerGains, state.equalizerEnabled))
        }
    }

    fun loadHome() {
        catalogJob?.cancel()
        catalogJob = scope.launch {
            setLoading(true)
            runCatching { withContext(Dispatchers.IO) { youtube.home() } }
                .onSuccess { page ->
                    _state.update { it.copy(homeShelves = filteredShelves(page.shelves), error = null) }
                }
                .onFailure { showError("Beranda gagal dimuat", it) }
            setLoading(false)
        }
    }

    fun loadExplore() {
        catalogJob?.cancel()
        catalogJob = scope.launch {
            setLoading(true)
            runCatching { withContext(Dispatchers.IO) { youtube.explore() } }
                .onSuccess { shelves ->
                    _state.update { it.copy(exploreShelves = filteredShelves(shelves), error = null) }
                }
                .onFailure { showError("Jelajahi gagal dimuat", it) }
            setLoading(false)
        }
    }

    fun search(query: String) {
        val q = query.trim()
        _state.update { it.copy(searchQuery = q, page = Page.SEARCH, detail = null) }
        if (q.isBlank()) {
            _state.update { it.copy(searchResult = null) }
            return
        }
        catalogJob?.cancel()
        catalogJob = scope.launch {
            setLoading(true)
            runCatching {
                withContext(Dispatchers.IO) {
                    youtube.search(q, SearchFilter.ALL, withLogin = false)
                }
            }.onSuccess { result ->
                _state.update { it.copy(searchResult = filteredSearch(result), error = null) }
            }.onFailure {
                showError("Pencarian gagal", it)
            }
            setLoading(false)
        }
    }

    fun openItem(item: MusicItem) {
        when (item) {
            is Track -> playTracks(listOf(item), 0, radio = true)
            is Album -> openAlbum(item)
            is Artist -> openArtist(item)
            is Playlist -> openPlaylist(item)
        }
    }

    private fun openAlbum(album: Album) {
        catalogJob?.cancel()
        catalogJob = scope.launch {
            setLoading(true)
            runCatching { withContext(Dispatchers.IO) { youtube.album(album.browseId) } }
                .onSuccess { page ->
                    _state.update { it.copy(detail = filteredDetail(Detail.AlbumDetail(page)), error = null) }
                }
                .onFailure { showError("Album gagal dimuat", it) }
            setLoading(false)
        }
    }

    private fun openArtist(artist: Artist) {
        catalogJob?.cancel()
        catalogJob = scope.launch {
            setLoading(true)
            runCatching { withContext(Dispatchers.IO) { youtube.artist(artist.browseId) } }
                .onSuccess { page ->
                    _state.update { it.copy(detail = filteredDetail(Detail.ArtistDetail(page)), error = null) }
                }
                .onFailure { showError("Artis gagal dimuat", it) }
            setLoading(false)
        }
    }

    private fun openPlaylist(playlist: Playlist) {
        catalogJob?.cancel()
        catalogJob = scope.launch {
            setLoading(true)
            runCatching { withContext(Dispatchers.IO) { youtube.playlist(playlist.realPlaylistId) } }
                .onSuccess { page ->
                    _state.update { it.copy(detail = filteredDetail(Detail.PlaylistDetail(page)), error = null) }
                }
                .onFailure { showError("Playlist gagal dimuat", it) }
            setLoading(false)
        }
    }

    fun closeDetail() {
        _state.update { it.copy(detail = null) }
    }

    fun playTracks(inputTracks: List<Track>, index: Int, radio: Boolean = false) {
        if (inputTracks.isEmpty()) return
        val requestedIndex = index.coerceIn(0, inputTracks.lastIndex)
        val tracks = if (_state.value.filterAiMusic && inputTracks.size > 1) {
            inputTracks.filterIndexed { i, track -> i == requestedIndex || !AiMusicFilter.isAiMusic(track) }
        } else {
            inputTracks
        }
        val safeIndex = tracks.indexOfFirst { it.videoId == inputTracks[requestedIndex].videoId }
            .takeIf { it >= 0 } ?: requestedIndex.coerceIn(0, tracks.lastIndex)
        _state.update {
            it.copy(
                queue = tracks,
                queueIndex = safeIndex,
                lyrics = LyricsDoc.EMPTY,
                lyricsSource = null,
                lyricsError = null,
            )
        }
        store.rememberAll(tracks)
        playCurrent()
        if (radio && tracks.size == 1) {
            scope.launch {
                val seed = tracks.first()
                runCatching { withContext(Dispatchers.IO) { youtube.radio(seed.videoId) } }
                    .onSuccess { radioQueue ->
                        if (_state.value.currentTrack?.videoId == seed.videoId && radioQueue.tracks.isNotEmpty()) {
                            val merged = (listOf(seed) + filteredTracks(radioQueue.tracks).filter { it.videoId != seed.videoId })
                                .distinctBy { it.videoId }
                            _state.update { it.copy(queue = merged, queueIndex = 0) }
                            store.rememberAll(merged)
                            saveQueue()
                        }
                    }
            }
        }
    }

    fun playQueueIndex(index: Int) {
        if (index !in _state.value.queue.indices) return
        _state.update { it.copy(queueIndex = index) }
        playCurrent()
    }

    private fun playCurrent(
        startPositionMs: Long = 0,
        refreshed: Boolean = false,
        excludedItags: Set<Int> = emptySet(),
        bypassLocal: Boolean = false,
    ) {
        val track = _state.value.currentTrack ?: return
        scope.launch {
            _state.update { it.copy(error = null) }
            if (!refreshed) loadLyrics(track)
            val localFile = if (bypassLocal) null else store.download(track.videoId)?.path?.let(::File)?.takeIf { it.isFile }
            if (localFile != null) {
                pendingTrack = track
                pendingCandidates = emptyList()
                pendingCandidateIndex = 0
                pendingStartPositionMs = startPositionMs
                pendingRefreshed = false
                pendingNotified = false
                attemptedItags.clear()
                runCatching { player.load(localFile.absolutePath, "NadaKreasi", startPositionMs) }
                    .onFailure { showError("File unduhan gagal diputar", it) }
                onPlaybackChanged?.invoke()
                saveQueue()
                return@launch
            }
            runCatching {
                val stream = withContext(Dispatchers.IO) { youtube.stream(track.videoId) }
                val candidates = stream.formats
                    .filter { it.url.isNotBlank() && it.itag !in excludedItags }
                    .sortedWith(
                        compareByDescending<com.auvalys.engine.model.AudioFormat> {
                            if (it.bitrate in 1..320_000) it.bitrate else 0
                        }.thenByDescending { it.isOpus }
                    )
                    .distinctBy { it.itag }
                if (candidates.isEmpty()) error("Tidak ada format audio lain yang bisa dicoba")
                pendingTrack = track
                pendingCandidates = candidates
                pendingCandidateIndex = 0
                pendingUserAgent = stream.userAgent
                pendingStartPositionMs = startPositionMs
                pendingRefreshed = refreshed
                if (!refreshed) {
                    pendingNotified = false
                    attemptedItags.clear()
                }
                loadPendingCandidate()
            }.onFailure {
                showError("Lagu gagal diputar", it)
                onPlaybackChanged?.invoke()
            }
        }
    }

    private suspend fun loadPendingCandidate() {
        val format = pendingCandidates.getOrNull(pendingCandidateIndex)
            ?: error("Tidak ada format audio yang bisa diputar")
        attemptedItags += format.itag
        player.load(format.url, pendingUserAgent, pendingStartPositionMs)
        onPlaybackChanged?.invoke()
        saveQueue()
    }

    private fun retryPlayback(): Boolean {
        val track = pendingTrack ?: return false
        if (_state.value.currentTrack?.videoId != track.videoId) return false
        scope.launch {
            if (pendingCandidates.isEmpty()) {
                playCurrent(startPositionMs = pendingStartPositionMs, bypassLocal = true)
            } else if (pendingCandidateIndex + 1 < pendingCandidates.size) {
                pendingCandidateIndex += 1
                runCatching { loadPendingCandidate() }
                    .onFailure { showError("Lagu gagal diputar", it) }
            } else if (!pendingRefreshed) {
                playCurrent(
                    startPositionMs = pendingStartPositionMs,
                    refreshed = true,
                    excludedItags = attemptedItags.toSet(),
                )
            } else {
                _state.update {
                    it.copy(error = "Semua format stream lagu ini gagal diputar. Coba lagu lain atau putar ulang sebentar lagi.")
                }
                onPlaybackChanged?.invoke()
            }
        }
        return true
    }

    private fun onPlaybackLoaded() {
        val track = pendingTrack ?: _state.value.currentTrack ?: return
        if (_state.value.currentTrack?.videoId != track.videoId || pendingNotified) return
        pendingNotified = true
        if (lastHistoryVideoId != track.videoId) {
            lastHistoryVideoId = track.videoId
            store.addHistory(track)
            refreshLibrary()
        }
        LinuxNotifier.nowPlaying(track)
        onPlaybackChanged?.invoke()
        saveQueue()
    }

    fun togglePlay() {
        scope.launch {
            val current = _state.value.currentTrack
            if (current == null) {
                _state.value.queue.firstOrNull()?.let { playTracks(_state.value.queue, 0) }
                return@launch
            }
            if (player.state.value.playing) {
                player.pause()
            } else if (player.state.value.durationMs > 0) {
                player.play()
            } else {
                playCurrent(store.loadQueue().positionMs)
            }
            onPlaybackChanged?.invoke()
            saveQueue()
        }
    }

    fun pause() {
        scope.launch {
            player.pause()
            onPlaybackChanged?.invoke()
            saveQueue()
        }
    }

    fun play() {
        scope.launch {
            if (_state.value.currentTrack != null && player.state.value.durationMs > 0) {
                player.play()
            } else {
                playCurrent(store.loadQueue().positionMs)
            }
            onPlaybackChanged?.invoke()
        }
    }

    fun next(auto: Boolean = false) {
        val state = _state.value
        if (state.queue.isEmpty()) return
        if (auto && state.repeatMode == RepeatMode.ONE) {
            playCurrent()
            return
        }
        val nextIndex = when {
            state.shuffle && state.queue.size > 1 -> {
                var candidate = state.queueIndex
                while (candidate == state.queueIndex) {
                    candidate = Random.nextInt(state.queue.size)
                }
                candidate
            }
            state.queueIndex < state.queue.lastIndex -> state.queueIndex + 1
            state.repeatMode == RepeatMode.ALL -> 0
            else -> -1
        }
        if (nextIndex < 0) {
            scope.launch { player.stop() }
            return
        }
        _state.update { it.copy(queueIndex = nextIndex) }
        playCurrent()
    }

    fun previous() {
        val state = _state.value
        if (state.queue.isEmpty()) return
        if (player.state.value.positionMs > 3_000) {
            seekTo(0)
            return
        }
        val previousIndex = if (state.queueIndex > 0) {
            state.queueIndex - 1
        } else if (state.repeatMode == RepeatMode.ALL) {
            state.queue.lastIndex
        } else {
            0
        }
        _state.update { it.copy(queueIndex = previousIndex) }
        playCurrent()
    }

    fun seekTo(positionMs: Long) {
        scope.launch {
            player.seekTo(positionMs.coerceAtLeast(0))
            onPlaybackChanged?.invoke()
            saveQueue()
        }
    }

    fun setVolume(volume: Float) {
        scope.launch {
            player.setVolume(volume)
            onPlaybackChanged?.invoke()
            saveQueue()
        }
    }

    fun toggleShuffle() {
        _state.update { it.copy(shuffle = !it.shuffle) }
        saveQueue()
    }

    fun cycleRepeat() {
        val next = when (_state.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        _state.update { it.copy(repeatMode = next) }
        saveQueue()
        onPlaybackChanged?.invoke()
    }

    fun setShuffle(value: Boolean) {
        _state.update { it.copy(shuffle = value) }
        saveQueue()
        onPlaybackChanged?.invoke()
    }

    fun setRepeatMode(value: RepeatMode) {
        _state.update { it.copy(repeatMode = value) }
        saveQueue()
        onPlaybackChanged?.invoke()
    }

    fun toggleFavorite(track: Track) {
        val favorite = track.videoId !in _state.value.favoriteIds
        store.setFavorite(track, favorite)
        refreshLibrary()
    }

    fun createPlaylist(name: String) {
        if (name.isBlank()) return
        store.createPlaylist(name)
        refreshLibrary()
    }

    fun deletePlaylist(id: Long) {
        store.deletePlaylist(id)
        refreshLibrary()
    }

    fun addToPlaylist(playlistId: Long, track: Track) {
        store.addToPlaylist(playlistId, track)
        refreshLibrary()
    }

    fun removeFromPlaylist(playlistId: Long, track: Track) {
        store.removeFromPlaylist(playlistId, track.videoId)
        refreshLibrary()
    }

    fun refreshLibrary() {
        val favorites = store.favorites()
        _state.update {
            it.copy(
                favorites = favorites,
                favoriteIds = favorites.map { track -> track.videoId }.toSet(),
                history = store.history(),
                playlists = store.playlists(),
            )
        }
    }

    private fun loadLyrics(track: Track) {
        lyricsJob?.cancel()
        val cached = store.loadLyrics(track.videoId)
        if (cached != null) {
            val doc = LrcFormat.parse(cached.second)
            if (!doc.isEmpty) {
                _state.update {
                    it.copy(
                        lyrics = doc,
                        lyricsSource = cached.first,
                        lyricsLoading = false,
                        lyricsError = null,
                    )
                }
                return
            }
        }
        _state.update {
            it.copy(
                lyrics = LyricsDoc.EMPTY,
                lyricsSource = null,
                lyricsLoading = true,
                lyricsError = null,
            )
        }
        lyricsJob = scope.launch {
            val query = SongQuery(
                title = track.title,
                artists = track.artists.map { it.name },
                album = track.album?.title,
                durationSec = track.durationSec,
                videoId = track.videoId,
                isVideo = track.isVideo,
            )
            when (val result = runCatching {
                withContext(Dispatchers.IO) { lyricsFinder.find(query, FinderSettings()) }
            }.getOrElse { FindResult.NoConnection }) {
                is FindResult.Found -> {
                    if (_state.value.currentTrack?.videoId == track.videoId) {
                        val doc = result.lyrics.doc
                        val source = result.lyrics.source.displayName
                        store.saveLyrics(track.videoId, source, LrcFormat.write(doc))
                        _state.update {
                            it.copy(
                                lyrics = doc,
                                lyricsSource = source,
                                lyricsLoading = false,
                                lyricsError = null,
                            )
                        }
                    }
                }
                is FindResult.NotFound -> {
                    if (_state.value.currentTrack?.videoId == track.videoId) {
                        _state.update {
                            it.copy(
                                lyricsLoading = false,
                                lyricsError = "Lirik belum ditemukan untuk lagu ini.",
                            )
                        }
                    }
                }
                FindResult.NoConnection -> {
                    if (_state.value.currentTrack?.videoId == track.videoId) {
                        _state.update {
                            it.copy(
                                lyricsLoading = false,
                                lyricsError = "Sumber lirik belum bisa dihubungi.",
                            )
                        }
                    }
                }
            }
        }
    }

    private fun setLoading(value: Boolean) {
        _state.update { it.copy(loading = value) }
    }

    private fun showError(prefix: String, error: Throwable) {
        val detail = error.message?.takeIf { it.isNotBlank() } ?: error.javaClass.simpleName
        _state.update { it.copy(error = "$prefix: $detail") }
    }

    private fun scheduleSave() {
        saveJob?.cancel()
        saveJob = scope.launch {
            delay(750)
            saveQueue()
        }
    }

    private fun saveQueue() {
        val state = _state.value
        store.saveQueue(
            SavedQueue(
                tracks = state.queue,
                index = state.queueIndex,
                positionMs = player.state.value.positionMs,
                shuffle = state.shuffle,
                repeatMode = state.repeatMode.ordinal,
                volume = player.state.value.volume,
            )
        )
    }

    override fun close() {
        saveQueue()
        player.close()
        store.close()
        scope.cancel()
    }
}
