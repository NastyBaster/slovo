package ua.slovo.data

import android.content.Context
import ua.slovo.game.Level
import ua.slovo.game.Levels

/** Reads the level files and the word list that ship inside the APK. */
object GameAssets {
    private const val LEVEL_PATH = "levels/level-%03d.json"
    private const val WORDS_PATH = "words/uk.txt"

    fun level(context: Context, id: Int): Level =
        Levels.parse(read(context, LEVEL_PATH.format(id)))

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
