package ua.slovo

import org.junit.Assert.assertTrue
import org.junit.Test
import ua.slovo.ui.contrastPairs
import ua.slovo.ui.contrastRatio

/**
 * The theme's contrast, measured rather than eyeballed.
 *
 * A dark palette is easy to make pretty and easy to make unreadable: mid grey on mid grey looks
 * fine in a screenshot and fails the moment someone plays in daylight. Each pair below carries
 * the ratio it has to reach, and this fails the build when one drops under it.
 */
class ContrastTest {
    @Test
    fun `every colour pair reaches its contrast minimum`() {
        val failures = mutableListOf<String>()
        for (pair in contrastPairs) {
            val ratio = contrastRatio(pair.foreground, pair.background)
            val line = "%-42s %5.2f : 1  (needs %.1f)  %s".format(
                pair.name,
                ratio,
                pair.minimum,
                if (ratio >= pair.minimum) "ok" else "FAILS",
            )
            println(line)
            if (ratio < pair.minimum) failures += line
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }
}
