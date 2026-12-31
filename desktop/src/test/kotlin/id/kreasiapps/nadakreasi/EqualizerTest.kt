package id.kreasiapps.nadakreasi

import id.kreasiapps.nadakreasi.player.Equalizer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EqualizerTest {
    @Test
    fun buildsMpvFilterAndRoundTripsGains() {
        val gains = Equalizer.presets.getValue("Bass")
        val filter = Equalizer.mpvFilter(gains, enabled = true)
        assertTrue(filter.contains("equalizer=f=31"))
        assertTrue(filter.contains("equalizer=f=16000"))
        assertEquals(gains, Equalizer.decode(Equalizer.encode(gains)))
        assertEquals("", Equalizer.mpvFilter(gains, enabled = false))
        assertEquals("", Equalizer.mpvFilter(Equalizer.presets.getValue("Flat"), enabled = true))
    }
}
