package ua.slovo

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.slovo.game.Board
import ua.slovo.game.GameSession
import ua.slovo.game.Levels
import ua.slovo.game.PlayResult
import ua.slovo.game.Rejection

/**
 * The shipped level, checked the way a player would meet it: the board has to be consistent, every
 * word has to be spellable from the wheel, and playing every word has to finish the level.
 *
 * Unit tests read the asset files straight off disk, so the same files the APK ships are the ones
 * under test.
 */
class LevelTest {
    private val level = Levels.parse(File("src/main/assets/levels/level-001.json").readText())
    private val dictionary: Set<String> = File("src/main/assets/words/uk.txt")
        .readLines()
        .map { it.trim().uppercase() }
        .filter { it.isNotEmpty() && !it.startsWith("#") }
        .toSet()

    @Test
    fun `board is consistent and inside its bounds`() {
        val board = Board.from(level)
        assertEquals(level.rows, board.rows)
        assertEquals(level.columns, board.columns)
    }

    @Test
    fun `every board word can be spelled from the wheel`() {
        val session = GameSession(level, dictionary)
        for (placed in level.words) {
            assertTrue(placed.word, session.canSpell(placed.word))
        }
    }

    @Test
    fun `every board word is in the shipped dictionary`() {
        for (placed in level.words) {
            assertTrue("${placed.word} is missing from uk.txt", placed.word in dictionary)
        }
    }

    @Test
    fun `the wheel cannot spell a word with a letter it does not have`() {
        val session = GameSession(level, dictionary)
        assertFalse(session.canSpell("МОРЕ"))
        assertFalse(session.canSpell("ТАРІЛКАА"))
    }

    @Test
    fun `playing every word finishes the level`() {
        val session = GameSession(level, dictionary)
        assertFalse(session.isComplete)
        for (placed in level.words) {
            val result = session.play(placed.word)
            assertTrue("${placed.word} gave $result", result is PlayResult.Accepted)
            assertTrue("${placed.word} should fill the board", (result as PlayResult.Accepted).onBoard)
        }
        assertTrue(session.isComplete)
        assertEquals(level.words.size, session.foundWords.size)
    }

    @Test
    fun `a word outside the wheel is rejected`() {
        val session = GameSession(level, dictionary)
        val result = session.play("МОРЕ")
        assertEquals(PlayResult.Rejected("МОРЕ", Rejection.NOT_IN_WHEEL), result)
        assertFalse(session.isComplete)
    }

    @Test
    fun `a word the dictionary does not know is rejected`() {
        val session = GameSession(level, dictionary)
        val result = session.play("КРАТ")
        assertEquals(PlayResult.Rejected("КРАТ", Rejection.NOT_IN_WORD_LIST), result)
    }

    @Test
    fun `words shorter than three letters are ignored`() {
        val session = GameSession(level, dictionary)
        assertEquals(PlayResult.TooShort, session.play("ІК"))
    }

    @Test
    fun `a word already found cannot be claimed twice`() {
        val session = GameSession(level, dictionary)
        assertTrue(session.play("КАРТА") is PlayResult.Accepted)
        assertEquals(PlayResult.Rejected("КАРТА", Rejection.ALREADY_FOUND), session.play("КАРТА"))
    }

    @Test
    fun `a dictionary word off the board counts as a bonus`() {
        val session = GameSession(level, dictionary)
        val result = session.play("КІЛ")
        assertTrue(result is PlayResult.Accepted)
        assertFalse((result as PlayResult.Accepted).onBoard)
        assertEquals(listOf("КІЛ"), session.bonusWordsFound)
        assertFalse(session.isComplete)
    }
}
