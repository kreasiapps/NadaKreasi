package id.kreasiapps.nadakreasi

import com.auvalys.engine.model.ArtistRef
import com.auvalys.engine.model.Track
import id.kreasiapps.nadakreasi.data.LocalStore
import id.kreasiapps.nadakreasi.data.SavedQueue
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocalStoreTest {
    @Test
    fun favoritesPlaylistsHistoryAndQueuePersist() {
        val file = File.createTempFile("nadakreasi-test", ".db")
        file.delete()
        val track = Track(
            videoId = "abcdefghijk",
            title = "Lagu Uji",
            artists = listOf(ArtistRef("Artis Uji")),
            durationSec = 180,
        )
        LocalStore(file).use { store ->
            store.setFavorite(track, true)
            assertEquals(listOf(track.videoId), store.favorites().map { it.videoId })

            val playlistId = store.createPlaylist("Favorit lokal")
            store.addToPlaylist(playlistId, track)
            assertEquals("Favorit lokal", store.playlists().single().name)
            assertEquals(track.videoId, store.playlists().single().tracks.single().videoId)

            store.addHistory(track)
            assertEquals(track.videoId, store.history().single().videoId)

            store.saveQueue(SavedQueue(listOf(track), index = 0, positionMs = 42_000, volume = 0.6f))
            assertEquals(42_000, store.loadQueue().positionMs)
            assertTrue(store.isFavorite(track.videoId))
        }
        file.delete()
    }
}
