package ua.slovo

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.slovo.game.Levels

/**
 * Guards the shipped word list against the mistake that got into the first version of the game:
 * Russian forms sitting in a Ukrainian dictionary, where they look plausible and play fine.
 *
 * The list is hand-written, so this is a net, not a proof: it catches the forms someone has
 * already caught by hand and recorded in tools/russian-forms.txt.
 */
class WordsTest {
    private fun read(file: File): List<String> = file.readLines()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("#") }

    private val words = read(File("src/main/assets/words/uk.txt"))
    private val blocked = read(File("../tools/russian-forms.txt")).map { it.uppercase() }.toSet()

    @Test
    fun `the word list is upper case, unique and non-empty`() {
        assertTrue("the word list is empty", words.isNotEmpty())
        for (word in words) {
            assertEquals("$word is not upper case", word.uppercase(), word)
        }
        assertEquals("the word list has duplicates", words.size, words.distinct().size)
    }

    @Test
    fun `no Russian-only form is in the word list`() {
        val found = words.filter { it in blocked }
        assertTrue("these are Russian, not Ukrainian: ${found.joinToString()}", found.isEmpty())
    }

    @Test
    fun `every level word is Ukrainian and in the word list`() {
        val dictionary = words.toSet()
        val levels = File("src/main/assets/levels").listFiles()
            .orEmpty()
            .filter { it.name.startsWith("level-") }
        assertTrue("no level files", levels.isNotEmpty())
        for (file in levels) {
            val level = Levels.parse(file.readText())
            val levelWords = level.words.map { it.word } + level.bonusWords
            for (word in levelWords) {
                assertTrue("$word is a Russian-only form", word !in blocked)
                assertTrue("$word is missing from uk.txt", word in dictionary)
            }
        }
    }
}
