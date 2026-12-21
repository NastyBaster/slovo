package ua.slovo.data

import android.content.Context
import ua.slovo.game.Level
import ua.slovo.game.LevelRef
import ua.slovo.game.Levels

/** Reads the levels, the word list and the about text that ship inside the APK. */
object GameAssets {
    private const val LEVEL_PATH = "levels/level-%03d.json"
    private const val INDEX_PATH = "levels/index.json"
    private const val WORDS_PATH = "words/uk.txt"
    private const val ABOUT_PATH = "about.txt"

    fun level(context: Context, id: Int): Level =
        Levels.parse(read(context, LEVEL_PATH.format(id)))

    /** The levels this build ships, in playing order. */
    fun index(context: Context): List<LevelRef> =
        Levels.parseIndex(read(context, INDEX_PATH)).levels

    /** The licence and attribution text shown from the screen. */
    fun about(context: Context): String = read(context, ABOUT_PATH)

    /** The shipped dictionary, upper case, one word per line, `#` lines ignored. */
    fun dictionary(context: Context): Set<String> =
        read(context, WORDS_PATH)
            .lineSequence()
            .map { it.trim().uppercase() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .toSet()

    private fun read(context: Context, path: String): String =
        context.assets.open(path).bufferedReader().use { it.readText() }
}
