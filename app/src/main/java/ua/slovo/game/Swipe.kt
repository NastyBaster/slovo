package ua.slovo.game

/**
 * The path a finger has drawn across the wheel.
 *
 * A tile can be used once per word, the way the game being modelled does it:
 *
 * - moving onto the tile the finger is already on changes nothing;
 * - moving back onto a tile used earlier in the word drops everything after it, so retracing
 *   shortens the word instead of starting a new one;
 * - any other tile is appended.
 *
 * Pure Kotlin, no Compose and no Android, so the whole rule is tested on the JVM.
 */
object Swipe {
    /** Where the path goes when the finger reaches [tile]. Returns the same list when nothing changes. */
    fun extend(path: List<Int>, tile: Int): List<Int> {
        if (path.lastOrNull() == tile) return path
        val earlier = path.indexOf(tile)
        if (earlier >= 0) return path.subList(0, earlier + 1).toList()
        return path + tile
    }
}
