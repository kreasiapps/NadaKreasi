package id.kreasiapps.nadakreasi.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.auvalys.engine.model.Album
import com.auvalys.engine.model.Artist
import com.auvalys.engine.model.MusicItem
import com.auvalys.engine.model.Playlist
import com.auvalys.engine.model.Shelf
import com.auvalys.engine.model.Thumbnail
import com.auvalys.engine.model.Track
import com.auvalys.engine.model.pick
import com.auvalys.engine.model.sized
import id.kreasiapps.nadakreasi.AppController
import id.kreasiapps.nadakreasi.Detail
import id.kreasiapps.nadakreasi.Page
import id.kreasiapps.nadakreasi.RepeatMode
import id.kreasiapps.nadakreasi.UiScale
import id.kreasiapps.nadakreasi.player.Equalizer

private val KreasiOrange = Color(0xFFEA580C)

@Composable
fun NadaKreasiTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors = if (dark) {
        darkColorScheme(
            primary = KreasiOrange,
            onPrimary = Color.White,
            secondary = Color(0xFFFDBA74),
            primaryContainer = Color(0xFF7C2D12),
            onPrimaryContainer = Color(0xFFFFEDD5),
            secondaryContainer = Color(0xFF7C2D12),
            onSecondaryContainer = Color.White,
            background = Color(0xFF121110),
            onBackground = Color(0xFFF5F0EB),
            surface = Color(0xFF1C1917),
            onSurface = Color(0xFFF5F0EB),
            surfaceVariant = Color(0xFF292524),
            onSurfaceVariant = Color(0xFFCFC4BB),
            outline = Color(0xFF57534E),
            outlineVariant = Color(0xFF44403C),
        )
    } else {
        lightColorScheme(
            primary = KreasiOrange,
            onPrimary = Color.White,
            secondary = Color(0xFF9A3412),
            primaryContainer = Color(0xFFFFEDD5),
            onPrimaryContainer = Color(0xFF7C2D12),
            secondaryContainer = Color(0xFFFFEDD5),
            onSecondaryContainer = Color(0xFF7C2D12),
            background = Color(0xFFF6F6F4),
            onBackground = Color(0xFF201713),
            surface = Color.White,
            onSurface = Color(0xFF201713),
            surfaceVariant = Color(0xFFF3EDE8),
            onSurfaceVariant = Color(0xFF6B5D55),
            outline = Color(0xFFC9BBAE),
            outlineVariant = Color(0xFFE7DDD4),
        )
    }
    val typography = Typography(
        headlineLarge = TextStyle(fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold),
        headlineMedium = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.Bold),
        titleLarge = TextStyle(fontSize = 21.sp, lineHeight = 27.sp, fontWeight = FontWeight.Bold),
        titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
        bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
        bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
        bodySmall = TextStyle(fontSize = 12.5.sp, lineHeight = 17.sp),
        labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold),
        labelMedium = TextStyle(fontSize = 12.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium),
    )
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NadaKreasiApp(controller: AppController) {
    val state by controller.state.collectAsState()
    val player by controller.playerState.collectAsState()
    var searchText by remember { mutableStateOf("") }
    var trackForPlaylist by remember { mutableStateOf<Track?>(null) }
    var showCreatePlaylist by remember { mutableStateOf(false) }

    NadaKreasiTheme(state.darkTheme) {
        val baseDensity = LocalDensity.current
        CompositionLocalProvider(
            LocalDensity provides Density(
                density = baseDensity.density * state.uiScale.factor,
                fontScale = baseDensity.fontScale,
            ),
        ) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            BoxWithConstraints(Modifier.fillMaxSize()) {
                val compact = maxWidth < 900.dp
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        Sidebar(
                            compact = compact,
                            page = state.page,
                            darkTheme = state.darkTheme,
                            autostart = state.autostart,
                            uiScale = state.uiScale,
                            filterAiMusic = state.filterAiMusic,
                            onPage = controller::setPage,
                            onToggleTheme = controller::toggleTheme,
                            onToggleAutostart = controller::toggleAutostart,
                            onCycleUiScale = controller::cycleUiScale,
                            onToggleAiMusicFilter = controller::toggleAiMusicFilter,
                        )
                        Column(Modifier.weight(1f).fillMaxHeight()) {
                            Header(
                                searchText = searchText,
                                onSearchText = { searchText = it },
                                onSearch = { controller.search(searchText) },
                                loading = state.loading,
                            )
                            state.error?.let { error ->
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 6.dp),
                                    shape = RoundedCornerShape(12.dp),
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            error,
                                            Modifier.weight(1f),
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        TextButton(onClick = controller::clearError) { Text("Tutup") }
                                    }
                                }
                            }
                            Box(Modifier.weight(1f).fillMaxWidth()) {
                                val detail = state.detail
                                when {
                                    detail != null -> DetailScreen(
                                        detail = detail,
                                        controller = controller,
                                        favoriteIds = state.favoriteIds,
                                        onAddToPlaylist = { trackForPlaylist = it },
                                    )
                                    state.page == Page.HOME -> ShelfPage(
                                        title = "Beranda",
                                        shelves = state.homeShelves,
                                        loading = state.loading,
                                        emptyText = "Beranda belum termuat. Periksa koneksi lalu coba lagi.",
                                        controller = controller,
                                        favoriteIds = state.favoriteIds,
                                        onAddToPlaylist = { trackForPlaylist = it },
                                        onRetry = controller::loadHome,
                                    )
                                    state.page == Page.EXPLORE -> ShelfPage(
                                        title = "Jelajahi",
                                        shelves = state.exploreShelves,
                                        loading = state.loading,
                                        emptyText = "Halaman Jelajahi belum termuat.",
                                        controller = controller,
                                        favoriteIds = state.favoriteIds,
                                        onAddToPlaylist = { trackForPlaylist = it },
                                        onRetry = controller::loadExplore,
                                    )
                                    state.page == Page.SEARCH -> SearchScreen(
                                        query = state.searchQuery,
                                        shelves = state.searchResult?.shelves.orEmpty(),
                                        top = state.searchResult?.top,
                                        loading = state.loading,
                                        controller = controller,
                                        favoriteIds = state.favoriteIds,
                                        onAddToPlaylist = { trackForPlaylist = it },
                                    )
                                    state.page == Page.LIBRARY -> LibraryScreen(
                                        controller = controller,
                                        onCreatePlaylist = { showCreatePlaylist = true },
                                        onAddToPlaylist = { trackForPlaylist = it },
                                    )
                                    state.page == Page.DOWNLOADS -> DownloadsScreen(controller)
                                    state.page == Page.EQUALIZER -> EqualizerScreen(controller)
                                    state.page == Page.QUEUE -> QueueScreen(controller)
                                    state.page == Page.LYRICS -> LyricsScreen(controller)
                                }
                                if (state.loading) {
                                    CircularProgressIndicator(
                                        Modifier.align(Alignment.TopEnd).padding(20.dp).size(28.dp)
                                    )
                                }
                            }
                        }
                    }
                    PlayerBar(
                        controller = controller,
                        onOpenLyrics = { controller.setPage(Page.LYRICS) },
                        onOpenQueue = { controller.setPage(Page.QUEUE) },
                    )
                }
            }
        }

        if (showCreatePlaylist) {
            CreatePlaylistDialog(
                onDismiss = { showCreatePlaylist = false },
                onCreate = {
                    controller.createPlaylist(it)
                    showCreatePlaylist = false
                },
            )
        }
        trackForPlaylist?.let { track ->
            AddToPlaylistDialog(
                track = track,
                playlists = state.playlists,
                onDismiss = { trackForPlaylist = null },
                onCreate = { showCreatePlaylist = true },
                onAdd = { playlistId ->
                    controller.addToPlaylist(playlistId, track)
                    trackForPlaylist = null
                },
            )
        }
    }
    }
}

