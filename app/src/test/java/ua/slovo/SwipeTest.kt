package ua.slovo

import org.junit.Assert.assertEquals
import org.junit.Test
import ua.slovo.game.Swipe

/**
 * The swipe rule. Each case here is a thing a finger does on a real wheel, and the bug that
 * prompted them: dragging over the same tile appended its letter every time, so ЛІ came out six
 * times from a wheel holding one Л and one І.
 */
class SwipeTest {
    @Test
    fun `moving onto the same tile again changes nothing`() {
        val path = listOf(0, 1, 2)
        assertEquals(path, Swipe.extend(path, 2))
        assertEquals(path, Swipe.extend(path, 2))
    }

    @Test
    fun `a tile already in the word cannot be added a second time`() {
        val path = listOf(3, 1, 4, 1, 5)
        val extended = Swipe.extend(path, 1)
        assertEquals(listOf(3, 1), extended)
        assertEquals("a tile appears once", 1, extended.count { it == 1 })
    }

    @Test
    fun `retracing shortens the word`() {
        val path = listOf(0, 1, 2, 3)
        assertEquals(listOf(0, 1, 2), Swipe.extend(path, 2))
        assertEquals(listOf(0, 1), Swipe.extend(listOf(0, 1, 2), 1))
        assertEquals(listOf(0), Swipe.extend(listOf(0, 1), 0))
    }

    @Test
    fun `a new tile is appended`() {
        assertEquals(listOf(0, 1), Swipe.extend(listOf(0), 1))
        assertEquals(listOf(5), Swipe.extend(emptyList(), 5))
    }

    @Test
    fun `a whole word cannot use a tile twice`() {
        val letters = listOf("Л", "І", "Т", "А", "К")
        var path: List<Int> = emptyList()
        for (tile in listOf(0, 1, 0, 1, 0, 1, 0, 1)) {
            path = Swipe.extend(path, tile)
        }
        assertEquals(listOf(0, 1), path)
        assertEquals("ЛІ", path.joinToString("") { letters[it] })
        assertEquals("no tile is used twice", path.size, path.distinct().size)
    }
}
