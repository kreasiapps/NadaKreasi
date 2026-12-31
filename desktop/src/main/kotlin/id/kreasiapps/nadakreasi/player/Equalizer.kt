package id.kreasiapps.nadakreasi.player

import java.util.Locale

object Equalizer {
    val bandsHz = listOf(31, 62, 125, 250, 500, 1_000, 2_000, 4_000, 8_000, 16_000)
    val bandLabels = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")

    val presets: Map<String, List<Float>> = linkedMapOf(
        "Flat" to listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f),
        "Bass" to listOf(6f, 5f, 4f, 2f, 0f, -1f, -1f, 0f, 1f, 2f),
        "Vokal" to listOf(-3f, -2f, -1f, 1f, 3f, 4f, 4f, 3f, 1f, 0f),
        "Dangdut" to listOf(5f, 4f, 3f, 1f, 0f, 2f, 3f, 3f, 2f, 1f),
        "Pop" to listOf(3f, 2f, 0f, -1f, 0f, 2f, 3f, 3f, 2f, 1f),
        "Rock" to listOf(4f, 3f, 1f, -1f, -2f, 0f, 2f, 3f, 4f, 4f),
        "Jazz" to listOf(3f, 2f, 1f, 2f, 0f, -1f, 0f, 1f, 2f, 3f),
        "Treble" to listOf(-2f, -2f, -1f, 0f, 0f, 1f, 3f, 4f, 5f, 6f),
    )

    fun normalize(gains: List<Float>): List<Float> =
        List(bandsHz.size) { index -> (gains.getOrNull(index) ?: 0f).coerceIn(-12f, 12f) }

    fun mpvFilter(gains: List<Float>, enabled: Boolean): String {
        if (!enabled) return ""
        val normalized = normalize(gains)
        if (normalized.all { it == 0f }) return ""
        return bandsHz.zip(normalized).joinToString(",") { (frequency, gain) ->
            String.format(
                Locale.US,
                "equalizer=f=%d:width_type=o:width=1:g=%.1f",
                frequency,
                gain,
            )
        }
    }

    fun encode(gains: List<Float>): String =
        normalize(gains).joinToString(",") { String.format(Locale.US, "%.1f", it) }

    fun decode(value: String?): List<Float> =
        normalize(value.orEmpty().split(',').mapNotNull { it.trim().toFloatOrNull() })
}
