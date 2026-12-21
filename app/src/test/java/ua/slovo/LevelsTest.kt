package ua.slovo

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.slovo.game.Board
import ua.slovo.game.GameSession
import ua.slovo.game.Levels
import ua.slovo.game.PlayResult

/**
 * Every level the app ships, not just the one the tests were written against.
 *
 * The index is the app's list of levels; these tests hold it to the files that actually exist, and
 * hold each file to the rules: the board is consistent, the words fit the wheel, the words are in
 * the shipped dictionary, and the level can be played to the end.
 */
class LevelsTest {
    private val index = Levels.parseIndex(File("src/main/assets/levels/index.json").readText()).levels
    private val dictionary: Set<String> = File("src/main/assets/words/uk.txt")
        .readLines()
        .map { it.trim().uppercase() }
        .filter { it.isNotEmpty() && !it.startsWith("#") }
        .toSet()

    private fun levelFile(id: Int) = File("src/main/assets/levels/%s.json".format("level-%03d".format(id)))

    @Test
    fun `the index lists consecutive levels, each with a file`() {
        assertTrue("the index is empty", index.isNotEmpty())
        assertEquals("levels must be numbered 1..n", (1..index.size).toList(), index.map { it.id })
        for (entry in index) {
            assertTrue("level ${entry.id} has no file", levelFile(entry.id).exists())
            assertTrue("level ${entry.id} has no title", entry.title.isNotBlank())
        }
    }

    @Test
    fun `every level is legal and can be finished`() {
        for (entry in index) {
            val level = Levels.parse(levelFile(entry.id).readText())
            val board = Board.from(level)
            assertEquals(level.rows, board.rows)

            val session = GameSession(level, dictionary)
            for (placed in level.words) {
                assertTrue("${placed.word} is not in uk.txt", placed.word in dictionary)
                assertTrue("${placed.word} cannot be spelled on level ${level.id}", session.canSpell(placed.word))
            }
            for (word in level.bonusWords) {
                assertTrue("$word is not in uk.txt", word in dictionary)
            }
            for (placed in level.words) {
                val result = session.play(placed.word)
                assertTrue("${placed.word} gave $result", result is PlayResult.Accepted)
            }
            assertTrue("level ${level.id} does not finish", session.isComplete)
        }
    }

    @Test
    fun `level 2 is harder than level 1 but the same kind of puzzle`() {
        val first = Levels.parse(levelFile(1).readText())
        val second = Levels.parse(levelFile(2).readText())
        assertTrue("level 2 should have a bigger wheel", second.letters.size > first.letters.size)
        assertTrue("level 2 should have more words", second.words.size >= first.words.size)
    }
}
