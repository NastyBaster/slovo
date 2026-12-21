package ua.slovo.game

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Which way a word runs from its first letter. */
@Serializable
enum class Direction { ACROSS, DOWN }

/** One word of the level and where its first letter sits on the board. */
@Serializable
data class PlacedWord(
    val word: String,
    val row: Int,
    val column: Int,
    val direction: Direction,
)

/**
 * A level: the wheel of letters, the board the words are hidden on, and the words themselves.
 *
 * Levels are data, not code. They live in `assets/levels/level-001.json` and are produced by
 * `tools/generate_level.py` from a much smaller spec file, so a new level is a spec plus one
 * command and no Kotlin at all.
 */
@Serializable
data class Level(
    val id: Int,
    val title: String,
    val letters: List<String>,
    val rows: Int,
    val columns: Int,
    val words: List<PlacedWord>,
    val bonusWords: List<String> = emptyList(),
) {
    /** The words that have to be found before the level is finished, in the order they are drawn. */
    val boardWords: List<String> get() = words.map { it.word }
}

/** One entry of `assets/levels/index.json`. */
@Serializable
data class LevelRef(val id: Int, val title: String)

@Serializable
data class LevelIndex(val levels: List<LevelRef>)

object Levels {
    private val json = Json { ignoreUnknownKeys = true }

    /** Reads a level from its JSON text. Throws if the file is malformed. */
    fun parse(text: String): Level = json.decodeFromString(Level.serializer(), text)

    /** Reads the list of levels the app ships, in playing order. */
    fun parseIndex(text: String): LevelIndex = json.decodeFromString(LevelIndex.serializer(), text)
}