@Composable
private fun Sidebar(
    compact: Boolean,
    page: Page,
    darkTheme: Boolean,
    autostart: Boolean,
    uiScale: UiScale,
    filterAiMusic: Boolean,
    onPage: (Page) -> Unit,
    onToggleTheme: () -> Unit,
    onToggleAutostart: () -> Unit,
    onCycleUiScale: () -> Unit,
    onToggleAiMusicFilter: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.width(if (compact) 76.dp else 232.dp).fillMaxHeight(),
    ) {
        Column(Modifier.fillMaxHeight().verticalScroll(rememberScrollState()).padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(42.dp).clip(CircleShape).background(KreasiOrange),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.MusicNote, null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                if (!compact) {
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("NadaKreasi", fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 23.sp)
                        Text("Kreasi Apps", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.5.sp, lineHeight = 16.sp)
                    }
                }
            }
            Spacer(Modifier.height(26.dp))
            NavItem(Icons.Filled.Home, "Beranda", page == Page.HOME, compact) { onPage(Page.HOME) }
            NavItem(Icons.Filled.Explore, "Jelajahi", page == Page.EXPLORE, compact) { onPage(Page.EXPLORE) }
            NavItem(Icons.Filled.Search, "Cari", page == Page.SEARCH, compact) { onPage(Page.SEARCH) }
            NavItem(Icons.Filled.LibraryMusic, "Library", page == Page.LIBRARY, compact) { onPage(Page.LIBRARY) }
            NavItem(Icons.Filled.Download, "Unduhan", page == Page.DOWNLOADS, compact) { onPage(Page.DOWNLOADS) }
            NavItem(Icons.Filled.Equalizer, "Equalizer", page == Page.EQUALIZER, compact) { onPage(Page.EQUALIZER) }
            NavItem(Icons.AutoMirrored.Filled.QueueMusic, "Antrean", page == Page.QUEUE, compact) { onPage(Page.QUEUE) }
            NavItem(Icons.Filled.Lyrics, "Lirik", page == Page.LYRICS, compact) { onPage(Page.LYRICS) }
            Spacer(Modifier.height(24.dp))
            NavItem(
                Icons.Filled.PowerSettingsNew,
                if (autostart) "Autostart aktif" else "Autostart mati",
                autostart,
                compact,
                onToggleAutostart,
            )
            NavItem(
                Icons.Filled.FilterAlt,
                if (filterAiMusic) "Saring musik AI aktif" else "Saring musik AI mati",
                filterAiMusic,
                compact,
                onToggleAiMusicFilter,
            )
            NavItem(
                Icons.Filled.FormatSize,
                "Ukuran UI: ${uiScale.label}",
                false,
                compact,
                onCycleUiScale,
            )
            NavItem(
                if (darkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                if (darkTheme) "Mode terang" else "Mode gelap",
                false,
                compact,
                onToggleTheme,
            )
            if (!compact) {
                Text(
                    "v0.2.1 • Linux",
                    Modifier.padding(start = 12.dp, top = 10.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

@Composable
private fun NavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable(onClick = onClick),
    ) {
        Row(
            Modifier.height(46.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (compact) Arrangement.Center else Arrangement.Start,
        ) {
            Icon(
                icon,
                label,
                modifier = Modifier.size(22.dp),
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            if (!compact) {
                Spacer(Modifier.width(12.dp))
                Text(label, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
            }
        }
    }
}

@Composable
private fun Header(
    searchText: String,
    onSearchText: (String) -> Unit,
    onSearch: () -> Unit,
    loading: Boolean,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = onSearchText,
            modifier = Modifier.weight(1f),
            singleLine = true,
            placeholder = { Text("Cari lagu, album, artis, playlist…") },
            leadingIcon = { Icon(Icons.Filled.Search, null, Modifier.size(22.dp)) },
            shape = RoundedCornerShape(28.dp),
        )
        Spacer(Modifier.width(10.dp))
        Button(onClick = onSearch, enabled = searchText.isNotBlank() && !loading) {
            Text("Cari")
        }
    }
}

@Composable
private fun ShelfPage(
    title: String,
    shelves: List<Shelf>,
    loading: Boolean,
    emptyText: String,
    controller: AppController,
    favoriteIds: Set<String>,
    onAddToPlaylist: (Track) -> Unit,
    onRetry: () -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp),
    ) {
        item {
            Text(title, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
        if (shelves.isEmpty() && !loading) {
            item {
                EmptyState(emptyText, "Muat ulang", onRetry)
            }
        }
        items(shelves) { shelf ->
            ShelfSection(shelf, controller, favoriteIds, onAddToPlaylist)
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun ShelfSection(
    shelf: Shelf,
    controller: AppController,
    favoriteIds: Set<String>,
    onAddToPlaylist: (Track) -> Unit,
) {
    Column {
        shelf.label?.takeIf { it.isNotBlank() }?.let {
            Text(it, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            shelf.title ?: "Untuk kamu",
            fontSize = 21.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(12.dp))
        val tracks = shelf.items.filterIsInstance<Track>()
        if (tracks.size >= 3 && tracks.size == shelf.items.size) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                tracks.take(6).forEachIndexed { index, track ->
                    TrackRow(
                        track = track,
                        isFavorite = track.videoId in favoriteIds,
                        onPlay = { controller.playTracks(tracks, index) },
                        onToggleFavorite = { controller.toggleFavorite(track) },
                        onAddToPlaylist = { onAddToPlaylist(track) },
                        downloaded = controller.state.collectAsState().value.downloads.any { it.track.videoId == track.videoId },
                        downloadProgress = controller.state.collectAsState().value.downloadProgress[track.videoId],
                        onDownload = { controller.downloadTrack(track) },
                    )
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(shelf.items) { item ->
                    MusicCard(
                        item = item,
                        onClick = { controller.openItem(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchScreen(
    query: String,
    shelves: List<Shelf>,
    top: MusicItem?,
    loading: Boolean,
    controller: AppController,
    favoriteIds: Set<String>,
    onAddToPlaylist: (Track) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            Text(
                if (query.isBlank()) "Pencarian" else "Hasil untuk “$query”",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        if (query.isBlank()) {
            item { EmptyState("Ketik judul lagu, nama artis, album, atau playlist di kolom pencarian.") }
        } else if (shelves.isEmpty() && top == null && !loading) {
            item { EmptyState("Tidak ada hasil yang bisa ditampilkan untuk pencarian ini.") }
        }
        top?.let { item ->
            item {
                Text("Hasil teratas", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                MusicCard(item, wide = true) { controller.openItem(item) }
            }
        }
        items(shelves) { shelf ->
            ShelfSection(shelf, controller, favoriteIds, onAddToPlaylist)
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun DetailScreen(
    detail: Detail,
    controller: AppController,
    favoriteIds: Set<String>,
    onAddToPlaylist: (Track) -> Unit,
) {
    when (detail) {
        is Detail.AlbumDetail -> TrackListDetail(
            title = detail.page.album.title,
            subtitle = listOfNotNull(
                detail.page.album.artists.joinToString(", ") { it.name }.ifBlank { null },
                detail.page.album.year?.toString(),
                detail.page.summary,
            ).joinUniqueParts(),
            thumbnails = detail.page.album.thumbnails,
            tracks = detail.page.tracks,
            shelves = detail.page.shelves,
            controller = controller,
            favoriteIds = favoriteIds,
            onAddToPlaylist = onAddToPlaylist,
        )
        is Detail.PlaylistDetail -> TrackListDetail(
            title = detail.page.playlist.title,
            subtitle = listOfNotNull(
                detail.page.playlist.author?.name,
                detail.page.playlist.subtitle,
                detail.page.count?.let { "$it lagu" },
            ).joinUniqueParts(),
            thumbnails = detail.page.playlist.thumbnails,
            tracks = detail.page.tracks,
            shelves = emptyList(),
            controller = controller,
            favoriteIds = favoriteIds,
            onAddToPlaylist = onAddToPlaylist,
        )
        is Detail.ArtistDetail -> LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(22.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                DetailHeader(
                    title = detail.page.artist.title,
                    subtitle = listOfNotNull(
                        detail.page.artist.subtitle,
                        detail.page.monthlyListeners,
                        detail.page.subscribers,
                    ).joinUniqueParts(),
                    thumbnails = detail.page.artist.thumbnails,
                    onBack = controller::closeDetail,
                )
            }
            items(detail.page.shelves) { shelf ->
                ShelfSection(shelf, controller, favoriteIds, onAddToPlaylist)
            }
        }
        is Detail.ShelfDetail -> ShelfPage(
            title = detail.title,
            shelves = detail.shelves,
            loading = false,
            emptyText = "Tidak ada isi.",
            controller = controller,
            favoriteIds = favoriteIds,
            onAddToPlaylist = onAddToPlaylist,
            onRetry = controller::closeDetail,
        )
    }
}

@Composable
private fun TrackListDetail(
    title: String,
    subtitle: String,
    thumbnails: List<Thumbnail>,
    tracks: List<Track>,
    shelves: List<Shelf>,
    controller: AppController,
    favoriteIds: Set<String>,
    onAddToPlaylist: (Track) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            DetailHeader(title, subtitle, thumbnails, controller::closeDetail)
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { controller.playTracks(tracks, 0) },
                enabled = tracks.isNotEmpty(),
            ) {
                Icon(Icons.Filled.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text("Putar semua")
            }
        }
        itemsIndexed(tracks) { index, track ->
            TrackRow(
                track = track,
                isFavorite = track.videoId in favoriteIds,
                onPlay = { controller.playTracks(tracks, index) },
                onToggleFavorite = { controller.toggleFavorite(track) },
                onAddToPlaylist = { onAddToPlaylist(track) },
                downloaded = controller.state.collectAsState().value.downloads.any { it.track.videoId == track.videoId },
                downloadProgress = controller.state.collectAsState().value.downloadProgress[track.videoId],
                onDownload = { controller.downloadTrack(track) },
            )
        }
        items(shelves) { shelf ->
            ShelfSection(shelf, controller, favoriteIds, onAddToPlaylist)
        }
    }
}

@Composable
private fun DetailHeader(
    title: String,
    subtitle: String,
    thumbnails: List<Thumbnail>,
    onBack: () -> Unit,
) {
    Column {
        TextButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
            Spacer(Modifier.width(6.dp))
            Text("Kembali")
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Cover(thumbnails, Modifier.size(150.dp), rounded = 18.dp)
            Spacer(Modifier.width(20.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 32.sp, fontWeight = FontWeight.Bold, maxLines = 3)
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun LibraryScreen(
    controller: AppController,
    onCreatePlaylist: () -> Unit,
    onAddToPlaylist: (Track) -> Unit,
) {
    val state by controller.state.collectAsState()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Library", Modifier.weight(1f), fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Button(onClick = onCreatePlaylist) {
                    Icon(Icons.Filled.Add, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Playlist baru")
                }
            }
        }
        item {
            SectionTitle("Favorit")
            if (state.favorites.isEmpty()) {
                EmptyState("Belum ada lagu favorit. Tekan ikon hati pada lagu untuk menyimpannya di sini.")
            } else {
                Column {
                    state.favorites.forEachIndexed { index, track ->
                        TrackRow(
                            track = track,
                            isFavorite = true,
                            onPlay = { controller.playTracks(state.favorites, index) },
                            onToggleFavorite = { controller.toggleFavorite(track) },
                            onAddToPlaylist = { onAddToPlaylist(track) },
                            downloaded = state.downloads.any { it.track.videoId == track.videoId },
                            downloadProgress = state.downloadProgress[track.videoId],
                            onDownload = { controller.downloadTrack(track) },
                        )
                    }
                }
            }
        }
        item {
            SectionTitle("Playlist lokal")
            if (state.playlists.isEmpty()) {
                EmptyState("Belum ada playlist lokal.")
            }
        }
        items(state.playlists) { playlist ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.PlaylistPlay, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(playlist.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text("${playlist.tracks.size} lagu", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Button(
                            onClick = { controller.playTracks(playlist.tracks, 0) },
                            enabled = playlist.tracks.isNotEmpty(),
                        ) {
                            Icon(Icons.Filled.PlayArrow, null)
                            Text("Putar")
                        }
                        IconButton(onClick = { controller.deletePlaylist(playlist.id) }) {
                            Icon(Icons.Filled.Delete, "Hapus playlist")
                        }
                    }
                    if (playlist.tracks.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        playlist.tracks.forEachIndexed { index, track ->
                            TrackRow(
                                track = track,
                                isFavorite = track.videoId in state.favoriteIds,
                                onPlay = { controller.playTracks(playlist.tracks, index) },
                                onToggleFavorite = { controller.toggleFavorite(track) },
                                onAddToPlaylist = { onAddToPlaylist(track) },
                                onRemove = { controller.removeFromPlaylist(playlist.id, track) },
                                downloaded = state.downloads.any { it.track.videoId == track.videoId },
                                downloadProgress = state.downloadProgress[track.videoId],
                                onDownload = { controller.downloadTrack(track) },
                            )
                        }
                    }
                }
            }
        }
        item {
            SectionTitle("Terakhir diputar")
            if (state.history.isEmpty()) {
                EmptyState("Riwayat putar masih kosong.")
            } else {
                Column {
                    state.history.take(30).forEachIndexed { index, track ->
                        TrackRow(
                            track = track,
                            isFavorite = track.videoId in state.favoriteIds,
                            onPlay = { controller.playTracks(state.history, index) },
                            onToggleFavorite = { controller.toggleFavorite(track) },
                            onAddToPlaylist = { onAddToPlaylist(track) },
                            downloaded = state.downloads.any { it.track.videoId == track.videoId },
                            downloadProgress = state.downloadProgress[track.videoId],
                            onDownload = { controller.downloadTrack(track) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueScreen(controller: AppController) {
    val state by controller.state.collectAsState()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item {
            Text("Antrean", fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                if (state.queue.isEmpty()) "Antrean kosong." else "${state.queue.size} lagu",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(14.dp))
        }
        itemsIndexed(state.queue) { index, track ->
            Surface(
                color = if (index == state.queueIndex) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    Color.Transparent
                },
                shape = RoundedCornerShape(14.dp),
            ) {
                TrackRow(
                    track = track,
                    isFavorite = track.videoId in state.favoriteIds,
                    onPlay = { controller.playQueueIndex(index) },
                    onToggleFavorite = { controller.toggleFavorite(track) },
                    onAddToPlaylist = {},
                    showMenu = false,
                    downloaded = state.downloads.any { it.track.videoId == track.videoId },
                    downloadProgress = state.downloadProgress[track.videoId],
                    onDownload = { controller.downloadTrack(track) },
                )
            }
        }
    }
}

@Composable
private fun LyricsScreen(controller: AppController) {
    val state by controller.state.collectAsState()
    val player by controller.playerState.collectAsState()
    val track = state.currentTrack
    val lines = state.lyrics.lines.filter { it.text.isNotBlank() || it.startMs >= 0 }
    val currentIndex = lines.indexOfLast { it.startMs in 0..player.positionMs }
    val listState = rememberLazyListState()

    LaunchedEffect(currentIndex, track?.videoId) {
        if (currentIndex >= 0) {
            listState.animateScrollToItem((currentIndex - 2).coerceAtLeast(0))
        }
    }

    Column(Modifier.fillMaxSize().padding(22.dp)) {
        Text("Lirik", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text(
            track?.let { "${it.title} — ${it.artistNames}" } ?: "Belum ada lagu yang dipilih.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        state.lyricsSource?.let {
            Text("Sumber: $it", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
        }
        Spacer(Modifier.height(18.dp))
        when {
            state.lyricsLoading -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(24.dp))
                Spacer(Modifier.width(12.dp))
                Text("Mencari lirik…")
            }
            lines.isEmpty() -> EmptyState(state.lyricsError ?: "Lirik belum tersedia.")
            else -> LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 80.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                itemsIndexed(lines) { index, line ->
                    val active = index == currentIndex
                    Text(
                        line.text.ifBlank { "♪" },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = line.startMs >= 0) { controller.seekTo(line.startMs) }
                            .padding(horizontal = 8.dp),
                        fontSize = if (active) 30.sp else 22.sp,
                        lineHeight = if (active) 38.sp else 30.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        color = if (active) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DownloadsScreen(controller: AppController) {
    val state by controller.state.collectAsState()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Unduhan", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "${state.downloads.size} lagu • tersimpan di ~/Music/NadaKreasi • diputar offline lebih dulu",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Button(onClick = controller::openDownloadsFolder) {
                    Icon(Icons.Filled.FolderOpen, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Buka folder")
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        if (state.downloads.isEmpty() && state.downloadProgress.isEmpty()) {
            item { EmptyState("Belum ada unduhan. Tekan ikon unduh pada lagu untuk menyimpannya offline.") }
        }
        items(state.downloads) { download ->
            val index = state.downloads.indexOf(download)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(16.dp),
            ) {
                Column(Modifier.padding(10.dp)) {
                    TrackRow(
                        track = download.track,
                        isFavorite = download.track.videoId in state.favoriteIds,
                        onPlay = { controller.playTracks(state.downloads.map { it.track }, index) },
                        onToggleFavorite = { controller.toggleFavorite(download.track) },
                        onAddToPlaylist = {},
                        downloaded = true,
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            "${formatBytes(download.sizeBytes)} • ${download.path}",
                            Modifier.weight(1f),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        TextButton(onClick = { controller.deleteDownload(download) }) {
                            Icon(Icons.Filled.Delete, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Hapus")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EqualizerScreen(controller: AppController) {
    val state by controller.state.collectAsState()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(22.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Equalizer", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "10 band • preset ${state.equalizerPreset} • perubahan langsung terdengar di mpv",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(if (state.equalizerEnabled) "Aktif" else "Mati", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(8.dp))
                Switch(
                    checked = state.equalizerEnabled,
                    onCheckedChange = controller::setEqualizerEnabled,
                )
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(Equalizer.presets.keys.toList()) { preset ->
                    FilterChip(
                        selected = state.equalizerPreset == preset,
                        onClick = { controller.setEqualizerPreset(preset) },
                        label = { Text(preset) },
                    )
                }
            }
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(18.dp),
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Equalizer.bandLabels.forEachIndexed { index, label ->
                        val gain = state.equalizerGains.getOrElse(index) { 0f }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(label, Modifier.width(52.dp), fontWeight = FontWeight.SemiBold)
                            Slider(
                                value = gain,
                                onValueChange = { controller.setEqualizerGain(index, it) },
                                valueRange = -12f..12f,
                                steps = 47,
                                enabled = state.equalizerEnabled,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                "%+.1f dB".format(gain),
                                Modifier.width(72.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row {
                        Spacer(Modifier.weight(1f))
                        TextButton(onClick = controller::resetEqualizer) { Text("Reset Flat") }
                    }
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String = when {
    bytes >= 1024L * 1024L -> "%.1f MB".format(bytes / 1024.0 / 1024.0)
    bytes >= 1024L -> "%.1f KB".format(bytes / 1024.0)
    else -> "$bytes B"
}

@Composable
private fun PlayerBar(
    controller: AppController,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
) {
    val state by controller.state.collectAsState()
    val player by controller.playerState.collectAsState()
    val track = state.currentTrack
    var dragging by remember(track?.videoId) { mutableStateOf(false) }
    var dragPosition by remember(track?.videoId) { mutableFloatStateOf(0f) }
    val duration = player.durationMs.takeIf { it > 0 }
        ?: track?.durationSec?.times(1000L)
        ?: 0L
    val position = if (dragging) dragPosition.toLong() else player.positionMs

    Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 10.dp) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Cover(track?.thumbnails.orEmpty(), Modifier.size(58.dp), rounded = 10.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.width(240.dp)) {
                    Text(
                        track?.title ?: "Belum ada lagu",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        track?.artistNames ?: "Pilih lagu untuk mulai mendengarkan",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 13.sp,
                    )
                }
                IconButton(
                    onClick = { track?.let(controller::toggleFavorite) },
                    enabled = track != null,
                ) {
                    Icon(
                        if (track?.videoId in state.favoriteIds) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        "Favorit",
                        tint = if (track?.videoId in state.favoriteIds) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
                IconButton(
                    onClick = { track?.let(controller::downloadTrack) },
                    enabled = track != null && state.downloads.none { it.track.videoId == track.videoId },
                ) {
                    Icon(
                        Icons.Filled.Download,
                        "Unduh lagu",
                        tint = if (state.downloads.any { it.track.videoId == track?.videoId }) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = controller::toggleShuffle) {
                    Icon(
                        Icons.Filled.Shuffle,
                        "Acak",
                        tint = if (state.shuffle) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    )
                }
                IconButton(onClick = controller::previous, enabled = track != null) {
                    Icon(Icons.Filled.SkipPrevious, "Sebelumnya", Modifier.size(30.dp))
                }
                FilledIconButton(
                    onClick = controller::togglePlay,
                    enabled = track != null,
                    modifier = Modifier.size(52.dp),
                ) {
                    if (player.loading) {
                        CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 3.dp)
                    } else {
                        Icon(
                            if (player.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            if (player.playing) "Jeda" else "Putar",
                            Modifier.size(30.dp),
                        )
                    }
                }
                IconButton(onClick = { controller.next() }, enabled = track != null) {
                    Icon(Icons.Filled.SkipNext, "Berikutnya", Modifier.size(30.dp))
                }
                IconButton(onClick = controller::cycleRepeat) {
                    Icon(
                        if (state.repeatMode == RepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                        "Ulangi",
                        tint = if (state.repeatMode != RepeatMode.OFF) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onOpenLyrics) { Icon(Icons.Filled.Lyrics, "Lirik") }
                IconButton(onClick = onOpenQueue) { Icon(Icons.AutoMirrored.Filled.QueueMusic, "Antrean") }
                Icon(Icons.Filled.VolumeUp, null)
                Slider(
                    value = player.volume,
                    onValueChange = controller::setVolume,
                    valueRange = 0f..1f,
                    modifier = Modifier.width(110.dp),
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(formatTime(position), fontSize = 12.sp, modifier = Modifier.width(48.dp))
                Slider(
                    value = position.toFloat(),
                    onValueChange = {
                        dragging = true
                        dragPosition = it
                    },
                    onValueChangeFinished = {
                        controller.seekTo(dragPosition.toLong())
                        dragging = false
                    },
                    valueRange = 0f..duration.coerceAtLeast(1L).toFloat(),
                    enabled = track != null && duration > 0,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    formatTime(duration),
                    fontSize = 12.sp,
                    modifier = Modifier.width(48.dp),
                    textAlign = TextAlign.End,
                )
            }
            player.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun MusicCard(item: MusicItem, wide: Boolean = false, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.width(if (wide) 320.dp else 176.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(Modifier.padding(12.dp)) {
            Cover(
                item.thumbnails,
                Modifier.fillMaxWidth().aspectRatio(1f),
                rounded = 14.dp,
            )
            Spacer(Modifier.height(10.dp))
            Text(item.title, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                itemSubtitle(item),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TrackRow(
    track: Track,
    isFavorite: Boolean,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onRemove: (() -> Unit)? = null,
    showMenu: Boolean = true,
    downloaded: Boolean = false,
    downloadProgress: Float? = null,
    onDownload: () -> Unit = {},
) {
    var menuOpen by remember { mutableStateOf(false) }
    ListItem(
        modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onPlay),
        colors = androidx.compose.material3.ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
        leadingContent = { Cover(track.thumbnails, Modifier.size(54.dp), rounded = 10.dp) },
        headlineContent = {
            Text(track.title, fontSize = 15.sp, lineHeight = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
        },
        supportingContent = {
            Text(
                listOfNotNull(
                    track.artistNames.ifBlank { null },
                    track.album?.title,
                    track.durationSec?.let { formatTime(it * 1000L) },
                ).joinUniqueParts(),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (downloadProgress != null) {
                    CircularProgressIndicator(
                        progress = { downloadProgress.coerceIn(0f, 1f) },
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 3.dp,
                    )
                } else {
                    IconButton(onClick = onDownload, enabled = !downloaded) {
                        Icon(
                            Icons.Filled.Download,
                            if (downloaded) "Sudah terunduh" else "Unduh lagu",
                            tint = if (downloaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        if (isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        "Favorit",
                        tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (onRemove != null) {
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Filled.Delete, "Hapus dari playlist")
                    }
                }
                if (showMenu) {
                    Box {
                        IconButton(onClick = { menuOpen = true }) {
                            Icon(Icons.Filled.MoreVert, "Menu lagu")
                        }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Putar") },
                                onClick = {
                                    menuOpen = false
                                    onPlay()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(if (downloaded) "Sudah terunduh" else "Unduh lagu") },
                                enabled = !downloaded && downloadProgress == null,
                                onClick = {
                                    menuOpen = false
                                    onDownload()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Tambah ke playlist") },
                                onClick = {
                                    menuOpen = false
                                    onAddToPlaylist()
                                },
                            )
                            DropdownMenuItem(
                                text = { Text(if (isFavorite) "Hapus dari favorit" else "Tambah ke favorit") },
                                onClick = {
                                    menuOpen = false
                                    onToggleFavorite()
                                },
                            )
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun Cover(
    thumbnails: List<Thumbnail>,
    modifier: Modifier,
    rounded: androidx.compose.ui.unit.Dp,
) {
    val url = thumbnails.pick(320)?.sized(480)
    Box(
        modifier.clip(RoundedCornerShape(rounded)).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        if (url != null) {
            AsyncImage(
                model = url,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
        } else {
            Icon(
                Icons.Filled.MusicNote,
                null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(34.dp),
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(title, fontSize = 21.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun EmptyState(text: String, action: String? = null, onAction: (() -> Unit)? = null) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.MusicNote, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp))
            Spacer(Modifier.height(10.dp))
            Text(text, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (action != null && onAction != null) {
                Spacer(Modifier.height(12.dp))
                Button(onClick = onAction) { Text(action) }
            }
        }
    }
}

@Composable
private fun CreatePlaylistDialog(onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Playlist baru") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama playlist") },
                singleLine = true,
            )
        },
        confirmButton = {
            Button(onClick = { onCreate(name) }, enabled = name.isNotBlank()) { Text("Buat") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}

@Composable
private fun AddToPlaylistDialog(
    track: Track,
    playlists: List<id.kreasiapps.nadakreasi.data.LocalPlaylist>,
    onDismiss: () -> Unit,
    onCreate: () -> Unit,
    onAdd: (Long) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah ke playlist") },
        text = {
            Column {
                Text(track.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(14.dp))
                if (playlists.isEmpty()) {
                    Text("Belum ada playlist lokal.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    playlists.forEach { playlist ->
                        ListItem(
                            modifier = Modifier.clickable { onAdd(playlist.id) },
                            leadingContent = { Icon(Icons.Filled.PlaylistPlay, null) },
                            headlineContent = { Text(playlist.name) },
                            supportingContent = { Text("${playlist.tracks.size} lagu") },
                        )
                    }
                }
                HorizontalDivider(Modifier.padding(vertical = 8.dp))
                TextButton(onClick = onCreate) {
                    Icon(Icons.Filled.Add, null)
                    Spacer(Modifier.width(6.dp))
                    Text("Buat playlist baru")
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        },
    )
}

private fun itemSubtitle(item: MusicItem): String = when (item) {
    is Track -> listOfNotNull(
        item.artistNames.ifBlank { null },
        item.durationSec?.let { formatTime(it * 1000L) },
    ).joinUniqueParts()
    is Album -> listOfNotNull(
        item.kind,
        item.artists.joinToString(", ") { it.name }.ifBlank { null },
        item.year?.toString(),
    ).joinUniqueParts()
    is Artist -> item.subtitle ?: "Artis"
    is Playlist -> listOfNotNull(item.author?.name, item.subtitle, item.count?.let { "$it lagu" })
        .joinToString(" • ")
}

private fun formatTime(ms: Long): String {
    if (ms <= 0) return "0:00"
    val totalSeconds = ms / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%d:%02d".format(minutes, seconds)
    }
}


private fun List<String?>.joinUniqueParts(): String {
    val parts = mapNotNull { it?.trim()?.takeIf(String::isNotBlank) }
    return parts.filterIndexed { index, part ->
        parts.none { other -> other !== part && other.contains(part, ignoreCase = true) } &&
            parts.indexOfFirst { it.equals(part, ignoreCase = true) } == index
    }.joinToString(" • ")
}
